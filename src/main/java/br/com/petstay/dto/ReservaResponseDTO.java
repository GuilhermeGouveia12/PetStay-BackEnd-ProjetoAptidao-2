package br.com.petstay.dto;

import br.com.petstay.model.ReservaEntity;
import br.com.petstay.model.StatusReservaEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Resposta de reserva: pet, entrada, saída, número de diárias, banho, valores, status e multa.
 * O número de diárias não é gravado: sai das datas (quantidade de noites).
 */
public record ReservaResponseDTO(
        Long codReserva,
        PetResponseDTO pet,
        LocalDate dataCadastro,
        LocalDate dataEntrada,
        LocalDate dataSaida,
        long quantidadeDiarias,
        Boolean banho,
        BigDecimal valorDiaria,
        BigDecimal valorDesconto,
        BigDecimal valorBanho,
        BigDecimal valorTotal,
        StatusReservaEnum status,
        BigDecimal valorMulta
) {

    public static ReservaResponseDTO deEntidade(ReservaEntity reserva) {
        return new ReservaResponseDTO(
                reserva.getCodReserva(),
                PetResponseDTO.deEntidade(reserva.getPet()),
                reserva.getDataCadastro(),
                reserva.getDataEntrada(),
                reserva.getDataSaida(),
                ChronoUnit.DAYS.between(reserva.getDataEntrada(), reserva.getDataSaida()),
                reserva.getBanho(),
                reserva.getValorDiaria(),
                reserva.getValorDesconto(),
                reserva.getValorBanho(),
                reserva.getValorTotal(),
                reserva.getStatus(),
                reserva.getValorMulta()
        );
    }
}
