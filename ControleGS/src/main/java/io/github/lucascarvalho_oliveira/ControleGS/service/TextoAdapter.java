package io.github.lucascarvalho_oliveira.ControleGS.service;

import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.RegraNegocioException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@Component
public class TextoAdapter {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public LocalDate paraData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida");
        }
    }

    public int paraValor(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Valor inválido");
        }
    }

    public String paraTexto(LocalDate data) {
        return data.format(FORMATO);
    }

    public String paraTexto(int valor) {
        return String.valueOf(valor);
    }
}
