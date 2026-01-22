package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import com.mycompany.trabalhofinales.model.Item;
import javax.swing.*;
import java.awt.*;

public class TelaConsultas extends JFrame {
    private Controle controle;
    private JTextArea txtAreaResultado;
    
    public TelaConsultas(Controle controle) {
        this.controle = controle;
        getContentPane().setBackground(Color.WHITE);
        initComponents();
        configurarJanela();
    }
    
    private void initComponents() {
        setTitle("Consultas e Relatórios");
        
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Painel de botões de consulta
        JPanel painelConsultas = new JPanel(new GridLayout(6, 1, 10, 10));
        painelConsultas.setBorder(BorderFactory.createTitledBorder("Consultas"));
        
        JButton btnListarAlunos = criarBotaoConsulta("Listar Todos os Alunos");
        JButton btnListarLivrosDisponiveis = criarBotaoConsulta("Listar Livros Disponíveis");
        JButton btnListarEmprestimosAtivos = criarBotaoConsulta("Listar Empréstimos Ativos");
        JButton btnListarEmprestimosAtrasados = criarBotaoConsulta("Listar Empréstimos Atrasados");
        JButton btnGerarRelatorio = criarBotaoConsulta("Gerar Relatório Geral");
        
        // Painel de consulta específica
        JPanel painelConsultaEspecifica = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        painelConsultaEspecifica.setBorder(BorderFactory.createTitledBorder("Consulta Específica"));
        
        JLabel lblRA = new JLabel("RA do Aluno:");
        JTextField txtRA = new JTextField(15);
        JButton btnConsultarDebitos = new JButton("Consultar Débitos");
        
        painelConsultaEspecifica.add(lblRA);
        painelConsultaEspecifica.add(txtRA);
        painelConsultaEspecifica.add(btnConsultarDebitos);
        
        // Painel de resultado
        JPanel painelResultado = new JPanel(new BorderLayout(10, 10));
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        
        txtAreaResultado = new JTextArea(15, 50);
        txtAreaResultado.setEditable(false);
        txtAreaResultado.setLineWrap(true);
        txtAreaResultado.setWrapStyleWord(true);
        JScrollPane scrollResultado = new JScrollPane(txtAreaResultado);
        
        painelResultado.add(scrollResultado, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnLimpar = new JButton("Limpar");
        JButton btnFechar = new JButton("Fechar");
        
        btnLimpar.setBackground(new Color(102, 102, 102));
        btnLimpar.setForeground(Color.WHITE);
        btnFechar.setBackground(new Color(204, 0, 0));
        btnFechar.setForeground(Color.WHITE);
        
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);
        
        // Adicionar ações
        btnListarAlunos.addActionListener(e -> listarAlunos());
        btnListarLivrosDisponiveis.addActionListener(e -> listarLivrosDisponiveis());
        btnListarEmprestimosAtivos.addActionListener(e -> listarEmprestimosAtivos());
        btnListarEmprestimosAtrasados.addActionListener(e -> listarEmprestimosAtrasados());
        btnGerarRelatorio.addActionListener(e -> gerarRelatorio());
        btnConsultarDebitos.addActionListener(e -> consultarDebitos(txtRA.getText().trim()));
        btnLimpar.addActionListener(e -> limparResultado());
        btnFechar.addActionListener(e -> dispose());
        
        // Adicionar botões ao painel de consultas
        painelConsultas.add(btnListarAlunos);
        painelConsultas.add(btnListarLivrosDisponiveis);
        painelConsultas.add(btnListarEmprestimosAtivos);
        painelConsultas.add(btnListarEmprestimosAtrasados);
        painelConsultas.add(btnGerarRelatorio);
        
        // Adicionar todos os painéis
        mainPanel.add(painelConsultas, BorderLayout.NORTH);
        mainPanel.add(painelConsultaEspecifica, BorderLayout.CENTER);
        mainPanel.add(painelResultado, BorderLayout.SOUTH);
        
        add(mainPanel);
        add(painelBotoes, BorderLayout.SOUTH);
    }
    
    private JButton criarBotaoConsulta(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(new Color(102, 102, 102));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        return botao;
    }
    
    private void listarAlunos() {
        var alunos = controle.listarAlunos();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== ALUNOS CADASTRADOS ===\n\n");
        
        if (alunos.isEmpty()) {
            sb.append("Nenhum aluno cadastrado.\n");
        } else {
            for (var aluno : alunos) {
                sb.append(String.format("RA: %s\n", aluno.getRA()));
                sb.append(String.format("Nome: %s\n", aluno.getNome()));
                sb.append("----------------------------\n");
            }
            sb.append(String.format("\nTotal de alunos: %d", alunos.size()));
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void listarLivrosDisponiveis() {
        var livros = controle.listarLivrosDisponiveis();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== LIVROS DISPONÍVEIS ===\n\n");
        
        if (livros.isEmpty()) {
            sb.append("Nenhum livro disponível no momento.\n");
        } else {
            for (var livro : livros) {
                sb.append(String.format("Código: %d\n", livro.getCodigo()));
                sb.append(String.format("ISBN: %s\n", livro.getTitulo().getIsbn()));
                sb.append(String.format("Título: %s\n", livro.getTitulo().getNome()));
                sb.append(String.format("Autor: %s\n", livro.getTitulo().getAutor()));
                sb.append(String.format("Prazo: %d dias\n", livro.getTitulo().getPrazo()));
                sb.append("----------------------------\n");
            }
            sb.append(String.format("\nTotal de livros disponíveis: %d", livros.size()));
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void listarEmprestimosAtivos() {
        var emprestimos = controle.listarEmprestimosAtivos();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== EMPRÉSTIMOS ATIVOS ===\n\n");
        
        if (emprestimos.isEmpty()) {
            sb.append("Nenhum empréstimo ativo no momento.\n");
        } else {
            for (var emp : emprestimos) {
                sb.append(String.format("ID: %d\n", emp.getId()));
                sb.append(String.format("Aluno: %s (RA: %s)\n", 
                    emp.getAluno().getNome(), emp.getAluno().getRA()));
                sb.append(String.format("Data do Empréstimo: %s\n", emp.getDataEmprestimo()));
                sb.append(String.format("Data Prevista: %s\n", emp.getDataPrevista()));
                
                // Adicionar códigos dos livros emprestados
                StringBuilder livrosStr = new StringBuilder("Livros: [");
                for (int i = 0; i < emp.getItens().size(); i++) {
                    Item item = emp.getItens().get(i);
                    livrosStr.append(item.getLivro().getCodigo());
                    if (i < emp.getItens().size() - 1) {
                        livrosStr.append(", ");
                    }
                }
                livrosStr.append("]\n");
                sb.append(livrosStr.toString());
                
                sb.append("Status: ").append(emp.estaAtrasado() ? "ATRASADO ⚠️\n" : "DENTRO DO PRAZO ✅\n");
                sb.append("----------------------------\n");
            }
            sb.append(String.format("\nTotal de empréstimos ativos: %d", emprestimos.size()));
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void listarEmprestimosAtrasados() {
        var emprestimos = controle.listarEmprestimosAtrasados();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== EMPRÉSTIMOS ATRASADOS ===\n\n");
        
        if (emprestimos.isEmpty()) {
            sb.append("Nenhum empréstimo atrasado no momento.\n");
        } else {
            for (var emp : emprestimos) {
                sb.append(String.format("ID: %d\n", emp.getId()));
                sb.append(String.format("Aluno: %s (RA: %s)\n", 
                    emp.getAluno().getNome(), emp.getAluno().getRA()));
                sb.append(String.format("Data do Empréstimo: %s\n", emp.getDataEmprestimo()));
                sb.append(String.format("Data Prevista: %s\n", emp.getDataPrevista()));
                sb.append(String.format("Multa: R$ %.2f\n", emp.getMulta()));
                sb.append("----------------------------\n");
            }
            sb.append(String.format("\nTotal de empréstimos atrasados: %d", emprestimos.size()));
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void consultarDebitos(String ra) {
        if (ra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o RA do aluno!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        var debitos = controle.listarDebitosPendentes(ra);
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== DÉBITOS DO ALUNO ===\n\n");
        sb.append("RA: ").append(ra).append("\n");
        
        var aluno = controle.consultarAluno(ra);
        if (aluno != null) {
            sb.append("Nome: ").append(aluno.getNome()).append("\n");
        }
        
        sb.append("\n");
        
        if (debitos == null || debitos.isEmpty()) {
            sb.append("Nenhum débito pendente.\n");
        } else {
            float total = 0;
            for (var debito : debitos) {
                sb.append(String.format("ID: %d\n", debito.getId()));
                sb.append(String.format("Motivo: %s\n", debito.getMotivo()));
                sb.append(String.format("Valor: R$ %.2f\n", debito.getValor()));
                sb.append(String.format("Data: %s\n", debito.getDataCriacao()));
                sb.append("Status: ").append(debito.isPago() ? "PAGO ✅\n" : "PENDENTE ⚠️\n");
                sb.append("----------------------------\n");
                total += debito.getValor();
            }
            sb.append(String.format("\nTotal devido: R$ %.2f", total));
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void gerarRelatorio() {
        String relatorio = controle.gerarRelatorioEmprestimos();
        txtAreaResultado.setText(relatorio);
    }
    
    private void limparResultado() {
        txtAreaResultado.setText("");
    }
    
    private void configurarJanela() {
        pack();
        setSize(700, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}