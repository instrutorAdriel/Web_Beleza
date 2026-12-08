package com.app.beleza.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "disponibilidade")
public class Disponibilidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_disponibilidade")
    private Integer id;

    @Column(name="total_vagas", nullable = false)
    private Integer totalVagas;

    @Column(name="hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name="hora_fim", nullable = false)
    private LocalTime horaFim;

    @Column(name="data_disponibilidade", nullable = false)
    private LocalDate dataDisponibilidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instrutor_turma", nullable = false)
    private InstrutorTurma instrutorTurma;

    @ManyToOne
    @JoinColumn(name = "id_produto_unidade", nullable = false)
    private ProdutoUnidade produtoUnidade;

    public Disponibilidade() {}

    public Disponibilidade(Integer totalVagas, LocalTime horaInicio, LocalTime horaFim, LocalDate dataDisponibilidade, ProdutoUnidade produtoUnidade) {
        this.totalVagas = totalVagas;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.dataDisponibilidade = dataDisponibilidade;
        this.produtoUnidade = produtoUnidade;
    }

    // Getter e Setters

    public Integer getId() {
        return id;
    }

    public Integer getTotalVagas() {
        return totalVagas;
    }

    public void setTotalVagas(int totalVagas) {
        this.totalVagas = totalVagas;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    public LocalDate getDataDisponibilidade() {
        return dataDisponibilidade;
    }

    public void setDataDisponibilidade(LocalDate dataDisponibilidade) {
        this.dataDisponibilidade = dataDisponibilidade;
    }

    public InstrutorTurma getInstrutorTurma() {
        return instrutorTurma;
    }

    public void setInstrutorTurma(InstrutorTurma instrutorTurma) {
        this.instrutorTurma = instrutorTurma;
    }

    public ProdutoUnidade getProdutoUnidade() {
        return produtoUnidade;
    }

    public void setProdutoUnidade(ProdutoUnidade produtoUnidade) {
        this.produtoUnidade = produtoUnidade;
    }
}