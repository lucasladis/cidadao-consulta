package com.cidadaoconsulta.dados;

import com.cidadaoconsulta.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Camada de acesso a dados do sistema CIDADÃO CONSULTA.
 *
 * A partir da Etapa 4, o repositório passou a ser um DAO que conversa
 * diretamente com o banco de dados MySQL (via JDBC), substituindo as
 * listas em memória usadas na Etapa 3. A assinatura pública dos métodos
 * já usados pelas telas (ui/*) foi mantida para que a camada de
 * apresentação não precisasse ser reescrita — apenas alguns métodos novos
 * foram acrescentados para permitir a persistência de operações que antes
 * apenas alteravam objetos em memória (atualizarUsuario, adicionarMovimentacao,
 * marcarTodasNotificacoesComoLidas).
 *
 * Qualquer falha de acesso ao banco é convertida em ExcecaoBancoDados
 * (RuntimeException), para que a interface possa capturá-la e exibir uma
 * mensagem amigável ao usuário sem precisar declarar "throws SQLException"
 * em toda a cadeia de chamadas do Swing.
 */
public final class Repositorio {

    private static final Repositorio INSTANCIA = new Repositorio();

    private Repositorio() {
    }

    public static Repositorio getInstancia() {
        return INSTANCIA;
    }

    // =====================================================================
    // Usuários
    // =====================================================================

    public List<Usuario> getUsuarios() {
        String sql = "SELECT id, nome, login, senha, perfil, unidade, ativo FROM usuario ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível carregar a lista de usuários.", e);
        }
        return usuarios;
    }

    public Usuario autenticar(String login, String senha) {
        String sql = "SELECT id, nome, login, senha, perfil, unidade, ativo FROM usuario "
                + "WHERE login = ? AND senha = ?";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = mapearUsuario(rs);
                    return usuario.isAtivo() ? usuario : null;
                }
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível validar login e senha.", e);
        }
        return null;
    }

    public Usuario buscarUsuarioPorLogin(String login) {
        String sql = "SELECT id, nome, login, senha, perfil, unidade, ativo FROM usuario WHERE login = ?";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível localizar o usuário informado.", e);
        }
        return null;
    }

    public Usuario cadastrarUsuario(String nome, String login, String senha, Perfil perfil, String unidade) {
        String sql = "INSERT INTO usuario (nome, login, senha, perfil, unidade, ativo) VALUES (?, ?, ?, ?, ?, TRUE)";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome);
            ps.setString(2, login);
            ps.setString(3, senha);
            ps.setString(4, perfil.name());
            ps.setString(5, unidade);
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                int id = chaves.next() ? chaves.getInt(1) : 0;
                return new Usuario(id, nome, login, senha, perfil, unidade, true);
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível cadastrar o usuário. "
                    + "Verifique se o login informado já não está em uso.", e);
        }
    }

    /**
     * Persiste no banco os dados atuais de um usuário já existente
     * (usado ao editar um usuário na tela de gerenciamento).
     */
    public void atualizarUsuario(Usuario usuario) {
        String sql = "UPDATE usuario SET nome = ?, login = ?, senha = ?, perfil = ?, unidade = ?, ativo = ? "
                + "WHERE id = ?";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getLogin());
            ps.setString(3, usuario.getSenha());
            ps.setString(4, usuario.getPerfil().name());
            ps.setString(5, usuario.getUnidade());
            ps.setBoolean(6, usuario.isAtivo());
            ps.setInt(7, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível salvar as alterações do usuário.", e);
        }
    }

    public void removerUsuario(Usuario usuario) {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível remover o usuário selecionado.", e);
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("login"),
                rs.getString("senha"),
                Perfil.valueOf(rs.getString("perfil")),
                rs.getString("unidade"),
                rs.getBoolean("ativo"));
    }

    // =====================================================================
    // Consultas / guias
    // =====================================================================

    public List<Consulta> getConsultas() {
        String sql = "SELECT id, paciente, unidade, profissional_responsavel, data_solicitacao, status "
                + "FROM consulta ORDER BY id";
        List<Consulta> consultas = new ArrayList<>();
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                consultas.add(mapearConsulta(rs));
            }
            carregarHistoricos(con, consultas);
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível carregar a lista de consultas/guias.", e);
        }
        return consultas;
    }

    public Consulta buscarConsultaPorId(int id) {
        String sql = "SELECT id, paciente, unidade, profissional_responsavel, data_solicitacao, status "
                + "FROM consulta WHERE id = ?";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            Consulta consulta = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    consulta = mapearConsulta(rs);
                }
            }
            if (consulta != null) {
                List<Consulta> apenasUma = new ArrayList<>();
                apenasUma.add(consulta);
                carregarHistoricos(con, apenasUma);
            }
            return consulta;
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível localizar a guia informada.", e);
        }
    }

    /**
     * Registra uma nova movimentação de status para a consulta informada,
     * persistindo tanto a movimentação (histórico) quanto o novo status da
     * guia no banco de dados. O objeto em memória também é atualizado, para
     * que a tela que originou a chamada não precise recarregar tudo do banco.
     */
    public void adicionarMovimentacao(Consulta consulta, Movimentacao movimentacao) {
        String sqlInsereMovimentacao = "INSERT INTO movimentacao (consulta_id, data_hora, status, observacao, responsavel) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlAtualizaStatus = "UPDATE consulta SET status = ? WHERE id = ?";

        try (Connection con = ConexaoBD.obterConexao()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlInsereMovimentacao)) {
                    ps.setInt(1, consulta.getId());
                    ps.setTimestamp(2, java.sql.Timestamp.valueOf(movimentacao.getData()));
                    ps.setString(3, movimentacao.getStatus().name());
                    ps.setString(4, movimentacao.getObservacao());
                    ps.setString(5, movimentacao.getResponsavel());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(sqlAtualizaStatus)) {
                    ps.setString(1, movimentacao.getStatus().name());
                    ps.setInt(2, consulta.getId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível registrar a atualização de status da guia.", e);
        }

        // Reflete a alteração no objeto já carregado em memória pela tela chamadora.
        consulta.adicionarMovimentacao(movimentacao);
    }

    private void carregarHistoricos(Connection con, List<Consulta> consultas) throws SQLException {
        if (consultas.isEmpty()) {
            return;
        }
        Map<Integer, Consulta> porId = new HashMap<>();
        StringBuilder placeholders = new StringBuilder();
        for (Consulta c : consultas) {
            porId.put(c.getId(), c);
            placeholders.append(placeholders.length() == 0 ? "?" : ", ?");
        }

        String sql = "SELECT consulta_id, data_hora, status, observacao, responsavel FROM movimentacao "
                + "WHERE consulta_id IN (" + placeholders + ") ORDER BY data_hora ASC, id ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int indice = 1;
            for (Consulta c : consultas) {
                ps.setInt(indice++, c.getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Consulta consulta = porId.get(rs.getInt("consulta_id"));
                    if (consulta == null) {
                        continue;
                    }
                    Movimentacao movimentacao = new Movimentacao(
                            rs.getTimestamp("data_hora").toLocalDateTime(),
                            StatusConsulta.valueOf(rs.getString("status")),
                            rs.getString("observacao"),
                            rs.getString("responsavel"));
                    // Adiciona diretamente na lista de histórico, sem repassar pelo
                    // "status" da consulta, que já veio correto da tabela consulta.
                    consulta.getHistorico().add(movimentacao);
                }
            }
        }
    }

    private Consulta mapearConsulta(ResultSet rs) throws SQLException {
        LocalDate dataSolicitacao = rs.getDate("data_solicitacao").toLocalDate();
        StatusConsulta status = StatusConsulta.valueOf(rs.getString("status"));
        return new Consulta(
                rs.getInt("id"),
                rs.getString("paciente"),
                rs.getString("unidade"),
                rs.getString("profissional_responsavel"),
                dataSolicitacao,
                status);
    }

    // =====================================================================
    // Notificações
    // =====================================================================

    public Notificacao registrarNotificacao(String mensagem, String setorDestino) {
        String sql = "INSERT INTO notificacao (mensagem, setor_destino, data_hora, lida) VALUES (?, ?, ?, FALSE)";
        LocalDateTime agora = LocalDateTime.now();
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mensagem);
            ps.setString(2, setorDestino);
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(agora));
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                int id = chaves.next() ? chaves.getInt(1) : 0;
                return new Notificacao(id, mensagem, setorDestino, agora, false);
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível registrar a notificação.", e);
        }
    }

    public List<Notificacao> getNotificacoes() {
        String sql = "SELECT id, mensagem, setor_destino, data_hora, lida FROM notificacao ORDER BY data_hora DESC";
        List<Notificacao> notificacoes = new ArrayList<>();
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                notificacoes.add(new Notificacao(
                        rs.getInt("id"),
                        rs.getString("mensagem"),
                        rs.getString("setor_destino"),
                        rs.getTimestamp("data_hora").toLocalDateTime(),
                        rs.getBoolean("lida")));
            }
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível carregar as notificações.", e);
        }
        return notificacoes;
    }

    public long getQuantidadeNaoLidas() {
        String sql = "SELECT COUNT(*) FROM notificacao WHERE lida = FALSE";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível contar as notificações não lidas.", e);
        }
    }

    /** Marca todas as notificações como lidas (usado no botão da tela 3.8). */
    public void marcarTodasNotificacoesComoLidas() {
        String sql = "UPDATE notificacao SET lida = TRUE WHERE lida = FALSE";
        try (Connection con = ConexaoBD.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ExcecaoBancoDados("Não foi possível atualizar as notificações.", e);
        }
    }
}
