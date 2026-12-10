package com.app.beleza.repository;

import com.app.beleza.model.Depoimento;
import com.app.beleza.model.enums.SituacaoAgendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepoimentoRepository extends JpaRepository<Depoimento, Integer> {
    void deleteByModeloUsuarioId(Integer usuarioId);

    boolean existsByAgendamentoId(Integer agendamentoId);

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Depoimento d " +
            "JOIN d.modelo m " +
            "JOIN m.usuario u " +
            "WHERE u.id <> :usuarioId AND " +
            "((:modeloId IS NOT NULL AND d.agendamento.modelo.idModelo = :modeloId) OR " +
            "(:modeloId IS NOT NULL AND m.idModelo = :modeloId))")
    boolean existeDepoimentoDeOutraPessoaVinculadoAConta(@Param("usuarioId") Integer usuarioId,
                                                         @Param("modeloId") Integer modeloId);

    @Query(value = "SELECT d FROM Depoimento d " +
            "JOIN FETCH d.modelo m " +
            "JOIN FETCH m.usuario u " +
            "JOIN FETCH d.agendamento a " +
            "JOIN FETCH a.disponibilidade disp " +
            "JOIN FETCH disp.produtoUnidade pu " +
            "JOIN FETCH pu.produto p " +
            "JOIN FETCH pu.unidade unid " +
            "WHERE d.statusModeracao = 'APROVADO' " +
            "AND (:unidade IS NULL OR unid.nomeUnidade = :unidade) " +
            "AND (:servico IS NULL OR p.nomeProduto = :servico) " +
            "AND (unid.situacao = 'A') " +
            "ORDER BY a.dataHoraAgendamento DESC",
            countQuery = "SELECT count(d) FROM Depoimento d " +
                    "JOIN d.agendamento a " +
                    "JOIN a.disponibilidade disp " +
                    "JOIN disp.produtoUnidade pu " +
                    "JOIN pu.produto p " +
                    "JOIN pu.unidade unid " +
                    "WHERE d.statusModeracao = 'APROVADO' " +
                    "AND (:unidade IS NULL OR unid.nomeUnidade = :unidade) " +
                    "AND (unid.situacao = 'A') " +
                    "AND (:servico IS NULL OR p.nomeProduto = :servico)")
    Page<Depoimento> buscarDepoimentosFiltrados(
            @Param("unidade") String unidade,
            @Param("servico") String servico,
            Pageable pageable
    );

    @Query(value = "SELECT d FROM Depoimento d " +
            "JOIN FETCH d.modelo m " +
            "JOIN FETCH m.usuario u " +
            "JOIN FETCH d.agendamento a " +
            "WHERE a.situacao = :situacao " +
            "ORDER BY CASE WHEN d.statusModeracao = 'PENDENTE' OR d.statusModeracao IS NULL THEN 0 ELSE 1 END, d.id DESC",
            countQuery = "SELECT count(d) FROM Depoimento d " +
                    "JOIN d.agendamento a " +
                    "WHERE a.situacao = :situacao")
    Page<Depoimento> findBySituacaoAgendamento(
            @Param("situacao") SituacaoAgendamento situacao,
            Pageable pageable
    );

    List<Depoimento> findByStatusModeracaoOrderByIdDesc(String statusModeracao);

    @Query(value = "SELECT " +
            "(SELECT COUNT(*) FROM agendamento) AS totalAgendamentos, " +
            "(SELECT COUNT(*) FROM usuario) AS totalUsuarios, " +
            "(SELECT COUNT(*) FROM produto) AS totalServicos, " +
            "(SELECT COUNT(*) FROM depoimento) AS totalDepoimentos",
            nativeQuery = true)
    List<Object[]> buscarTotaisDashboard();
}