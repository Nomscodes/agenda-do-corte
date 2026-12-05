package br.com.agendadocorte.api.servico.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Serviço enviado pelo dono na tela de serviços (RF10), com os nomes que o front usa. */
public record ServicoRequest(
        @NotBlank(message = "informe o nome do serviço") @Size(max = 120) String nome,

        // null = mantém a descrição atual (a tela do painel não tem esse campo); "" apaga
        @Size(max = 500) String descricao,

        // precisa ser maior que zero
        @NotNull(message = "informe um valor válido")
        @DecimalMin(value = "0.0", inclusive = false, message = "o valor precisa ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "o valor pode ter até 8 dígitos inteiros e 2 casas decimais")
        BigDecimal preco,

        // tempo médio em minutos
        @NotNull(message = "informe o tempo médio")
        @Min(value = 5, message = "o tempo médio precisa ser de pelo menos 5 minutos")
        @Max(value = 600, message = "o tempo médio pode ser de no máximo 10 horas")
        Integer duracao,

        // profissionais que fazem o serviço; vazio ou null = ninguém por enquanto
        List<UUID> profissionalIds,

        // aparece em "Serviços em destaque" no portal (D12); null = mantém (o serviço novo nasce em destaque)
        Boolean destaque) {

    // o tempo médio é de 5 em 5 minutos (regra da tela de serviços)
    @AssertTrue(message = "o tempo médio precisa ser de 5 em 5 minutos")
    @JsonIgnore
    public boolean isDuracaoDe5em5() {
        return duracao == null || duracao % 5 == 0;
    }
}
