package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.StatusConsulta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tela 3.5 — Relatórios.
 * Voltada aos perfis Enfermeiro e Administrador; permite filtrar e exportar
 * dados consolidados por unidade, status e profissional responsável, com
 * indicadores de resumo (KPIs) em destaque.
 */
public class RelatoriosPanel extends JPanel {

    private JComboBox<String> filtroUnidade;
    private JComboBox<Object> filtroStatus;
    private JComboBox<String> filtroProfissional;
    private DefaultTableModel modeloTabela;
    private JLabel kpiTotal, kpiConcluidas, kpiCanceladas, kpiTaxaConclusao;

    public RelatoriosPanel() {
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(16, 0, 0, 0));
        centro.add(criarPainelKpis(), BorderLayout.NORTH);
        centro.add(criarPainelFiltrosETabela(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        aplicarFiltros();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        JLabel titulo = new JLabel("Relatórios gerenciais");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        JLabel subtitulo = new JLabel("Consolidado por unidade, status, período e profissional responsável");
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

    private JPanel criarPainelKpis() {
        JPanel painel = new JPanel(new GridLayout(1, 4, 16, 0));
        painel.setOpaque(false);

        kpiTotal = new JLabel();
        kpiConcluidas = new JLabel();
        kpiCanceladas = new JLabel();
        kpiTaxaConclusao = new JLabel();

        painel.add(criarCartaoKpi("Guias no período", kpiTotal, Cores.AZUL_INSTITUCIONAL));
        painel.add(criarCartaoKpi("Entregues", kpiConcluidas, Cores.VERDE_STATUS));
        painel.add(criarCartaoKpi("Canceladas", kpiCanceladas, Cores.VERMELHO_STATUS));
        painel.add(criarCartaoKpi("Taxa de conclusão", kpiTaxaConclusao, Cores.AMBAR_STATUS));

        return painel;
    }

    private JPanel criarCartaoKpi(String titulo, JLabel valor, Color cor) {
        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(14, 16, 14, 16)));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Cores.FONTE_SUBTITULO);
        rotulo.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        valor.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valor.setForeground(cor);
        cartao.add(rotulo);
        cartao.add(valor);
        return cartao;
    }

    private JPanel criarPainelFiltrosETabela() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filtros.setOpaque(false);

        filtroUnidade = new JComboBox<>(new String[]{"Todas as unidades", "UBS Central", "UBS Vila Nova", "UBS Jardim das Flores"});
        filtroStatus = new JComboBox<>();
        filtroStatus.addItem("Todos os status");
        for (StatusConsulta s : StatusConsulta.values()) {
            filtroStatus.addItem(s);
        }
        filtroProfissional = new JComboBox<>(new String[]{"Todos os profissionais", "Dra. Marina Alves", "Dr. Ricardo Nunes", "Dr. Pedro Camargo"});

        filtroUnidade.addActionListener(e -> aplicarFiltros());
        filtroStatus.addActionListener(e -> aplicarFiltros());
        filtroProfissional.addActionListener(e -> aplicarFiltros());

        filtros.add(new JLabel("Unidade:"));
        filtros.add(filtroUnidade);
        filtros.add(new JLabel("Status:"));
        filtros.add(filtroStatus);
        filtros.add(new JLabel("Profissional:"));
        filtros.add(filtroProfissional);

        JButton exportar = new JButton("Exportar CSV");
        exportar.addActionListener(e -> exportarCsv());
        filtros.add(exportar);

        String[] colunas = {"Guia", "Paciente", "Unidade", "Profissional", "Data solicitação", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(Cores.FONTE_BASE);
        tabela.getTableHeader().setFont(Cores.FONTE_BASE_NEGRITO);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.CINZA_BORDA));

        painel.add(filtros, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    private void aplicarFiltros() {
        String unidadeSelecionada = (String) filtroUnidade.getSelectedItem();
        Object statusSelecionado = filtroStatus.getSelectedItem();
        String profissionalSelecionado = (String) filtroProfissional.getSelectedItem();

        List<Consulta> filtradas = Repositorio.getInstancia().getConsultas().stream()
                .filter(c -> unidadeSelecionada == null || "Todas as unidades".equals(unidadeSelecionada)
                        || c.getUnidade().equals(unidadeSelecionada))
                .filter(c -> !(statusSelecionado instanceof StatusConsulta) || c.getStatus() == statusSelecionado)
                .filter(c -> profissionalSelecionado == null || "Todos os profissionais".equals(profissionalSelecionado)
                        || c.getProfissionalResponsavel().equals(profissionalSelecionado))
                .collect(Collectors.toList());

        modeloTabela.setRowCount(0);
        for (Consulta c : filtradas) {
            modeloTabela.addRow(new Object[]{
                    c.getCodigoGuia(), c.getPaciente(), c.getUnidade(), c.getProfissionalResponsavel(),
                    c.getDataSolicitacaoFormatada(), c.getStatus().getRotulo()
            });
        }

        long total = filtradas.size();
        long entregues = filtradas.stream().filter(c -> c.getStatus() == StatusConsulta.ENTREGUE).count();
        long canceladas = filtradas.stream().filter(c -> c.getStatus() == StatusConsulta.CANCELADA).count();
        double taxa = total == 0 ? 0 : (entregues * 100.0 / total);

        kpiTotal.setText(String.valueOf(total));
        kpiConcluidas.setText(String.valueOf(entregues));
        kpiCanceladas.setText(String.valueOf(canceladas));
        kpiTaxaConclusao.setText(String.format("%.0f%%", taxa));
    }

    private void exportarCsv() {
        JFileChooser seletor = new JFileChooser();
        seletor.setSelectedFile(new java.io.File("relatorio_cidadao_consulta.csv"));
        int opcao = seletor.showSaveDialog(this);
        if (opcao != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try (FileWriter escritor = new FileWriter(seletor.getSelectedFile())) {
            escritor.write("Guia;Paciente;Unidade;Profissional;Data solicitacao;Status\n");
            for (int linha = 0; linha < modeloTabela.getRowCount(); linha++) {
                for (int coluna = 0; coluna < modeloTabela.getColumnCount(); coluna++) {
                    escritor.write(String.valueOf(modeloTabela.getValueAt(linha, coluna)));
                    escritor.write(coluna < modeloTabela.getColumnCount() - 1 ? ";" : "\n");
                }
            }
            JOptionPane.showMessageDialog(this, "Relatório exportado com sucesso.",
                    "Exportação concluída", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível exportar o arquivo:\n" + ex.getMessage(),
                    "Erro na exportação", JOptionPane.ERROR_MESSAGE);
        }
    }
}
