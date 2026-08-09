package com.cidadaoconsulta.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notificacao {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private final String mensagem;
    private final String setorDestino;
    private final LocalDateTime data;
    private boolean lida;

    public Notificacao(int id, String mensagem, String setorDestino, LocalDateTime data, boolean lida) {
        this.id = id;
        this.mensagem = mensagem;
        this.setorDestino = setorDestino;
        this.data = data;
        this.lida = lida;
    }

    public int getId() {
        return id;
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getSetorDestino() {
        return setorDestino;
    }

    public String getDataFormatada() {
        return data.format(FORMATO);
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }
}
