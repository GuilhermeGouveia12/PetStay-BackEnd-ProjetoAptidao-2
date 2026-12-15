package br.com.petstay.repository;

import br.com.petstay.model.ReservaEntity;
import br.com.petstay.model.StatusReservaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {

    List<ReservaEntity> findAllByOrderByDataEntradaAsc();

    List<ReservaEntity> findAllByStatusOrderByDataEntradaAsc(StatusReservaEnum status);

    boolean existsByPetCodPetAndStatus(Long codPet, StatusReservaEnum status);

    /**
     * Busca, no banco, reservas AGENDADA do pet cujo período cruza com [entrada, saida).
     * Dois períodos se cruzam quando um começa antes do outro terminar:
     * entradaExistente < saidaNova  E  saidaExistente > entradaNova.
     * Como a comparação é estrita, sair no dia 10 e entrar no dia 10 não conflita.
     * codReservaIgnorada tira da busca a própria reserva em edição (0 no cadastro).
     */
    @Query("""
            SELECT r FROM ReservaEntity r
            WHERE r.pet.codPet = :codPet
              AND r.status = br.com.petstay.model.StatusReservaEnum.AGENDADA
              AND r.dataEntrada < :saida
              AND r.dataSaida > :entrada
              AND r.codReserva <> :codReservaIgnorada
            ORDER BY r.dataEntrada
            """)
    List<ReservaEntity> buscarReservasSobrepostas(@Param("codPet") Long codPet,
                                                  @Param("entrada") LocalDate entrada,
                                                  @Param("saida") LocalDate saida,
                                                  @Param("codReservaIgnorada") Long codReservaIgnorada);

    @Modifying
    @Query("DELETE FROM ReservaEntity r WHERE r.pet.codPet = :codPet AND r.status = :status")
    void excluirPorPetEStatus(@Param("codPet") Long codPet, @Param("status") StatusReservaEnum status);
}
