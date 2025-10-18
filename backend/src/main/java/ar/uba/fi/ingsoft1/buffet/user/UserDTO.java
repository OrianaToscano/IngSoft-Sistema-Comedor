package ar.uba.fi.ingsoft1.buffet.user;

public record UserDTO(
        String username,
        String name,
        String surname,
        String email,
        Integer age,
        String gender,
        String address
) {
    public UserDTO(User user) {
        this(user.getUsername(), user.getName(), user.getSurname(), user.getEmail(), user.getAge(), user.getGender(), user.getAddress());
    }
}
