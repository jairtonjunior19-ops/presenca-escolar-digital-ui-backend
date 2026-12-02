package br.com.jair.presenca_escolar.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Presente/falta de UM aluno dentro de uma chamada. Nome e matrícula copiados (histórico). */
@Entity
@Table(name = "registros_presenca", indexes = {
        @Index(name = "idx_registros_chamada", columnList = "chamada_id"),
        @Index(name = "idx_registros_aluno", columnList = "aluno_id")
})
public class RegistroPresenca {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chamada_id", nullable = false)
    private Chamada chamada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id")
    private Aluno aluno;

    @Column(name = "aluno_nome", nullable = false, length = 120)
    private String alunoNome;

    @Column(name = "aluno_matricula", nullable = false, length = 30)
    private String alunoMatricula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPresenca status;

    public UUID getId() { return id; }
    public Chamada getChamada() { return chamada; }
    public void setChamada(Chamada chamada) { this.chamada = chamada; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome; }
    public String getAlunoMatricula() { return alunoMatricula; }
    public void setAlunoMatricula(String alunoMatricula) { this.alunoMatricula = alunoMatricula; }
    public StatusPresenca getStatus() { return status; }
    public void setStatus(StatusPresenca status) { this.status = status; }
}
