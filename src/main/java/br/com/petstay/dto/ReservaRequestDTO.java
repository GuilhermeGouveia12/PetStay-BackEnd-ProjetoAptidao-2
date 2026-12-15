package br.com.petstay.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Dados recebidos para cadastrar ou editar uma reserva.
 * Valores e status não vêm do cliente: são calculados no service.
 */
public record ReservaRequestDTO(

        @NotNull(message = "é obrigatório.")
        Long codPet,

        @NotNull(message = "é obrigatória.")
        LocalDate dataEntrada,

        @NotNull(message = "é obrigatória.")
        LocalDate dataSaida,

        @NotNull(message = "é obrigatório (true ou false).")
        Boolean banho
) {
}
