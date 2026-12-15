package br.com.petstay.service;

import br.com.petstay.dto.ReservaRequestDTO;
import br.com.petstay.dto.ReservaResponseDTO;
import br.com.petstay.exceptions.DefaultExceptionHandler;
import br.com.petstay.model.EspecieEnum;
import br.com.petstay.model.PetEntity;
import br.com.petstay.model.ReservaEntity;
import br.com.petstay.model.StatusReservaEnum;
import br.com.petstay.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservaService {

    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final int MAXIMO_DIARIAS = 30;
    private static final int DIARIAS_PARA_DESCONTO = 7;
    private static final BigDecimal PERCENTUAL_DESCONTO = new BigDecimal("0.10");
    private static final BigDecimal VALOR_DIARIA_GATO = new BigDecimal("50.00");
    private static final BigDecimal VALOR_BANHO = new BigDecimal("40.00");
    private static final LocalTime HORARIO_ENTRADA = LocalTime.of(12, 0);
    private static final Duration ANTECEDENCIA_SEM_MULTA = Duration.ofHours(48);

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PetService petService;

    public List<ReservaResponseDTO> listar(StatusReservaEnum status) {
        List<ReservaEntity> reservas = status == null
                ? reservaRepository.findAllByOrderByDataEntradaAsc()
                : reservaRepository.findAllByStatusOrderByDataEntradaAsc(status);

        return reservas.stream()
                .map(ReservaResponseDTO::deEntidade)
                .toList();
    }

    public ReservaResponseDTO consultar(Long codReserva) throws DefaultExceptionHandler {
        return ReservaResponseDTO.deEntidade(buscarReserva(codReserva));
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponseDTO cadastrar(ReservaRequestDTO dto) throws DefaultExceptionHandler {
        ReservaEntity reserva = new ReservaEntity();
        reserva.setDataCadastro(LocalDate.now(FUSO_HORARIO));
        reserva.setStatus(StatusReservaEnum.AGENDADA);

        preencherReserva(reserva, dto);
        return ReservaResponseDTO.deEntidade(reservaRepository.save(reserva));
    }

    /**
     * Regra 6: só AGENDADA pode ser editada; todas as regras são revalidadas e o valor recalculado.
     */
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponseDTO editar(Long codReserva, ReservaRequestDTO dto) throws DefaultExceptionHandler {
        ReservaEntity reserva = buscarReserva(codReserva);

        if (reserva.getStatus() != StatusReservaEnum.AGENDADA) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "Somente reservas agendadas podem ser editadas.");
        }

        preencherReserva(reserva, dto);
        return ReservaResponseDTO.deEntidade(reservaRepository.save(reserva));
    }

    /**
     * Regra 5: só AGENDADA pode ser cancelada. Faltando menos de 48h para a entrada
     * (às 12h00), cobra multa de 1 diária; senão a multa é zero.
     */
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ReservaResponseDTO cancelar(Long codReserva) throws DefaultExceptionHandler {
        ReservaEntity reserva = buscarReserva(codReserva);

        if (reserva.getStatus() != StatusReservaEnum.AGENDADA) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "Somente reservas agendadas podem ser canceladas.");
        }

        LocalDateTime agora = LocalDateTime.now(FUSO_HORARIO);
        LocalDateTime momentoEntrada = reserva.getDataEntrada().atTime(HORARIO_ENTRADA);
        boolean faltamMenosDe48Horas = Duration.between(agora, momentoEntrada).compareTo(ANTECEDENCIA_SEM_MULTA) < 0;

        reserva.setValorMulta(faltamMenosDe48Horas ? reserva.getValorDiaria() : BigDecimal.ZERO.setScale(2));
        reserva.setStatus(StatusReservaEnum.CANCELADA);
        reserva.setDataCancelamento(agora);

        return ReservaResponseDTO.deEntidade(reservaRepository.save(reserva));
    }

    private ReservaEntity buscarReserva(Long codReserva) throws DefaultExceptionHandler {
        return reservaRepository.findById(codReserva)
                .orElseThrow(() -> new DefaultExceptionHandler(HttpStatus.NOT_FOUND.value(), "Reserva não encontrada."));
    }

    /**
     * Valida as regras 1 a 3 e calcula os valores (regra 4). Usado no cadastro e na edição.
     */
    private void preencherReserva(ReservaEntity reserva, ReservaRequestDTO dto) throws DefaultExceptionHandler {
        PetEntity pet = petService.buscarPet(dto.codPet());
        LocalDate entrada = dto.dataEntrada();
        LocalDate saida = dto.dataSaida();

        // Regra 1: datas
        if (!saida.isAfter(entrada)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A data de saída deve ser posterior à data de entrada.");
        }

        if (entrada.isBefore(reserva.getDataCadastro())) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A entrada não pode ser anterior à data de cadastro da reserva ("
                            + reserva.getDataCadastro().format(FORMATO_DATA) + ").");
        }

        long diarias = ChronoUnit.DAYS.between(entrada, saida);
        if (diarias > MAXIMO_DIARIAS) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A estadia pode ter no máximo " + MAXIMO_DIARIAS + " diárias (informado: " + diarias + ").");
        }

        // Regra 2: vacina válida até a saída, inclusive
        if (pet.getDataValidadeVacina().isBefore(saida)) {
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "A vacina do pet " + pet.getNome() + " vence em " + pet.getDataValidadeVacina().format(FORMATO_DATA)
                            + ", antes da saída em " + saida.format(FORMATO_DATA) + ".");
        }

        // Regra 3: sem sobreposição (consulta feita no banco; no cadastro não há reserva a ignorar)
        Long codReservaIgnorada = reserva.getCodReserva() == null ? 0L : reserva.getCodReserva();
        List<ReservaEntity> conflitos = reservaRepository.buscarReservasSobrepostas(
                pet.getCodPet(), entrada, saida, codReservaIgnorada);

        if (!conflitos.isEmpty()) {
            ReservaEntity conflito = conflitos.get(0);
            throw new DefaultExceptionHandler(HttpStatus.BAD_REQUEST.value(),
                    "O pet " + pet.getNome() + " já possui reserva agendada entre "
                            + conflito.getDataEntrada().format(FORMATO_DATA) + " e "
                            + conflito.getDataSaida().format(FORMATO_DATA) + ".");
        }

        reserva.setPet(pet);
        reserva.setDataEntrada(entrada);
        reserva.setDataSaida(saida);
        reserva.setBanho(dto.banho());
        calcularValores(reserva, pet, diarias);
    }

    /**
     * Regra 4: diárias (com 10% de desconto a partir de 7) + banho (R$ 40,00, sem desconto).
     */
    private void calcularValores(ReservaEntity reserva, PetEntity pet, long diarias) {
        BigDecimal valorDiaria = pet.getEspecie() == EspecieEnum.GATO
                ? VALOR_DIARIA_GATO
                : pet.getPorte().getValorDiaria();

        BigDecimal valorDiarias = valorDiaria.multiply(BigDecimal.valueOf(diarias));

        BigDecimal valorDesconto = diarias >= DIARIAS_PARA_DESCONTO
                ? valorDiarias.multiply(PERCENTUAL_DESCONTO).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);

        BigDecimal valorBanho = Boolean.TRUE.equals(reserva.getBanho())
                ? VALOR_BANHO
                : BigDecimal.ZERO.setScale(2);

        BigDecimal valorTotal = valorDiarias.subtract(valorDesconto).add(valorBanho)
                .setScale(2, RoundingMode.HALF_UP);

        reserva.setValorDiaria(valorDiaria);
        reserva.setValorDesconto(valorDesconto);
        reserva.setValorBanho(valorBanho);
        reserva.setValorTotal(valorTotal);
    }
}
