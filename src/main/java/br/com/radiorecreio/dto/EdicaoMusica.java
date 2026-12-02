package br.com.radiorecreio.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

public record EdicaoMusica(
        @Size(max = 200) String titulo,
        @Size(max = 1000) String linkPlataforma) {
    @AssertTrue(message = "Informe título e/ou link, sem valores em branco.")
    public boolean isEdicaoValida() {
        return (titulo != null || linkPlataforma != null)
                && (titulo == null || !titulo.isBlank())
                && (linkPlataforma == null || !linkPlataforma.isBlank());
    }
}
