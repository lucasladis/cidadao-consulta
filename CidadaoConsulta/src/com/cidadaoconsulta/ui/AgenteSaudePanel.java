package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.ExcecaoBancoDados;
import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.Movimentacao;
import com.cidadaoconsulta.model.Notificacao;
import com.cidadaoconsulta.model.StatusConsulta;
import com.cidadaoconsulta.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tela 3.7 — Visão simplificada do Agente de Saúde.
 * Interface reduzida a três ações (avisos, confirmar entrega, histórico),
 * com navegação enxuta e cartões grandes e diretos, priorizando o essencial
 * para o acompanhamento domiciliar.
 */
public class AgenteSaudePanel extends JPanel {

    private static final String CARTOES = "cartoes";
    private static final String AVISOS = "avisos";
    private static final String CONFIRMAR = "confirmar";
    private static final String HISTORICO = "historico";

    private final Usuario usuarioLogado;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel conteudo = new JPanel();

    public AgenteSaudePanel(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        conteudo.setLayout(cardLayout);
        conteudo.setOpaque(false);
        conteudo.add(criarTelaCartoes(), CARTOES);
        conteudo.add(criarTelaAvisos(), AVISOS);
        conteudo.add(criarTelaConfirmarEntrega(), CONFIRMAR);
        conteudo.add(criarTelaHistorico(), HISTORICO);

        add(conteudo, BorderLayout.CENTER);
    }

    private JPanel criarTelaCartoes() {
        JPanel painel = new JPanel(new GridLayout(1, 3, 20, 0));
        painel.setOpaque(false);

        painel.add(criarCartaoAcao("📋 Avisos", "Veja as notificações mais recentes", () -> mostrar(AVISOS)));
        painel.add(criarCartaoAcao("✅ Confirmar entrega", "Registre a entrega de uma guia ao paciente", () -> mostrar(CONFIRMAR)));
        painel.add(criarCartaoAcao("🕘 Histórico", "Consulte as guias já acompanhadas", () -> mostrar(HISTORICO)));

        return painel;
    }

    private JPanel criarCartaoAcao(String titulo, String descricao, Runnable acao) {
        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(28, 22, 28, 22)));
        cartao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTitulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        labelTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelDescricao = new JLabel("<html><body style='width:180px'>" + descricao + "</body></html>");
        labelDescricao.setFont(Cores.FONTE_BASE);
        labelDescricao.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        labelDescricao.setBorder(new EmptyBorder(10, 0, 0, 0));
        labelDescricao.setAlignmentX(Component.LEFT_ALIGNMENT);

        cartao.add(labelTitulo);
        cartao.add(labelDescricao);
        cartao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                acao.run();
            }
        });
        return cartao;
    }

    private JPanel criarTelaComVoltar(String titulo, JComponent conteudoTela) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);

        JButton voltar = new JButton("← Voltar");
        voltar.setFocusPainted(false);
        voltar.addActionListener(e -> mostrar(CARTOES));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(Cores.FONTE_TITULO);
        labelTitulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        labelTitulo.setBorder(new EmptyBorder(0, 12, 0, 0));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topo.setOpaque(false);
        topo.add(voltar);
        topo.add(labelTitulo);
        topo.setBorder(new EmptyBorder(0, 0, 16, 0));

        painel.add(topo, BorderLayout.NORTH);
        painel.add(conteudoTela, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarTelaAvisos() {
        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);

        List<Notificacao> notificacoes = Repositorio.getInstancia().getNotificacoes();
        for (Notificacao n : notificacoes) {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(Cores.BRANCO);
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                    new EmptyBorder(12, 14, 12, 14)));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            JLabel mensagem = new JLabel(n.getMensagem());
            mensagem.setFont(n.isLida() ? Cores.FONTE_BASE : Cores.FONTE_BASE_NEGRITO);

            JLabel data = new JLabel(n.getDataFormatada());
            data.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            data.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);

            item.add(mensagem, BorderLayout.WEST);
            item.add(data, BorderLayout.EAST);
            lista.add(item);
            lista.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(null);
        return criarTelaComVoltar("Avisos", scroll);
    }

    private JPanel criarTelaConfirmarEntrega() {
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);

        JComboBox<Consulta> comboGuias = new JComboBox<>();
        for (Consulta c : Repositorio.getInstancia().getConsultas()) {
            if (c.getStatus() == StatusConsulta.EM_TRANSPORTE) {
                comboGuias.addItem(c);
            }
        }
        comboGuias.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboGuias.setMaximumSize(new Dimension(420, 34));

        JLabel rotulo = new JLabel("Selecione a guia em transporte para confirmar a entrega:");
        rotulo.setFont(Cores.FONTE_BASE_NEGRITO);
        rotulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton confirmar = new JButton("Confirmar entrega");
        confirmar.setFont(Cores.FONTE_BASE_NEGRITO);
        confirmar.setForeground(Cores.BRANCO);
        confirmar.setBackground(Cores.VERDE_STATUS);
        confirmar.setFocusPainted(false);
        confirmar.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmar.setBorder(new EmptyBorder(10, 18, 10, 18));
        confirmar.addActionListener(e -> {
            Consulta selecionada = (Consulta) comboGuias.getSelectedItem();
            if (selecionada == null) {
                JOptionPane.showMessageDialog(this, "Não há guias em transporte no momento.",
                        "Nenhuma guia disponível", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Movimentacao movimentacao = new Movimentacao(LocalDateTime.now(), StatusConsulta.ENTREGUE,
                    "Entrega confirmada pelo agente de saúde em campo.", usuarioLogado.getNome());
            try {
                Repositorio.getInstancia().adicionarMovimentacao(selecionada, movimentacao);
                Repositorio.getInstancia().registrarNotificacao(
                        "Guia " + selecionada.getCodigoGuia() + " marcada como \"Entregue\" pelo agente.",
                        "Recepção");
            } catch (ExcecaoBancoDados ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Erro ao salvar no banco de dados", JOptionPane.ERROR_MESSAGE);
                return;
            }
            comboGuias.removeItem(selecionada);
            JOptionPane.showMessageDialog(this, "Entrega da guia " + selecionada.getCodigoGuia() + " confirmada!",
                    "Entrega confirmada", JOptionPane.INFORMATION_MESSAGE);
        });

        formulario.add(rotulo);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(comboGuias);
        formulario.add(Box.createVerticalStrut(16));
        formulario.add(confirmar);

        return criarTelaComVoltar("Confirmar entrega", formulario);
    }

    private JPanel criarTelaHistorico() {
        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);

        for (Consulta c : Repositorio.getInstancia().getConsultas()) {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(Cores.BRANCO);
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                    new EmptyBorder(12, 14, 12, 14)));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            JLabel texto = new JLabel(c.getCodigoGuia() + " — " + c.getPaciente() + " (" + c.getUnidade() + ")");
            texto.setFont(Cores.FONTE_BASE);

            JLabel status = new JLabel(c.getStatus().getRotulo());
            status.setFont(Cores.FONTE_BASE_NEGRITO);
            status.setForeground(c.getStatus().getCor());

            item.add(texto, BorderLayout.WEST);
            item.add(status, BorderLayout.EAST);
            lista.add(item);
            lista.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(null);
        return criarTelaComVoltar("Histórico de guias", scroll);
    }

    private void mostrar(String tela) {
        cardLayout.show(conteudo, tela);
    }
}
