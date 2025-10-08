package ar.uba.fi.ingsoft1.buffet.config.security;

public record JwtUserDetails(
        String username,
        String role
) {
}