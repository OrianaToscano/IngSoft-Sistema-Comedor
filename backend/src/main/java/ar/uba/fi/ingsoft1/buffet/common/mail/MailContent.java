package ar.uba.fi.ingsoft1.buffet.common.mail;

public record MailContent (
        String receiverEmail,
        String subject,
        String body
) { }
