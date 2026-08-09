package com.cidadaoconsulta.dados;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões JDBC com o banco de dados MySQL do sistema
 * CIDADÃO CONSULTA (Etapa 4 — Programação com integração de banco de dados).
 *
 * Ajuste as constantes abaixo conforme a configuração do MySQL Workbench
 * usada em sua máquina (host, porta, nome do banco, usuário e senha).
 * O script de criação do banco está em banco/cidadao_consulta.sql.
 */
public final class ConexaoBD {

    private static final String HOST = "localhost";
    private static final String PORTA = "3306";
    private static final String BANCO = "cidadao_consulta";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORTA + "/" + BANCO
            + "?useTimezone=true&serverTimezone=America/Sao_Paulo&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String USUARIO = "root";
    private static final String SENHA = "root";

    static {
        try {
            // Em versões recentes do driver o registro é automático (via
            // META-INF/services), mas o carregamento explícito evita problemas
            // em ambientes de execução mais antigos/restritos.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExcecaoBancoDados(
                    "Driver JDBC do MySQL não encontrado. Verifique se o arquivo "
                            + "mysql-connector-j-*.jar foi adicionado às bibliotecas do projeto "
                            + "(pasta lib/, veja lib/LEIA-ME.txt).", e);
        }
    }

    private ConexaoBD() {
    }

    /**
     * Abre uma nova conexão com o banco de dados. Quem chamar este método é
     * responsável por fechar a conexão (preferencialmente usando try-with-resources).
     */
    public static Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
