package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "aluno")
public class Aluno {

    @Id
    @Column(name = "ra", unique = true, nullable = false, length = 20)
    private String RA;

    @Column(name = "nome")
    private String nome;
    
    @Transient  // Não persistir no banco - é calculado
    private List<Livro> livrosParaEmprestar;
    
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Debito> debitos = new ArrayList<>();
    
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Emprestimo> emprestimos = new ArrayList<>();

    // Construtor padrão necessário para JPA
    public Aluno() {
    }

    // Seu construtor original
    public Aluno(String RA) {
        this.RA = RA;
        this.nome = "Aluno " + RA; // Valor padrão, ajuste conforme necessário
    }

    // Getters e Setters
    public String getRA() {
        return RA;
    }

    public void setRA(String RA) {
        this.RA = RA;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Debito> getDebitos() {
        return debitos;
    }

    public void setDebitos(List<Debito> debitos) {
        this.debitos = debitos;
    }

    public List<Emprestimo> getEmprestimos() {
        return emprestimos;
    }

    public void setEmprestimos(List<Emprestimo> emprestimos) {
        this.emprestimos = emprestimos;
    }

    // Métodos de negócio originais
    public boolean verficaAluno() {
        if (this.RA == null || this.RA.trim().isEmpty()) {
            return false;
        } else {
            return true;
        }
    }

    public boolean verificaDebito() {
        // Verifica na lista de débitos se há algum pendente
        if (debitos == null || debitos.isEmpty()) {
            return false;
        }
        
        for (Debito debito : debitos) {
            if (debito.isPendente()) { // Assumindo que Debito terá método isPendente()
                return true;
            }
        }
        return false;
    }

    // Método que delega a funcionalidade de emprestar para a classe emprestimo
    public boolean emprestar(List<Livro> livros) {
        if (verificaDebito()) {
            System.out.println("Aluno com débito pendente não pode emprestar.");
            return false;
        }
        
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setAluno(this);
        boolean sucesso = emprestimo.emprestar(livros);
        
        if (sucesso) {
            this.emprestimos.add(emprestimo);
        }
        
        return sucesso;
    }
    
    // Método auxiliar para JPA
    public void adicionarDebito(Debito debito) {
        if (debitos == null) {
            debitos = new ArrayList<>();
        }
        debito.setAluno(this);
        debitos.add(debito);
    }
    
    public void adicionarEmprestimo(Emprestimo emprestimo) {
        if (emprestimos == null) {
            emprestimos = new ArrayList<>();
        }
        emprestimo.setAluno(this);
        emprestimos.add(emprestimo);
    }
}