# Agenda do Corte

![Licença](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F)
![React](https://img.shields.io/badge/React-19-61DAFB)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![Versão](https://img.shields.io/badge/vers%C3%A3o-v1.0.0-blue)
![Status](https://img.shields.io/badge/status-publicado-brightgreen)
[![Site](https://img.shields.io/badge/site-www.agendadocorte.com.br-6B1D24)](https://www.agendadocorte.com.br)
[![Homologação](https://img.shields.io/badge/homologa%C3%A7%C3%A3o-homolog.agendadocorte.com.br-C9A46A)](https://homolog.agendadocorte.com.br)

Plataforma SaaS multi-tenant de agendamento online **white-label** para barbearias e salões. Cada estabelecimento tem seu próprio portal de marcação de horários, personalizado com logo, cor primária e nome fantasia, para que o cliente final veja a marca do salão ao agendar.

Projeto desenvolvido como Projeto Integrador do curso de Análise e Desenvolvimento de Sistemas (ADS) do **SENAI FATESG**, em Goiânia/GO.

---

## Acesse o sistema

| | Endereço |
|---|---|
| **Site principal** | **[www.agendadocorte.com.br](https://www.agendadocorte.com.br)** |
| **Homologação** (usado na apresentação) | **[homolog.agendadocorte.com.br](https://homolog.agendadocorte.com.br)** |

> **Para testar no homolog:** as contas de demonstração do sistema publicado estão no Documento de Projeto (V10), seção 9, em "Contas de demonstração" ([`docs/requisitos/documento-de-projeto-de-software-v10.pdf`](docs/requisitos/documento-de-projeto-de-software-v10.pdf)).

---

## Situação atual: versão 1.0.0 publicada

A versão **v1.0.0** está na branch **`main`** e é a versão final do Projeto Integrador. Antes de chegar à `main`, ela passou pela branch **`homologacao`**, que funciona como o ambiente de **QA, testes finais e homologação** do projeto.

- Backend, frontend e banco de dados estão **integrados e publicados no Railway**, em **https://homolog.agendadocorte.com.br** (publicado a partir da `homologacao`). O endereço principal, **https://www.agendadocorte.com.br**, entrou no ar em 06/12/2026.
- A v0.10.0 foi promovida da `desenvolvimento` para a `homologacao` em 28/11/2026. Ela resolveu as pendências levantadas pela equipe na revisão do projeto (documento V8) e foi validada com os testes automatizados (341 no backend e 131 no frontend), com o banco povoado de novo e com uma passada pelas telas do cliente, do dono e do funcionário.
- Depois da v0.10.0, a área do cliente ganhou a página **Meus dados**, o sistema foi **renomeado de Cadeira Livre para Agenda do Corte** (repositório, banco local, pacotes do backend e logo) e recebeu correções: textos das notificações, regra que impede o cliente de marcar dois horários ao mesmo tempo, validações nos campos de entrada e ajustes de tela. Com isso, a v1.0.0 foi validada com 364 testes no backend e 136 no frontend.
- **Na banca do Projeto Integrador**, a versão apresentada é a **v1.0.0**, na `main` e no ar.

| Versão | Branch | Situação |
|---|---|---|
| v0.8.0 | `desenvolvimento` | Integração de backend, frontend e banco concluída |
| v0.9.0 | `homologacao` | Versão apresentada ao professor da matéria em 16/11/2026 |
| v0.10.0 | `homologacao` | Versão validada em homologação, antes do deploy |
| **v1.0.0** | **`main`** | **Versão final (atual), publicada no Railway** |

O que mudou em cada versão está no [`CHANGELOG.md`](CHANGELOG.md).

---

## Sumário

- [Acesse o sistema](#acesse-o-sistema)
- [Situação atual: versão 1.0.0 publicada](#situação-atual-versão-100-publicada)
- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Fora do escopo do MVP](#fora-do-escopo-do-mvp)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Instalação e execução](#instalação-e-execução)
- [Contas de demonstração](#contas-de-demonstração)
- [Testes](#testes)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Documentação](#documentação)
- [Fluxo de trabalho e contribuição](#fluxo-de-trabalho-e-contribuição)
- [Equipe](#equipe)
- [Licença](#licença)

---

## Sobre o projeto

Muitas barbearias de pequeno e médio porte ainda controlam agendamentos em agendas físicas ou por trocas de mensagens. Isso gera conflitos de horário, filas desnecessárias e clientes sem saber se há disponibilidade.

A Agenda do Corte centraliza esse processo em uma plataforma online em que:

- o **cliente** consulta horários disponíveis, escolhe os serviços e solicita um agendamento;
- o **dono do salão** gerencia serviços, equipe, horários de funcionamento e as solicitações, aprovando ou recusando cada uma;
- o **funcionário** acompanha a própria agenda;
- cada salão tem um **portal white-label** próprio, com sua identidade visual.

O sistema não processa pagamentos e não emite nota fiscal. As notificações acontecem dentro do sistema (sino de notificações); o envio por SMS, e-mail ou WhatsApp está fora do escopo.

## Funcionalidades

Implementadas até a versão v1.0.0:

- Cadastro e autenticação de clientes, donos e funcionários, com login por JWT e logout com encerramento da sessão
- Personalização do portal: logo, capa, galeria, cor primária, nome fantasia, sobre, redes sociais, validação e publicação
- Portal do salão com o mapa do endereço, ou o aviso de atendimento apenas a domicílio
- Busca de salões por cidade, categoria, serviço e nome
- Catálogo de serviços com descrição, preço, duração e destaque, e combos de serviços
- Equipe de profissionais, com horário próprio e acesso do funcionário por código de convite
- Horários de funcionamento por dia da semana, folgas e bloqueio de datas específicas
- Solicitação de agendamento com um ou mais serviços e um profissional para cada um, com estado `PENDENTE`
- Painel do dono para aprovar, recusar e concluir solicitações, com os pedidos do mesmo horário respondidos por ordem de chegada
- Regra de conflito: um horário só pode ter um agendamento aprovado por vez (com trava no banco)
- O cliente não consegue marcar dois horários ao mesmo tempo, nem em salões diferentes: se ele já tem um pedido pendente ou aprovado no mesmo momento, o novo pedido é recusado (409)
- Área do cliente: histórico, cancelamento no prazo definido pelo salão e avaliação do atendimento
- Página Meus dados: o cliente corrige nome, e-mail e telefone, troca a senha e exclui a conta
- Notificações dentro do sistema para dono, cliente e funcionário, com lembretes automáticos
- Aviso ao cliente quando o salão fecha o dia, dá folga, desativa um profissional ou apaga os dados (horário cancelado pelo profissional)
- Agenda do funcionário: atendimentos do dia, calendário do mês, descansos com duração configurável e alertas para o dono
- Transferência do cargo de administrador para um profissional com conta, trocando o acesso entre dono e funcionário
- Recuperação de senha em 3 passos, com resposta neutra e código de 6 números (em desenvolvimento, o código aparece no log da API)
- Validação dos campos de entrada no frontend e no backend: máscaras de CPF, CNPJ e valor em reais, preço maior que zero com até 2 casas decimais, tempo médio de 5 em 5 minutos e campos de texto no tamanho do banco, com a mensagem exata do erro na tela
- LGPD: aceite dos termos, e-mail e telefone criptografados no banco, apagar dados e encerrar conta com a senha do dono, e exclusão da conta do cliente respeitando o prazo de cancelamento
- Auditoria das alterações importantes
- Isolamento de dados entre salões (multi-tenant com `barbearia_id`, vindo do token)

Os requisitos completos (RF01 a RF29 e RNF01 a RNF10) estão no Documento de Projeto (versão 8).

## Fora do escopo do MVP

- Pagamento online integrado
- Notificações automáticas por SMS ou e-mail
- Aplicativo mobile nativo
- Integração com agendas externas (Google Calendar, Outlook)
- Dashboard analítico avançado
- Ações de marketing em redes sociais e emissão de nota fiscal

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Security e Spring Data JPA |
| Frontend | React 19 e Vite, com HTML e CSS |
| Banco de dados | PostgreSQL 16 no ambiente local e nos testes, e 18 no Railway, com migrations pelo Flyway |
| Autenticação | JWT, com sessão salva no banco (logout) |
| Segurança dos dados | AES-GCM para e-mail e telefone e BCrypt para senhas |
| Documentação da API | Swagger (OpenAPI) |
| Testes | JUnit 5, Mockito, AssertJ, Testcontainers e JaCoCo (backend); Vitest e Testing Library (frontend) |
| Containers | Docker e Docker Compose |
| Versionamento | Git e GitHub |
| Hospedagem (produção) | Railway, plano Hobby, em três serviços: frontend e API (build pelo Nixpacks) e PostgreSQL gerenciado |
| Domínio | `agendadocorte.com.br`, registrado no Registro.br, com DNS na Cloudflare |

## Pré-requisitos

| Ferramenta | Versão |
|---|---|
| Java Development Kit (JDK) | 21 (LTS) |
| Node.js | 20.19 ou superior, com npm |
| Git | 2.40 ou superior |
| Docker Desktop | 4.0 ou superior (com Compose) |
| Editor de código | Visual Studio Code |

O Maven não precisa ser instalado: o backend usa o Maven Wrapper (`mvnw`).

Hardware recomendado: processador Intel i5 / AMD Ryzen 5, 8 GB de RAM e 512 GB de SSD.

## Variáveis de ambiente

As variáveis ficam em arquivos `.env`, que **nunca** devem ser versionados. Use os modelos `.env.example` como base.

**Backend** ([`.env.example`](.env.example)):

| Variável | Finalidade |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil do Spring (`dev` só na máquina local) |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL |
| `JWT_SECRET` | Chave para assinar os tokens JWT |
| `CRYPTO_KEY` | Chave da criptografia de e-mail e telefone |
| `PORT` | Porta em que a API será executada (padrão 8080) |
| `CORS_ORIGINS` | Endereço do frontend que pode chamar a API |

No ambiente local, o perfil `dev` já traz valores de desenvolvimento, então o backend roda sem `.env`.

**Frontend** ([`frontend/.env.example`](frontend/.env.example)):

| Variável | Finalidade |
|---|---|
| `VITE_API_URL` | Endereço da API. Em desenvolvimento não é obrigatória, porque o Vite encaminha `/api` para o backend. Em outros ambientes, use `http://localhost:8080/api` ou a URL da API publicada. No Railway, ela é definida na hora do build do frontend |
| `VITE_SUPPORT_URL` | Link do canal de suporte (opcional) |

## Instalação e execução

1. Clonar o repositório e entrar na branch `main`, que tem a versão final (v1.0.0):
   ```bash
   git clone https://github.com/Nomscodes/agenda-do-corte.git
   cd agenda-do-corte
   git switch main
   ```
2. Subir o banco de dados (PostgreSQL na porta **5433**):
   ```bash
   docker compose up -d
   ```
   > **Quem já rodava o projeto com o nome antigo (Cadeira Livre):** o banco local passou a ser o `agenda_do_corte` (usuário `agendadocorte`), no container `agenda-do-corte-db`. Se o container antigo `cadeira-livre-db` ainda estiver ligado, ele ocupa a porta 5433 e o novo não sobe: pare o antigo antes, com `docker stop cadeira-livre-db`. O volume do banco leva o nome da pasta do projeto, então use o repositório numa pasta `agenda-do-corte`. Assim o banco novo começa vazio (rode o povoamento do passo 5) e os dados antigos ficam guardados no volume do Cadeira Livre, sem ser apagados. Se a pasta ainda se chamar `cadeira-livre`, o Docker reaproveita o volume antigo, com o banco e o usuário de nomes antigos, e a API não conecta.
3. Executar o backend (API na porta **8080**):
   ```bash
   cd backend
   mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```
4. Em outro terminal, executar o frontend (porta **5173**):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Em desenvolvimento, o Vite encaminha as chamadas `/api` para o backend (porta 8080), então não é preciso criar o `.env`. Só crie `frontend/.env` (a partir do `.env.example`) se quiser apontar para outra URL da API.
5. Com o banco vazio, povoar com os dados de demonstração (com a API rodando, na raiz do projeto):
   ```bash
   node database/povoar-pela-api.mjs
   ```
   O script só cria dados quando o banco está vazio. Se já houver salões, ele apenas avisa e não altera nada.
6. Abrir `http://localhost:5173`.

### Zerar o banco e povoar de novo

Use este passo quando quiser começar do zero. **Atenção:** apaga todos os dados do banco local.

1. Pare o backend e o frontend (Ctrl+C nos dois terminais).
2. Na raiz do projeto, zere e suba o banco:
   ```bash
   docker compose down -v
   docker compose up -d
   ```
3. Suba o backend de novo, para ele recriar as tabelas:
   ```bash
   cd backend
   mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```
4. Em outro terminal, na raiz do projeto, povoe o banco:
   ```bash
   node database/povoar-pela-api.mjs
   ```

Endereços úteis:

| O quê | Endereço |
|---|---|
| Sistema | http://localhost:5173 |
| API | http://localhost:8080/api |
| Swagger | http://localhost:8080/api/swagger-ui/index.html |
| Sistema publicado (homologação) | https://homolog.agendadocorte.com.br |
| Sistema publicado (endereço principal) | https://www.agendadocorte.com.br |

## Contas de demonstração

### No ambiente local

Criadas pelo script `database/povoar-pela-api.mjs`. Todas usam a senha `12345678` (só para demonstração).

| Perfil | E-mail | Onde entrar |
|---|---|---|
| Dono (Barbearia Lâmina Clássica) | `admin@teste.com` | `/login` |
| Funcionário (Barbearia Lâmina Clássica) | `func@teste.com` | `/login` |
| Dono (Barbearia Sete Lâminas, com equipe) | `gabriel.naoki@teste.com` | `/login` |
| Dona (Studio Juliana Matos, autônoma) | `juliana.matos@teste.com` | `/login` |
| Cliente (Amanda Oliveira) | `cliente@teste.com` | `/acesso` ("Sou cliente, quero agendar um horário") |

As demais contas (donos e clientes de outros salões) aparecem na saída do script.

### No sistema publicado

As contas do sistema publicado (https://homolog.agendadocorte.com.br) não ficam neste README. Elas estão no Documento de Projeto (V10), seção 9, em "Contas de demonstração" ([`docs/requisitos/documento-de-projeto-de-software-v10.pdf`](docs/requisitos/documento-de-projeto-de-software-v10.pdf)).

## Testes

| Parte | Comando | Resultado atual |
|---|---|---|
| Backend | `cd backend` e `mvnw test` | 364 testes: 363 passam e 1 está desativado |
| Frontend | `cd frontend` e `npm test` | 136 testes passando |
| Build do frontend | `cd frontend` e `npm run build` | sem erros |

Resultados da última execução completa, em 06/12/2026, com o código da versão 1.0.0.

Os testes do frontend usam dados simulados dentro dos próprios testes e não precisam do backend.

A meta da especificação (RNF10) é cobertura de testes unitários **superior a 80%** do código crítico. Na medição mais recente (06/12/2026, v1.0.0), o backend tem **93%** de cobertura de instruções e **86%** de ramificações, medidas pelo JaCoCo (relatório em `backend/target/site/jacoco/index.html` depois do `mvnw test`). Na medição anterior (28/11/2026, v0.10.0), eram 92% e 85%.

> O JaCoCo não gera o relatório em pastas com acento no caminho. Nesse caso, use uma letra de unidade temporária, por exemplo `subst X: "C:\caminho\do\agenda-do-corte"`, e rode os testes a partir de `X:`.

### Como instalar e rodar os testes

É preciso ter o **JDK 21** e o **Node.js 20.19+**. O **Docker Desktop** só é necessário para os testes de integração. Não precisa deixar a API, o frontend ou o banco local rodando.

> Se a API estiver rodando pelo `mvnw spring-boot:run`, pare-a antes de rodar `mvnw clean test`: o `clean` apaga a pasta `backend/target`, que a API em execução está usando.

**Backend** (o Maven Wrapper baixa as dependências na primeira execução):

```bash
cd backend

# todos os testes
mvnw clean test

# só os testes unitários do agendamento do cliente
mvnw clean test "-Dtest=ClienteAgendamentoServiceTest"

# só os testes unitários do pedido de agendamento e do painel (inclui o horário sobreposto do cliente)
mvnw clean test "-Dtest=AgendamentoServiceTest"

# só os testes unitários da página Meus dados do cliente
mvnw clean test "-Dtest=ContaClienteServiceTest"

# só as validações de entrada do serviço, do combo e do código de recuperação de senha
mvnw clean test "-Dtest=ServicoValidacaoTest,RecuperacaoSenhaValidacaoTest"

# só os três casos unitários da N2 (U-01, U-02 e U-03)
mvnw clean test "-Dtest=ClienteAgendamentoServiceTest#cancelarPendenteMudaParaCancelado+faltandoMenosDe1HoraNaoDaPraCancelar+faltandoExatamente1HoraAindaDaPraCancelar"

# só o teste de integração C-01 (com o Docker Desktop aberto)
mvnw clean test "-Dtest=CadastroClienteIntegracaoTest"

# só o teste de integração da transferência do administrador (com o Docker Desktop aberto)
mvnw clean test "-Dtest=TransferenciaAdministradorIntegracaoTest"

# só o teste de integração do agendamento: pedido, aprovação e avisos (com o Docker Desktop aberto)
mvnw clean test "-Dtest=AgendamentoIntegracaoTest"

# só uma classe de teste (troque pelo nome da classe que quiser)
mvnw clean test "-Dtest=AuthServiceTest"
```

No Linux ou macOS, use `./mvnw` em vez de `mvnw`. Os testes do backend ficam em `backend/src/test/java`, separados por funcionalidade (`auth`, `agendamento`, `barbearia`, `horario`, `notificacao` e outras).

| Pasta em `backend/src/test/java/br/com/agendadocorte/api` | O que testa | Testes |
|---|---|---|
| `agendamento` | Pedido de agendamento, aprovação, recusa e conclusão, fila por ordem de chegada (D7), conflito de horário do profissional e do cliente, disponibilidade, cancelamento pelo cliente e dados cifrados | 62 |
| `barbearia` | Portal white-label, busca de salões, transferência do administrador, troca de senha do dono, apagar dados e encerrar conta | 48 |
| `notificacao` | Sino do dono, do cliente e da equipe, e lembretes automáticos | 46 |
| `auth` | Cadastro, login, logout, conta do funcionário pelo convite e recuperação de senha (com o formato do código) | 35 |
| `servico` | Serviços e combos, com as validações de preço e de tempo médio | 35 |
| `horario` | Horário de funcionamento, folgas e bloqueios de datas, com os avisos ao cliente | 31 |
| `common` | Criptografia (AES-GCM), respostas de erro da API e slugs dos salões | 23 |
| `security` | Token JWT, filtro de autenticação, sessões e formato das respostas de erro | 21 |
| `agenda` | Agenda do funcionário: atendimentos, calendário do mês, descansos e alertas para o dono | 17 |
| `profissional` | Equipe e horário próprio do profissional | 14 |
| `usuario` | Página Meus dados do cliente: corrigir os dados, trocar a senha e excluir a conta | 14 |
| `avaliacao` | Avaliação do atendimento | 13 |
| `integracao` | Testes de integração com a API e o PostgreSQL reais (Testcontainers) | 3 |
| `auditoria` | Registro da auditoria | 1 |
| raiz (`AgendaDoCorteApiApplicationTests`) | Subida da aplicação inteira (desativado) | 1 |
| **Total** | | **364** |

| Execução | Resultado esperado |
|---|---|
| Todos os testes, com Docker | `Tests run: 364, Failures: 0, Errors: 0, Skipped: 1` |
| Todos os testes, sem Docker | `Tests run: 364, Failures: 0, Errors: 0, Skipped: 4` |
| Casos U-01, U-02 e U-03 | `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` |
| Unitários do agendamento do cliente | `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0` |
| Unitários do pedido de agendamento e do painel | `Tests run: 30, Failures: 0, Errors: 0, Skipped: 0` |
| Unitários da página Meus dados | `Tests run: 14, Failures: 0, Errors: 0, Skipped: 0` |
| Validações do serviço, do combo e do código de recuperação | `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0` |
| Integração C-01, com Docker | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| Integração C-01, sem Docker | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 1` |
| Integração da transferência do administrador, com Docker | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| Integração do agendamento, com Docker | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |

Todas as execuções terminam com `BUILD SUCCESS`. O teste desativado da suíte é o `AgendaDoCorteApiApplicationTests`. Sem Docker, os 4 pulados são esse teste e os três testes de integração (o C-01, o da transferência do administrador e o do agendamento).

O C-01 cria o próprio PostgreSQL 16 em um container temporário, aplica as migrations e testa cadastro, login, consulta da conta e a proteção dos dados no banco. Ele não usa o banco local da porta 5433, e o container é removido no fim. Sem Docker, o teste é pulado e o build continua passando. O teste da transferência do administrador funciona do mesmo jeito: cria o dono, o funcionário pelo código de convite, transfere o cargo e confere no banco que os papéis foram trocados. O do agendamento cria um salão, o cliente pede um horário, o dono aprova e o teste confere os avisos no sino do dono e do cliente, o histórico e as avaliações do portal. Ele também confere que o mesmo cliente não consegue pedir um segundo horário no mesmo momento (409), que cada aviso do sino mostra o serviço uma vez só e que, depois de cancelar, o cliente consegue pedir aquele horário de novo.

**Casos da avaliação N2 (Teste de Software):**

| Caso | Tipo | Regra | Classe / método |
|---|---|---|---|
| U-01 | Unitário (resultado esperado) | Cancelar um agendamento pendente muda o status para cancelado e avisa o dono | `ClienteAgendamentoServiceTest#cancelarPendenteMudaParaCancelado` |
| U-02 | Unitário (erro) | Faltando menos de 1 hora, o cancelamento é recusado (422) e o status não muda | `ClienteAgendamentoServiceTest#faltandoMenosDe1HoraNaoDaPraCancelar` |
| U-03 | Unitário (limite) | Faltando exatamente 1 hora, ainda dá para cancelar | `ClienteAgendamentoServiceTest#faltandoExatamente1HoraAindaDaPraCancelar` |
| C-01 | Integração | Cadastro, login e consulta da conta com a API e o PostgreSQL reais; no banco, e-mail cifrado e senha em BCrypt | `CadastroClienteIntegracaoTest` |

**Frontend (Vitest e Testing Library):**

```bash
cd frontend
npm install

# todos os testes
npm test

# só um arquivo de teste
npx vitest run src/test/api.test.js

# build de produção
npm run build
```

| Arquivo em `frontend/src/test` | O que testa | Testes |
|---|---|---|
| `api.test.js` | Regras da API simulada: autenticação, agendamento, horários, painel, notificações e conta do cliente | 54 |
| `flows.test.jsx` | Fluxos de tela: login, agendamento, painel, área do cliente (com a página Meus dados) e funcionário | 63 |
| `integracao-base.test.jsx` | Contrato com o backend: chamadas, formatos e status dos agendamentos | 14 |
| `tema.test.jsx` | Tema do salão pelo temaId do backend e por uma cor livre | 5 |
| **Total** | | **136** |

Resultado esperado: `Test Files 4 passed (4)`, `Tests 136 passed (136)` e o build sem erros.

### Teste com o sistema rodando

Além dos testes automatizados, dá para conferir o fluxo principal pelo navegador, com a API, o frontend e o banco povoado rodando (veja [Instalação e execução](#instalação-e-execução)). Um roteiro rápido com as contas de demonstração:

1. Como cliente (`cliente@teste.com`), peça um horário na Barbearia Lâmina Clássica e confira que ele aparece como pendente no histórico.
2. Tente pedir outro horário no mesmo dia e hora, em qualquer salão: o sistema recusa e diz qual horário já está marcado.
3. Como dono da Barbearia Lâmina Clássica (`admin@teste.com`), aprove o pedido no painel e confira o aviso no sino do cliente.
4. Como cliente, cancele dentro do prazo do salão e confira o aviso no sino do dono.

## Estrutura do repositório

```
agenda-do-corte/
├── backend/        # API REST em Java e Spring Boot (pacotes por funcionalidade)
├── frontend/       # Aplicação React com Vite (inclui a API simulada usada nos testes)
├── database/       # Script que povoa o banco com dados de demonstração pela API
├── docs/           # Contrato da API, banco de dados, diagramas, decisões de arquitetura, documento do projeto e relatórios técnicos
├── .github/        # Templates de issue e pull request e CODEOWNERS
├── docker-compose.yml  # Banco PostgreSQL para desenvolvimento local
├── .env.example    # Modelo de variáveis de ambiente, sem valores reais
├── CHANGELOG.md    # Histórico de versões
└── README.md
```

As migrations do banco (V1 a V23) ficam em `backend/src/main/resources/db/migration` e são aplicadas pelo Flyway quando a API sobe.

## Documentação

- [`docs/api/openapi.yaml`](docs/api/openapi.yaml): contrato da API REST (também disponível no Swagger, com a API rodando)
- [`docs/banco/dicionario-de-dados.md`](docs/banco/dicionario-de-dados.md): dicionário de dados do banco
- [`docs/diagramas/der-agenda-do-corte.png`](docs/diagramas/der-agenda-do-corte.png): diagrama entidade-relacionamento
- [`docs/adr/`](docs/adr/): registros de decisões de arquitetura (ADRs)
- [`docs/requisitos/documento-de-projeto-de-software-v10.pdf`](docs/requisitos/documento-de-projeto-de-software-v10.pdf): Documento de Projeto de Software (V10), com requisitos, TAP, EAP, diagrama de classes, interface e as contas de demonstração do sistema publicado
- [`docs/arquitetura/relatorio-tecnico-sistemas-distribuidos.pdf`](docs/arquitetura/relatorio-tecnico-sistemas-distribuidos.pdf): relatório técnico de Desenvolvimento de Sistemas Distribuídos (arquitetura, integrações, provisionamento e observabilidade)
- [`docs/arquitetura/relatorio-tecnico-sistemas-para-web.pdf`](docs/arquitetura/relatorio-tecnico-sistemas-para-web.pdf): relatório técnico de Desenvolvimento de Sistemas para Web (front-end, API REST, segurança e publicação)
- [`docs/banco/relatorio-tecnico-banco-de-dados.pdf`](docs/banco/relatorio-tecnico-banco-de-dados.pdf): relatório técnico de Gerenciamento de Banco de Dados (plataforma, multi-tenant, modelagem, backup e segurança)
- [`docs/interface/relatorio-tecnico-interface-homem-computador.pdf`](docs/interface/relatorio-tecnico-interface-homem-computador.pdf): relatório técnico de Interface Homem Computador (personas, tarefas, protótipos, heurísticas de Nielsen e acessibilidade)
- [`docs/testes/relatorio-tecnico-teste-de-software.pdf`](docs/testes/relatorio-tecnico-teste-de-software.pdf): relatório técnico de Teste de Software (roteiro STLC, casos de teste e cobertura)
- [`docs/change-requests/cr-001-renomeacao-e-analise-do-ccb.pdf`](docs/change-requests/cr-001-renomeacao-e-analise-do-ccb.pdf): Change Request CR-001 (renomeação para Agenda do Corte) e análise do CCB
- [`docs/auditoria/relatorio-tecnico-manutencao-e-configuracao.pdf`](docs/auditoria/relatorio-tecnico-manutencao-e-configuracao.pdf): relatório técnico de Manutenção e Configuração de Software (change requests, CCB, itens de configuração, auditoria e regressão)
- [`backend/README.md`](backend/README.md): estrutura do backend e fluxo de uma requisição
- [`CONTRIBUTING.md`](CONTRIBUTING.md): guia de contribuição, com fluxo de branches e padrão de commits
- [`CHANGELOG.md`](CHANGELOG.md): histórico de versões
- [`SECURITY.md`](SECURITY.md): como reportar vulnerabilidades

## Fluxo de trabalho e contribuição

O repositório usa três branches permanentes, uma para cada ambiente:

| Branch | Ambiente | Função |
|---|---|---|
| `main` | Produção | Versão estável e entregue. Protegida, sem commits diretos. **Versão atual: v1.0.0** |
| `homologacao` | QA / testes finais / homologação | Validação de uma versão antes de publicar. Publicada em https://homolog.agendadocorte.com.br |
| `desenvolvimento` | Desenvolvimento | Integração do trabalho da equipe |

Cada tarefa é feita em uma branch curta (`feat/nome-da-funcionalidade` ou `fix/nome-do-problema`), criada a partir de `desenvolvimento`, e entra por pull request revisada por pelo menos um integrante. Os commits seguem o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/).

Quando uma versão fica pronta, a `desenvolvimento` é promovida para a `homologacao` por pull request (com merge commit, para manter o histórico) e recebe uma tag de versão ([Semantic Versioning](https://semver.org/lang/pt-BR/)). Depois de validada, a versão segue da `homologacao` para a `main`.

Detalhes completos em [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Equipe

| Integrante | Papel no projeto | GitHub |
|---|---|---|
| Cassiano Nunes de Abreu | Gerente do projeto, documentações e deploy | [@Nomscodes](https://github.com/Nomscodes) |
| Caio Nunes de Abreu | Desenvolvedor Frontend e UI/UX | [@Caio4breu](https://github.com/Caio4breu) |
| Gabriel Naoki Uto Turigoe | Desenvolvedor Backend, banco de dados, testes e integração | [@GabrielNaokiUT](https://github.com/GabrielNaokiUT) |
| Wyllian Mariano Nogueira | Suporte e README | [@wyllianmn](https://github.com/wyllianmn) |

Projeto orientado pelo Coordenador Alisson Rodrigues, da Faculdade SENAI FATESG.

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE) para mais detalhes.
