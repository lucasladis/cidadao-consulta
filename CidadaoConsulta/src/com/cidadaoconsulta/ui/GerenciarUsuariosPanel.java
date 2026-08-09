package com.cidadaoconsulta.ui;

import com.cidadaoconsulta.dados.ExcecaoBancoDados;
import com.cidadaoconsulta.dados.Repositorio;
import com.cidadaoconsulta.model.Perfil;
import com.cidadaoconsulta.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Tela 3.6 — Gerenciamento de usuários (Administrador).
 * Tela restrita ao perfil Administrador para cadastro, edição e definição
 * de permissões, com listagem à esquerda e formulário de edição à direita.
 */
public class GerenciarUsuariosPanel extends JPanel {

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private JTextField campoNome;
    private JTextField campoLogin;
    private JTextField campoSenha;
    private JComboBox<Perfil> campoPerfil;
    private JComboBox<String> campoUnidade;
    private JCheckBox campoAtivo;
    private JLabel labelModoEdicao;

    private Usuario usuarioEmEdicao;

    public GerenciarUsuariosPanel() {
        setLayout(new BorderLayout());
        setBackground(Cores.CINZA_FUNDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(criarCabecalho(), BorderLayout.NORTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                criarPainelListagem(), criarPainelFormulario());
        divisor.setResizeWeight(0.55);
        divisor.setDividerLocation(500);
        divisor.setBorder(null);
        add(divisor, BorderLayout.CENTER);

        atualizarListagem();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        JLabel titulo = new JLabel("Gerenciamento de usuários");
        titulo.setFont(Cores.FONTE_TITULO);
        titulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        JLabel subtitulo = new JLabel("Cadastro, edição e definição de permissões dos usuários do sistema");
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

    private JPanel criarPainelListagem() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(0, 0, 0, 14));

        String[] colunas = {"Nome", "Login", "Perfil", "Unidade", "Ativo"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(Cores.FONTE_BASE);
        tabela.getTableHeader().setFont(Cores.FONTE_BASE_NEGRITO);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecaoNoFormulario();
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.CINZA_BORDA));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rodape.setOpaque(false);
        JButton novo = new JButton("Novo usuário");
        novo.addActionListener(e -> limparFormulario());
        JButton remover = new JButton("Remover selecionado");
        remover.addActionListener(e -> removerSelecionado());
        rodape.add(novo);
        rodape.add(remover);

        painel.add(scroll, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelFormulario() {
        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Cores.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.CINZA_BORDA),
                new EmptyBorder(18, 18, 18, 18)));

        labelModoEdicao = new JLabel("Novo usuário");
        labelModoEdicao.setFont(Cores.FONTE_BASE_NEGRITO);
        labelModoEdicao.setForeground(Cores.AZUL_INSTITUCIONAL);
        labelModoEdicao.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartao.add(labelModoEdicao);
        cartao.add(Box.createVerticalStrut(10));

        campoNome = new JTextField();
        campoLogin = new JTextField();
        campoSenha = new JTextField();
        campoPerfil = new JComboBox<>(Perfil.values());
        campoUnidade = new JComboBox<>(new String[]{"Secretaria de Saúde", "UBS Central", "UBS Vila Nova", "UBS Jardim das Flores"});
        campoAtivo = new JCheckBox("Usuário ativo", true);
        campoAtivo.setOpaque(false);
        campoAtivo.setAlignmentX(Component.LEFT_ALIGNMENT);

        cartao.add(campoRotulado("Nome completo", campoNome));
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(campoRotulado("Login", campoLogin));
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(campoRotulado("Senha", campoSenha));
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(campoRotulado("Perfil", campoPerfil));
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(campoRotulado("Unidade", campoUnidade));
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(campoAtivo);
        cartao.add(Box.createVerticalStrut(16));

        JButton salvar = new JButton("Salvar usuário");
        salvar.setFont(Cores.FONTE_BASE_NEGRITO);
        salvar.setForeground(Cores.BRANCO);
        salvar.setBackground(Cores.AZUL_INSTITUCIONAL);
        salvar.setFocusPainted(false);
        salvar.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvar.setBorder(new EmptyBorder(8, 16, 8, 16));
        salvar.addActionListener(e -> salvarUsuario());
        cartao.add(salvar);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(cartao, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel campoRotulado(String texto, JComponent campo) {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Cores.FONTE_BASE_NEGRITO);
        rotulo.setForeground(Cores.AZUL_INSTITUCIONAL);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(320, 32));
        painel.add(rotulo);
        painel.add(campo);
        return painel;
    }

    private void atualizarListagem() {
        modeloTabela.setRowCount(0);
        for (Usuario u : Repositorio.getInstancia().getUsuarios()) {
            modeloTabela.addRow(new Object[]{u.getNome(), u.getLogin(), u.getPerfil().getDescricao(),
                    u.getUnidade(), u.isAtivo() ? "Sim" : "Não"});
        }
    }

    private void carregarSelecaoNoFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        String login = (String) modeloTabela.getValueAt(linha, 1);
        Usuario usuario = Repositorio.getInstancia().buscarUsuarioPorLogin(login);
        if (usuario == null) {
            return;
        }
        usuarioEmEdicao = usuario;
        labelModoEdicao.setText("Editando: " + usuario.getNome());
        campoNome.setText(usuario.getNome());
        campoLogin.setText(usuario.getLogin());
        campoSenha.setText(usuario.getSenha());
        campoPerfil.setSelectedItem(usuario.getPerfil());
        campoUnidade.setSelectedItem(usuario.getUnidade());
        campoAtivo.setSelected(usuario.isAtivo());
    }

    private void limparFormulario() {
        usuarioEmEdicao = null;
        labelModoEdicao.setText("Novo usuário");
        campoNome.setText("");
        campoLogin.setText("");
        campoSenha.setText("");
        campoPerfil.setSelectedIndex(0);
        campoUnidade.setSelectedIndex(0);
        campoAtivo.setSelected(true);
        tabela.clearSelection();
    }

    private void salvarUsuario() {
        String nome = campoNome.getText().trim();
        String login = campoLogin.getText().trim();
        String senha = campoSenha.getText().trim();

        if (nome.isEmpty() || login.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha nome, login e senha.",
                    "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Perfil perfil = (Perfil) campoPerfil.getSelectedItem();
        String unidade = (String) campoUnidade.getSelectedItem();
        boolean ativo = campoAtivo.isSelected();

        try {
            if (usuarioEmEdicao == null) {
                Repositorio.getInstancia().cadastrarUsuario(nome, login, senha, perfil, unidade);
                JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso.",
                        "Cadastro concluído", JOptionPane.INFORMATION_MESSAGE);
            } else {
                usuarioEmEdicao.setNome(nome);
                usuarioEmEdicao.setLogin(login);
                usuarioEmEdicao.setSenha(senha);
                usuarioEmEdicao.setPerfil(perfil);
                usuarioEmEdicao.setUnidade(unidade);
                usuarioEmEdicao.setAtivo(ativo);
                Repositorio.getInstancia().atualizarUsuario(usuarioEmEdicao);
                JOptionPane.showMessageDialog(this, "Usuário atualizado com sucesso.",
                        "Atualização concluída", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (ExcecaoBancoDados e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Erro ao salvar no banco de dados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        atualizarListagem();
        limparFormulario();
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário na lista.",
                    "Nenhuma seleção", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String login = (String) modeloTabela.getValueAt(linha, 1);
        Usuario usuario = Repositorio.getInstancia().buscarUsuarioPorLogin(login);
        if (usuario == null) {
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Remover o usuário \"" + usuario.getNome() + "\"? Esta ação é irreversível.",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                Repositorio.getInstancia().removerUsuario(usuario);
            } catch (ExcecaoBancoDados e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Erro ao remover usuário", JOptionPane.ERROR_MESSAGE);
                return;
            }
            atualizarListagem();
            limparFormulario();
        }
    }
}
