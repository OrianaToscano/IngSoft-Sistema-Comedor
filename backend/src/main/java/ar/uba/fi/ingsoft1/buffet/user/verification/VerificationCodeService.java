package ar.uba.fi.ingsoft1.buffet.user.verification;

import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VerificationCodeService {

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
    """;

    private final VerificationCodeRepository verificationCodeRepository;

    public VerificationCodeService(VerificationCodeRepository repository) {
        this.verificationCodeRepository = repository;
    }

    public String generateAndSaveCodeFor(String email) {
        String code = VerificationCode.generateCode();

        VerificationCode verificationCode = new VerificationCode(email, code);
        verificationCodeRepository.save(verificationCode);

        return code;
    }

    public boolean validateCode(String email, String code) {
        Optional<VerificationCode> maybeCode = verificationCodeRepository.findByEmailAndCode(email, code);

        if (maybeCode.isEmpty()) {
            return false;
        }

        VerificationCode verificationCode = maybeCode.get();

        if (verificationCode.isValid()) {
            verificationCode.deactivate();
            verificationCodeRepository.save(verificationCode);
            return true;
        }

        return false;
    }

    public MailContent getMailContent(String email, String code) {
        String formattedBody = EMAIL_BODY.formatted(code, VerificationCode.EXPIRATION_TIME_MINUTES);

        return new MailContent(email, "Solicitud de Creación de Cuenta", formattedBody);
    }
}
