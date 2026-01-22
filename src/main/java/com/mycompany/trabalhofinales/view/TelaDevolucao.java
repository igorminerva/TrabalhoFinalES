package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import javax.swing.*;
import java.awt.*;

public class TelaDevolucao extends JFrame {
    private Controle controle;
    private JTextField txtCodigoLivro;
    private JTextArea txtAreaResultado;
    
    public TelaDevolucao(Controle controle) {
        this.controle = controle;
        initComponents();
        configurarJanela();
    }
    
    
    private void initComponents() {
        setTitle("Realizar Devolução");
        
        // Configurar fundo branco
        getContentPane().setBackground(Color.WHITE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE); // Fundo branco
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Painel de entrada
        JPanel painelEntrada = new JPanel(new GridLayout(2, 2, 10, 10));
        painelEntrada.setBackground(Color.WHITE); // Fundo branco
        painelEntrada.setBorder(BorderFactory.createTitledBorder("Dados da Devolução"));
        
        JLabel lblCodigoLivro = new JLabel("Código do Livro:");
        lblCodigoLivro.setForeground(Color.BLACK); // Texto preto
        txtCodigoLivro = new JTextField();
        txtCodigoLivro.setBackground(Color.WHITE); // Fundo branco
        txtCodigoLivro.setForeground(Color.BLACK); // Texto preto
        txtCodigoLivro.setCaretColor(Color.BLACK); // Cursor preto
        
        JButton btnConsultarLivro = new JButton("Consultar Livro");
        btnConsultarLivro.setBackground(new Color(0, 153, 76));
        btnConsultarLivro.setForeground(Color.WHITE);
        btnConsultarLivro.addActionListener(e -> consultarLivro());
        
        painelEntrada.add(lblCodigoLivro);
        painelEntrada.add(txtCodigoLivro);
        painelEntrada.add(new JLabel()); // Espaço vazio
        painelEntrada.add(btnConsultarLivro);
        
        // Painel de resultado
        JPanel painelResultado = new JPanel(new BorderLayout(10, 10));
        painelResultado.setBackground(Color.WHITE); // Fundo branco
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        
        txtAreaResultado = new JTextArea(10, 40);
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
        JButton btnRealizarDevolucao = new JButton("Realizar Devolução");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnFechar = new JButton("Fechar");
        
        btnRealizarDevolucao.setBackground(new Color(0, 153, 76));
        btnRealizarDevolucao.setForeground(Color.WHITE);
        btnLimpar.setBackground(new Color(102, 102, 102));
        btnLimpar.setForeground(Color.WHITE);
        btnFechar.setBackground(new Color(204, 0, 0));
        btnFechar.setForeground(Color.WHITE);
        
        painelBotoes.add(btnRealizarDevolucao);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);
        
        // Adicionar ações
        btnRealizarDevolucao.addActionListener(e -> realizarDevolucao());
        btnLimpar.addActionListener(e -> limparCampos());
        btnFechar.addActionListener(e -> dispose());
        
        // Adicionar todos os painéis
        mainPanel.add(painelEntrada, BorderLayout.NORTH);
        mainPanel.add(painelResultado, BorderLayout.CENTER);
        
        add(mainPanel);
        add(painelBotoes, BorderLayout.SOUTH);
    }
    
    private void consultarLivro() {
        String codigoStr = txtCodigoLivro.getText().trim();
        if (codigoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o código do livro!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int codigo = Integer.parseInt(codigoStr);
            var livro = controle.consultarLivro(codigo);
            
            if (livro != null) {
                JOptionPane.showMessageDialog(this, 
                    String.format("Livro encontrado:\n\nCódigo: %d\nTítulo: %s\nAutor: %s\nDisponível: %s",
                        livro.getCodigo(), 
                        livro.getTitulo().getNome(),
                        livro.getTitulo().getAutor(),
                        livro.isDisponivel() ? "Sim" : "Não"),
                    "Consulta de Livro",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Livro não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código do livro deve ser numérico!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void realizarDevolucao() {
        String codigoStr = txtCodigoLivro.getText().trim();
        if (codigoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o código do livro!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int codigo = Integer.parseInt(codigoStr);
            var resultado = controle.devolver(codigo);
            
            // Exibir resultado
            StringBuilder sb = new StringBuilder();
            sb.append(resultado.isSucesso() ? "✅ " : "❌ ");
            sb.append(resultado.getMensagem()).append("\n\n");
            
            if (resultado.isSucesso()) {
                sb.append("Detalhes da Devolução:\n");
                sb.append("Livro: ").append(resultado.getLivro().getTitulo().getNome()).append("\n");
                sb.append("Aluno: ").append(resultado.getAluno().getNome()).append("\n");
                sb.append("RA: ").append(resultado.getAluno().getRA()).append("\n");
                
                if (resultado.isMultaAplicada()) {
                    sb.append(String.format("Multa aplicada: R$ %.2f", resultado.getValorMulta()));
                }
            }
            
            txtAreaResultado.setText(sb.toString());
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código do livro deve ser numérico!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limparCampos() {
        txtCodigoLivro.setText("");
        txtAreaResultado.setText("");
        txtCodigoLivro.requestFocus();
    }
    
    private void configurarJanela() {
        pack();
        setSize(500, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}