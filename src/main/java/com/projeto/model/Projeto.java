package com.projeto.model;

import java.time.LocalDate;
import java.util.List;

public class Projeto {

    private String id;
    private String nome;
    private String professorResponsavel;
    private List<String> tecnologias;
    private String descricao;
    private LocalDate dataCriacao;
    private String status;

    public Projeto() {}

    public Projeto(String nome, String professorResponsavel, List<String> tecnologias,
                   String descricao, LocalDate dataCriacao, String status) {
        this.nome = nome;
        this.professorResponsavel = professorResponsavel;
        this.tecnologias = tecnologias;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getProfessorResponsavel() { return professorResponsavel; }
    public void setProfessorResponsavel(String professorResponsavel) {
        this.professorResponsavel = professorResponsavel;
    }

    public List<String> getTecnologias() { return tecnologias; }
    public void setTecnologias(List<String> tecnologias) { this.tecnologias = tecnologias; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format(
            "  ID         : %s\n" +
            "  Nome       : %s\n" +
            "  Professor  : %s\n" +
            "  Tecnologias: %s\n" +
            "  Descricao  : %s\n" +
            "  Criado em  : %s\n" +
            "  Status     : %s",
            id, nome, professorResponsavel,
            tecnologias, descricao, dataCriacao, status
        );
    }
}
