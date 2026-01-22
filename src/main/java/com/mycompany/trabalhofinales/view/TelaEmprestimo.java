package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TelaEmprestimo extends JFrame {
    private Controle controle;
    private JTextField txtRA;
    private JTextField txtCodigoLivro;
    private JTextArea txtAreaResultado;
    private JButton btnAdicionarLivro;
    private JButton btnRealizarEmprestimo;
    private JButton btnLimpar;
    private DefaultListModel<String> listModel;
    private JList<String> listLivros;
    private List<Integer> codigosLivros;
    
    public TelaEmprestimo(Controle controle) {
        this.controle = controle;
        this.codigosLivros = new ArrayList<>(); // Inicializa a lista
        initComponents();
        configurarJanela();
    }
    
    private void initComponents() {
        setTitle("Realizar Empréstimo");
        
        // Configurar fundo branco
        getContentPane().setBackground(Color.WHITE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Painel superior - Dados do aluno
        JPanel painelAluno = new JPanel(new GridLayout(2, 2, 10, 10));
        painelAluno.setBackground(Color.WHITE);
        painelAluno.setBorder(BorderFactory.createTitledBorder("Dados do Aluno"));
        
        // CORRIGIDO: Label com texto PRETO
        JLabel lblRA = new JLabel("RA do Aluno:");
        lblRA.setForeground(Color.BLACK); // TEXTO PRETO - visível!
        
        txtRA = new JTextField();
        txtRA.setBackground(Color.WHITE);
        txtRA.setForeground(Color.BLACK); // Texto preto para digitar
        txtRA.setCaretColor(Color.BLACK); // Cursor preto
        
        JButton btnConsultarAluno = new JButton("Consultar Aluno");
        btnConsultarAluno.setBackground(new Color(0, 102, 204));
        btnConsultarAluno.setForeground(Color.WHITE); // Texto branco OK (botão azul)
        
        btnConsultarAluno.addActionListener(e -> consultarAluno());
        
        painelAluno.add(lblRA);
        painelAluno.add(txtRA);
        painelAluno.add(new JLabel()); // Espaço vazio
        painelAluno.add(btnConsultarAluno);
        
        // Painel central - Livros
        JPanel painelLivros = new JPanel(new BorderLayout(10, 10));
        painelLivros.setBackground(Color.WHITE);
        painelLivros.setBorder(BorderFactory.createTitledBorder("Livros para Empréstimo"));
        
        JPanel painelEntradaLivro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        painelEntradaLivro.setBackground(Color.WHITE);
        
        // CORRIGIDO: Label com texto PRETO
        JLabel lblCodigoLivro = new JLabel("Código do Livro:");
        lblCodigoLivro.setForeground(Color.BLACK); // TEXTO PRETO - visível!
        
        txtCodigoLivro = new JTextField(15);
        txtCodigoLivro.setBackground(Color.WHITE);
        txtCodigoLivro.setForeground(Color.BLACK); // Texto preto para digitar
        txtCodigoLivro.setCaretColor(Color.BLACK); // Cursor preto
        
        btnAdicionarLivro = new JButton("Adicionar Livro");
        btnAdicionarLivro.setBackground(new Color(0, 153, 76));
        btnAdicionarLivro.setForeground(Color.WHITE); // Texto branco OK (botão verde)
        
        painelEntradaLivro.add(lblCodigoLivro);
        painelEntradaLivro.add(txtCodigoLivro);
        painelEntradaLivro.add(btnAdicionarLivro);
        
        listModel = new DefaultListModel<>();
        listLivros = new JList<>(listModel);
        listLivros.setBackground(Color.WHITE);
        listLivros.setForeground(Color.BLACK); // TEXTO PRETO na lista - visível!
        JScrollPane scrollPane = new JScrollPane(listLivros);
        scrollPane.setPreferredSize(new Dimension(300, 150));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        painelLivros.add(painelEntradaLivro, BorderLayout.NORTH);
        painelLivros.add(scrollPane, BorderLayout.CENTER);
        
        // Painel inferior - Resultado
        JPanel painelResultado = new JPanel(new BorderLayout(10, 10));
        painelResultado.setBackground(Color.WHITE);
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        
        txtAreaResultado = new JTextArea(8, 40);
        txtAreaResultado.setEditable(false);
        txtAreaResultado.setLineWrap(true);
        txtAreaResultado.setWrapStyleWord(true);
        txtAreaResultado.setBackground(Color.WHITE);
        txtAreaResultado.setForeground(Color.BLACK); // TEXTO PRETO - visível!
        txtAreaResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultado = new JScrollPane(txtAreaResultado);
        scrollResultado.getViewport().setBackground(Color.WHITE);
        
        painelResultado.add(scrollResultado, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        painelBotoes.setBackground(Color.WHITE);
        btnRealizarEmprestimo = new JButton("Realizar Empréstimo");
        btnLimpar = new JButton("Limpar");
        JButton btnFechar = new JButton("Fechar");
        
        btnRealizarEmprestimo.setBackground(new Color(0, 102, 204));
        btnRealizarEmprestimo.setForeground(Color.WHITE); // Texto branco OK
        btnLimpar.setBackground(new Color(102, 102, 102));
        btnLimpar.setForeground(Color.WHITE); // Texto branco OK
        btnFechar.setBackground(new Color(204, 0, 0));
        btnFechar.setForeground(Color.WHITE); // Texto branco OK
        
        painelBotoes.add(btnRealizarEmprestimo);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);
        
        // Adicionar ações
        btnAdicionarLivro.addActionListener(e -> adicionarLivro());
        btnRealizarEmprestimo.addActionListener(e -> realizarEmprestimo());
        btnLimpar.addActionListener(e -> limparCampos());
        btnFechar.addActionListener(e -> dispose());
        
        // Adicionar todos os painéis
        mainPanel.add(painelAluno, BorderLayout.NORTH);
        mainPanel.add(painelLivros, BorderLayout.CENTER);
        mainPanel.add(painelResultado, BorderLayout.SOUTH);
        
        add(mainPanel);
        add(painelBotoes, BorderLayout.SOUTH);
    }
    
    private void consultarAluno() {
        String ra = txtRA.getText().trim();
        if (ra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o RA do aluno!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        var aluno = controle.consultarAluno(ra);
        if (aluno != null) {
            JOptionPane.showMessageDialog(this, 
                String.format("Aluno encontrado:\n\nRA: %s\nNome: %s", 
                    aluno.getRA(), aluno.getNome()), 
                "Consulta de Aluno", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Aluno não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void adicionarLivro() {
        String codigoStr = txtCodigoLivro.getText().trim();
        if (codigoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o código do livro!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int codigo = Integer.parseInt(codigoStr);
            
            // Verificar se livro existe
            var livro = controle.consultarLivro(codigo);
            if (livro == null) {
                JOptionPane.showMessageDialog(this, "Livro não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!livro.isDisponivel()) {
                JOptionPane.showMessageDialog(this, "Livro não disponível para empréstimo!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Adiciona na lista de exibição E na lista de códigos
            listModel.addElement("Livro #" + codigo + " - " + livro.getTitulo().getNome());
            codigosLivros.add(codigo); // Armazena o código separadamente
            
            txtCodigoLivro.setText("");
            txtCodigoLivro.requestFocus();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código do livro deve ser numérico!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
     private void realizarEmprestimo() {
        String ra = txtRA.getText().trim();
        if (ra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o RA do aluno!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (codigosLivros.isEmpty()) { // Usa a lista de códigos
            JOptionPane.showMessageDialog(this, "Adicione pelo menos um livro!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Já temos os códigos na lista codigosLivros
        var resultado = controle.emprestar(ra, codigosLivros);
        
        // Exibir resultado
        StringBuilder sb = new StringBuilder();
        sb.append(resultado.isSucesso() ? "✅ " : "❌ ");
        sb.append(resultado.getMensagem()).append("\n\n");
        
        if (resultado.isSucesso()) {
            sb.append("Detalhes do Empréstimo:\n");
            sb.append("Data de Devolução: ").append(resultado.getDataDevolucao()).append("\n");
            sb.append("Livros emprestados: ").append(resultado.getLivrosEmprestados()).append("\n");
        }
        
        if (resultado.getLivrosInvalidos() != null && !resultado.getLivrosInvalidos().isEmpty()) {
            sb.append("\nLivros com problemas:\n");
            for (String problema : resultado.getLivrosInvalidos()) {
                sb.append("• ").append(problema).append("\n");
            }
        }
        
        txtAreaResultado.setText(sb.toString());
        
        if (resultado.isSucesso()) {
            listModel.clear();
            codigosLivros.clear(); // Limpa também a lista de códigos
        }
    }
    
    private void limparCampos() {
        txtRA.setText("");
        txtCodigoLivro.setText("");
        listModel.clear();
        codigosLivros.clear(); // Limpa a lista de códigos
        txtAreaResultado.setText("");
        txtRA.requestFocus();
    }
    
    private void configurarJanela() {
        pack();
        setSize(600, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}