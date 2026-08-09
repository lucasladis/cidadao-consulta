package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.Perfil;
import com.cidadaoconsulta.model.StatusConsulta;
import com.cidadaoconsulta.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tela 3.2 — Painel de consultas (visão da Recepção).
 * Tela inicial após o login para os perfis operacionais. Reúne indicadores
 * rápidos, filtros por unidade/status/data e a listagem das consultas.
 */
public class PainelConsultasPanel extends JPanel {

    private final MainFrame mainFrame;
    private final Usuario usuarioLogado;

    private JLabel cardTotal, cardPendentes, cardTransporte, cardEntregues;
    private JComboBox<String> filtroUnidade;
    private JComboBox<Object> filtroStatus;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelConsultasPanel(MainFrame mainFrame, Usuario usuarioLogado) {
        this.mainFrame = mainFrame;
        this.usuarioLogado = usuarioLogado;
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(20, 0, 0, 0));
        centro.add(criarCartoesIndicadores(), BorderLayout.NORTH);
        centro.add(criarPainelFiltrosETabela(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        atualizarDados();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);

        JLabel titulo = new JLabel("Painel de consultas");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);

        JLabel subtitulo = new JLabel("Indicadores e listagem das guias por unidade, status e data");
        subtitulo.setFont(Cores.FONTE_SUBTITULO);
        subtitulo.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(subtitulo);

        painel.add(textos, BorderLayout.WEST);
        return painel;
    }

    private JPanel criarCartoesIndicadores() {
        JPanel painel = new JPanel(new GridLayout(1, 4, 16, 0));
        painel.setOpaque(false);

        cardTotal = new JLabel();
        cardPendentes = new JLabel();
        cardTransporte = new JLabel();
        cardEntregues = new JLabel();

        painel.add(criarCartao("Total de guias", cardTotal, Cores.AZUL_INSTITUCIONAL));
        painel.add(criarCartao("Pendentes", cardPendentes, Cores.AMBAR_STATUS));
        painel.add(criarCartao("Em transporte", cardTransporte, Cores.AMBAR_STATUS));
        painel.add(criarCartao("Entregues", cardEntregues, Cores.VERDE_STATUS));

        return painel;
    }

    private JPanel criarCartao(String titulo, JLabel labelValor, Color corValor) {
        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA, 1),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(Cores.FONTE_SUBTITULO);
        labelTitulo.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);

        labelValor.setFont(new Font("Segoe UI", Font.BOLD, 30));
        labelValor.setForeground(corValor);
        labelValor.setBorder(new EmptyBorder(6, 0, 0, 0));

        cartao.add(labelTitulo);
        cartao.add(labelValor);
        return cartao;
    }

    private JPanel criarPainelFiltrosETabela() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filtros.setOpaque(false);

        filtroUnidade = new JComboBox<>(new String[]{"Todas as unidades", "UBS Central", "UBS Vila Nova", "UBS Jardim das Flores"});
        filtroStatus = new JComboBox<>();
        filtroStatus.addItem("Todos os status");
        for (StatusConsulta s : StatusConsulta.values()) {
            filtroStatus.addItem(s);
        }

        filtroUnidade.addActionListener(e -> atualizarDados());
        filtroStatus.addActionListener(e -> atualizarDados());

        filtros.add(new JLabel("Unidade:"));
        filtros.add(filtroUnidade);
        filtros.add(new JLabel("Status:"));
        filtros.add(filtroStatus);

        JButton limpar = new JButton("Limpar filtros");
        limpar.addActionListener(e -> {
            filtroUnidade.setSelectedIndex(0);
            filtroStatus.setSelectedIndex(0);
            atualizarDados();
        });
        filtros.add(limpar);

        String[] colunas = {"Guia", "Paciente", "Unidade", "Data solicitação", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(Cores.FONTE_BASE);
        tabela.getTableHeader().setFont(Cores.FONTE_BASE_NEGRITO);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.CINZA_BORDA));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setOpaque(false);
        JButton verDetalhe = new JButton("Ver / atualizar status selecionada");
        verDetalhe.addActionListener(e -> abrirSelecionada());
        if (usuarioLogado.getPerfil() == Perfil.ENFERMEIRO) {
            // Enfermeiro também consegue abrir a atualização de status pelo painel.
        }
        rodape.add(verDetalhe);

        painel.add(filtros, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    private void abrirSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma consulta na lista.",
                    "Nenhuma seleção", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String codigoGuia = (String) modeloTabela.getValueAt(linha, 0);
        int id = Integer.parseInt(codigoGuia.replace("GUIA-", ""));
        Consulta consulta = Repositorio.getInstancia().buscarConsultaPorId(id);
        if (consulta != null) {
            mainFrame.abrirAtualizacaoStatus(consulta);
        }
    }

    public void atualizarDados() {
        List<Consulta> todas = Repositorio.getInstancia().getConsultas();

        String unidadeSelecionada = (String) filtroUnidade.getSelectedItem();
        Object statusSelecionado = filtroStatus.getSelectedItem();

        List<Consulta> filtradas = todas.stream()
                .filter(c -> unidadeSelecionada == null || "Todas as unidades".equals(unidadeSelecionada)
                        || c.getUnidade().equals(unidadeSelecionada))
                .filter(c -> !(statusSelecionado instanceof StatusConsulta) || c.getStatus() == statusSelecionado)
                .collect(Collectors.toList());

        modeloTabela.setRowCount(0);
        for (Consulta c : filtradas) {
            modeloTabela.addRow(new Object[]{
                    c.getCodigoGuia(), c.getPaciente(), c.getUnidade(),
                    c.getDataSolicitacaoFormatada(), c.getStatus().getRotulo()
            });
        }

        long total = todas.size();
        long pendentes = todas.stream().filter(c -> c.getStatus() == StatusConsulta.SOLICITADA
                || c.getStatus() == StatusConsulta.EM_ANALISE).count();
        long transporte = todas.stream().filter(c -> c.getStatus() == StatusConsulta.EM_TRANSPORTE).count();
        long entregues = todas.stream().filter(c -> c.getStatus() == StatusConsulta.ENTREGUE).count();

        cardTotal.setText(String.valueOf(total));
        cardPendentes.setText(String.valueOf(pendentes));
        cardTransporte.setText(String.valueOf(transporte));
        cardEntregues.setText(String.valueOf(entregues));
    }
}
