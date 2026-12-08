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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelaRegistroTest {

    private static final String BASE = "http://localhost/ControleGS/apresentacao/view/";

    private WebDriver driver;
    private WebDriverWait wait;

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
    void cadastraLoteComOs() {
        abrirTelaRegistro();
        String numero = "L" + System.currentTimeMillis();

        cadastrar(numero, "OS" + numero, "15/03/2026", "20");

        assertTrue(driver.findElement(By.id("sucesso")).getText().startsWith("Lote " + numero + " cadastrado"));
    }

    @Test
    void loteRepetidoMostraErro() {
        abrirTelaRegistro();
        String numero = "R" + System.currentTimeMillis();
        cadastrar(numero, "OS" + numero, "15/03/2026", "20");
        driver.findElement(By.id("sucesso"));

        cadastrar(numero, "OSB" + numero, "15/03/2026", "20");

        assertEquals("Lote já cadastrado.", driver.findElement(By.id("erro")).getText());
    }

    @Test
    void dataInvalidaMostraErro() {
        abrirTelaRegistro();
        String numero = "D" + System.currentTimeMillis();

        cadastrar(numero, "OS" + numero, "31/02/2026", "20");

        assertEquals("Data inválida.", driver.findElement(By.id("erro")).getText());
    }

    @Test
    void registraEtapaEAtualizaSituacao() {
        abrirTelaRegistro();
        String numero = abrirLoteNovo("E");

        registrarEtapa("Entrada no peneirão", "PENEIRAO", "OK", "");

        assertEquals("Etapa registrada.", driver.findElement(By.id("sucesso")).getText());
        assertEquals("EM_PENEIRAMENTO", driver.findElement(By.id("situacao")).getText());
        assertTrue(driver.findElement(By.id("timeline")).getText().contains("Entrada no peneirão"));
    }

    @Test
    void estacaoErradaMostraErro() {
        abrirTelaRegistro();
        abrirLoteNovo("M");

        registrarEtapa("Classificação na mesa", "MESA", "OK", "");

        assertEquals("Lote não está nessa estação.", driver.findElement(By.id("erro")).getText());
        assertEquals("RECEBIDO", driver.findElement(By.id("situacao")).getText());
    }

    @Test
    void etapaSemDescricaoMostraErro() {
        abrirTelaRegistro();
        abrirLoteNovo("V");

        registrarEtapa("", "PENEIRAO", "OK", "");

        assertEquals("Preencha os campos obrigatórios.", driver.findElement(By.id("erro")).getText());
    }

    @Test
    void retrabalhoVoltaParaMesaEOkArquivaLote() {
        abrirTelaRegistro();
        abrirLoteNovo("F");
        registrarEtapa("Entrada no peneirão", "PENEIRAO", "OK", "");
        registrarEtapa("Peneiramento concluído", "PENEIRAO", "OK", "");
        registrarEtapa("Classificação na mesa", "MESA", "OK", "");

        registrarEtapa("Classificação na eletrônica", "ELETRONICA", "REV", "Reventilar na mesa 2");

        assertEquals("EM_CLASSIFICACAO_MESA", driver.findElement(By.id("situacao")).getText());
        assertEquals("1", driver.findElement(By.id("retrabalhos")).getText());
        assertTrue(driver.findElement(By.id("timeline")).getText().contains("Reventilar na mesa 2"));

        registrarEtapa("Reclassificação na mesa", "MESA", "OK", "");
        registrarEtapa("Classificação na eletrônica", "ELETRONICA", "OK", "");

        assertEquals("ARQUIVADO", driver.findElement(By.id("situacao")).getText());
    }

    private String abrirLoteNovo(String prefixo) {
        String numero = prefixo + System.currentTimeMillis();
        cadastrar(numero, "OS" + numero, "15/03/2026", "20");
        driver.findElement(By.id("buscaLote")).sendKeys(numero);
        clicarEAguardar(By.id("buscar"));
        return numero;
    }

    private void registrarEtapa(String descricao, String estacao, String resultado, String rota) {
        driver.findElement(By.id("descricao")).sendKeys(descricao);
        new Select(driver.findElement(By.id("estacao"))).selectByValue(estacao);
        new Select(driver.findElement(By.id("tulha"))).selectByIndex(1);
        new Select(driver.findElement(By.id("resultado"))).selectByValue(resultado);
        driver.findElement(By.id("rota")).sendKeys(rota);
        clicarEAguardar(By.id("registrar"));
    }

    private void clicarEAguardar(By local) {
        WebElement elemento = driver.findElement(local);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", elemento);
        wait.ignoring(WebDriverException.class).until(ExpectedConditions.stalenessOf(elemento));
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    private void cadastrar(String numero, String numeroOs, String dataEmissao, String meta) {
        driver.findElement(By.id("numero")).sendKeys(numero);
        driver.findElement(By.id("numeroOs")).sendKeys(numeroOs);
        driver.findElement(By.id("cliente")).sendKeys("Fazenda Teste");
        driver.findElement(By.id("dataEmissao")).sendKeys(dataEmissao);
        driver.findElement(By.id("peneira0")).sendKeys("17/18");
        driver.findElement(By.id("metaDefeitos0")).sendKeys(meta);
        clicarEAguardar(By.id("cadastrar"));
    }

    private void abrirTelaRegistro() {
        driver.get(BASE + "TelaLogin.php");
        driver.findElement(By.id("login")).sendKeys("operador");
        driver.findElement(By.id("senha")).sendKeys("Gs@Operador2026");
        clicarEAguardar(By.id("entrar"));
        clicarEAguardar(By.id("registro"));
    }
}
