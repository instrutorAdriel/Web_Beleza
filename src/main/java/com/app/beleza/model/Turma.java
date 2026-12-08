package com.app.beleza.model;

import com.app.beleza.model.enums.Turno;
import com.app.beleza.model.enums.TurnoConverter;
import jakarta.persistence.*;

@Entity
@Table
public class Turma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turma")
    private Integer id;

    @Column(name = "nome_turma", unique = true, length = 60)
    private String nomeTurma;

    @Convert(converter = TurnoConverter.class)
    @Column(name = "turno")
    private Turno turno;

    @Column(name = "situacao", length = 1)
    private char situacao;

    public Integer getId() {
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
