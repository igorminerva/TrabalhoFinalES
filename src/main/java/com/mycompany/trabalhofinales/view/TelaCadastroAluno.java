package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import javax.swing.*;
import java.awt.*;

public class TelaCadastroAluno extends JFrame {
    private Controle controle;
    private JTextField txtRA;
    private JTextField txtNome;
    private JTextArea txtAreaResultado;
    
    public TelaCadastroAluno(Controle controle) {
        this.controle = controle;
        initComponents();
        configurarJanela();
    }
    
    private void initComponents() {
        setTitle("Cadastrar Aluno");
        
        // Configurar fundo branco
        getContentPane().setBackground(Color.WHITE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE); // Fundo branco
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Painel de entrada
        JPanel painelEntrada = new JPanel(new GridLayout(2, 2, 10, 15));
        painelEntrada.setBackground(Color.WHITE); // Fundo branco
        painelEntrada.setBorder(BorderFactory.createTitledBorder("Dados do Aluno"));
        
        JLabel lblRA = new JLabel("RA:");
        lblRA.setForeground(Color.BLACK); // Texto preto
        txtRA = new JTextField();
        txtRA.setBackground(Color.WHITE); // Fundo branco
        txtRA.setForeground(Color.BLACK); // Texto preto
        txtRA.setCaretColor(Color.BLACK); // Cursor preto
        
        JLabel lblNome = new JLabel("Nome:");
        lblNome.setForeground(Color.BLACK); // Texto preto
        txtNome = new JTextField();
        txtNome.setBackground(Color.WHITE); // Fundo branco
        txtNome.setForeground(Color.BLACK); // Texto preto
        txtNome.setCaretColor(Color.BLACK); // Cursor preto
        
        painelEntrada.add(lblRA);
        painelEntrada.add(txtRA);
        painelEntrada.add(lblNome);
        painelEntrada.add(txtNome);
        
        // Painel de resultado
        JPanel painelResultado = new JPanel(new BorderLayout(10, 10));
        painelResultado.setBackground(Color.WHITE); // Fundo branco
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        
        txtAreaResultado = new JTextArea(8, 40);
        txtAreaResultado.setEditable(false);
        txtAreaResultado.setLineWrap(true);
        txtAreaResultado.setWrapStyleWord(true);
        txtAreaResultado.setBackground(Color.WHITE); // Fundo branco
        txtAreaResultado.setForeground(Color.BLACK); // Texto preto
        JScrollPane scrollResultado = new JScrollPane(txtAreaResultado);
        scrollResultado.getViewport().setBackground(Color.WHITE); // Fundo branco
        
        painelResultado.add(scrollResultado, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        painelBotoes.setBackground(Color.WHITE); // Fundo branco
        JButton btnCadastrar = new JButton("Cadastrar Aluno");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnFechar = new JButton("Fechar");
        
        btnCadastrar.setBackground(new Color(153, 0, 153));
        btnCadastrar.setForeground(Color.WHITE);
        btnLimpar.setBackground(new Color(102, 102, 102));
        btnLimpar.setForeground(Color.WHITE);
        btnFechar.setBackground(new Color(204, 0, 0));
        btnFechar.setForeground(Color.WHITE);
        
        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);
        
        // Adicionar ações
        btnCadastrar.addActionListener(e -> cadastrarAluno());
        btnLimpar.addActionListener(e -> limparCampos());
        btnFechar.addActionListener(e -> dispose());
        
        // Adicionar todos os painéis
        mainPanel.add(painelEntrada, BorderLayout.NORTH);
        mainPanel.add(painelResultado, BorderLayout.CENTER);
        
        add(mainPanel);
        add(painelBotoes, BorderLayout.SOUTH);
    }
    
    private void cadastrarAluno() {
        String ra = txtRA.getText().trim();
        String nome = txtNome.getText().trim();
        
        if (ra.isEmpty() || nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        var resultado = controle.cadastrarAluno(ra, nome);
        
        // Exibir resultado
        StringBuilder sb = new StringBuilder();
        sb.append(resultado.isSucesso() ? "✅ " : "❌ ");
        sb.append(resultado.getMensagem()).append("\n\n");
        
        if (resultado.isSucesso()) {
            sb.append("Aluno cadastrado com sucesso:\n");
            sb.append("RA: ").append(ra).append("\n");
            sb.append("Nome: ").append(nome);
            
            // Limpar campos após cadastro bem-sucedido
            limparCampos();
        }
        
        txtAreaResultado.setText(sb.toString());
    }
    
    private void limparCampos() {
        txtRA.setText("");
        txtNome.setText("");
        txtAreaResultado.setText("");
        txtRA.requestFocus();
    }
    
    private void configurarJanela() {
        pack();
        setSize(500, 400);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}