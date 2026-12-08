package com.app.beleza.model;

import com.app.beleza.model.enums.Turno;
import jakarta.persistence.*;

@Entity
@Table
public class Turma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turma")
    private Long id;

    @Column(name = "nome_turma", unique = true, length = 60)
    private String nomeTurma;

    @Column(name = "turno")
    private Turno turno;

    @Column(name = "situacao", columnDefinition = "A")
    private char situacao;

    public Long getId() {
        return id;
    }

    public String getNomeTurma() {
        return nomeTurma;
    }

    public void setNomeTurma(String nomeTurma) {
        this.nomeTurma = nomeTurma;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public char getSituacao() {
        return situacao;
    }

    public void setSituacao(char situacao) {
        this.situacao = situacao;
    }
}
