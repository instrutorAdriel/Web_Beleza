package com.app.beleza.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "depoimento")
public class Depoimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_depoimento")
    private Integer id;

    @Column(name = "depoimento", nullable = false, length = 255)
    private String depoimento;

    @Column(name = "imagem_anexo_1", nullable = false, length = 255)
    private String imagemAnexo1;

    @Column(name = "imagem_anexo_2", nullable = false, length = 255)
    private String imagemAnexo2;

    @Column(name = "avaliacao")
    private Integer avaliacao;

    @Column(name = "status_moderacao", length = 20)
    private String statusModeracao = "PENDENTE";

    @Column(name = "data_envio")
    private LocalDateTime dataEnvio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_modelo", nullable = false)
    private Modelo modelo;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_agendamento", nullable = false)
    private Agendamento agendamento;

    public Depoimento() {}

    public Depoimento(String depoimento, String imagemAnexo1, String imagemAnexo2, Modelo modelo, Agendamento agendamento) {
        this.depoimento = depoimento;
        this.imagemAnexo1 = imagemAnexo1;
        this.imagemAnexo2 = imagemAnexo2;
        this.modelo = modelo;
        this.agendamento = agendamento;
        this.statusModeracao = "PENDENTE";
        this.dataEnvio = LocalDateTime.now();
    }

    // Getters e Setters

    public Integer getId() {
        return id;
    }

    public String getDepoimento() {
        return depoimento;
    }

    public void setDepoimento(String depoimento) {
        this.depoimento = depoimento;
    }

    public String getImagemAnexo1() {
        return imagemAnexo1;
    }

    public void setImagemAnexo1(String imagemAnexo1) {
        this.imagemAnexo1 = imagemAnexo1;
    }

    public String getImagemAnexo2() {
        return imagemAnexo2;
    }

    public void setImagemAnexo2(String imagemAnexo2) {
        this.imagemAnexo2 = imagemAnexo2;
    }

    public Integer getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Integer avaliacao) {
        this.avaliacao = avaliacao;
    }

    public String getStatusModeracao() {
        return statusModeracao;
    }

    public void setStatusModeracao(String statusModeracao) {
        this.statusModeracao = statusModeracao;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(LocalDateTime dataEnvio) {
        this.dataEnvio = dataEnvio;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public void setModelo(Modelo modelo) {
        this.modelo = modelo;
    }

    public Agendamento getAgendamento() {
        return agendamento;
    }

    public void setAgendamento(Agendamento agendamento) {
        this.agendamento = agendamento;
    }
}