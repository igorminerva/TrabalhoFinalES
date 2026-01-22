package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import javax.swing.*;
import java.awt.*;

public class TelaCadastroLivro extends JFrame {
    private Controle controle;
    private JTextField txtCodigo;
    private JTextField txtISBN;
    private JTextField txtTitulo;
    private JTextField txtAutor;
    private JTextField txtPrazo;
    private JTextArea txtAreaResultado;
    
    public TelaCadastroLivro(Controle controle) {
        this.controle = controle;
        initComponents();
        configurarJanela();
    }
    
    private void initComponents() {
        setTitle("Cadastrar Livro");
        
        // Configurar fundo branco
        getContentPane().setBackground(Color.WHITE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE); // Fundo branco
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Painel de entrada
        JPanel painelEntrada = new JPanel(new GridLayout(5, 2, 10, 15));
        painelEntrada.setBackground(Color.WHITE); // Fundo branco
        painelEntrada.setBorder(BorderFactory.createTitledBorder("Dados do Livro"));
        
        // Configurar todos os campos com cores claras
        JLabel lblCodigo = new JLabel("Código:");
        lblCodigo.setForeground(Color.BLACK);
        txtCodigo = criarCampoTexto();
        
        JLabel lblISBN = new JLabel("ISBN:");
        lblISBN.setForeground(Color.BLACK);
        txtISBN = criarCampoTexto();
        
        JLabel lblTitulo = new JLabel("Título:");
        lblTitulo.setForeground(Color.BLACK);
        txtTitulo = criarCampoTexto();
        
        JLabel lblAutor = new JLabel("Autor:");
        lblAutor.setForeground(Color.BLACK);
        txtAutor = criarCampoTexto();
        
        JLabel lblPrazo = new JLabel("Prazo (dias):");
        lblPrazo.setForeground(Color.BLACK);
        txtPrazo = criarCampoTexto();
        
        painelEntrada.add(lblCodigo);
        painelEntrada.add(txtCodigo);
        painelEntrada.add(lblISBN);
        painelEntrada.add(txtISBN);
        painelEntrada.add(lblTitulo);
        painelEntrada.add(txtTitulo);
        painelEntrada.add(lblAutor);
        painelEntrada.add(txtAutor);
        painelEntrada.add(lblPrazo);
        painelEntrada.add(txtPrazo);
        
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
        JButton btnCadastrar = new JButton("Cadastrar Livro");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnFechar = new JButton("Fechar");
        
        btnCadastrar.setBackground(new Color(255, 102, 0));
        btnCadastrar.setForeground(Color.WHITE);
        btnLimpar.setBackground(new Color(102, 102, 102));
        btnLimpar.setForeground(Color.WHITE);
        btnFechar.setBackground(new Color(204, 0, 0));
        btnFechar.setForeground(Color.WHITE);
        
        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);
        
        // Adicionar ações
        btnCadastrar.addActionListener(e -> cadastrarLivro());
        btnLimpar.addActionListener(e -> limparCampos());
        btnFechar.addActionListener(e -> dispose());
        
        // Adicionar todos os painéis
        mainPanel.add(painelEntrada, BorderLayout.NORTH);
        mainPanel.add(painelResultado, BorderLayout.CENTER);
        
        add(mainPanel);
        add(painelBotoes, BorderLayout.SOUTH);
    }
    
    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setBackground(Color.WHITE);
        campo.setForeground(Color.BLACK);
        campo.setCaretColor(Color.BLACK);
        return campo;
    }
    
    private void cadastrarLivro() {
        try {
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            String isbn = txtISBN.getText().trim();
            String titulo = txtTitulo.getText().trim();
            String autor = txtAutor.getText().trim();
            int prazo = Integer.parseInt(txtPrazo.getText().trim());
            
            if (isbn.isEmpty() || titulo.isEmpty() || autor.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            var resultado = controle.cadastrarLivro(codigo, isbn, titulo, autor, prazo);
            
            // Exibir resultado
            StringBuilder sb = new StringBuilder();
            sb.append(resultado.isSucesso() ? "✅ " : "❌ ");
            sb.append(resultado.getMensagem()).append("\n\n");
            
            if (resultado.isSucesso()) {
                sb.append("Livro cadastrado com sucesso:\n");
                sb.append("Código: ").append(codigo).append("\n");
                sb.append("ISBN: ").append(isbn).append("\n");
                sb.append("Título: ").append(titulo).append("\n");
                sb.append("Autor: ").append(autor).append("\n");
                sb.append("Prazo: ").append(prazo).append(" dias");
                
                // Limpar campos após cadastro bem-sucedido
                limparCampos();
            }
            
            txtAreaResultado.setText(sb.toString());
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código e Prazo devem ser números inteiros!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limparCampos() {
        txtCodigo.setText("");
        txtISBN.setText("");
        txtTitulo.setText("");
        txtAutor.setText("");
        txtPrazo.setText("");
        txtAreaResultado.setText("");
        txtCodigo.requestFocus();
    }
    
    private void configurarJanela() {
        pack();
        setSize(500, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}