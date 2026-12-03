package br.ifsp.demo.ui;

import br.ifsp.demo.ui.pages.DetalheDoHorarioPage;
import br.ifsp.demo.ui.pages.MinhaAgendaPage;
import br.ifsp.demo.ui.pages.NovoHorarioPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static br.ifsp.demo.ui.ConfiguracaoUi.FAKER;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("UiTest")
public class AgendamentoUiTest extends UiTestBase {
    @Override
    protected void setInitialPage() {
        final MinhaAgendaPage agenda = UsuarioUiHelper.entrarPelaUi(driver, UsuarioUiHelper.criarContaPelaApi());
        agenda.clicarMarcarHorarioNoMenu();
        agenda.aguardarCaminho("/novo");
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 11})
    @DisplayName("Deve criar agendamento com dados do Faker e navegar para a tela de detalhes")
    public void deveCriarAgendamentoComDadosDoFakerENavegarParaATelaDeDetalhes(int qtdDigitos) {
        String nome = FAKER.name().firstName() + " " + FAKER.name().lastName();
        String telefone = FAKER.number().digits(qtdDigitos);

        NovoHorarioPage novoPage = new NovoHorarioPage(driver);

        DetalheDoHorarioPage detalhePage = novoPage
                .selecionarServico("Barba")
                .selecionarBarbeiro("Neide")
                .selecionarDiaDisponivel()
                .selecionarHorarioDisponivel()
                .preencherNome(nome)
                .preencherTelefone(telefone)
                .submeterAgendamentoComSucesso();

        assertThat(detalhePage.obterMensagemAviso()).isEqualTo("Horário marcado.");
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 9, 12, 13})
    @DisplayName("Deve exibir erro de validação ao informar telefone com uma quantidade de digitos incorreta")
    public void deveExibirErroDeValidacaoAoInformarTelefoneComUmaQuantidadeDeDigitosIncorreta(int qtdDigitos) {
        String nome = FAKER.name().firstName() + " " + FAKER.name().lastName();
        String telefone = FAKER.number().digits(qtdDigitos);

        NovoHorarioPage novoPage = new NovoHorarioPage(driver);

        novoPage
                .selecionarServico("Barba")
                .selecionarBarbeiro("Neide")
                .selecionarDiaDisponivel()
                .selecionarHorarioDisponivel()
                .preencherNome(nome)
                .preencherTelefone(telefone)
                .submeterAgendamentoComErro();

        assertThat(novoPage.obterMensagemErro())
                .isEqualTo("Informe o telefone com DDD, com 10 ou 11 dígitos.");
    }

    @Test
    @DisplayName("Deve desmarcar horário ao alterar o serviço selecionado")
    public void deveDesmarcarHorarioAoAlterarServicoSelecionado() {
        NovoHorarioPage novoPage = new NovoHorarioPage(driver);

        novoPage
                .selecionarServico("Barba")
                .selecionarBarbeiro("Neide")
                .selecionarDiaDisponivel()
                .selecionarHorarioDisponivel()
                .selecionarServico("Sobrancelha");

        assertThat(novoPage.aguardarResumo("Nenhum horário escolhido."))
                .isEqualTo("Nenhum horário escolhido.");
    }

    @Test
    @DisplayName("Deve desmarcar horário ao alterar o barbeiro")
    public void deveDesmarcarHorarioAoAlterarBarbeiro() {
        NovoHorarioPage novoPage = new NovoHorarioPage(driver);

        novoPage
                .selecionarServico("Barba")
                .selecionarBarbeiro("Neide")
                .selecionarDiaDisponivel()
                .selecionarHorarioDisponivel()
                .selecionarBarbeiro("Tavares");

        assertThat(novoPage.aguardarResumo("Nenhum horário escolhido."))
                .isEqualTo("Nenhum horário escolhido.");
    }
}
