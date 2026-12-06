package br.com.agendadocorte.api.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.agendadocorte.api.auth.RecuperacaoSenhaController.CodigoRequest;
import br.com.agendadocorte.api.auth.RecuperacaoSenhaController.RedefinirRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** Confere o formato do código de recuperação de senha: 6 números, como o código que a API gera. */
class RecuperacaoSenhaValidacaoTest {

    private static final String EMAIL = "gabriel.naoki@teste.com";

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void codigoComSeisNumerosPassa() {
        // o código pode começar com zero: a API gera com String.format("%06d")
        assertTrue(validator.validate(new CodigoRequest(EMAIL, "012345")).isEmpty());
    }

    @Test
    void codigoComMenosDeSeisNumerosEhRecusado() {
        assertUmErroNoCodigo(validator.validate(new CodigoRequest(EMAIL, "12345")));
    }

    @Test
    void codigoComLetrasEhRecusado() {
        assertUmErroNoCodigo(validator.validate(new CodigoRequest(EMAIL, "12a456")));
    }

    @Test
    void redefinirComCodigoDeSeisNumerosPassa() {
        assertTrue(validator.validate(new RedefinirRequest(EMAIL, "654321", "senha-nova-123")).isEmpty());
    }

    @Test
    void redefinirComCodigoDeSeteNumerosEhRecusado() {
        assertUmErroNoCodigo(validator.validate(new RedefinirRequest(EMAIL, "1234567", "senha-nova-123")));
    }

    private static <T> void assertUmErroNoCodigo(Set<ConstraintViolation<T>> erros) {
        assertEquals(1, erros.size(), "esperava um erro, veio: " + erros);
        ConstraintViolation<T> erro = erros.iterator().next();
        assertEquals("codigo", erro.getPropertyPath().toString());
        assertEquals("o código tem 6 números", erro.getMessage());
    }
}
