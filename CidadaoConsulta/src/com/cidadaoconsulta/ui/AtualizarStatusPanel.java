package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.ExcecaoBancoDados;
import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.Movimentacao;
import com.cidadaoconsulta.model.StatusConsulta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela 3.4 — Atualização de status da consulta.
 * Tela de detalhe de uma guia, onde o usuário autorizado seleciona o novo
 * status por meio de botões de opção única, pode registrar uma observação
 * e escolhe quais setores devem ser notificados. O histórico permanece visível.
 */
public class AtualizarStatusPanel extends JPanel {

    private final MainFrame mainFrame;
    private Consulta consultaAtual;

    private JLabel labelTituloGuia;
    private JLabel labelInfoPaciente;
    private final List<JRadioButton> radiosStatus = new ArrayList<>();
    private final ButtonGroup grupoStatus = new ButtonGroup();
    private JTextArea campoObservacao;
    private JCheckBox checkEnfermagem, checkTransporte, checkAgenteSaude;
    private JPanel painelHistorico;

    public AtualizarStatusPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                criarPainelFormulario(), criarPainelHistorico());
        divisor.setResizeWeight(0.55);
        divisor.setDividerLocation(500);
        divisor.setBorder(null);
        add(divisor, BorderLayout.CENTER);
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel titulo = new JLabel("Atualização de status");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelTituloGuia = new JLabel("Nenhuma guia selecionada");
        labelTituloGuia.setFont(Cores.FONTE_BASE_NEGRITO);
        labelTituloGuia.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        labelTituloGuia.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelInfoPaciente = new JLabel(" ");
        labelInfoPaciente.setFont(Cores.FONTE_SUBTITULO);
        labelInfoPaciente.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        labelInfoPaciente.setAlignmentX(Component.LEFT_ALIGNMENT);

        painel.add(titulo);
        painel.add(labelTituloGuia);
        painel.add(labelInfoPaciente);
        return painel;
    }

    private JPanel criarPainelFormulario() {
        JPanel externo = new JPanel(new BorderLayout());
        externo.setOpaque(false);
        externo.setBorder(new EmptyBorder(0, 0, 0, 14));

        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(18, 18, 18, 18)));

        JLabel rotuloStatus = new JLabel("Novo status");
        rotuloStatus.setFont(Cores.FONTE_BASE_NEGRITO);
        rotuloStatus.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotuloStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartao.add(rotuloStatus);
        cartao.add(Box.createVerticalStrut(6));

        for (StatusConsulta status : StatusConsulta.values()) {
            JRadioButton radio = new JRadioButton(status.getRotulo());
            radio.setFont(Cores.FONTE_BASE);
            radio.setOpaque(false);
            radio.setAlignmentX(Component.LEFT_ALIGNMENT);
            radio.putClientProperty("status", status);
            grupoStatus.add(radio);
            radiosStatus.add(radio);
            cartao.add(radio);
        }

        cartao.add(Box.createVerticalStrut(14));
        JLabel rotuloObs = new JLabel("Observação");
        rotuloObs.setFont(Cores.FONTE_BASE_NEGRITO);
        rotuloObs.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotuloObs.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartao.add(rotuloObs);

        campoObservacao = new JTextArea(4, 20);
        campoObservacao.setFont(Cores.FONTE_BASE);
        campoObservacao.setLineWrap(true);
        campoObservacao.setWrapStyleWord(true);
        campoObservacao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA), new EmptyBorder(6, 8, 6, 8)));
        JScrollPane scrollObs = new JScrollPane(campoObservacao);
        scrollObs.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollObs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        cartao.add(Box.createVerticalStrut(4));
        cartao.add(scrollObs);

        cartao.add(Box.createVerticalStrut(14));
        JLabel rotuloSetores = new JLabel("Notificar setores");
        rotuloSetores.setFont(Cores.FONTE_BASE_NEGRITO);
        rotuloSetores.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotuloSetores.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartao.add(rotuloSetores);

        checkEnfermagem = criarCheckSetor("Enfermagem");
        checkTransporte = criarCheckSetor("Setor de transporte");
        checkAgenteSaude = criarCheckSetor("Agente de saúde");
        cartao.add(checkEnfermagem);
        cartao.add(checkTransporte);
        cartao.add(checkAgenteSaude);

        cartao.add(Box.createVerticalStrut(18));
        JButton salvar = new JButton("Salvar atualização");
        salvar.setFont(Cores.FONTE_BASE_NEGRITO);
        salvar.setForeground(Cores.BRANCO);
        salvar.setBackground(Cores.AZUL_INSTITUCIONAL);
        salvar.setFocusPainted(false);
        salvar.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvar.setBorder(new EmptyBorder(8, 16, 8, 16));
        salvar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        salvar.addActionListener(e -> salvarAtualizacao());
        cartao.add(salvar);

        externo.add(cartao, BorderLayout.NORTH);
        JScrollPane scrollGeral = new JScrollPane(externo);
        scrollGeral.setBorder(null);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scrollGeral, BorderLayout.CENTER);
        return wrapper;
    }

    private JCheckBox criarCheckSetor(String texto) {
        JCheckBox check = new JCheckBox(texto);
        check.setFont(Cores.FONTE_BASE);
        check.setOpaque(false);
        check.setAlignmentX(Component.LEFT_ALIGNMENT);
        return check;
    }

    private JPanel criarPainelHistorico() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Cores.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel titulo = new JLabel("Histórico de movimentações");
        titulo.setFont(Cores.FONTE_BASE_NEGRITO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);

        painelHistorico = new JPanel();
        painelHistorico.setLayout(new BoxLayout(painelHistorico, BoxLayout.Y_AXIS));
        painelHistorico.setOpaque(false);

        JScrollPane scroll = new JScrollPane(painelHistorico);
        scroll.setBorder(null);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    public void carregarConsulta(Consulta consulta) {
        this.consultaAtual = consulta;
        labelTituloGuia.setText(consulta.getCodigoGuia());
        labelInfoPaciente.setText(consulta.getPaciente() + " — " + consulta.getUnidade()
                + " — Status atual: " + consulta.getStatus().getRotulo());

        grupoStatus.clearSelection();
        campoObservacao.setText("");
        checkEnfermagem.setSelected(false);
        checkTransporte.setSelected(false);
        checkAgenteSaude.setSelected(false);

        atualizarHistoricoVisual();
    }

    private void atualizarHistoricoVisual() {
        painelHistorico.removeAll();
        if (consultaAtual != null) {
            for (Movimentacao m : consultaAtual.getHistorico()) {
                JLabel linha = new JLabel("<html><b>" + m.getStatus().getRotulo() + "</b> — " + m.getDataFormatada()
                        + "<br><span style='color:#5A6673'>" + m.getObservacao() + " (" + m.getResponsavel() + ")</span></html>");
                linha.setFont(Cores.FONTE_BASE);
                linha.setBorder(new EmptyBorder(0, 0, 12, 0));
                linha.setAlignmentX(Component.LEFT_ALIGNMENT);
                painelHistorico.add(linha);
            }
        }
        painelHistorico.add(Box.createVerticalGlue());
        painelHistorico.revalidate();
        painelHistorico.repaint();
    }

    private void salvarAtualizacao() {
        if (consultaAtual == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma guia carregada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StatusConsulta novoStatus = null;
        for (JRadioButton radio : radiosStatus) {
            if (radio.isSelected()) {
                novoStatus = (StatusConsulta) radio.getClientProperty("status");
                break;
            }
        }
        if (novoStatus == null) {
            JOptionPane.showMessageDialog(this, "Selecione o novo status da guia.",
                    "Status obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder setores = new StringBuilder();
        if (checkEnfermagem.isSelected()) setores.append("Enfermagem, ");
        if (checkTransporte.isSelected()) setores.append("Setor de transporte, ");
        if (checkAgenteSaude.isSelected()) setores.append("Agente de saúde, ");
        String setoresTexto = setores.length() > 0 ? setores.substring(0, setores.length() - 2) : "nenhum setor";

        String observacao = campoObservacao.getText().trim();
        if (observacao.isEmpty()) {
            observacao = "Status atualizado sem observações adicionais.";
        }

        Movimentacao movimentacao = new Movimentacao(LocalDateTime.now(), novoStatus, observacao, "Usuário logado");

        try {
            Repositorio.getInstancia().adicionarMovimentacao(consultaAtual, movimentacao);
            Repositorio.getInstancia().registrarNotificacao(
                    "Guia " + consultaAtual.getCodigoGuia() + " atualizada para \"" + novoStatus.getRotulo() + "\".",
                    setoresTexto);
        } catch (ExcecaoBancoDados e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Erro ao salvar no banco de dados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Status atualizado para \"" + novoStatus.getRotulo() + "\".\nSetores notificados: " + setoresTexto,
                "Atualização salva", JOptionPane.INFORMATION_MESSAGE);

        labelInfoPaciente.setText(consultaAtual.getPaciente() + " — " + consultaAtual.getUnidade()
                + " — Status atual: " + consultaAtual.getStatus().getRotulo());
        atualizarHistoricoVisual();
        mainFrame.notificarAtualizacao();
    }
}
