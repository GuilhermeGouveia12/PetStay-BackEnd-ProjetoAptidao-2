package br.com.petstay.service;

import br.com.petstay.dto.PetRequestDTO;
import br.com.petstay.dto.PetResponseDTO;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.EspecieEnum;
import br.com.petstay.model.PetEntity;
import br.com.petstay.model.StatusReservaEnum;
import br.com.petstay.repository.PetRepository;
import br.com.petstay.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    public List<PetResponseDTO> listar() {
        return petRepository.findAllByOrderByNomeAsc().stream()
                .map(PetResponseDTO::deEntidade)
                .toList();
    }

    public PetResponseDTO consultar(Long codPet) throws DefaultExceptionHandler {
        return PetResponseDTO.deEntidade(buscarPet(codPet));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PetResponseDTO cadastrar(PetRequestDTO dto) throws DefaultExceptionHandler {
        PetEntity pet = new PetEntity();
        preencherPet(pet, dto);
        return PetResponseDTO.deEntidade(petRepository.save(pet));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PetResponseDTO editar(Long codPet, PetRequestDTO dto) throws DefaultExceptionHandler {
        PetEntity pet = buscarPet(codPet);
        preencherPet(pet, dto);
        return PetResponseDTO.deEntidade(petRepository.save(pet));
    }

    /**
     * Regra 7: pet com reserva AGENDADA não pode ser excluído.
     * As reservas CANCELADA do pet são apagadas junto, pois dependem dele (chave estrangeira).
     */
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void excluir(Long codPet) throws DefaultExceptionHandler {
        PetEntity pet = buscarPet(codPet);

        if (reservaRepository.existsByPetCodPetAndStatus(codPet, StatusReservaEnum.AGENDADA)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "O pet " + pet.getNome() + " possui reserva agendada e não pode ser excluído.");
        }

        reservaRepository.excluirPorPetEStatus(codPet, StatusReservaEnum.CANCELADA);
        petRepository.delete(pet);
    }

    /**
     * Usado também pelo ReservaService para carregar o pet da reserva.
     */
    public PetEntity buscarPet(Long codPet) throws DefaultExceptionHandler {
        return petRepository.findById(codPet)
                .orElseThrow(() -> new DefaultExceptionHandler(HttpStatus.NOT_FOUND.value(), "Pet não encontrado."));
    }

    private void preencherPet(PetEntity pet, PetRequestDTO dto) throws DefaultExceptionHandler {
        if (dto.especie() == EspecieEnum.CAO && dto.porte() == null) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "Informe o porte do cão (P, M ou G).");
        }

        pet.setNome(dto.nome().trim());
        pet.setEspecie(dto.especie());
        pet.setPorte(dto.especie() == EspecieEnum.CAO ? dto.porte() : null);
        pet.setDataNascimento(dto.dataNascimento());
        pet.setDataValidadeVacina(dto.dataValidadeVacina());
        pet.setNomeTutor(dto.nomeTutor().trim());
        pet.setTelefoneTutor(dto.telefoneTutor());
    }
}
