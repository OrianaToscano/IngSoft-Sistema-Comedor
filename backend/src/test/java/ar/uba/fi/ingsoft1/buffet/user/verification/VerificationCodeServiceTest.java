package ar.uba.fi.ingsoft1.buffet.user.verification;

import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;


public class VerificationCodeServiceTest {
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_CODE = "523723";
    private static final String EMAIL_BODY = """
    <p>Hola,</p>
    <p>
      Recibimos una solicitud para dar de alta un usuario con esta dirección de correo.
      A continuación se encuentra el código requerido:
    </p>
    
    <div style="
        margin: 20px auto;
        padding: 12px 24px;
        width: fit-content;
        font-size: 28px;
        font-weight: bold;
        background-color: #f3f4f6;
        color: #1d4ed8;
        border-radius: 8px;
        border: 2px dashed #1d4ed8;
        text-align: center;
    ">
      %s
    </div>
    
    <p>
      Este código expirará en %d minutos por motivos de seguridad.
      <br>Si no solicitaste este cambio, podés ignorar este mensaje y la cuenta no será creada.
    </p>
    
    <p>Saludos,<br>El equipo de Soporte</p>
    """.formatted(TEST_CODE, VerificationCode.EXPIRATION_TIME_MINUTES);

    private VerificationCodeService verificationCodeService;
    private VerificationCodeRepository verificationCodeRepository;
    private VerificationCode verificationCode;

    @BeforeEach
    void setup() {
        verificationCodeRepository = mock(VerificationCodeRepository.class);
        verificationCode = mock(VerificationCode.class);

        when(verificationCode.isValid()).thenReturn(true);
        doAnswer(invocation -> {
           when(verificationCode.isValid()).thenReturn(false);
           return null;
        }).when(verificationCode).deactivate();

        when(verificationCodeRepository.save(verificationCode)).thenReturn(verificationCode);
        when(verificationCodeRepository.findByEmailAndCode(TEST_EMAIL, TEST_CODE)).thenReturn(Optional.of(verificationCode));

        verificationCodeService = new VerificationCodeService(
                verificationCodeRepository
        );
    }

    @Test
    void automaticallyGeneratedVerificationCodeIsSavedCorrectly() {
        try (MockedStatic<VerificationCode> mockedCode = Mockito.mockStatic(VerificationCode.class)) {

            mockedCode.when(VerificationCode::generateCode).thenReturn(TEST_CODE);

            String generatedCode = verificationCodeService.generateAndSaveCodeFor(TEST_EMAIL);

            assertEquals(TEST_CODE, generatedCode);
        }
    }

    @Test
    void createMailFromCode() {
        MailContent content = verificationCodeService.getMailContent(TEST_EMAIL, TEST_CODE);

        assertEquals(TEST_EMAIL, content.receiverEmail());
        assertEquals("Solicitud de Creación de Cuenta", content.subject());
        assertEquals(EMAIL_BODY, content.body());
    }

    @Test
    void validatedCodeCannotBeUsedAgain() {
        assertTrue(verificationCodeService.validateCode(TEST_EMAIL, TEST_CODE));
        assertFalse(verificationCodeService.validateCode(TEST_EMAIL, TEST_CODE));
    }
}
