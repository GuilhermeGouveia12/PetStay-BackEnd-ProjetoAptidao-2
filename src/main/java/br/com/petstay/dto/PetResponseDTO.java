package br.com.petstay.dto;

import br.com.petstay.model.EspecieEnum;
import br.com.petstay.model.PetEntity;
import br.com.petstay.model.PorteEnum;

import java.time.LocalDate;

/**
 * Dados do pet devolvidos pela API (a entidade nunca sai do back-end).
 */
public record PetResponseDTO(
        Long codPet,
        String nome,
        EspecieEnum especie,
        PorteEnum porte,
        LocalDate dataNascimento,
        LocalDate dataValidadeVacina,
        String nomeTutor,
        String telefoneTutor
) {

    public static PetResponseDTO deEntidade(PetEntity pet) {
        return new PetResponseDTO(
                pet.getCodPet(),
                pet.getNome(),
                pet.getEspecie(),
                pet.getPorte(),
                pet.getDataNascimento(),
                pet.getDataValidadeVacina(),
                pet.getNomeTutor(),
                pet.getTelefoneTutor()
        );
    }
}
