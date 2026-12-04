package br.com.agendadocorte.api.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import br.com.agendadocorte.api.auth.dto.SessaoResponse;

/**
 * Fluxo do agendamento com o banco de verdade: o cliente pede um horário, o dono aprova e os dois veem os avisos.
 * Passa pelas consultas que carregam o agendamento com os itens (notificações, histórico, painel e avaliações),
 * que só um PostgreSQL real consegue conferir. Sem Docker, o teste é pulado e o resto da suíte continua normal.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
class AgendamentoIntegracaoTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Value("${local.server.port}")
    int porta;

    @DynamicPropertySource
    static void configurar(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url", postgres::getJdbcUrl);
        registro.add("spring.datasource.username", postgres::getUsername);
        registro.add("spring.datasource.password", postgres::getPassword);
        registro.add("app.jwt.secret", () -> gerarChaveBase64(48));
        registro.add("app.cripto.chave", () -> gerarChaveBase64(32));
    }

    @Test
    @SuppressWarnings("unchecked")
    void clientePedeODonoAprovaEOsDoisVeemOsAvisos() {
        RestClient api = RestClient.create("http://localhost:" + porta + "/api");
        String senha = "senha-de-teste-123";

        // 1. o dono (autônomo, também atende) monta e publica o salão
        SessaoResponse dono = api.post().uri("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nome", "Gabriel Naoki", "razaoSocial", "Barbearia Agendamento Gabriel Naoki",
                        "documento", "12345678901", "email", "dono+" + UUID.randomUUID() + "@teste.com",
                        "senha", senha, "aceitouTermos", true, "atuacao", "autonomo"))
                .retrieve().body(SessaoResponse.class);
        String tokenDono = dono.token();
        String profissionalId = dono.usuario().profissionalId().toString();
        Map<String, Object> corte = api.post().uri("/painel/servicos").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nome", "Corte", "preco", 40, "duracao", 30, "profissionalIds", List.of(profissionalId)))
                .retrieve().body(Map.class);
        Map<String, Object> semana = new HashMap<>();
        for (int d = 0; d < 7; d++) semana.put(String.valueOf(d), Map.of("ativo", d >= 1 && d <= 5, "inicio", "09:00", "fim", "18:00"));
        api.put().uri("/painel/horarios/salao").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono)
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("horarios", semana)).retrieve().toBodilessEntity();
        api.put().uri("/painel/portal/publicacao").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono)
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("publico", true)).retrieve().toBodilessEntity();
        String slug = (String) api.get().uri("/painel/portal").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono)
                .retrieve().body(Map.class).get("slug");

        // 2. o cliente cria a conta e pede um Corte às 10:00 do próximo dia útil
        SessaoResponse cliente = api.post().uri("/auth/cadastro/cliente").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nome", "Gabriel Naoki (cliente)", "email", "cliente+" + UUID.randomUUID() + "@teste.com",
                        "telefone", "(62) 98100-0010", "senha", senha, "aceitouTermos", true))
                .retrieve().body(SessaoResponse.class);
        String tokenCliente = cliente.token();
        LocalDate dia = LocalDate.now().plusDays(7);
        while (dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY) dia = dia.plusDays(1);
        Map<String, Object> pedido = api.post().uri("/saloes/{slug}/agendamentos", slug)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("itens", List.of(Map.of("servicoId", corte.get("id"), "profissionalId", profissionalId)),
                        "data", dia.toString(), "hora", "10:00", "clienteNome", "Gabriel Naoki (cliente)",
                        "clienteWhats", "(62) 98100-0010"))
                .retrieve().body(Map.class);
        assertThat(pedido.get("status")).isEqualTo("PENDENTE");
        // o pedido pendente não ocupa a agenda do profissional (fila D7), mas ocupa a do cliente:
        // ele não pode pedir outro atendimento no mesmo horário
        String mesmoDia = dia.toString(); // a lambda abaixo precisa de uma variável que não muda
        HttpClientErrorException choque = assertThrows(HttpClientErrorException.class,
                () -> api.post().uri("/saloes/{slug}/agendamentos", slug)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("itens", List.of(Map.of("servicoId", corte.get("id"), "profissionalId", profissionalId)),
                                "data", mesmoDia, "hora", "10:00", "clienteNome", "Gabriel Naoki (cliente)",
                                "clienteWhats", "(62) 98100-0010"))
                        .retrieve().toBodilessEntity());
        assertThat(choque.getStatusCode().value()).isEqualTo(409);
        assertThat(choque.getResponseBodyAsString(StandardCharsets.UTF_8))
                .contains("Você já tem um horário em").contains("às 10:00");

        // 3. o dono vê o pedido no painel e no sino, com o serviço vindo dos itens
        List<Map<String, Object>> painel = api.get().uri("/painel/agendamentos?data={d}", dia)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono).retrieve().body(List.class);
        assertThat(painel).hasSize(1);
        assertThat(painel.get(0).get("servicos")).isEqualTo("Corte");
        List<Map<String, Object>> sinoDono = api.get().uri("/notificacoes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono).retrieve().body(List.class);
        assertThat(sinoDono).isNotEmpty();
        List<Map<String, Object>> sinoPainel = api.get().uri("/painel/notificacoes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono).retrieve().body(List.class);
        assertThat((String) sinoPainel.get(0).get("texto")).contains("pediu Corte");

        // 4. o dono aprova e o cliente vê o horário confirmado no sino e no histórico
        Map<String, Object> aprovado = api.post().uri("/painel/agendamentos/{id}/aprovar", pedido.get("id"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono).retrieve().body(Map.class);
        assertThat(aprovado.get("status")).isEqualTo("APROVADO");
        List<Map<String, Object>> sinoCliente = api.get().uri("/cliente/notificacoes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).retrieve().body(List.class);
        assertThat(sinoCliente).extracting(n -> n.get("tipo")).contains("HORARIO_APROVADO");
        assertThat(sinoCliente).extracting(n -> (String) n.get("texto")).anyMatch(t -> t.contains("Corte"));
        List<Map<String, Object>> historico = api.get().uri("/cliente/agendamentos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).retrieve().body(List.class);
        assertThat(historico.get(0).get("servicos")).isEqualTo("Corte");

        // 5. a página de avaliações do portal abre (mesmo sem avaliações ainda)
        Map<String, Object> avaliacoes = api.get().uri("/saloes/{slug}/avaliacoes", slug).retrieve().body(Map.class);
        assertThat(avaliacoes.get("total")).isEqualTo(0);

        // 6. o cliente cancela: o dono fica com dois avisos do mesmo horário (o pedido e o cancelamento),
        //    e cada aviso mostra o serviço uma vez só (antes aparecia "Corte + Corte")
        api.post().uri("/cliente/agendamentos/{id}/cancelar", pedido.get("id"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).retrieve().toBodilessEntity();
        List<Map<String, Object>> avisosDoDono = api.get().uri("/painel/notificacoes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDono).retrieve().body(List.class);
        assertThat(avisosDoDono).extracting(n -> (String) n.get("texto"))
                .anyMatch(t -> t.contains("pediu Corte com"))
                .anyMatch(t -> t.contains("cancelou Corte com"))
                .noneMatch(t -> t.contains("Corte + Corte"));

        // 7. com o horário cancelado, o cliente pode pedir o mesmo horário de novo
        Map<String, Object> deNovo = api.post().uri("/saloes/{slug}/agendamentos", slug)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCliente).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("itens", List.of(Map.of("servicoId", corte.get("id"), "profissionalId", profissionalId)),
                        "data", dia.toString(), "hora", "10:00", "clienteNome", "Gabriel Naoki (cliente)",
                        "clienteWhats", "(62) 98100-0010"))
                .retrieve().body(Map.class);
        assertThat(deNovo.get("status")).isEqualTo("PENDENTE");
    }

    private static String gerarChaveBase64(int tamanhoEmBytes) {
        byte[] chave = new byte[tamanhoEmBytes];
        new SecureRandom().nextBytes(chave);
        return Base64.getEncoder().encodeToString(chave);
    }
}
