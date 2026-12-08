package io.github.lucascarvalho_oliveira.ControleGS.apresentacao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelaConsultaTest {

    private static final String BASE = "http://localhost/ControleGS/apresentacao/view/";

    private WebDriver driver;
    private WebDriverWait wait;
    private String numero;

    @BeforeEach
    void abrirNavegador() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void fecharNavegador() {
        driver.quit();
    }

    @Test
    void consultaPorNumeroDoLote() {
        prepararLote();
        consultar(numero);

        assertTrue(driver.findElement(By.id("lotes")).getText().contains(numero));
    }

    @Test
    void consultaPorNumeroDaOs() {
        prepararLote();
        consultar("OS" + numero);

        assertTrue(driver.findElement(By.id("lotes")).getText().contains(numero));
    }

    @Test
    void consultaPorData() {
        prepararLote();
        consultar(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        assertTrue(driver.findElement(By.id("lotes")).getText().contains(numero));
    }

    @Test
    void consultaSemResultadoMostraAviso() {
        prepararLote();
        consultar("NAOEXISTE");

        assertEquals("Nenhum lote encontrado.", driver.findElement(By.id("erro")).getText());
    }

    @Test
    void historicoMostraEtapasDoLote() {
        prepararLote();
        consultar(numero);

        clicarEAguardar(By.cssSelector("#lotes a"));

        assertTrue(driver.findElement(By.id("timeline")).getText().contains("Entrada no peneirão"));
    }

    @Test
    void loteNaoEncerradoApareceEmAndamento() {
        prepararLote();
        String linhas = driver.findElement(By.id("andamento")).getText();

        assertTrue(linhas.contains(numero));
        assertTrue(linhas.contains("EM_PENEIRAMENTO"));
    }

    private void consultar(String filtro) {
        driver.findElement(By.id("filtro")).sendKeys(filtro);
        clicarEAguardar(By.id("consultar"));
    }

    private void clicarEAguardar(By local) {
        WebElement elemento = driver.findElement(local);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", elemento);
        wait.ignoring(WebDriverException.class).until(ExpectedConditions.stalenessOf(elemento));
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    private void prepararLote() {
        driver.get(BASE + "TelaLogin.php");
        driver.findElement(By.id("login")).sendKeys("operador");
        driver.findElement(By.id("senha")).sendKeys("Gs@Operador2026");
        clicarEAguardar(By.id("entrar"));

        numero = "C" + System.currentTimeMillis();
        driver.get(BASE + "TelaRegistro.php");
        driver.findElement(By.id("numero")).sendKeys(numero);
        driver.findElement(By.id("numeroOs")).sendKeys("OS" + numero);
        driver.findElement(By.id("cliente")).sendKeys("Fazenda Teste");
        driver.findElement(By.id("dataEmissao")).sendKeys("15/03/2026");
        driver.findElement(By.id("peneira0")).sendKeys("17/18");
        driver.findElement(By.id("metaDefeitos0")).sendKeys("20");
        clicarEAguardar(By.id("cadastrar"));
        driver.findElement(By.id("buscaLote")).sendKeys(numero);
        clicarEAguardar(By.id("buscar"));
        driver.findElement(By.id("descricao")).sendKeys("Entrada no peneirão");
        new Select(driver.findElement(By.id("estacao"))).selectByValue("PENEIRAO");
        new Select(driver.findElement(By.id("tulha"))).selectByIndex(1);
        new Select(driver.findElement(By.id("resultado"))).selectByValue("OK");
        clicarEAguardar(By.id("registrar"));

        driver.get(BASE + "TelaConsulta.php");
    }
}
