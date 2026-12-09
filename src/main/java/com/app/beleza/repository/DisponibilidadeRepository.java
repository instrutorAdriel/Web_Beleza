package com.app.beleza.repository;

import com.app.beleza.model.Disponibilidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.time.LocalTime;

@Repository
public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Integer> {
    Optional<Disponibilidade> findById(Integer id);

    @Query("SELECT d FROM Disponibilidade d " +
            "JOIN FETCH d.produtoUnidade pu " +
            "JOIN FETCH pu.produto p " +
            "JOIN FETCH pu.unidade u " +
            "WHERE d.id IN (" +
            "    SELECT MIN(sub.id) FROM Disponibilidade sub " +
            "    JOIN sub.produtoUnidade subPu " +
            "    JOIN subPu.unidade subU " +
            "    WHERE subU.situacao = 'A' " +
            "    GROUP BY subPu.produto.id, subU.id" +
            ") AND u.situacao = 'A'")
    Optional<List<Disponibilidade>> findServicosUnicosComRelacionamentos();

    Optional<List<Disponibilidade>> findByDataDisponibilidade(LocalDate dataDisponibilidade);

    // Procura disponibilidades com vagas ativas para uma data
    List<Disponibilidade> findByDataDisponibilidadeAndTotalVagasGreaterThan(LocalDate data, Integer vagas);


    @Query(value = "SELECT * FROM disponibilidade WHERE id_disponibilidade = :id FOR UPDATE", nativeQuery = true)
    Optional<Disponibilidade> findByIdComLock(@Param("id") Integer id);

    @Query("SELECT d FROM Disponibilidade d " +
            "JOIN FETCH d.produtoUnidade pu " +
            "JOIN FETCH pu.produto p " +
            "JOIN FETCH pu.unidade u " +
            "WHERE pu.id = :idProdutoUnidade " +
            "ORDER BY d.dataDisponibilidade ASC, d.horaInicio ASC")
    List<Disponibilidade> listarPorProdutoUnidade(@Param("idProdutoUnidade") Integer idProdutoUnidade);


    @Query("""
    SELECT d FROM Disponibilidade d
    WHERE d.produtoUnidade.id = :produtoUnidadeId
      AND (
        d.dataDisponibilidade > :hoje
        OR (d.dataDisponibilidade = :hoje AND d.horaInicio >= :agora)
      )
    ORDER BY d.dataDisponibilidade ASC, d.horaInicio ASC
""")
    List<Disponibilidade> listarPorProdutoUnidadeAPartirDeAgora(
            @Param("produtoUnidadeId") Integer produtoUnidadeId,
            @Param("hoje") LocalDate hoje,
            @Param("agora") LocalTime agora);

}