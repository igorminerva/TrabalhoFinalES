package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import org.hibernate.Hibernate;
import org.hibernate.HibernateException;
import org.hibernate.proxy.HibernateProxy;

@Entity
@Table(name = "livro")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", unique = true)
    private int codigo;

    @Column(name = "prazo")
    private int prazo;

    @Column(name = "exemplar_biblioteca")
    private boolean exemplarBiblioteca;

    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "titulo_id")
    private Titulo titulo;

    @Column(name = "disponivel")
    private boolean disponivel = true;

    // Construtores
    public Livro() {
    }

    public Livro(int codigo) {
        this.codigo = codigo;
        // instância um titulo e o associa ao livro
        this.titulo = new Titulo(codigo);
        // codigo aleat�rio para definir se o livro � exemplar unico
        if (codigo == 2 || codigo == 4) {
            exemplarBiblioteca = true;
        } else {
            exemplarBiblioteca = false;
        }
    }

    public Livro(int codigo, Titulo titulo) {
        this.codigo = codigo;
        this.titulo = titulo;
        // codigo aleat�rio para definir se o livro � exemplar unico
        if (codigo == 2 || codigo == 4) {
            exemplarBiblioteca = true;
        } else {
            exemplarBiblioteca = false;
        }
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getPrazo() {
        return prazo;
    }

    public void setPrazo(int prazo) {
        this.prazo = prazo;
    }

    public boolean isExemplarBiblioteca() {
        return exemplarBiblioteca;
    }

    public void setExemplarBiblioteca(boolean exemplarBiblioteca) {
        this.exemplarBiblioteca = exemplarBiblioteca;
    }

    public Titulo getTitulo() {
        return titulo;
    }

    public void setTitulo(Titulo titulo) {
        this.titulo = titulo;
        if (titulo != null) {
            this.prazo = titulo.getPrazo();
        }
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    // Métodos de negócio originais
    public int verPrazo() {
        if (titulo != null) {
            // Forçar inicialização se for um proxy
            if (titulo instanceof HibernateProxy) {
                try {
                    // Tenta inicializar o proxy
                    Hibernate.initialize(titulo);
                    return titulo.getPrazo();
                } catch (HibernateException e) {
                    // Se falhar, retorna o prazo do livro
                    return this.prazo;
                }
            }
            return titulo.getPrazo();
        }
        return prazo;
    }

    public boolean verificaLivro() {
        return exemplarBiblioteca;
    }

    // Métodos auxiliares
    public void emprestar() {
        this.disponivel = false;
    }

    public void devolver() {
        this.disponivel = true;
    }
}
