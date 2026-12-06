-- Item 20: desde a V17 o agendamento tem itens (agendamento_item), cada um com o serviço ou combo e o profissional.
-- As colunas antigas servico_id e profissional_id (o serviço e o profissional "principais") eram uma segunda fonte
-- de verdade e nenhum código usa mais. Todo agendamento tem pelo menos um item (a V17 migrou os antigos), então
-- nada se perde. Apagar a coluna apaga junto as chaves estrangeiras dela.
ALTER TABLE agendamento
    DROP COLUMN servico_id,
    DROP COLUMN profissional_id;
