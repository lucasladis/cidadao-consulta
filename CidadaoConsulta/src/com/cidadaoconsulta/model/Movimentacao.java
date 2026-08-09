package com.cidadaoconsulta.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa um item do histórico de movimentação de uma consulta/guia,
 * exibido na linha do tempo (tela 3.3) e na tela de atualização de status (3.4).
 */
public class Movimentacao {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final LocalDateTime data;
    private final StatusConsulta status;
    private final String observacao;
    private final String responsavel;

    public Movimentacao(LocalDateTime data, StatusConsulta status, String observacao, String responsavel) {
        this.data = data;
        this.status = status;
        this.observacao = observacao;
        this.responsavel = responsavel;
    }

    public LocalDateTime getData() {
        return data;
    }

    public String getDataFormatada() {
        return data.format(FORMATO);
    }

    public StatusConsulta getStatus() {
        return status;
    }

    public String getObservacao() {
        return observacao;
    }

    public String getResponsavel() {
        return responsavel;
    }
}
