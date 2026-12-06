package br.com.agendadocorte.api.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.agendadocorte.api.agendamento.Agendamento;
import br.com.agendadocorte.api.agendamento.AgendamentoRepository;
import br.com.agendadocorte.api.agendamento.StatusAgendamento;
import br.com.agendadocorte.api.barbearia.Barbearia;
import br.com.agendadocorte.api.common.cripto.Criptografia;
import br.com.agendadocorte.api.common.exception.ApiException;
import br.com.agendadocorte.api.notificacao.NotificacaoService;
import br.com.agendadocorte.api.notificacao.TipoNotificacao;
import br.com.agendadocorte.api.usuario.dto.AtualizacaoContaRequest;
import br.com.agendadocorte.api.usuario.dto.ContaResponse;
import br.com.agendadocorte.api.usuario.dto.ExclusaoContaRequest;
import br.com.agendadocorte.api.usuario.dto.TrocaSenhaRequest;

@ExtendWith(MockitoExtension.class)
class ContaClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private NotificacaoService notificacaoService;
    @Mock
    private PasswordEncoder passwordEncoder;

    private ContaClienteService contaClienteService;

    // "Agora" fixo nos testes: 10/11/2026 às 09:00 no horário de Brasília
    private final Clock relogio = Clock.fixed(Instant.parse("2026-11-10T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    // criptografia de verdade (chave só de teste): o hash do e-mail é o mesmo que o login usa para achar a conta
    private final Criptografia criptografia = new Criptografia("Y2hhdmUtZGUtdGVzdGUtY29tLTMyLWJ5dGVzLW9rISE=");

    private Cliente gabriel;

    @BeforeEach
    void preparar() {
        // o Clock e a Criptografia não são mocks, por isso o service é criado na mão
        contaClienteService = new ContaClienteService(clienteRepository, usuarioRepository, agendamentoRepository,
                notificacaoService, passwordEncoder, criptografia, relogio);

        gabriel = new Cliente();
        gabriel.setId(UUID.randomUUID());
        gabriel.setNome("Gabriel Naoki");
        gabriel.setEmail("gabriel@teste.com");
        gabriel.setEmailHash(criptografia.hash("gabriel@teste.com"));
        gabriel.setTelefone("62981234567");
        gabriel.setSenhaHash("hash-da-senha-atual");
    }

    @AfterEach
    void limpar() {
        SecurityContextHolder.clearContext();
    }

    // ---------- meus dados ----------

    @Test
    void meusDadosMostraOsDadosDoClienteLogado() {
        logarComoGabriel();

        ContaResponse dados = contaClienteService.meusDados();

        assertEquals("Gabriel Naoki", dados.nome());
        assertEquals("gabriel@teste.com", dados.email());
        assertEquals("62981234567", dados.telefone());
    }

    @Test
    void tokenDeUmaContaJaExcluidaDevolve401() {
        logarComo(gabriel.getId(), "ROLE_CLIENTE");
        when(clienteRepository.findById(gabriel.getId())).thenReturn(Optional.empty());

        ApiException erro = assertThrows(ApiException.class, () -> contaClienteService.meusDados());

        assertEquals(401, erro.getStatus().value());
    }

    @Test
    void quemNaoEhClienteNaoAcessaAConta() {
        // o SecurityConfig já barra o dono em /cliente/**; o service confere de novo por segurança
        logarComo(UUID.randomUUID(), "ROLE_DONO");

        ApiException erro = assertThrows(ApiException.class, () -> contaClienteService.meusDados());

        assertEquals(401, erro.getStatus().value());
        verifyNoInteractions(clienteRepository);
    }

    // ---------- correção dos dados ----------

    @Test
    void atualizarContaGravaOsNovosDadosEOHashDoNovoEmail() {
        logarComoGabriel();
        String hashDoNovo = criptografia.hash("gabriel.naoki@teste.com");
        when(usuarioRepository.existsByEmailHash(hashDoNovo)).thenReturn(false);

        ContaResponse dados = contaClienteService.atualizarConta(
                new AtualizacaoContaRequest("  Gabriel Naoki Uto ", " Gabriel.Naoki@Teste.com ", "62999990000"));

        assertEquals("Gabriel Naoki Uto", gabriel.getNome());
        assertEquals("gabriel.naoki@teste.com", gabriel.getEmail());
        // com o hash novo, o login passa a achar a conta pelo e-mail novo
        assertEquals(hashDoNovo, gabriel.getEmailHash());
        assertEquals("62999990000", gabriel.getTelefone());
        assertEquals("gabriel.naoki@teste.com", dados.email());
        // os agendamentos antigos não são tocados: guardam o nome e o telefone da época
        verifyNoInteractions(agendamentoRepository);
    }

    @Test
    void manterOMesmoEmailNaoAcusaEmailRepetido() {
        logarComoGabriel();

        // mesmo e-mail com letras maiúsculas: é a própria conta, não um e-mail de outra pessoa
        contaClienteService.atualizarConta(new AtualizacaoContaRequest("Gabriel Naoki", "GABRIEL@teste.com", "62981234567"));

        assertEquals("gabriel@teste.com", gabriel.getEmail());
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void emailDeOutraContaDevolve409ENaoMudaNada() {
        logarComoGabriel();
        when(usuarioRepository.existsByEmailHash(criptografia.hash("dono@teste.com"))).thenReturn(true);

        ApiException erro = assertThrows(ApiException.class, () -> contaClienteService.atualizarConta(
                new AtualizacaoContaRequest("Outro Nome", "dono@teste.com", "62900000000")));

        assertEquals(409, erro.getStatus().value());
        assertEquals("Este e-mail já está cadastrado.", erro.getMessage());
        assertEquals("Gabriel Naoki", gabriel.getNome());
        assertEquals("gabriel@teste.com", gabriel.getEmail());
        assertEquals("62981234567", gabriel.getTelefone());
    }

    // ---------- troca de senha ----------

    @Test
    void trocarSenhaComASenhaAtualCertaGravaANovaCriptografada() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);
        when(passwordEncoder.matches("senhaNova2", "hash-da-senha-atual")).thenReturn(false);
        when(passwordEncoder.encode("senhaNova2")).thenReturn("hash-da-senha-nova");

        contaClienteService.trocarSenha(new TrocaSenhaRequest("senhaAtual1", "senhaNova2"));

        assertEquals("hash-da-senha-nova", gabriel.getSenhaHash());
    }

    @Test
    void senhaAtualErradaNaoTrocaASenha() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaErrada", "hash-da-senha-atual")).thenReturn(false);

        ApiException erro = assertThrows(ApiException.class,
                () -> contaClienteService.trocarSenha(new TrocaSenhaRequest("senhaErrada", "senhaNova2")));

        assertEquals(422, erro.getStatus().value());
        assertEquals("hash-da-senha-atual", gabriel.getSenhaHash());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void novaSenhaIgualAAtualDevolve422() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);

        ApiException erro = assertThrows(ApiException.class,
                () -> contaClienteService.trocarSenha(new TrocaSenhaRequest("senhaAtual1", "senhaAtual1")));

        assertEquals(422, erro.getStatus().value());
        verify(passwordEncoder, never()).encode(any());
    }

    // ---------- exclusão da conta (LGPD) ----------

    @Test
    void excluirContaApagaOClienteETiraOsDadosPessoaisDosAgendamentos() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);
        // atendimento que já aconteceu: continua no histórico da barbearia
        Agendamento concluido = agendamento(LocalDate.of(2026, 11, 6), StatusAgendamento.CONCLUIDO);
        when(agendamentoRepository.findAllByClienteIdOrderByDataDescHoraInicioDesc(gabriel.getId()))
                .thenReturn(List.of(concluido));

        contaClienteService.excluirConta(new ExclusaoContaRequest("senhaAtual1"));

        verify(clienteRepository).delete(gabriel);
        assertNull(concluido.getCliente());
        assertEquals("Cliente removido", concluido.getClienteNome());
        assertEquals("removido", concluido.getClienteTelefone());
        assertEquals(StatusAgendamento.CONCLUIDO, concluido.getStatus());
    }

    @Test
    void excluirContaCancelaOsAgendamentosQueAindaIamAcontecer() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);
        Agendamento aprovadoAmanha = agendamento(LocalDate.of(2026, 11, 11), StatusAgendamento.APROVADO);
        Agendamento pendenteAmanha = agendamento(LocalDate.of(2026, 11, 11), StatusAgendamento.PENDENTE);
        when(agendamentoRepository.findAllByClienteIdOrderByDataDescHoraInicioDesc(gabriel.getId()))
                .thenReturn(List.of(aprovadoAmanha, pendenteAmanha));

        contaClienteService.excluirConta(new ExclusaoContaRequest("senhaAtual1"));

        // cancelados, o horário volta a ficar livre na agenda do profissional
        assertEquals(StatusAgendamento.CANCELADO, aprovadoAmanha.getStatus());
        assertEquals(StatusAgendamento.CANCELADO, pendenteAmanha.getStatus());
        assertEquals("Cliente removido", aprovadoAmanha.getClienteNome());
        // o salão é avisado dos dois; a equipe só do que já estava aprovado na agenda
        verify(notificacaoService).paraDono(aprovadoAmanha, TipoNotificacao.CANCELAMENTO);
        verify(notificacaoService).paraDono(pendenteAmanha, TipoNotificacao.CANCELAMENTO);
        verify(notificacaoService).paraEquipe(aprovadoAmanha, TipoNotificacao.CANCELAMENTO);
        verify(notificacaoService, never()).paraEquipe(pendenteAmanha, TipoNotificacao.CANCELAMENTO);
    }

    @Test
    void horarioForaDoPrazoDeCancelamentoBloqueiaAExclusao() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);
        // agora são 09:00 e o salão pede 4 horas: o horário das 12:00 de hoje já não pode ser cancelado
        Agendamento hojeAoMeioDia = agendamento(LocalDate.of(2026, 11, 10), LocalTime.of(12, 0), StatusAgendamento.APROVADO);
        Agendamento amanha = agendamento(LocalDate.of(2026, 11, 11), StatusAgendamento.PENDENTE);
        when(agendamentoRepository.findAllByClienteIdOrderByDataDescHoraInicioDesc(gabriel.getId()))
                .thenReturn(List.of(amanha, hojeAoMeioDia));

        ApiException erro = assertThrows(ApiException.class,
                () -> contaClienteService.excluirConta(new ExclusaoContaRequest("senhaAtual1")));

        assertEquals(422, erro.getStatus().value());
        assertEquals("Você tem um horário em 10/11/2026 às 12:00 que não pode mais ser cancelado. "
                + "Exclua a conta depois do atendimento ou fale com o salão.", erro.getMessage());
        // nada muda: nem a conta, nem os horários, nem avisos
        verify(clienteRepository, never()).delete(any());
        assertEquals(StatusAgendamento.APROVADO, hojeAoMeioDia.getStatus());
        assertEquals(StatusAgendamento.PENDENTE, amanha.getStatus());
        assertEquals("Gabriel Naoki", amanha.getClienteNome());
        verifyNoInteractions(notificacaoService);
    }

    @Test
    void horarioExatamenteNoLimiteDoPrazoAindaDeixaExcluir() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaAtual1", "hash-da-senha-atual")).thenReturn(true);
        // 13:00 com prazo de 4 horas: o limite é 09:00, que é agora
        Agendamento noLimite = agendamento(LocalDate.of(2026, 11, 10), LocalTime.of(13, 0), StatusAgendamento.APROVADO);
        when(agendamentoRepository.findAllByClienteIdOrderByDataDescHoraInicioDesc(gabriel.getId()))
                .thenReturn(List.of(noLimite));

        contaClienteService.excluirConta(new ExclusaoContaRequest("senhaAtual1"));

        verify(clienteRepository).delete(gabriel);
        assertEquals(StatusAgendamento.CANCELADO, noLimite.getStatus());
    }

    @Test
    void excluirContaComSenhaErradaNaoApagaNada() {
        logarComoGabriel();
        when(passwordEncoder.matches("senhaErrada", "hash-da-senha-atual")).thenReturn(false);

        ApiException erro = assertThrows(ApiException.class,
                () -> contaClienteService.excluirConta(new ExclusaoContaRequest("senhaErrada")));

        assertEquals(422, erro.getStatus().value());
        verify(clienteRepository, never()).delete(any());
        verifyNoInteractions(agendamentoRepository);
    }

    // ---------- métodos de apoio ----------

    private void logarComoGabriel() {
        logarComo(gabriel.getId(), "ROLE_CLIENTE");
        when(clienteRepository.findById(gabriel.getId())).thenReturn(Optional.of(gabriel));
    }

    // simula o que o JwtAuthenticationFilter faz com o token
    private void logarComo(UUID usuarioId, String papel) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                usuarioId.toString(), null, List.of(new SimpleGrantedAuthority(papel))));
    }

    private Agendamento agendamento(LocalDate data, StatusAgendamento status) {
        return agendamento(data, LocalTime.of(10, 0), status);
    }

    private Agendamento agendamento(LocalDate data, LocalTime hora, StatusAgendamento status) {
        Barbearia salao = new Barbearia();
        salao.setCancelamentoHoras(4);
        Agendamento a = new Agendamento();
        a.setBarbearia(salao);
        a.setId(UUID.randomUUID());
        a.setCliente(gabriel);
        a.setClienteNome("Gabriel Naoki");
        a.setClienteTelefone("62981234567");
        a.setData(data);
        a.setHoraInicio(hora);
        a.setHoraFim(hora.plusMinutes(30));
        a.setStatus(status);
        return a;
    }
}
