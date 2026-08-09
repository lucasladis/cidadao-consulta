package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.model.Consulta;
import com.cidadaoconsulta.model.Perfil;
import com.cidadaoconsulta.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela principal do sistema, exibida após o login. Reúne o menu lateral,
 * a barra superior com identificação do usuário/perfil (RF001) e a área de
 * conteúdo onde as telas são trocadas via CardLayout, sem necessidade de
 * abrir novas janelas para cada funcionalidade.
 */
public class MainFrame extends JFrame {

    public static final String TELA_PAINEL = "painel";
    public static final String TELA_CONSULTA_STATUS = "consultaStatus";
    public static final String TELA_ATUALIZAR_STATUS = "atualizarStatus";
    public static final String TELA_RELATORIOS = "relatorios";
    public static final String TELA_USUARIOS = "usuarios";
    public static final String TELA_NOTIFICACOES = "notificacoes";
    public static final String TELA_AGENTE = "agente";

    private final Usuario usuarioLogado;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel painelConteudo = new JPanel();
    private final List<JButton> botoesMenu = new ArrayList<>();
    private JLabel labelNotificacoes;

    private PainelConsultasPanel painelConsultasPanel;
    private ConsultaStatusPanel consultaStatusPanel;
    private AtualizarStatusPanel atualizarStatusPanel;
    private NotificacoesPanel notificacoesPanel;

    public MainFrame(Usuario usuarioLogado) {
        super("CIDADÃO CONSULTA");
        this.usuarioLogado = usuarioLogado;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        if (usuarioLogado.getPerfil() == Perfil.AGENTE_SAUDE) {
            montarTelaSimplificada();
        } else {
            montarTelaCompleta();
        }
    }

    // ---------------------------------------------------------------
    // Visão simplificada — Agente de Saúde (tela 3.7)
    // ---------------------------------------------------------------

    private void montarTelaSimplificada() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Cores.CINZA_FUNDO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Cores.AZUL_INSTITUCIONAL);
        topo.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Olá, " + primeiroNome(usuarioLogado.getNome()));
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(Cores.BRANCO);
        topo.add(titulo, BorderLayout.WEST);

        JButton sair = new JButton("Sair");
        estilizarBotaoSecundarioClaro(sair);
        sair.addActionListener(e -> encerrarSessao());
        topo.add(sair, BorderLayout.EAST);

        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(new AgenteSaudePanel(usuarioLogado), BorderLayout.CENTER);

        setContentPane(raiz);
    }

    // ---------------------------------------------------------------
    // Visão completa — demais perfis
    // ---------------------------------------------------------------

    private void montarTelaCompleta() {
        JPanel raiz = new JPanel(new BorderLayout());

        raiz.add(criarBarraSuperior(), BorderLayout.NORTH);
        raiz.add(criarMenuLateral(), BorderLayout.WEST);

        painelConteudo.setLayout(cardLayout);
        painelConteudo.setBackground(Cores.CINZA_FUNDO);

        painelConsultasPanel = new PainelConsultasPanel(this, usuarioLogado);
        consultaStatusPanel = new ConsultaStatusPanel(this);
        notificacoesPanel = new NotificacoesPanel();

        painelConteudo.add(painelConsultasPanel, TELA_PAINEL);
        painelConteudo.add(consultaStatusPanel, TELA_CONSULTA_STATUS);
        painelConteudo.add(new RelatoriosPanel(), TELA_RELATORIOS);
        painelConteudo.add(notificacoesPanel, TELA_NOTIFICACOES);

        if (usuarioLogado.getPerfil() == Perfil.ADMINISTRADOR) {
            painelConteudo.add(new GerenciarUsuariosPanel(), TELA_USUARIOS);
        }
        if (usuarioLogado.getPerfil() == Perfil.RECEPCIONISTA || usuarioLogado.getPerfil() == Perfil.ENFERMEIRO
                || usuarioLogado.getPerfil() == Perfil.ADMINISTRADOR) {
            atualizarStatusPanel = new AtualizarStatusPanel(this);
            painelConteudo.add(atualizarStatusPanel, TELA_ATUALIZAR_STATUS);
        }

        raiz.add(painelConteudo, BorderLayout.CENTER);
        setContentPane(raiz);
        exibirTela(TELA_PAINEL);
    }

    private JPanel criarBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Cores.AZUL_INSTITUCIONAL);
        barra.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel titulo = new JLabel("CIDADÃO CONSULTA");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Cores.BRANCO);
        barra.add(titulo, BorderLayout.WEST);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        direita.setOpaque(false);

        labelNotificacoes = new JLabel();
        atualizarContadorNotificacoes();
        labelNotificacoes.setFont(Cores.FONTE_BASE);
        labelNotificacoes.setForeground(new Color(0xE8, 0xC1, 0x6A));
        labelNotificacoes.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        labelNotificacoes.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                exibirTela(TELA_NOTIFICACOES);
            }
        });

        JLabel usuarioInfo = new JLabel(usuarioLogado.getNome() + " — " + usuarioLogado.getPerfil().getDescricao());
        usuarioInfo.setFont(Cores.FONTE_BASE);
        usuarioInfo.setForeground(Cores.BRANCO);

        JButton sair = new JButton("Sair");
        estilizarBotaoSecundarioClaro(sair);
        sair.addActionListener(e -> encerrarSessao());

        direita.add(labelNotificacoes);
        direita.add(usuarioInfo);
        direita.add(sair);
        barra.add(direita, BorderLayout.EAST);

        return barra;
    }

    private JPanel criarMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Cores.AZUL_ESCURO);
        menu.setPreferredSize(new Dimension(220, 0));
        menu.setBorder(new EmptyBorder(18, 0, 18, 0));

        adicionarItemMenu(menu, "Painel de consultas", TELA_PAINEL);
        adicionarItemMenu(menu, "Consulta de status", TELA_CONSULTA_STATUS);

        if (usuarioLogado.getPerfil() == Perfil.RECEPCIONISTA || usuarioLogado.getPerfil() == Perfil.ENFERMEIRO
                || usuarioLogado.getPerfil() == Perfil.ADMINISTRADOR) {
            adicionarItemMenu(menu, "Atualizar status", TELA_ATUALIZAR_STATUS);
        }
        if (usuarioLogado.getPerfil() == Perfil.ENFERMEIRO || usuarioLogado.getPerfil() == Perfil.ADMINISTRADOR) {
            adicionarItemMenu(menu, "Relatórios", TELA_RELATORIOS);
        }
        if (usuarioLogado.getPerfil() == Perfil.ADMINISTRADOR) {
            adicionarItemMenu(menu, "Gerenciar usuários", TELA_USUARIOS);
        }
        adicionarItemMenu(menu, "Notificações", TELA_NOTIFICACOES);

        menu.add(Box.createVerticalGlue());
        return menu;
    }

    private void adicionarItemMenu(JPanel menu, String texto, String telaAlvo) {
        JButton botao = new JButton(texto);
        botao.setFont(Cores.FONTE_MENU);
        botao.setForeground(Cores.BRANCO);
        botao.setBackground(Cores.AZUL_ESCURO);
        botao.setBorder(new EmptyBorder(14, 24, 14, 24));
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setContentAreaFilled(true);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.putClientProperty("telaAlvo", telaAlvo);
        botao.addActionListener(e -> exibirTela(telaAlvo));
        botoesMenu.add(botao);
        menu.add(botao);
    }

    // ---------------------------------------------------------------
    // Navegação
    // ---------------------------------------------------------------

    public void exibirTela(String nomeTela) {
        cardLayout.show(painelConteudo, nomeTela);
        for (JButton botao : botoesMenu) {
            boolean selecionado = nomeTela.equals(botao.getClientProperty("telaAlvo"));
            botao.setBackground(selecionado ? Cores.AZUL_INSTITUCIONAL : Cores.AZUL_ESCURO);
        }
        if (TELA_PAINEL.equals(nomeTela) && painelConsultasPanel != null) {
            painelConsultasPanel.atualizarDados();
        }
        if (TELA_NOTIFICACOES.equals(nomeTela) && notificacoesPanel != null) {
            notificacoesPanel.atualizarDados();
            atualizarContadorNotificacoes();
        }
    }

    public void abrirAtualizacaoStatus(Consulta consulta) {
        if (atualizarStatusPanel != null) {
            atualizarStatusPanel.carregarConsulta(consulta);
            exibirTela(TELA_ATUALIZAR_STATUS);
        }
    }

    public void notificarAtualizacao() {
        atualizarContadorNotificacoes();
        if (painelConsultasPanel != null) {
            painelConsultasPanel.atualizarDados();
        }
    }

    private void atualizarContadorNotificacoes() {
        if (labelNotificacoes != null) {
            long naoLidas = com.cidadaoconsulta.dados.Repositorio.getInstancia().getQuantidadeNaoLidas();
            labelNotificacoes.setText("🔔 " + naoLidas + " nova(s)");
        }
    }

    private void estilizarBotaoSecundarioClaro(JButton botao) {
        botao.setFont(Cores.FONTE_BASE);
        botao.setForeground(Cores.AZUL_INSTITUCIONAL);
        botao.setBackground(Cores.BRANCO);
        botao.setFocusPainted(false);
        botao.setBorder(new EmptyBorder(6, 14, 6, 14));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private String primeiroNome(String nomeCompleto) {
        int espaco = nomeCompleto.indexOf(' ');
        return espaco > 0 ? nomeCompleto.substring(0, espaco) : nomeCompleto;
    }

    private void encerrarSessao() {
        int opcao = JOptionPane.showConfirmDialog(this, "Deseja realmente sair do sistema?",
                "Confirmar saída", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcao == JOptionPane.YES_OPTION) {
            dispose();
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        }
    }
}
