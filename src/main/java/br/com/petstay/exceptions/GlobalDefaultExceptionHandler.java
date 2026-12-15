package br.com.petstay.exceptions;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

/**
 * Converte toda exceção da API no ErrorResponse padrão do SSM.
 */
@ControllerAdvice
public class GlobalDefaultExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String MENSAGEM_CAMPOS_INVALIDOS = "Verifique os campos informados.";
    private static final String MENSAGEM_REQUISICAO_INVALIDA = "Requisição inválida. Verifique a URL, o método e os dados enviados.";
    private static final String MENSAGEM_ERRO_GENERICO = "Operação inválida! Ocorreu um erro ao executar a operação.";

    /**
     * 1) Regra de negócio violada: devolve o status e a mensagem que o service informou.
     */
    @ExceptionHandler(DefaultExceptionHandler.class)
    public ResponseEntity<ErrorResponse> tratarRegraDeNegocio(DefaultExceptionHandler ex) {
        ErrorResponse erro = new ErrorResponse(ex.getStatusCode(), ex.getMessage(), null, null, List.of());
        return ResponseEntity.status(ex.getStatusCode()).body(erro);
    }

    /**
     * 2) Erro de Bean Validation (@Valid): 400 com a mensagem de cada campo em details.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .sorted()
                .toList();
        ErrorResponse erro = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), MENSAGEM_CAMPOS_INVALIDOS,
                null, null, detalhes);
        return ResponseEntity.badRequest().body(erro);
    }

    /**
     * Demais erros que o próprio Spring trata (JSON mal formado, data ou enum inválido,
     * rota inexistente...): mantém o status do Spring, mas no formato ErrorResponse.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             @Nullable Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode statusCode,
                                                             WebRequest request) {
        String mensagem = statusCode.is4xxClientError() ? MENSAGEM_REQUISICAO_INVALIDA : MENSAGEM_ERRO_GENERICO;
        ErrorResponse erro = new ErrorResponse(statusCode.value(), mensagem,
                ex.getClass().getName(), ex.getMessage(), List.of());
        return ResponseEntity.status(statusCode).headers(headers).body(erro);
    }

    /**
     * 3) Qualquer outra exceção: 500 com mensagem genérica; detalhes técnicos só para o desenvolvedor.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> tratarErroInesperado(Exception ex) {
        ErrorResponse erro = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), MENSAGEM_ERRO_GENERICO,
                ex.getClass().getName(), ex.getMessage(), List.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
    }
}
