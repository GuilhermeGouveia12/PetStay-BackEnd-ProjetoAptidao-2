package br.com.petstay.exceptions;

import java.util.List;

/**
 * Corpo padrão de erro das APIs do SSM.
 */
public class ErrorResponse {

    private String errorCode;
    private Integer statusCode;
    private String userMessage;
    private String developerMessage;
    private String exceptionMessage;
    private List<String> details;

    public ErrorResponse(Integer statusCode, String userMessage, String developerMessage,
                         String exceptionMessage, List<String> details) {
        this.statusCode = statusCode;
        this.userMessage = userMessage;
        this.developerMessage = developerMessage;
        this.exceptionMessage = exceptionMessage;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getDeveloperMessage() {
        return developerMessage;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public List<String> getDetails() {
        return details;
    }
}
