package com.techtrio.ecommerce.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.techtrio.ecommerce.dto.ErroResponse;
import com.techtrio.ecommerce.excecao.PagamentoRecusadoException;

import org.junit.jupiter.api.Test;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void deveRetornar400ParaArgumentoInvalido() {

        ResponseEntity<ErroResponse> resposta = handler
                .tratarArgumentoInvalido(new IllegalArgumentException("Inválido"));

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals("Inválido", resposta.getBody().erro());
    }

    @Test
    void deveRetornar422ParaRegraDeNegocio() {

        ResponseEntity<ErroResponse> resposta = handler.tratarRegraDeNegocio(
                new PagamentoRecusadoException("cartão", "saldo insuficiente"));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        assertEquals(
                "Pagamento por cartão recusado: saldo insuficiente",
                resposta.getBody().erro());
    }

    @Test
    void deveRetornar409ParaViolacaoDeIntegridade() {

        ResponseEntity<ErroResponse> resposta = handler.tratarConflito(
                new DataIntegrityViolationException("duplicado"));

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
    }

    @Test
    void deveRetornar400ParaDataInvalida() {

        DateTimeParseException erro = assertThrows(
                DateTimeParseException.class,
                () -> LocalDate.parse("10/12/2026"));

        ResponseEntity<ErroResponse> resposta = handler.tratarDataInvalida(erro);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(
                "Data inválida. Use o formato AAAA-MM-DD.",
                resposta.getBody().erro());
    }
}
