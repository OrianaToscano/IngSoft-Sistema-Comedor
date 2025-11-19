package ar.uba.fi.ingsoft1.buffet.common.mail;

import jakarta.mail.MessagingException;

public interface MailSender {
    void send(MailContent content) throws MessagingException;
}
