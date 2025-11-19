package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.dtos.*;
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
public class UserService implements UserDetailsService {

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
        if (isUserInfoAlreadyInUse(data)) {
            return Optional.empty();
        } else {
            var user = data.asUser(passwordEncoder::encode);
            userRepository.save(user);
            return Optional.of(generateTokens(user));
        }
    }

    private boolean isUserInfoAlreadyInUse(UserCreateDTO data) {
        return userRepository.findByUsername(data.username()).isPresent() || userRepository.findByEmail(data.email()).isPresent();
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

    public Optional<UserDTO> updateCredit(String username, UserCreditUpdateDTO data) {
        if(data.addedCredit() <= 0){
            throw new IllegalArgumentException("Added credit must be greater than zero");
        }
        return userRepository.findByUsername(username)
                .map(user -> {
                    Float credit = user.getCredit();
                    user.setCredit(credit+data.addedCredit());
                    userRepository.save(user);
                    return new UserDTO(user);
                });
    }

    public Optional<UserDTO> updatePhoto(String username, UserPhotoUpdateDTO data) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setPhotoUrl(data.newUrl());
                    userRepository.save(user);
                    return new UserDTO(user);
                });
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
}
