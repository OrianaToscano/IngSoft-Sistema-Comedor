package ar.uba.fi.ingsoft1.buffet.user.refresh_token;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class RefreshTokenServiceTest {

    private RefreshTokenService refreshTokenService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        long defaultExpirationMillis = 3600000L;
        int defaultLength = 20;
        refreshTokenService = new RefreshTokenService(defaultExpirationMillis, defaultLength, refreshTokenRepository);
    }

    @Test
    void testFindByValue() {
        String tokenValue = "valid-token";

        RefreshToken mockToken = mock(RefreshToken.class);

        when(refreshTokenRepository.findById(tokenValue)).thenReturn(Optional.of(mockToken));
        when(mockToken.isValid()).thenReturn(true);

        Optional<RefreshToken> result = refreshTokenService.findByValue(tokenValue);

        assertTrue(result.isPresent());
        assertEquals(mockToken, result.get());

        verify(refreshTokenRepository, times(1)).delete(mockToken);
    }

    @Test
    void testFindByValueInvalidToken() {
        String tokenValue = "invalid-token";
        RefreshToken mockToken = mock(RefreshToken.class);

        when(refreshTokenRepository.findById(tokenValue)).thenReturn(Optional.of(mockToken));
        when(mockToken.isValid()).thenReturn(false);

        Optional<RefreshToken> result = refreshTokenService.findByValue(tokenValue);

        assertTrue(result.isEmpty());

        verify(refreshTokenRepository, times(1)).delete(mockToken);
    }

    @Test
    void testFindByValueTokenNotFound() {
        String tokenValue = "non-existent-token";

        when(refreshTokenRepository.findById(tokenValue)).thenReturn(Optional.empty());

        Optional<RefreshToken> result = refreshTokenService.findByValue(tokenValue);

        assertTrue(result.isEmpty());

        verify(refreshTokenRepository, never()).delete(any());
    }
}
