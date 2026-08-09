package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.Movimentacao;
import com.cidadaoconsulta.model.StatusConsulta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tela 3.3 — Consulta de status.
 * Tela dedicada à busca de uma consulta específica, com filtros combináveis
 * e uma linha do tempo que exibe o histórico de movimentação da guia.
 */
public class ConsultaStatusPanel extends JPanel {

    private final MainFrame mainFrame;

    private JTextField campoBusca;
    private JComboBox<String> filtroUnidade;
    private JComboBox<Object> filtroStatus;
    private DefaultTableModel modeloResultados;
    private JTable tabelaResultados;
    private JPanel painelLinhaDoTempo;
    private JLabel labelGuiaSelecionada;

    public ConsultaStatusPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                criarPainelBuscaEResultados(), criarPainelLinhaDoTempo());
        divisor.setResizeWeight(0.55);
        divisor.setBorder(null);
        divisor.setDividerLocation(480);
        add(divisor, BorderLayout.CENTER);

        pesquisar();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        JLabel titulo = new JLabel("Consulta de status");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        JLabel subtitulo = new JLabel("Busque uma guia e acompanhe sua linha do tempo de movimentações");
        subtitulo.setFont(Cores.FONTE_SUBTITULO);
        subtitulo.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(subtitulo);
        painel.add(textos, BorderLayout.WEST);
        painel.setBorder(new EmptyBorder(0, 0, 16, 0));
        return painel;
    }

    private JPanel criarPainelBuscaEResultados() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(0, 0, 0, 14));

        JPanel filtros = new JPanel();
        filtros.setLayout(new BoxLayout(filtros, BoxLayout.Y_AXIS));
        filtros.setOpaque(false);

        campoBusca = new JTextField();
        campoBusca.setFont(Cores.FONTE_BASE);
        campoBusca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        campoBusca.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoBusca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA), new EmptyBorder(4, 8, 4, 8)));

        filtroUnidade = new JComboBox<>(new String[]{"Todas as unidades", "UBS Central", "UBS Vila Nova", "UBS Jardim das Flores"});
        filtroUnidade.setAlignmentX(Component.LEFT_ALIGNMENT);
        filtroStatus = new JComboBox<>();
        filtroStatus.addItem("Todos os status");
        for (StatusConsulta s : StatusConsulta.values()) {
            filtroStatus.addItem(s);
        }
        filtroStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton buscar = new JButton("Buscar");
        buscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        buscar.addActionListener(e -> pesquisar());

        filtros.add(rotulado("Paciente ou código da guia", campoBusca));
        filtros.add(Box.createVerticalStrut(10));
        filtros.add(rotulado("Unidade", filtroUnidade));
        filtros.add(Box.createVerticalStrut(10));
        filtros.add(rotulado("Status", filtroStatus));
        filtros.add(Box.createVerticalStrut(12));
        filtros.add(buscar);

        String[] colunas = {"Guia", "Paciente", "Unidade", "Status"};
        modeloResultados = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaResultados = new JTable(modeloResultados);
        tabelaResultados.setRowHeight(26);
        tabelaResultados.setFont(Cores.FONTE_BASE);
        tabelaResultados.getTableHeader().setFont(Cores.FONTE_BASE_NEGRITO);
        tabelaResultados.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                exibirTimelineDaSelecao();
            }
        });

        JScrollPane scroll = new JScrollPane(tabelaResultados);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.CINZA_BORDA));

        painel.add(filtros, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    private JPanel rotulado(String texto, JComponent campo) {
        JPanel painel = new JPanel();
        painel.setOpaque(false);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Cores.FONTE_BASE_NEGRITO);
        rotulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(rotulo);
        painel.add(campo);
        return painel;
    }

    private JPanel criarPainelLinhaDoTempo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Cores.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(16, 18, 16, 18)));

        labelGuiaSelecionada = new JLabel("Selecione uma guia na lista para ver a linha do tempo");
        labelGuiaSelecionada.setFont(Cores.FONTE_BASE_NEGRITO);
        labelGuiaSelecionada.setForeground(Cores.AZUL_INSTITUCIONAL);

        painelLinhaDoTempo = new JPanel();
        painelLinhaDoTempo.setLayout(new BoxLayout(painelLinhaDoTempo, BoxLayout.Y_AXIS));
        painelLinhaDoTempo.setOpaque(false);

        JScrollPane scroll = new JScrollPane(painelLinhaDoTempo);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        painel.add(labelGuiaSelecionada, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    private void pesquisar() {
        String termo = campoBusca.getText().trim().toLowerCase();
        String unidadeSelecionada = (String) filtroUnidade.getSelectedItem();
        Object statusSelecionado = filtroStatus.getSelectedItem();

        List<Consulta> resultado = Repositorio.getInstancia().getConsultas().stream()
                .filter(c -> termo.isEmpty() || c.getPaciente().toLowerCase().contains(termo)
                        || c.getCodigoGuia().toLowerCase().contains(termo))
                .filter(c -> unidadeSelecionada == null || "Todas as unidades".equals(unidadeSelecionada)
                        || c.getUnidade().equals(unidadeSelecionada))
                .filter(c -> !(statusSelecionado instanceof StatusConsulta) || c.getStatus() == statusSelecionado)
                .collect(Collectors.toList());

        modeloResultados.setRowCount(0);
        for (Consulta c : resultado) {
            modeloResultados.addRow(new Object[]{c.getCodigoGuia(), c.getPaciente(), c.getUnidade(), c.getStatus().getRotulo()});
        }
        limparLinhaDoTempo();
    }

    private void exibirTimelineDaSelecao() {
        int linha = tabelaResultados.getSelectedRow();
        if (linha < 0) {
            limparLinhaDoTempo();
            return;
        }
        String codigoGuia = (String) modeloResultados.getValueAt(linha, 0);
        int id = Integer.parseInt(codigoGuia.replace("GUIA-", ""));
        Consulta consulta = Repositorio.getInstancia().buscarConsultaPorId(id);
        if (consulta == null) {
            limparLinhaDoTempo();
            return;
        }

        labelGuiaSelecionada.setText(consulta.getCodigoGuia() + " — " + consulta.getPaciente()
                + " (" + consulta.getUnidade() + ")");

        painelLinhaDoTempo.removeAll();
        List<Movimentacao> historico = consulta.getHistorico();
        for (int i = 0; i < historico.size(); i++) {
            painelLinhaDoTempo.add(criarItemTimeline(historico.get(i), i == historico.size() - 1));
        }
        painelLinhaDoTempo.add(Box.createVerticalGlue());
        painelLinhaDoTempo.revalidate();
        painelLinhaDoTempo.repaint();
    }

    private JPanel criarItemTimeline(Movimentacao movimentacao, boolean ultimo) {
        JPanel item = new JPanel(new BorderLayout(12, 0));
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(0, 0, ultimo ? 0 : 18, 0));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JPanel bolinha = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(movimentacao.getStatus().getCor());
                g2.fillOval(2, 2, 14, 14);
            }
        };
        bolinha.setOpaque(false);
        bolinha.setPreferredSize(new Dimension(18, 18));

        JPanel textoPanel = new JPanel();
        textoPanel.setOpaque(false);
        textoPanel.setLayout(new BoxLayout(textoPanel, BoxLayout.Y_AXIS));

        JLabel statusLabel = new JLabel(movimentacao.getStatus().getRotulo() + " — " + movimentacao.getDataFormatada());
        statusLabel.setFont(Cores.FONTE_BASE_NEGRITO);
        statusLabel.setForeground(Cores.AZUL_INSTITUCIONAL);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel obsLabel = new JLabel("<html><body style='width:280px'>" + movimentacao.getObservacao()
                + " (" + movimentacao.getResponsavel() + ")</body></html>");
        obsLabel.setFont(Cores.FONTE_BASE);
        obsLabel.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        obsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textoPanel.add(statusLabel);
        textoPanel.add(obsLabel);

        item.add(bolinha, BorderLayout.WEST);
        item.add(textoPanel, BorderLayout.CENTER);
        return item;
    }

    private void limparLinhaDoTempo() {
        labelGuiaSelecionada.setText("Selecione uma guia na lista para ver a linha do tempo");
        painelLinhaDoTempo.removeAll();
        painelLinhaDoTempo.revalidate();
        painelLinhaDoTempo.repaint();
    }
}
