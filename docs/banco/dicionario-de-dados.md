# Dicionário de dados - Cadeira Livre

Banco **PostgreSQL 16**. A estrutura é criada e versionada pelo **Flyway**, com as migrations em
`backend/src/main/resources/db/migration` (V1 a V22). Elas são a fonte oficial do schema: este documento
só explica o que cada tabela guarda.

![Diagrama do banco](../diagramas/der-cadeira-livre.png)

## Como o banco separa as barbearias (multi-tenant)

- Cada barbearia é um **tenant**. As tabelas do painel (`servico`, `combo`, `profissional`, `horario_funcionamento`,
  `bloqueio_horario`, `agendamento`, `barbearia_foto`, `funcionario`) têm a coluna **`barbearia_id`**.
- O `barbearia_id` vem sempre do token (JWT) do dono, nunca do que chega na requisição. Por isso uma
  barbearia não enxerga os dados de outra (RNF04 e RNF05).
- Todas as chaves primárias são **UUID**, para os ids não serem sequenciais nem fáceis de adivinhar.

## Dados criptografados (RNF03)

| Coluna | Como é guardada |
|---|---|
| `usuario.email` | Criptografado com AES-GCM |
| `usuario.telefone` | Criptografado com AES-GCM |
| `usuario.email_hash` | HMAC-SHA256 do e-mail, usado no login e na regra de e-mail único (RF03) |
| `usuario.senha_hash` | Hash BCrypt, nunca a senha |
| `agendamento.cliente_telefone` | Criptografado com AES-GCM |
| `profissional.telefone` | Criptografado com AES-GCM |
| `recuperacao_senha.codigo_hash` | Hash BCrypt do código de recuperação, nunca o código |

O texto criptografado muda a cada gravação, por isso as colunas criptografadas têm até 512 caracteres
e a busca por e-mail usa o `email_hash`.

## Tabelas

### barbearia
A barbearia (tenant) e o portal dela (RF06 a RF09).

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| slug | varchar(80) | Endereço do portal (`/saloes/{slug}`), único |
| nome_fantasia | varchar(120) | Nome mostrado no portal (RF08) |
| razao_social | varchar(160) | Nome da empresa |
| documento | varchar(14) | CPF ou CNPJ, só números |
| logo_url | text | Logo em base64 (data URL), até 1,4 milhão de caracteres, cerca de 1 MB (RF06) |
| cor_primaria | varchar(7) | Cor do portal em `#RRGGBB` (RF07). Coluna antiga: hoje o tema vem do `tema_id` |
| endereco | varchar(255) | Endereço, usado no mapa |
| telefone | varchar(20) | Telefone/WhatsApp de contato do portal |
| cidade | varchar(120) | Cidade e UF, como o dono escreve (busca de salões) |
| categoria | varchar(20) | `barbearia`, `salão de beleza` ou `unhas` |
| tema_id | varchar(40) | Um dos 14 temas de cor (RF07, RF09). Vale no portal, no painel e na agenda |
| sobre | varchar(600) | Texto "sobre nós" do portal |
| redes | varchar(255) | Link de rede social |
| capa_url | text | Imagem de capa em base64, até 2,8 milhões de caracteres, cerca de 2 MB |
| atendimento | varchar(10) | `local` (o cliente vai ao salão) ou `domicilio` |
| cancelamento_horas | integer | Até quantas horas antes o cliente pode cancelar (0 a 72) |
| funcionarios_editam_horario | boolean | Se os funcionários podem marcar descanso na própria agenda |
| atuacao | varchar(10) | `autonomo` (o dono também atende) ou `equipe` (o dono só gerencia) |
| descanso_minutos | integer | Duração do descanso do profissional: 15, 30, 45 ou 60 (padrão 60) |
| publico | boolean | Se o portal está publicado |
| criado_em | timestamptz | Data do cadastro |

### barbearia_foto
Galeria de fotos do portal, até 20 fotos. Fica separada para as fotos não serem carregadas junto com a
barbearia em toda requisição. Se a barbearia for apagada, as fotos vão junto.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia |
| imagem | text | Foto em base64 (data URL), até 1,4 milhão de caracteres |
| ordem | integer | Posição na galeria (0 = primeira) |

### usuario
Dados comuns a cliente, dono e funcionário. Usa **herança**: `cliente`, `dono_barbearia` e `funcionario` têm
o mesmo `id` do `usuario`.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| nome | varchar(120) | Nome |
| email | varchar(512) | E-mail criptografado |
| email_hash | varchar(64) | Hash do e-mail, único |
| senha_hash | varchar(100) | Hash BCrypt da senha |
| telefone | varchar(512) | Telefone criptografado |
| papel | varchar(20) | `CLIENTE`, `DONO` ou `FUNCIONARIO` |
| aceite_termos_em | timestamptz | Quando aceitou os termos e a política de privacidade (RNF02) |
| criado_em | timestamptz | Data do cadastro |

### cliente
Cliente que agenda horários (RF01). Só tem o `id`, que aponta para `usuario`. Se a conta for excluída
(LGPD), a linha é apagada e os agendamentos dele ficam anônimos.

### dono_barbearia
Dono da barbearia (RF02). Tem o `id` (aponta para `usuario`) e o `barbearia_id` da barbearia dele.

### funcionario
Profissional da equipe com login próprio. Tem o `id` (aponta para `usuario`) e o `barbearia_id`. A conta é
criada com o código de convite do profissional e fica ligada a ele em `profissional.usuario_id`. Vê a própria
agenda, não o painel. Na transferência do cargo de administrador, a conta troca entre `dono_barbearia` e
`funcionario` (e o `usuario.papel` muda junto).

### servico
Catálogo de serviços (RF010 e RF12).

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia dona do serviço |
| nome | varchar(120) | Ex.: Corte, Barba |
| descricao | varchar(500) | Descrição opcional |
| preco | numeric(10,2) | Preço |
| duracao_minutos | integer | Duração do serviço |
| destaque | boolean | Aparece em "Serviços em destaque" no portal (até 4); nasce `true` |
| ativo | boolean | `false` = excluído sem perder o histórico (exclusão lógica) |

### profissional
Barbeiros da barbearia.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia do profissional |
| nome | varchar(120) | Nome |
| telefone | varchar(512) | Telefone/WhatsApp criptografado |
| usuario_id | uuid | Conta que entra como este profissional (o dono ou um funcionário); vazio = sem login |
| nome_social | varchar(60) | Nome mostrado aos clientes |
| atende | boolean | `false` = não atende clientes (ex.: dono de salão com equipe) |
| administrador | boolean | Se é o administrador da barbearia |
| encaminhar | boolean | Se os avisos de agendamento vão também para o WhatsApp dele |
| codigo_convite | varchar(8) | Código para o funcionário criar o login; some depois de usado |
| ativo | boolean | `false` = desativado |

### profissional_servico
Quais serviços cada profissional faz (muitos para muitos). Chave primária: `profissional_id` + `servico_id`.

### profissional_horario
Horário de trabalho de cada profissional por dia da semana. Um registro por dia para cada profissional.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| profissional_id | uuid | Profissional |
| dia_semana | varchar(10) | `MONDAY` a `SUNDAY` |
| hora_inicio / hora_fim | time | Horário de trabalho no dia |
| ativo | boolean | `false` = não trabalha nesse dia |

### combo
Pacote de 2 ou mais serviços com preço próprio. A duração é a soma dos serviços.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia dona do combo |
| nome | varchar(120) | Nome do combo |
| preco | numeric(10,2) | Preço do combo (maior que zero) |
| ativo | boolean | `false` = excluído sem perder o histórico (exclusão lógica) |

### combo_servico
Serviços que fazem parte de cada combo. Chave primária: `combo_id` + `servico_id`.

### combo_profissional
Profissionais que fazem cada combo. Chave primária: `combo_id` + `profissional_id`.

### horario_funcionamento
Horário de funcionamento por dia da semana (RF19). Um registro por dia em cada barbearia.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia |
| dia_semana | varchar(10) | `MONDAY` a `SUNDAY` |
| hora_abertura | time | Abre às |
| hora_fechamento | time | Fecha às |
| ativo | boolean | `false` = fechado nesse dia |

### bloqueio_horario
Datas e horários bloqueados: feriado, manutenção ou folga de um profissional (RF20).

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia |
| profissional_id | uuid | Vazio = vale para a barbearia toda; preenchido = folga do profissional |
| data | date | Dia bloqueado |
| hora_inicio / hora_fim | time | Vazios = dia inteiro; preenchidos = só esse intervalo |
| motivo | varchar(160) | Motivo opcional |

### agendamento
Pedidos de horário feitos pelo cliente (RF14, RF15 e RF21).

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| barbearia_id | uuid | Barbearia |
| servico_id | uuid | Serviço principal (o do primeiro item) |
| profissional_id | uuid | Profissional principal (o do primeiro item) |
| cliente_id | uuid | Cliente com conta (vazio se ele excluiu a conta) |
| cliente_nome | varchar(120) | Nome informado no pedido |
| cliente_telefone | varchar(512) | Telefone criptografado |
| data | date | Dia do atendimento |
| hora_inicio / hora_fim | time | Horário do atendimento |
| status | varchar(20) | `PENDENTE`, `APROVADO`, `RECUSADO`, `CANCELADO` ou `CONCLUIDO` |
| valor | numeric(10,2) | Valor total (soma dos itens) |
| criado_em | timestamptz | Data do pedido |

Todo pedido nasce `PENDENTE` (RF15) e não bloqueia o horário. Na aprovação, o sistema confere que nenhum
profissional dos itens tem outro agendamento aprovado no mesmo horário (RF21) e que não existe um pedido
pendente do mesmo horário que chegou antes (fila por ordem de chegada, pelo `criado_em`).

As colunas `servico_id` e `profissional_id` são da V1 e continuam obrigatórias. Desde a V17 o que vale são os
itens (`agendamento_item`): as regras de conflito, a agenda e os avisos leem os itens.

### agendamento_item
Itens do agendamento: cada item é um serviço **ou** um combo, com o profissional que vai fazer.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| agendamento_id | uuid | Agendamento do item |
| servico_id | uuid | Serviço do item (vazio quando é combo) |
| combo_id | uuid | Combo do item (vazio quando é serviço) |
| profissional_id | uuid | Profissional que faz o item |
| nome | varchar(120) | Nome no momento do pedido |
| preco | numeric(10,2) | Preço no momento do pedido (o salão pode mudar depois) |
| duracao_minutos | integer | Duração no momento do pedido |
| ordem | integer | Posição do item no agendamento |

### avaliacao
Nota que o cliente dá depois do atendimento concluído. Uma por agendamento.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| agendamento_id | uuid | Agendamento avaliado, único |
| nota | smallint | De 1 a 5 |
| comentario | text | Comentário opcional |
| criado_em | timestamptz | Data da avaliação |

### notificacao
Avisos dentro do sistema para o dono, para a equipe e para o cliente, incluindo os lembretes automáticos
(RF03 e RF04 dos requisitos de alto nível).

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| tipo | varchar(30) | Para o dono: `NOVO_AGENDAMENTO`, `CANCELAMENTO`, `LEMBRETE_DONO`, `CONCLUIDO_PARA_DONO`. Equipe: `AVISO_EQUIPE`, `ALERTA_FUNCIONARIO`, `ATENDIMENTO_NA_AGENDA`. Cliente: `HORARIO_APROVADO`, `HORARIO_RECUSADO`, `ATENDIMENTO_CONCLUIDO`, `LEMBRETE_CLIENTE`, `PEDIDO_AVALIACAO`, `HORARIO_CANCELADO_PELO_SALAO`, `AVISO_DO_SALAO` |
| agendamento_id | uuid | Agendamento da notificação. Vazio só no aviso de um horário que o salão apagou (V21) |
| barbearia_id | uuid | Preenchido quando o aviso é para o dono ou para a equipe |
| cliente_id | uuid | Preenchido quando o aviso é para o cliente |
| profissional_id | uuid | Preenchido quando o aviso é para um profissional da equipe |
| texto | varchar(500) | Texto guardado do aviso do dono, do alerta do funcionário e dos avisos do salão ao cliente |
| remetente | varchar(120) | Quem mandou o aviso ou o alerta |
| criada_em | timestamptz | Quando foi enviada |
| lida_em | timestamptz | Quando foi aberta (vazio = não lida) |

A notificação é para o salão **ou** para o cliente, nunca os dois (regra no banco). Nas notificações
automáticas o texto não fica guardado: é montado na hora de mostrar, para não guardar dados pessoais (LGPD).
Os avisos com texto escrito (aviso, alerta e avisos do salão ao cliente) guardam o texto, sem dados pessoais
do cliente. Cada lembrete é criado uma vez só por agendamento (índice único).

### sessao
Sessões de login (RF04 e RF05). O token leva o id da sessão.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária, vai dentro do token |
| usuario_id | uuid | Usuário que fez login |
| criada_em | timestamptz | Hora do login |
| expira_em | timestamptz | Vence junto com o token (24 horas) |
| encerrada_em | timestamptz | Hora do logout (vazio = sessão aberta) |

Todo dia às 3h as sessões vencidas são apagadas.

### recuperacao_senha
Códigos da tela "Recuperar senha". O código tem 6 dígitos, vale 15 minutos, aceita poucas tentativas e só pode
ser usado uma vez. A resposta ao pedido é a mesma com ou sem conta, para não revelar quem tem cadastro.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| usuario_id | uuid | Conta que pediu |
| codigo_hash | varchar(72) | Hash BCrypt do código |
| criada_em | timestamptz | Quando foi pedido |
| expira_em | timestamptz | Quando deixa de valer |
| tentativas | smallint | Códigos errados digitados |
| usada_em | timestamptz | Quando a senha foi trocada (vazio = ainda não usado) |

### log_auditoria
Registro das ações críticas com data/hora e usuário (RNF09). Não tem chave estrangeira de propósito:
o registro continua existindo mesmo se o usuário ou a barbearia forem excluídos.

| Coluna | Tipo | Descrição |
|---|---|---|
| id | uuid | Chave primária |
| data_hora | timestamptz | Quando aconteceu |
| usuario_id | uuid | Quem fez |
| barbearia_id | uuid | Em qual barbearia |
| acao | varchar(40) | `PORTAL_ALTERADO`, `PORTAL_PUBLICADO`, `PORTAL_OCULTADO`, `AGENDAMENTO_APROVADO`, `AGENDAMENTO_RECUSADO`, `AGENDAMENTO_CONCLUIDO` |
| detalhe | varchar(500) | Texto curto sobre a ação |

## Migrations (Flyway)

| Versão | O que fez |
|---|---|
| V1 | Schema inicial: barbearia, usuario, cliente, dono_barbearia, servico, horario_funcionamento, bloqueio_horario, agendamento e avaliacao |
| V2 | E-mail e telefone criptografados, coluna `email_hash` (e-mail único) e data do aceite dos termos |
| V3 | Tabela `log_auditoria` |
| V4 | Tabelas `profissional` e `profissional_servico` |
| V5 | Folga de profissional no `bloqueio_horario` e regra das horas do bloqueio |
| V6 | Coluna `profissional_id` no agendamento |
| V7 | Profissional passa a ser obrigatório no agendamento |
| V8 | Telefone do agendamento criptografado |
| V9 | Índice para o histórico do cliente |
| V10 | Tabela `notificacao` |
| V11 | Lembrete criado uma vez só por agendamento |
| V12 | Tabela `sessao` (logout) |
| V13 | Dados do portal na barbearia (cidade, categoria, tema, sobre, redes, capa, atendimento, prazo de cancelamento, atuação) e tabela `barbearia_foto` |
| V14 | Profissional completo: conta de acesso, nome social, se atende, administrador e encaminhar para o WhatsApp |
| V15 | Destaque do serviço e tabelas `combo`, `combo_servico` e `combo_profissional` |
| V16 | Tabela `profissional_horario` e código de convite do profissional |
| V17 | Tabela `agendamento_item` e valor total do agendamento |
| V18 | Notificações da equipe: profissional, texto e remetente |
| V19 | Tabela `funcionario` |
| V20 | Tabela `recuperacao_senha` |
| V21 | Notificação ao cliente sem agendamento (aviso do salão) |
| V22 | Duração do descanso na barbearia |

A tabela `flyway_schema_history` é criada pelo próprio Flyway e guarda quais migrations já rodaram.
