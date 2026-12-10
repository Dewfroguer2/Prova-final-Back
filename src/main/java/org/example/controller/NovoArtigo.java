package org.example.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NovoArtigo(
        @NotBlank String titulos,
        @NotBlank @Size(max = 3000) String descricao,
        @NotNull @Min(0) @Max(10) Integer prioridade) {
}
