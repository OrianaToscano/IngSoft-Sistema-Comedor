package ar.uba.fi.ingsoft1.buffet.common.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService implements MailSender {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send(MailContent content) throws MessagingException {
        MimeMessage message = generateMimeMessageWith(content);

        mailSender.send(message);
    }

    private MimeMessage generateMimeMessageWith(MailContent content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        fillMessage(helper, content);

        return message;
    }

    private void fillMessage(MimeMessageHelper helper, MailContent content) throws MessagingException {
        helper.setTo(content.receiverEmail());
        helper.setSubject(content.subject());
        helper.setText(content.body(), true);
    }
}
