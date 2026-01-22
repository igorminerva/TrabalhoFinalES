package com.mycompany.trabalhofinales;


import com.mycompany.trabalhofinales.view.MenuPrincipal;
import javax.swing.*;
import java.awt.*;


public class Main {

    public static void main(String[] args) {


        // Inicializa a interface gráfica
        SwingUtilities.invokeLater(() -> {
            try {

                UIManager.put("Panel.background", Color.WHITE);
                UIManager.put("Label.foreground", Color.BLACK);
                UIManager.put("TextField.background", Color.WHITE);
                UIManager.put("TextField.foreground", Color.BLACK);
                UIManager.put("TextField.caretForeground", Color.BLACK);
                UIManager.put("TextArea.background", Color.WHITE);
                UIManager.put("TextArea.foreground", Color.BLACK);
                UIManager.put("TextArea.caretForeground", Color.BLACK);
                UIManager.put("List.background", Color.WHITE);
                UIManager.put("List.foreground", Color.BLACK);

                // Cria e exibe a janela principal
                MenuPrincipal menu = new MenuPrincipal();
                menu.setVisible(true);

            } catch (Exception e) {
                // Fallback em caso de erro
                System.err.println("Erro ao inicializar interface:");
                e.printStackTrace();

                // Tenta criar com look and feel básico
                try {
                    MenuPrincipal menu = new MenuPrincipal();
                    menu.setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Não foi possível iniciar o sistema: " + ex.getMessage(),
                            "Erro Crítico",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }

    
}
