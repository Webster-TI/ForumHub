package br.com.alura.ForumHub.domain.topico;

import br.com.alura.ForumHub.domain.usuario.Usuario;
import br.com.alura.ForumHub.dto.topico.DadosAtualizacaoTopico;
import br.com.alura.ForumHub.dto.topico.DadosCadastroTopico;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "topicos")
public class Topico {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TopicoStatus status;

    @ManyToOne(optional = false)
    private Usuario autor;

    @Column(nullable = false)
    private Boolean ativo = true;

    public Topico() {}

    public Topico(DadosCadastroTopico dados, Usuario autor) {
        this.titulo = dados.titulo();
        this.mensagem = dados.mensagem();
        this.dataCriacao = LocalDateTime.now();
        this.status = TopicoStatus.ABERTO;
        this.autor = autor;
        this.ativo = true;
    }

    // Construtor usado no controller simples sem autor autenticado (fallback)
    public Topico(DadosCadastroTopico dados) {
        this.titulo = dados.titulo();
        this.mensagem = dados.mensagem();
        this.dataCriacao = LocalDateTime.now();
        this.status = TopicoStatus.ABERTO;
        this.ativo = true;
    }

    public void atualizar(DadosAtualizacaoTopico dados) {
        this.titulo = dados.titulo();
        this.mensagem = dados.mensagem();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public TopicoStatus getStatus() { return status; }
    public Usuario getAutor() { return autor; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}

