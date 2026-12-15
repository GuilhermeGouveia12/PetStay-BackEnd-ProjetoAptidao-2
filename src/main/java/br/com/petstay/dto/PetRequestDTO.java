package br.com.petstay.dto;

import br.com.petstay.model.EspecieEnum;
import br.com.petstay.model.PorteEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados recebidos para cadastrar ou editar um pet.
 * O porte só é exigido para cão (regra conferida no service).
 */
public record PetRequestDTO(

        @NotBlank(message = "é obrigatório.")
        @Size(min = 2, max = 60, message = "deve ter de 2 a 60 caracteres.")
        String nome,

        @NotNull(message = "é obrigatória (CAO ou GATO).")
        EspecieEnum especie,

        PorteEnum porte,

        @NotNull(message = "é obrigatória.")
        @PastOrPresent(message = "não pode ser futura.")
        LocalDate dataNascimento,

        @NotNull(message = "é obrigatória.")
        LocalDate dataValidadeVacina,

        @NotBlank(message = "é obrigatório.")
        @Size(min = 3, max = 100, message = "deve ter de 3 a 100 caracteres.")
        String nomeTutor,

        @NotBlank(message = "é obrigatório.")
        @Pattern(regexp = "\\d{10,11}", message = "deve ter 10 ou 11 dígitos, somente números.")
        String telefoneTutor
) {
}
