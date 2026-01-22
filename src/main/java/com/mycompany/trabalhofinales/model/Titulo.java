package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "titulo")
public class Titulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "prazo")
    private int prazo;
    
    @Column(name = "isbn", unique = true, length = 20)
    private String isbn;
    
    @Column(name = "edicao")
    private Integer edicao;
    
    @Column(name = "ano")
    private Integer ano;
    
    @Column(name = "nome")
    private String nome;
    
    @Column(name = "autor")
    private String autor;
    
    @Column(name = "area")
    private String area;
    
    @OneToMany(mappedBy = "titulo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Livro> exemplares = new ArrayList<>();

    // Construtores
    public Titulo() {
    }
    
    public Titulo(int codigo) {
        this.prazo = codigo + 1;
        this.nome = "Título " + codigo;
        this.isbn = "ISBN-" + codigo;
    }
    
    public Titulo(String isbn, String nome, String autor, int prazo) {
        this.isbn = isbn;
        this.nome = nome;
        this.autor = autor;
        this.prazo = prazo;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getPrazo() {
        return prazo;
    }

    public void setPrazo(int prazo) {
        this.prazo = prazo;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getEdicao() {
        return edicao;
    }

    public void setEdicao(Integer edicao) {
        this.edicao = edicao;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public List<Livro> getExemplares() {
        return exemplares;
    }

    public void setExemplares(List<Livro> exemplares) {
        this.exemplares = exemplares;
    }
    
    // Métodos auxiliares
    public void adicionarExemplar(Livro livro) {
        if (exemplares == null) {
            exemplares = new ArrayList<>();
        }
        livro.setTitulo(this);
        exemplares.add(livro);
    }
    
    public int getQuantidadeExemplares() {
        return exemplares != null ? exemplares.size() : 0;
    }
    
    public int getQuantidadeDisponiveis() {
        if (exemplares == null) {
            return 0;
        }
        
        int disponiveis = 0;
        for (Livro livro : exemplares) {
            if (livro.isDisponivel()) {
                disponiveis++;
            }
        }
        return disponiveis;
    }
}