package com.mycompany.trabalhofinales.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "data_emprestimo")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataEmprestimo = new Date();
    
    @Column(name = "data_prevista")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataPrevista = new Date();
    
    @Column(name = "data_devolucao")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataDevolucao;
    
    @Transient
    private Date data_aux = new Date();
    
    @Column(name = "multa")
    private Float multa = 0.0f;
    
    @Column(name = "atraso")
    private Boolean atraso = false;
    
    @Column(name = "valor")
    private Float valor = 0.0f;
    
    @Column(name = "nome")
    private String nome;
    
    @Column(name = "emprestimo")
    private int emprestimo = 0;
    
    // Cada emprestimo tem um conjutno de itens
    @OneToMany(mappedBy = "emprestimo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Item> itens = new ArrayList<Item>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_ra", referencedColumnName = "ra")
    private Aluno aluno;

    // Construtores
    public Emprestimo() {
    }
    
    public Emprestimo(Aluno aluno) {
        this.aluno = aluno;
        this.nome = aluno.getNome();
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(Date dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public Date getDataPrevista() {
        return dataPrevista;
    }

    public void setDataPrevista(Date dataPrevista) {
        this.dataPrevista = dataPrevista;
    }

    public Date getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(Date dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public Date getData_aux() {
        return data_aux;
    }

    public void setData_aux(Date data_aux) {
        this.data_aux = data_aux;
    }

    public Float getMulta() {
        return multa;
    }

    public void setMulta(Float multa) {
        this.multa = multa;
    }

    public Boolean getAtraso() {
        return atraso;
    }

    public void setAtraso(Boolean atraso) {
        this.atraso = atraso;
    }

    public Float getValor() {
        return valor;
    }

    public void setValor(Float valor) {
        this.valor = valor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getEmprestimo() {
        return emprestimo;
    }

    public void setEmprestimo(int emprestimo) {
        this.emprestimo = emprestimo;
    }

    public List<Item> getItens() {
        return itens;
    }

    public void setItens(List<Item> itens) {
        this.itens = itens;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
        if (aluno != null) {
            this.nome = aluno.getNome();
        }
    }

    // Métodos de negócio originais
    // Metodo respons�vel por realizar o empr�stimo
    public boolean emprestar(List<Livro> livros) {
        if (livros == null || livros.isEmpty()) {
            return false;
        }
        
        this.emprestimo = livros.size();
        
        // Para o numero de livros a ser emprestado
        for (int i = 0; i < livros.size(); i++) {
            // Adiciona um novo item no conjunto de items, e passa o livro a ser associado a ele
            Item item = new Item(livros.get(i));
            item.setEmprestimo(this);
            itens.add(item);
        }

        // Chama o metodo para calcular a data de devolu��o caso tenha pelo menos um livro que possa ser emprestado
        calculaDataDevolucao();
        
        System.out.print("\nNumero de Livros Emprestados: " + this.emprestimo);
        System.out.print("\nData de Empréstimo: " + this.dataEmprestimo);
        System.out.print("\nData de Devolução: " + this.dataPrevista);
        
        return true;
    }

    public Date calculaDataDevolucao() {
        Date dataMaisRecente = dataEmprestimo;

        for (int j = 0; j < itens.size(); j++) {
            data_aux = itens.get(j).calculaDataDevolucao(dataEmprestimo);
            if (dataPrevista.compareTo(data_aux) < 0) {
                dataPrevista = data_aux;
                dataMaisRecente = data_aux;
            }
        }
        
        if (itens.size() > 2) {
            int tam = itens.size() - 2;
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(dataPrevista);
            calendar.add(Calendar.DATE, (tam * 2));
            dataPrevista = calendar.getTime();
            dataMaisRecente = dataPrevista;
        }
        
        // Removido: não definir dataDevolucao aqui, deve ser null para empréstimos ativos

        this.dataPrevista = dataMaisRecente;
        return dataPrevista;
    }
    
    // Métodos auxiliares para JPA
    public void adicionarItem(Item item) {
        if (itens == null) {
            itens = new ArrayList<>();
        }
        item.setEmprestimo(this);
        itens.add(item);
    }
    
    public boolean estaAtrasado() {
        if (dataDevolucao != null) {
            return false; // Já devolvido
        }
        return new Date().after(dataPrevista);
    }
    
    public void calcularMulta() {
        if (estaAtrasado()) {
            long diff = new Date().getTime() - dataPrevista.getTime();
            long diasAtraso = diff / (1000 * 60 * 60 * 24);
            this.multa = diasAtraso * 2.0f; // R$ 2,00 por dia de atraso
            this.atraso = true;
        }
    }
}