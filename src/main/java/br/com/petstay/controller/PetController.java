package br.com.petstay.controller;

import br.com.petstay.dto.PetRequestDTO;
import br.com.petstay.dto.PetResponseDTO;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.service.PetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    public ResponseEntity<List<PetResponseDTO>> listar() {
        return ResponseEntity.ok(petService.listar());
    }

    @GetMapping("/{codPet}")
    public ResponseEntity<PetResponseDTO> consultar(@PathVariable("codPet") Long codPet) throws DefaultExceptionHandler {
        return ResponseEntity.ok(petService.consultar(codPet));
    }

    @PostMapping
    public ResponseEntity<PetResponseDTO> cadastrar(@Valid @RequestBody PetRequestDTO dto) throws DefaultExceptionHandler {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.cadastrar(dto));
    }

    @PutMapping("/{codPet}")
    public ResponseEntity<PetResponseDTO> editar(@PathVariable("codPet") Long codPet,
                                                 @Valid @RequestBody PetRequestDTO dto) throws DefaultExceptionHandler {
        return ResponseEntity.ok(petService.editar(codPet, dto));
    }

    @DeleteMapping("/{codPet}")
    public ResponseEntity<Void> excluir(@PathVariable("codPet") Long codPet) throws DefaultExceptionHandler {
        petService.excluir(codPet);
        return ResponseEntity.noContent().build();
    }
}
