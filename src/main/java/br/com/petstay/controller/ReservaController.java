package br.com.petstay.controller;

import br.com.petstay.dto.ReservaRequestDTO;
import br.com.petstay.dto.ReservaResponseDTO;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.StatusReservaEnum;
import br.com.petstay.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping
    public ResponseEntity<List<ReservaResponseDTO>> listar(@RequestParam(name = "status", required = false) StatusReservaEnum status) {
        return ResponseEntity.ok(reservaService.listar(status));
    }

    @GetMapping("/{codReserva}")
    public ResponseEntity<ReservaResponseDTO> consultar(@PathVariable("codReserva") Long codReserva) throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.consultar(codReserva));
    }

    @PostMapping
    public ResponseEntity<ReservaResponseDTO> cadastrar(@Valid @RequestBody ReservaRequestDTO dto) throws DefaultExceptionHandler {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.cadastrar(dto));
    }

    @PutMapping("/{codReserva}")
    public ResponseEntity<ReservaResponseDTO> editar(@PathVariable("codReserva") Long codReserva,
                                                     @Valid @RequestBody ReservaRequestDTO dto) throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.editar(codReserva, dto));
    }

    @PatchMapping("/{codReserva}/cancelamento")
    public ResponseEntity<ReservaResponseDTO> cancelar(@PathVariable("codReserva") Long codReserva) throws DefaultExceptionHandler {
        return ResponseEntity.ok(reservaService.cancelar(codReserva));
    }
}
