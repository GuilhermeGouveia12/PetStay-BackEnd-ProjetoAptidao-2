package br.com.petstay.exceptions;

/**
 * Exceção de negócio. O service lança quando uma regra é violada, informando
 * o status HTTP e a mensagem que o usuário vai ver.
 * Ex.: throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(), "...");
 */
public class DefaultExceptionHandler extends Exception {

    private final int statusCode;

    public DefaultExceptionHandler(int statusCode, String userMessage) {
        super(userMessage);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
