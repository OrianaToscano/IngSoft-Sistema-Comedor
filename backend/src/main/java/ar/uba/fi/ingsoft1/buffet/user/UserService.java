package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.buffet.user.refresh_token.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    @Autowired
    UserService(
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            RefreshTokenService refreshTokenService
    ) {
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    var msg = String.format("Username '%s' not found", username);
                    return new UsernameNotFoundException(msg);
                });

        return org.springframework.security.core.userdetails.User
                .withUsername(user.username())
                .password(user.password())
                .authorities("ROLE_" + user.getRole())
                .build();
    }

    Optional<TokenDTO> createUser(UserCreateDTO data) {
        if (userRepository.findByUsername(data.username()).isPresent()) {
            return Optional.empty();
        } else {
            var user = data.asUser(passwordEncoder::encode);
            userRepository.save(user);
            return Optional.of(generateTokens(user));
        }
    }

    Optional<TokenDTO> loginUser(UserCredentials data) {
        Optional<User> maybeUser = userRepository.findByUsername(data.username());
        return maybeUser
                .filter(user -> passwordEncoder.matches(data.password(), user.getPassword()))
                .map(this::generateTokens);
    }

    Optional<TokenDTO> refresh(RefreshDTO data) {
        return refreshTokenService.findByValue(data.refreshToken())
                .map(RefreshToken::user)
                .map(this::generateTokens);
    }

    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getUsername(),
                user.getRole()
        ));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(accessToken, refreshToken.value());
    }

    public List<UserDTO> getUsers() {
        return userRepository.findAll().stream()
                .map(UserDTO::new)
                .filter(userDTO -> !userDTO.role().equals(SecurityConfig.ADMIN_ROLE))
                .toList();
    }

    public Optional<UserDTO> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(UserDTO::new);
    }

    public UserDTO updateRole(UserDTO user) {
        Optional<UserDTO> maybeUser = Optional.empty();
        if (user.role().equals(SecurityConfig.ADMIN_ROLE)) {
            throw new IllegalArgumentException();
        }

        maybeUser = switch (user.role()) {
            case SecurityConfig.USER_ROLE -> promoteUser(user.username());
            case SecurityConfig.EMPLOYEE_ROLE -> demoteUser(user.username());
            default -> maybeUser;
        };

        assert maybeUser.isPresent();
        return maybeUser.get();
    }


    private Optional<UserDTO> promoteUser(String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setRole(SecurityConfig.EMPLOYEE_ROLE);
                    return user;
                        })
                .map(userRepository::save)
                .map(UserDTO::new);
    }

    private Optional<UserDTO> demoteUser(String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setRole(SecurityConfig.USER_ROLE);
                    return user;
                })
                .map(userRepository::save)
                .map(UserDTO::new);
    }

    public void createAdminIfDoesNotExist(UserCreateDTO maybeAdmin) {
        if (!isAdmin(maybeAdmin)) { return; }

        User admin = new User(
                maybeAdmin.username(),
                maybeAdmin.password(),
                SecurityConfig.ADMIN_ROLE,
                maybeAdmin.name(),
                maybeAdmin.surname(),
                maybeAdmin.email(),
                maybeAdmin.age(),
                maybeAdmin.gender(),
                maybeAdmin.address()
        );

        userRepository.save(admin);
    }

    private boolean isAdmin(UserCreateDTO maybeAdmin) {
        String adminUsername = "admin";
        String adminPassword = passwordEncoder.encode("1234");

        Optional<User> admin = userRepository.findByUsername(adminUsername);

        boolean adminWasNotCreatedYet = admin.isEmpty();
        boolean isAdminData = maybeAdmin.username().equals(adminUsername) && maybeAdmin.password().equals(adminPassword);

        return adminWasNotCreatedYet && isAdminData;
    }
}
