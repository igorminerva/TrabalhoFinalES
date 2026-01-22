package com.mycompany.trabalhofinales.view;

import com.mycompany.trabalhofinales.controller.Controle;
import javax.swing.*;
import java.awt.*;

public class MenuPrincipal extends JFrame {
    private Controle controle;
    
    public MenuPrincipal() {
        this.controle = new Controle();
        initComponents();
        configurarJanela();
    }
    
    private void initComponents() {
        setTitle("Sistema de Biblioteca - Menu Principal");
        
        // Configurar fundo branco
        getContentPane().setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Título - AGORA COM TEXTO AZUL (visível no fundo branco)
        JLabel titulo = new JLabel("SISTEMA DE BIBLIOTECA", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(new Color(0, 102, 204)); // AZUL - visível
        
        // Painel de botões
        JPanel botoesPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        botoesPanel.setBackground(Color.WHITE);
        
        // Botões com texto branco (OK, pois fundo dos botões é colorido)
        JButton btnEmprestimo = criarBotaoMenu("Realizar Empréstimo", new Color(0, 102, 204));
        JButton btnDevolucao = criarBotaoMenu("Realizar Devolução", new Color(0, 153, 76));
        JButton btnCadastrarAluno = criarBotaoMenu("Cadastrar Aluno", new Color(153, 0, 153));
        JButton btnCadastrarLivro = criarBotaoMenu("Cadastrar Livro", new Color(255, 102, 0));
        JButton btnConsultas = criarBotaoMenu("Consultas e Relatórios", new Color(102, 102, 102));
        JButton btnSair = criarBotaoMenu("Sair", new Color(204, 0, 0));
        
        // Adicionar ações aos botões
        btnEmprestimo.addActionListener(e -> abrirTelaEmprestimo());
        btnDevolucao.addActionListener(e -> abrirTelaDevolucao());
        btnCadastrarAluno.addActionListener(e -> abrirTelaCadastroAluno());
        btnCadastrarLivro.addActionListener(e -> abrirTelaCadastroLivro());
        btnConsultas.addActionListener(e -> abrirTelaConsultas());
        btnSair.addActionListener(e -> System.exit(0));
        
        botoesPanel.add(btnEmprestimo);
        botoesPanel.add(btnDevolucao);
        botoesPanel.add(btnCadastrarAluno);
        botoesPanel.add(btnCadastrarLivro);
        botoesPanel.add(btnConsultas);
        botoesPanel.add(btnSair);
        
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(botoesPanel, BorderLayout.CENTER);
        
        add(panel);
    }
    
    private JButton criarBotaoMenu(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Arial", Font.BOLD, 14));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE); // Texto branco (OK em botão colorido)
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return botao;
    }
    
    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void abrirTelaEmprestimo() {
        SwingUtilities.invokeLater(() -> new TelaEmprestimo(controle));
    }
    
    private void abrirTelaDevolucao() {
        SwingUtilities.invokeLater(() -> new TelaDevolucao(controle));
    }
    
    private void abrirTelaCadastroAluno() {
        SwingUtilities.invokeLater(() -> new TelaCadastroAluno(controle));
    }
    
    private void abrirTelaCadastroLivro() {
        SwingUtilities.invokeLater(() -> new TelaCadastroLivro(controle));
    }
    
    private void abrirTelaConsultas() {
        SwingUtilities.invokeLater(() -> new TelaConsultas(controle));
    }
}