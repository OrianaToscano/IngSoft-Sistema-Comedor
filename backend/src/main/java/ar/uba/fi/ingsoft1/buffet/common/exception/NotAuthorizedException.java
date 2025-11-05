package ar.uba.fi.ingsoft1.buffet.common.exception;

public class NotAuthorizedException extends RuntimeException {
    private static final String message = "User does not have the authorization for the request";
    public NotAuthorizedException() {
        super(message);
    }
}
