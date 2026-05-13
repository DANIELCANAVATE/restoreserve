package com.gastrotech.restoreserve.dto;

import jakarta.validation.constraints.*;

public record TableRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @Min(value = 1, message = "Capacidad mínima: 1")
        int capacity
) {}