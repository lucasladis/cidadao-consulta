package com.cidadaoconsulta;

import com.cidadaoconsulta.ui.LoginFrame;

import javax.swing.*;

/**
 * Ponto de entrada da aplicação desktop CIDADÃO CONSULTA.
 * Projeto Integrador I — Etapa 3 (programação das telas em Java/Swing,
 * com dados simulados em memória, sem uso de banco de dados).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorado) {
                // Mantém o look and feel padrão caso o do sistema não esteja disponível.
            }
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
