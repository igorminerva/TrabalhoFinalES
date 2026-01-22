package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "debito")
public class Debito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "codigo_aluno")
    private int codigoAluno;
    
    @Column(name = "valor")
    private Double valor;
    
    @Column(name = "data_criacao")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataCriacao;
    
    @Column(name = "pago")
    private boolean pago;
    
    @Column(name = "data_pagamento")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataPagamento;
    
    @Column(name = "motivo")
    private String motivo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_ra", referencedColumnName = "ra")
    private Aluno aluno;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emprestimo_id")
    private Emprestimo emprestimo;

    // Construtor padrão JPA
    public Debito() {
        this.dataCriacao = new Date();
        this.pago = false;
    }

    // Seu construtor original
    public Debito(int aluno) {
        this();
        this.codigoAluno = aluno;
    }
    
    // Construtor adicional
    public Debito(int aluno, double valor, String motivo) {
        this(aluno);
        this.valor = valor;
        this.motivo = motivo;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getCodigoAluno() {
        return codigoAluno;
    }

    public void setCodigoAluno(int codigoAluno) {
        this.codigoAluno = codigoAluno;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Date getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(Date dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public boolean isPago() {
        return pago;
    }

    public void setPago(boolean pago) {
        this.pago = pago;
        if (pago) {
            this.dataPagamento = new Date();
        }
    }

    public Date getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(Date dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public void setEmprestimo(Emprestimo emprestimo) {
        this.emprestimo = emprestimo;
    }

    // Método de negócio original
    public boolean verificaDebito() {
        // codigo aleatorio para definir se o aluno tem d�bito
        // � necess�rio fazer a verifica��o de forma persistente
        if (this.codigoAluno == 4) {
            return false;
        } else {
            return true;
        }
    }
    
    // Método adicional para JPA
    public boolean isPendente() {
        return !pago;
    }
    
    public void pagar() {
        this.pago = true;
        this.dataPagamento = new Date();
    }
}