package com.system.system.dto.request;

import com.system.system.entity.enums.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TreinoRequestDTO(

        @NotBlank(message = "O nome do treino é obrigatório")
        String nome,

        @NotNull(message = "A categoria é obrigatória")
        Categoria categoria,

        String cor,

        @NotNull(message = "O ID do usuário é obrigatório")
        UUID idUsuario

) {}
