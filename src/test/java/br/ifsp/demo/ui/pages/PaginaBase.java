package br.ifsp.demo.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;

import static br.ifsp.demo.ui.ConfiguracaoUi.URL_FRONT;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;


public abstract class PaginaBase {
    private static final By HORARIOS_CARREGADOS = By.cssSelector(".seletor__horarios[aria-busy='false']");
    private static final By PRIMEIRO_HORARIO_LIVRE = By.cssSelector(".seletor__horarios button:not([disabled])");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected PaginaBase(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }


    protected void abrir(String caminho) {
        driver.get(URL_FRONT + caminho);
    }

    protected WebElement visivel(By localizador) {
        return wait.until(visibilityOfElementLocated(localizador));
    }


    protected void digitar(By localizador, String texto) {
        final WebElement campo = visivel(localizador);
        campo.clear();
        campo.sendKeys(texto);
    }


    protected void clicar(By localizador) {
        wait.until(elementToBeClickable(localizador)).click();
    }

    protected void selecionarDiaNoSeletor(LocalDate dia) {
        final By radio = By.cssSelector("[data-testid='dia-" + dia + "'] input[type='radio']");
        final By opcao = By.cssSelector("label[data-testid='dia-" + dia + "']");

        if (!wait.until(presenceOfElementLocated(radio)).isSelected()) {
            clicar(opcao);
        }
        visivel(HORARIOS_CARREGADOS);
    }

    protected void selecionarPrimeiroHorarioLivreNoSeletor() {
        visivel(HORARIOS_CARREGADOS);
        clicar(PRIMEIRO_HORARIO_LIVRE);
    }

    public String caminhoAtual() {
        return URI.create(Objects.requireNonNull(driver.getCurrentUrl())).getPath();
    }

    public void aguardarCaminho(String caminho) {
        wait.until(urlToBe(URL_FRONT + caminho));
    }

    public void aguardarCaminhoIniciadoPor(String prefixo) {
        wait.until(urlContains(URL_FRONT + prefixo));
    }

    protected void garantirCaminho() {
        try {
            aguardarCaminho("/");
        } catch (TimeoutException e) {
            throw new IllegalStateException("Página errada: " + driver.getCurrentUrl());
        }
    }

}
