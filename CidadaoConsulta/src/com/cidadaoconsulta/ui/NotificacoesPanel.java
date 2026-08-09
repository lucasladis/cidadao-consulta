package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Notificacao;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Tela 3.8 — Central de notificações internas.
 * Lista cronológica de alertas automáticos gerados a cada mudança de status,
 * com destaque visual para notificações ainda não lidas.
 */
public class NotificacoesPanel extends JPanel {

    private final JPanel listaPanel = new JPanel();

    public NotificacoesPanel() {
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        listaPanel.setLayout(new BoxLayout(listaPanel, BoxLayout.Y_AXIS));
        listaPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listaPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        atualizarDados();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel titulo = new JLabel("Central de notificações internas");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);

        JLabel subtitulo = new JLabel("Alertas automáticos gerados a cada mudança de status");
        subtitulo.setFont(Cores.FONTE_SUBTITULO);
        subtitulo.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(subtitulo);

        JButton marcarTodasLidas = new JButton("Marcar todas como lidas");
        marcarTodasLidas.addActionListener(e -> {
            Repositorio.getInstancia().marcarTodasNotificacoesComoLidas();
            atualizarDados();
        });

        painel.add(textos, BorderLayout.WEST);
        painel.add(marcarTodasLidas, BorderLayout.EAST);
        return painel;
    }

    public void atualizarDados() {
        listaPanel.removeAll();
        for (Notificacao n : Repositorio.getInstancia().getNotificacoes()) {
            listaPanel.add(criarItem(n));
            listaPanel.add(Box.createVerticalStrut(10));
        }
        listaPanel.add(Box.createVerticalGlue());
        listaPanel.revalidate();
        listaPanel.repaint();
    }

    private JPanel criarItem(Notificacao notificacao) {
        JPanel item = new JPanel(new BorderLayout(12, 0));
        item.setBackground(notificacao.isLida() ? Cores.BRANCO : new Color(0xEA, 0xF1, 0xF9));
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(14, 16, 14, 16)));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel mensagem = new JLabel((notificacao.isLida() ? "" : "● ") + notificacao.getMensagem());
        mensagem.setFont(notificacao.isLida() ? Cores.FONTE_BASE : Cores.FONTE_BASE_NEGRITO);
        mensagem.setForeground(notificacao.isLida() ? Cores.CINZA_TEXTO_SECUNDARIO : Cores.AZUL_INSTITUCIONAL);
        mensagem.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel destino = new JLabel("Setor: " + notificacao.getSetorDestino());
        destino.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        destino.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        destino.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(mensagem);
        textos.add(destino);

        JLabel data = new JLabel(notificacao.getDataFormatada());
        data.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        data.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);

        item.add(textos, BorderLayout.CENTER);
        item.add(data, BorderLayout.EAST);
        return item;
    }
}
