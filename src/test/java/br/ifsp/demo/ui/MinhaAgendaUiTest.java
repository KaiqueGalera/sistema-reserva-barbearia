package br.ifsp.demo.ui;

import br.ifsp.demo.ui.pages.DetalheDoHorarioPage;
import br.ifsp.demo.ui.pages.MinhaAgendaPage;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static br.ifsp.demo.ui.UsuarioUiHelper.contaComHorarios;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class MinhaAgendaUiTest extends UiTestBase {

    @Test
    @DisplayName("Deve mostrar a agenda vazia para um usuário sem horários")
    void deveMostrarAgendaVaziaParaUsuarioNovo() {

        //cria um user e ja deixa ele logado
        UsuarioUiHelper.cadastrarNaUiMantendoLogado(driver);

        //cria a agenda
        final MinhaAgendaPage agenda = new MinhaAgendaPage(driver);

        assertThat(agenda.estaVazia()).isTrue();
        assertThat(agenda.tituloDaAgendaVazia()).isEqualTo("Sua agenda está livre");
    }



    @Test
    @DisplayName("Deve ir para novo horário pelo botão da agenda vazia")
    void deveIrParaNovoHorarioPeloBotaoDaAgendaVazia() {

        UsuarioUiHelper.cadastrarNaUiMantendoLogado(driver);

        final MinhaAgendaPage agenda = new MinhaAgendaPage(driver);

        agenda.clicarMarcarHorarioDaAgendaVazia();
        agenda.aguardarCaminho("/novo");

        assertThat(agenda.caminhoAtual()).isEqualTo("/novo");
    }


    @Test
    @DisplayName("Deve ir para novo horário pelo menu")
    void deveIrParaNovoHorarioPeloMenu() {

        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, UsuarioUiHelper.criarContaPelaApi());

        agenda.clicarMarcarHorarioNoMenu();

        agenda.aguardarCaminho("/novo");
        assertThat(agenda.caminhoAtual()).isEqualTo("/novo");
    }


    @Test
    @DisplayName("Deve mostrar a placa do próximo horário com os dados do agendamento")
    void deveMostrarPlacaDoProximoHorario() {

        final UsuarioUiHelper.Credenciais credenciais = UsuarioUiHelper.criarContaPelaApi();
        final Response agendamento = ApiUiHelper.agendarCorte(ApiUiHelper.autenticar(credenciais), 2);
        final String horaAgendada = LocalDateTime.parse(agendamento.jsonPath().getString("inicio"))
                .format(DateTimeFormatter.ofPattern("HH:mm"));

        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, credenciais);

        assertThat(agenda.temProximoHorario()).isTrue();
        assertThat(agenda.diaDoProximo()).contains("Seu próximo horário é");
        assertThat(agenda.horaDoProximo()).isEqualTo(horaAgendada);
        assertThat(agenda.detalheDoProximo()).contains("Corte");
        assertThat(agenda.statusDoProximo()).isEqualTo("Falta confirmar presença");
    }


    @Test
    @DisplayName("Deve listar os demais horários futuros em 'Depois desse'")
    void deveListarHorariosSeguintesEmDepoisDesse() {

        final UsuarioUiHelper.Credenciais credenciais = contaComHorarios(10, 11, 12);

        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, credenciais);

        assertThat(agenda.temProximoHorario()).isTrue();
        assertThat(agenda.quantidadeDepoisDesse()).isEqualTo(2);
        assertThat(agenda.quantidadeNoHistorico()).isZero();
    }

    @Test
    @DisplayName("Deve mostrar horário cancelado no histórico")
    void deveMostrarHorarioCanceladoNoHistorico() {

        final UsuarioUiHelper.Credenciais credenciais = UsuarioUiHelper.criarContaPelaApi();
        final String token = ApiUiHelper.autenticar(credenciais);
        final Response agendamento = ApiUiHelper.agendarCorte(token, 13);
        ApiUiHelper.cancelar(token, agendamento);

        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, credenciais);

        assertThat(agenda.temProximoHorario()).isFalse();
        assertThat(agenda.quantidadeNoHistorico()).isEqualTo(1);
        assertThat(agenda.statusDasLinhasDoHistorico().getFirst()).contains("Cancelado");
    }


    @Test
    @DisplayName("Deve cancelar pelo detalhe e ver o horário cancelado no histórico da agenda")
    void deveCancelarPeloDetalheEVerNoHistorico() {

        final UsuarioUiHelper.Credenciais credenciais = UsuarioUiHelper.contaComHorarios(13);

        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, credenciais);
        agenda.abrirProximoHorario();

        final DetalheDoHorarioPage detalhe = new DetalheDoHorarioPage(driver);
        detalhe.cancelarHorario();
        assertThat(detalhe.obterMensagemAviso()).contains("Horário cancelado");

        final MinhaAgendaPage agendaAtualizada = detalhe.voltarParaAgenda();

        assertThat(agendaAtualizada.temProximoHorario()).isFalse();
        assertThat(agendaAtualizada.quantidadeNoHistorico()).isEqualTo(1);
        assertThat(agendaAtualizada.statusDasLinhasDoHistorico().getFirst()).contains("Cancelado");
    }


    @Test
    @DisplayName("Deve abrir o detalhe ao clicar na placa do próximo horário")
    void deveAbrirDetalheAoClicarNaPlaca() {
        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, contaComHorarios(14));

        agenda.abrirProximoHorario();

        agenda.aguardarCaminhoIniciadoPor("/horarios/");
        assertThat(agenda.caminhoAtual()).startsWith("/horarios/");
    }


    @Test
    @DisplayName("Deve manter o login e a agenda ao recarregar a página")
    void deveManterAgendaAoRecarregar() {
        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, contaComHorarios(15));

        agenda.recarregar();

        assertThat(agenda.caminhoAtual()).isEqualTo("/");
        assertThat(agenda.temProximoHorario()).isTrue();
    }




}
