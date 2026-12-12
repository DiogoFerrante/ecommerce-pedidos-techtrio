package com.techtrio.ecommerce.controller;

import java.time.format.DateTimeParseException;

import com.techtrio.ecommerce.dto.ErroResponse;
import com.techtrio.ecommerce.excecao.ECommerceException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Converte as exceções da aplicação em respostas JSON no formato
 * {"erro": "mensagem"}, com o status HTTP adequado.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(
            IllegalArgumentException e) {

        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // Regras de negócio: estoque insuficiente, pagamento recusado,
    // pedido inválido etc.
    @ExceptionHandler(ECommerceException.class)
    public ResponseEntity<ErroResponse> tratarRegraDeNegocio(
            ECommerceException e) {

        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarConflito(
            DataIntegrityViolationException e) {

        return resposta(
                HttpStatus.CONFLICT,
                "Já existe um registro com os mesmos dados únicos."
        );
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<ErroResponse> tratarDataInvalida(
            DateTimeParseException e) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Data inválida. Use o formato AAAA-MM-DD."
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(
            HttpMessageNotReadableException e) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarTipoInvalido(
            MethodArgumentTypeMismatchException e) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Valor inválido para o parâmetro: " + e.getName()
        );
    }

    private ResponseEntity<ErroResponse> resposta(
            HttpStatus status,
            String mensagem) {

        return ResponseEntity.status(status).body(new ErroResponse(mensagem));
    }
}
