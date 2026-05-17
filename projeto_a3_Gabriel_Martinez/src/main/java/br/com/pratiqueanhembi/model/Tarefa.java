package br.com.pratiqueanhembi.model;

import java.time.LocalDate;

public class Tarefa {
    private long id;
    private String nome;
    private String descricao;
    private long projetoId;
    private String projetoNome;
    private Long responsavelId;
    private String responsavelNome;
    private LocalDate prazo;
    private StatusTarefa status;

    public Tarefa() {
    }

    public Tarefa(long id, String nome, String descricao, long projetoId, String projetoNome,
                  Long responsavelId, String responsavelNome, LocalDate prazo, StatusTarefa status) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.projetoId = projetoId;
        this.projetoNome = projetoNome;
        this.responsavelId = responsavelId;
        this.responsavelNome = responsavelNome;
        this.prazo = prazo;
        this.status = status;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public long getProjetoId() { return projetoId; }
    public void setProjetoId(long projetoId) { this.projetoId = projetoId; }

    public String getProjetoNome() { return projetoNome; }
    public void setProjetoNome(String projetoNome) { this.projetoNome = projetoNome; }

    public Long getResponsavelId() { return responsavelId; }
    public void setResponsavelId(Long responsavelId) { this.responsavelId = responsavelId; }

    public String getResponsavelNome() { return responsavelNome; }
    public void setResponsavelNome(String responsavelNome) { this.responsavelNome = responsavelNome; }

    public LocalDate getPrazo() { return prazo; }
    public void setPrazo(LocalDate prazo) { this.prazo = prazo; }

    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }
}
