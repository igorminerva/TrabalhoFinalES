package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import java.util.Calendar;
import java.util.Date;

@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cada Item tem um livro associado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @Column(name = "data_devolucao")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataDevolucao;

    @Column(name = "data_prevista")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataPrevista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emprestimo_id")
    private Emprestimo emprestimo;

    // Construtores
    public Item() {
    }

    // Quando um item � criado, um livro � associado a ele
    public Item(Livro livro) {
        this.livro = livro;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public Date getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(Date dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public Date getDataPrevista() {
        return dataPrevista;
    }

    public void setDataPrevista(Date dataPrevista) {
        this.dataPrevista = dataPrevista;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public void setEmprestimo(Emprestimo emprestimo) {
        this.emprestimo = emprestimo;
    }

    // Metodo para calcular a data de Devolucao de cada Item
    public Date calculaDataDevolucao(Date data) {
        if (livro == null) {
            return new Date();
        }

        try {
            int prazoDias = livro.verPrazo();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.DATE, prazoDias);
            this.dataPrevista = calendar.getTime();
            return dataPrevista;
        } catch (Exception e) {
            // Fallback para 15 dias se houver erro
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.DATE, 15);
            this.dataPrevista = calendar.getTime();
            return dataPrevista;
        }
    }

    // Métodos auxiliares
    public boolean estaDevolvido() {
        return dataDevolucao != null;
    }

    public int calcularDiasAtraso() {
        if (dataDevolucao != null || dataPrevista == null) {
            return 0;
        }

        Date hoje = new Date();
        if (hoje.after(dataPrevista)) {
            long diff = hoje.getTime() - dataPrevista.getTime();
            return (int) (diff / (1000 * 60 * 60 * 24));
        }
        return 0;
    }
}
