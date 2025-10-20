package ar.uba.fi.ingsoft1.buffet.user;

public record UserDTO(
        String username,
        String role,
        String name,
        String surname,
        String email,
        Integer age,
        String gender,
        String address
) {
    public UserDTO(User user) {
        this(user.getUsername(), user.getRole(), user.getName(), user.getSurname(), user.getEmail(), user.getAge(), user.getGender(), user.getAddress());
    }
}
