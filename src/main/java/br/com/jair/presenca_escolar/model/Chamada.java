package br.com.jair.presenca_escolar.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Uma chamada (registro de presença) enviada por um professor.
 *
 * Os nomes do professor e da turma são copiados no momento do envio:
 * se o professor ou a turma forem excluídos depois, o histórico continua legível
 * (as referências viram NULL, os nomes ficam).
 */
@Entity
@Table(name = "chamadas", indexes = {
        @Index(name = "idx_chamadas_professor", columnList = "professor_id"),
        @Index(name = "idx_chamadas_turma", columnList = "turma_id"),
        @Index(name = "idx_chamadas_criado_em", columnList = "criado_em")
})
public class Chamada {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id")
    private Usuario professor;

    @Column(name = "professor_nome", nullable = false, length = 120)
    private String professorNome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_id")
    private Turma turma;

    @Column(name = "turma_nome", nullable = false, length = 80)
    private String turmaNome;

    @Column(nullable = false, length = 100)
    private String materia;

    @Column(name = "tipo_aula", nullable = false, length = 30)
    private String tipoAula;

    /** Dia da aula no fuso de Brasília. */
    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    @OneToMany(mappedBy = "chamada", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("alunoNome ASC")
    private List<RegistroPresenca> registros = new ArrayList<>();

    public void adicionarRegistro(RegistroPresenca registro) {
        registro.setChamada(this);
        registros.add(registro);
    }

    public UUID getId() { return id; }
    public Usuario getProfessor() { return professor; }
    public void setProfessor(Usuario professor) { this.professor = professor; }
    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }
    public Turma getTurma() { return turma; }
    public void setTurma(Turma turma) { this.turma = turma; }
    public String getTurmaNome() { return turmaNome; }
    public void setTurmaNome(String turmaNome) { this.turmaNome = turmaNome; }
    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }
    public String getTipoAula() { return tipoAula; }
    public void setTipoAula(String tipoAula) { this.tipoAula = tipoAula; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public Instant getCriadoEm() { return criadoEm; }
    public List<RegistroPresenca> getRegistros() { return registros; }
}
