package com.system.system.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record ExercicioRequestDTO(

        @NotBlank(message = "O nome do exercício é obrigatório")
        String nome,

        String descricao,

        UUID idUsuario

) {}
