package ar.uba.fi.ingsoft1.buffet.common.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EmailServiceTest {

    private static final String CONTENT_EMAIL = "test@example.com";
    private static final String CONTENT_SUBJECT = "test subject";
    private static final String CONTENT_BODY = "test body";

    JavaMailSender mailSender;
    EmailService emailService;
    MimeMessage mimeMessage;

    @BeforeEach
    void setup() {
        mailSender = mock(JavaMailSender.class);
        emailService = new EmailService(mailSender);

        mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendShouldGenerateMimeMessageAndSendIt() throws MessagingException {
        MailContent content = new MailContent(
                CONTENT_EMAIL,
                CONTENT_SUBJECT,
                CONTENT_BODY
        );

        emailService.send(content);

        verify(mailSender, times(1)).send(mimeMessage);

        assertEquals(CONTENT_EMAIL, mimeMessage.getAllRecipients()[0].toString());
        assertEquals(CONTENT_SUBJECT, mimeMessage.getSubject());
    }
}
