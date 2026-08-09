package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.ExcecaoBancoDados;
import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Tela 3.1 — Tela de login.
 * Ponto de entrada único do sistema (RF001). Painel lateral esquerdo reforça
 * a identidade institucional; formulário à direita mantém apenas dois campos.
 */
public class LoginFrame extends JFrame {

    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JLabel labelMensagem;

    public LoginFrame() {
        super("CIDADÃO CONSULTA — Login");
        montarTela();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 520);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(criarPainelInstitucional(), BorderLayout.WEST);
        raiz.add(criarPainelFormulario(), BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel criarPainelInstitucional() {
        JPanel painel = new JPanel();
        painel.setBackground(Cores.AZUL_INSTITUCIONAL);
        painel.setPreferredSize(new Dimension(320, 0));
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(new EmptyBorder(40, 30, 40, 30));

        JLabel titulo = new JLabel("<html>CIDADÃO<br>CONSULTA</html>");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titulo.setForeground(Cores.BRANCO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("<html>Gestão e acompanhamento de<br>consultas médicas nas<br>unidades de saúde</html>");
        subtitulo.setFont(Cores.FONTE_SUBTITULO);
        subtitulo.setForeground(new Color(0xCF, 0xDA, 0xE6));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setBorder(new EmptyBorder(16, 0, 0, 0));

        painel.add(titulo);
        painel.add(subtitulo);
        painel.add(Box.createVerticalGlue());

        JLabel rodape = new JLabel("Projeto Integrador I — Etapa 3");
        rodape.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rodape.setForeground(new Color(0xA9, 0xBB, 0xCF));
        rodape.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(rodape);

        return painel;
    }

    private JPanel criarPainelFormulario() {
        JPanel painelExterno = new JPanel(new GridBagLayout());
        painelExterno.setBackground(Cores.CINZA_FUNDO);

        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA, 1),
                new EmptyBorder(32, 32, 32, 32)));
        cartao.setPreferredSize(new Dimension(340, 300));
        cartao.setMaximumSize(new Dimension(340, 320));

        JLabel titulo = new JLabel("Acessar o sistema");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instrucao = new JLabel("Informe seu login e senha para continuar");
        instrucao.setFont(Cores.FONTE_SUBTITULO);
        instrucao.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        instrucao.setAlignmentX(Component.LEFT_ALIGNMENT);
        instrucao.setBorder(new EmptyBorder(4, 0, 20, 0));

        JLabel rotuloLogin = criarRotulo("Login");
        campoLogin = new JTextField();
        estilizarCampo(campoLogin);

        JLabel rotuloSenha = criarRotulo("Senha");
        campoSenha = new JPasswordField();
        estilizarCampo(campoSenha);

        labelMensagem = new JLabel(" ");
        labelMensagem.setFont(Cores.FONTE_BASE);
        labelMensagem.setForeground(Cores.VERMELHO_STATUS);
        labelMensagem.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelMensagem.setBorder(new EmptyBorder(6, 0, 6, 0));

        JButton botaoEntrar = new JButton("Entrar");
        estilizarBotaoPrimario(botaoEntrar);
        botaoEntrar.addActionListener(e -> autenticar());

        JLabel dica = new JLabel("<html><i>Dica: admin/admin123, enfermeira/enf123,<br>recepcao/rec123 ou agente/agt123</i></html>");
        dica.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dica.setForeground(Cores.CINZA_TEXTO_SECUNDARIO);
        dica.setAlignmentX(Component.LEFT_ALIGNMENT);
        dica.setBorder(new EmptyBorder(14, 0, 0, 0));

        KeyAdapter enterParaEntrar = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    autenticar();
                }
            }
        };
        campoLogin.addKeyListener(enterParaEntrar);
        campoSenha.addKeyListener(enterParaEntrar);

        cartao.add(titulo);
        cartao.add(instrucao);
        cartao.add(rotuloLogin);
        cartao.add(Box.createVerticalStrut(4));
        cartao.add(campoLogin);
        cartao.add(Box.createVerticalStrut(14));
        cartao.add(rotuloSenha);
        cartao.add(Box.createVerticalStrut(4));
        cartao.add(campoSenha);
        cartao.add(labelMensagem);
        cartao.add(Box.createVerticalStrut(6));
        cartao.add(botaoEntrar);
        cartao.add(dica);

        painelExterno.add(cartao);
        return painelExterno;
    }

    private JLabel criarRotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Cores.FONTE_BASE_NEGRITO);
        rotulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return rotulo;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(Cores.FONTE_BASE);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(280, 34));
        campo.setPreferredSize(new Dimension(280, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA, 1),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private void estilizarBotaoPrimario(JButton botao) {
        botao.setFont(Cores.FONTE_BASE_NEGRITO);
        botao.setForeground(Cores.BRANCO);
        botao.setBackground(Cores.AZUL_INSTITUCIONAL);
        botao.setFocusPainted(false);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(280, 38));
        botao.setPreferredSize(new Dimension(280, 38));
        botao.setBorder(new EmptyBorder(6, 12, 6, 12));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void autenticar() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            labelMensagem.setText("Informe login e senha.");
            return;
        }

        Usuario usuario;
        try {
            usuario = Repositorio.getInstancia().autenticar(login, senha);
            if (usuario == null) {
                Usuario existente = Repositorio.getInstancia().buscarUsuarioPorLogin(login);
                if (existente != null && !existente.isAtivo()) {
                    labelMensagem.setText("Usuário inativo. Procure o administrador.");
                } else {
                    labelMensagem.setText("Login ou senha inválidos.");
                }
                campoSenha.setText("");
                return;
            }
        } catch (ExcecaoBancoDados e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage() + "\n\nVerifique se o MySQL está em execução e se o banco "
                            + "\"cidadao_consulta\" foi criado (banco/cidadao_consulta.sql).",
                    "Erro de conexão com o banco de dados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        MainFrame mainFrame = new MainFrame(usuario);
        mainFrame.setVisible(true);
        dispose();
    }
}
