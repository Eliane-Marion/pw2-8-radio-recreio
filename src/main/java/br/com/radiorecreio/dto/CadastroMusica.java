package br.com.radiorecreio.dto;

import jakarta.validation.constraints.*;

// Somente dados editáveis são recebidos; id, votos e status não vêm do cliente.
public record CadastroMusica(
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank @Size(max = 200) String artista,
        @NotBlank @Size(max = 1000) String linkPlataforma,
        @NotNull @Min(1) @Max(300) Integer duracaoSegundos) {
}
