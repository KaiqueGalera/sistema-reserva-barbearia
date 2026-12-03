package br.ifsp.demo.ui;

import br.ifsp.demo.ui.pages.DetalheDoHorarioPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class DetalheDoHorarioUiTest extends UiTestBase {

    private String token;

    @Override
    protected void setInitialPage() {
        final UsuarioUiHelper.Credenciais credenciais = UsuarioUiHelper.criarContaPelaApi();
        token = ApiUiHelper.autenticar(credenciais);
        UsuarioUiHelper.entrarPelaUi(driver, credenciais);
    }

    private DetalheDoHorarioPage abrirDetalhe(String agendamentoId) {
        return new DetalheDoHorarioPage(driver).abrirPag(agendamentoId);
    }

    private String agendamentoFuturo() {
        return ApiUiHelper.agendarCorte(token, 2).jsonPath().getString("id");
    }

    @Test
    @DisplayName("Deve confirmar presença no agendamento")
    public void deveConfirmarPresencaNoAgendamento() {
        final String id = ApiUiHelper.agendarCorteDentroDaJanelaDeConfirmacao(token).jsonPath().getString("id");
        DetalheDoHorarioPage detalhePage = abrirDetalhe(id);

        detalhePage.confirmarPresenca();

        assertThat(detalhePage.obterMensagemAviso())
                .isEqualTo("Presença confirmada.");
        assertThat(detalhePage.obterStatus())
                .isEqualTo("Presença confirmada.");
    }

    @Test
    @DisplayName("Deve cancelar agendamento com sucesso")
    public void deveCancelarAgendamentoComSucesso() {
        DetalheDoHorarioPage detalhePage = abrirDetalhe(agendamentoFuturo());

        detalhePage.cancelarHorario();

        assertThat(detalhePage.obterMensagemAviso())
                .isEqualTo("Horário cancelado.");
        assertThat(detalhePage.obterStatus())
                .isEqualTo("Cancelado.");
    }

    @Test
    @DisplayName("Deve manter agendamento ao desistir do cancelamento")
    public void deveManterAgendamentoAoDesistirDoCancelamento() {
        DetalheDoHorarioPage detalhePage = abrirDetalhe(agendamentoFuturo());

        detalhePage.manterHorario();

        assertThat(detalhePage.cancelamentoFechado()).isTrue();
        assertThat(detalhePage.obterStatus()).isEqualTo("Falta confirmar presença.");
        assertThat(detalhePage.temMensagemAviso()).isFalse();
    }

    @Test
    @DisplayName("Deve reagendar horário com sucesso")
    public void deveReagendarHorarioComSucesso() {
        DetalheDoHorarioPage detalhePage = abrirDetalhe(agendamentoFuturo());

        detalhePage.reagendarHorarioPara(LocalDate.now().plusDays(3));

        assertThat(detalhePage.obterMensagemAviso())
                .isEqualTo("Horário alterado.");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    @DisplayName("Deve registrar avaliação do atendimento")
    public void deveRegistrarAvaliacaoDoAtendimento(int nota) {
        DetalheDoHorarioPage detalhePage = abrirDetalhe(ApiUiHelper.criarAtendimentoRealizado(token));

        detalhePage.avaliar(nota);

        assertThat(detalhePage.obterMensagemAviso())
                .isEqualTo("Avaliação registrada: nota " + nota + ".");
    }
}