package br.com.agendadocorte.api.avaliacao.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import br.com.agendadocorte.api.agendamento.Agendamento;
import br.com.agendadocorte.api.agendamento.AgendamentoItem;
import br.com.agendadocorte.api.avaliacao.Avaliacao;

/**
 * Avaliações mostradas no portal público: média, total e as mais recentes.
 * Não tem nome nem telefone do cliente (LGPD).
 */
public record AvaliacoesDoPortalResponse(Double media, long total, List<AvaliacaoDoPortal> avaliacoes) {

    public record AvaliacaoDoPortal(int nota, String comentario, String servico, String profissional, LocalDate data) {

        /**
         * Serviços e profissionais vêm dos itens do atendimento (combo + serviço, um ou mais profissionais).
         * Deve ser chamado dentro de transação (agendamento e itens são LAZY).
         */
        public static AvaliacaoDoPortal de(Avaliacao a) {
            Agendamento ag = a.getAgendamento();
            String servicos = ag.getItens().stream().map(AgendamentoItem::getNome)
                    .collect(Collectors.joining(" + "));
            String profissionais = ag.getItens().stream().map(i -> i.getProfissional().getNome())
                    .distinct().collect(Collectors.joining(", "));
            return new AvaliacaoDoPortal(a.getNota(), a.getComentario(), servicos, profissionais, ag.getData());
        }
    }
}
