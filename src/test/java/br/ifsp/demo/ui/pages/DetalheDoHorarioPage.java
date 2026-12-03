package br.ifsp.demo.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;

public class DetalheDoHorarioPage extends PaginaBase {
    private final By mensagemAviso = By.cssSelector("p.aviso[role='status']");
    private final By status = By.cssSelector("span.linha__status");

    private final By btnAbrirReagendamento = By.xpath("//button[text()='Escolher outro horário']");
    private final By btnConfirmarReagendamento = By.xpath("//button[text()='Mudar para este horário']");
    private final By btnAbrirCancelamento = By.xpath("//button[text()='Cancelar este horário']");
    private final By btnConfirmarCancelamento = By.xpath("//button[text()='Cancelar horário']");
    private final By btnConfirmarPresenca = By.xpath("//button[text()='Confirmar presença']");
    private final By btnManterHorario = By.xpath("//button[text()='Manter horário']");

    private final By voltar = By.cssSelector("a.voltar");
    private final By cabecalhoCarregado = By.cssSelector("header.detalhe__cabeca");

    public DetalheDoHorarioPage(WebDriver driver) {
        super(driver);
    }

    public DetalheDoHorarioPage abrirPag(String agendamentoId) {
        abrir("/horarios/" + agendamentoId);
        visivel(cabecalhoCarregado);
        return this;
    }

    public String obterMensagemAviso() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(mensagemAviso)).getText();
    }

    public String obterStatus() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(status)).getText();
    }

    public void avaliar(int nota) {
        By btnNota = By.cssSelector("button[aria-label='Dar nota " + nota + "']");

        wait.until(ExpectedConditions.elementToBeClickable(btnNota)).click();

    }

    public void reagendarHorarioPara(LocalDate dia) {
        wait.until(ExpectedConditions.elementToBeClickable(btnAbrirReagendamento)).click();

        selecionarDiaNoSeletor(dia);
        selecionarPrimeiroHorarioLivreNoSeletor();
        wait.until(ExpectedConditions.elementToBeClickable(btnConfirmarReagendamento)).click();

    }

    public void cancelarHorario() {
        wait.until(ExpectedConditions.elementToBeClickable(btnAbrirCancelamento)).click();
        wait.until(ExpectedConditions.elementToBeClickable(btnConfirmarCancelamento)).click();

    }

    public void confirmarPresenca() {
        wait.until(ExpectedConditions.elementToBeClickable(btnConfirmarPresenca)).click();

    }

    public MinhaAgendaPage voltarParaAgenda() {
        wait.until(ExpectedConditions.elementToBeClickable(voltar)).click();

        return new MinhaAgendaPage(driver);
    }

    public boolean cancelamentoFechado() {
        visivel(btnAbrirCancelamento);
        return driver.findElements(btnConfirmarCancelamento).isEmpty();
    }

    public boolean temMensagemAviso() {
        return !driver.findElements(mensagemAviso).isEmpty();
    }

    public void manterHorario() {
        wait.until(ExpectedConditions.elementToBeClickable(btnAbrirCancelamento)).click();
        wait.until(ExpectedConditions.elementToBeClickable(btnManterHorario))
                .click();

    }
}
