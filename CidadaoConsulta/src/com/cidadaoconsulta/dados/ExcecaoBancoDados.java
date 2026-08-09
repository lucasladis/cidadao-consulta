package com.cidadaoconsulta.dados;

/**
 * Exceção de tempo de execução usada para encapsular falhas de acesso ao
 * banco de dados (SQLException) e repassar uma mensagem amigável até a
 * camada de interface, que exibe um JOptionPane ao usuário.
 */
public class ExcecaoBancoDados extends RuntimeException {

    public ExcecaoBancoDados(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
