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
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelaLoginTest {

    private static final String URL = "http://localhost/ControleGS/apresentacao/view/TelaLogin.php";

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
    void loginValidoAbreTelaInicial() {
        entrar("operador", "Gs@Operador2026");

        assertEquals("Operador", driver.findElement(By.id("usuario")).getText());
        assertTrue(driver.getCurrentUrl().endsWith("inicio.php"));
    }

    @Test
    void senhaErradaMostraErro() {
        entrar("operador", "errada");

        assertEquals("Login ou senha inválidos.", driver.findElement(By.id("erro")).getText());
    }

    private void entrar(String login, String senha) {
        driver.get(URL);
        driver.findElement(By.id("login")).sendKeys(login);
        driver.findElement(By.id("senha")).sendKeys(senha);
        clicarEAguardar(By.id("entrar"));
    }

    private void clicarEAguardar(By local) {
        WebElement elemento = driver.findElement(local);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", elemento);
        wait.ignoring(WebDriverException.class).until(ExpectedConditions.stalenessOf(elemento));
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }
}
