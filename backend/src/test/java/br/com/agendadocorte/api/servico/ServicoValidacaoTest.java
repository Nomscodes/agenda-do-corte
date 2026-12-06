package br.com.agendadocorte.api.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.agendadocorte.api.servico.dto.ComboRequest;
import br.com.agendadocorte.api.servico.dto.ServicoRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** Confere as validações da tela de serviços (serviço e combo), as mesmas que o @Valid aplica no controller. */
class ServicoValidacaoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void servicoComoOFrontEnviaPassaNaValidacao() {
        assertTrue(validator.validate(servico("45.00", 30)).isEmpty());
    }

    @Test
    void servicoComPrecoZeroEhRecusado() {
        assertUmErro(validator.validate(servico("0.00", 30)), "preco", "o valor precisa ser maior que zero");
    }

    @Test
    void servicoComTresCasasDecimaisEhRecusado() {
        assertUmErro(validator.validate(servico("45.555", 30)), "preco",
                "o valor pode ter até 8 dígitos inteiros e 2 casas decimais");
    }

    @Test
    void servicoComMaisDe8DigitosInteirosEhRecusado() {
        assertUmErro(validator.validate(servico("123456789.00", 30)), "preco",
                "o valor pode ter até 8 dígitos inteiros e 2 casas decimais");
    }

    @Test
    void servicoNoMaiorValorQueOBancoGuardaPassa() {
        // a coluna é numeric(10,2): 8 dígitos inteiros e 2 casas decimais
        assertTrue(validator.validate(servico("99999999.99", 30)).isEmpty());
    }

    @Test
    void tempoMedioForaDe5Em5MinutosEhRecusado() {
        assertUmErro(validator.validate(servico("45.00", 32)), "duracaoDe5em5",
                "o tempo médio precisa ser de 5 em 5 minutos");
    }

    @Test
    void tempoMedioDe5Em5MinutosPassa() {
        for (int minutos : new int[] {5, 15, 45, 600}) {
            assertTrue(validator.validate(servico("45.00", minutos)).isEmpty(), minutos + " minutos deveria passar");
        }
    }

    @Test
    void comboComoOFrontEnviaPassaNaValidacao() {
        assertTrue(validator.validate(combo("70.00")).isEmpty());
    }

    @Test
    void comboComTresCasasDecimaisEhRecusado() {
        assertUmErro(validator.validate(combo("70.005")), "preco",
                "o valor pode ter até 8 dígitos inteiros e 2 casas decimais");
    }

    @Test
    void comboComPrecoZeroEhRecusado() {
        assertUmErro(validator.validate(combo("0")), "preco", "informe o valor final do combo");
    }

    private static ServicoRequest servico(String preco, int duracao) {
        return new ServicoRequest("Corte Gabriel Naoki", null, new BigDecimal(preco), duracao,
                List.of(UUID.randomUUID()), null);
    }

    private static ComboRequest combo(String preco) {
        return new ComboRequest("Corte + Barba Gabriel Naoki", List.of(UUID.randomUUID(), UUID.randomUUID()),
                new BigDecimal(preco), List.of(UUID.randomUUID()));
    }

    private static <T> void assertUmErro(Set<ConstraintViolation<T>> erros, String campo, String mensagem) {
        assertEquals(1, erros.size(), "esperava um erro, veio: " + erros);
        ConstraintViolation<T> erro = erros.iterator().next();
        assertEquals(campo, erro.getPropertyPath().toString());
        assertEquals(mensagem, erro.getMessage());
    }
}
