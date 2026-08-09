package com.cidadaoconsulta.model;

import java.awt.Color;

/**
 * Status possíveis de uma guia/consulta, com a cor associada definida
 * no guia de estilo da Etapa 2 (verde/âmbar/vermelho apenas para status,
 * sempre acompanhados de rótulo textual).
 */
public enum StatusConsulta {
    SOLICITADA("Solicitada", new Color(0x64, 0x74, 0x8B)),
    EM_ANALISE("Em análise", new Color(0xD9, 0x8A, 0x00)),
    AUTORIZADA("Autorizada", new Color(0x1E, 0x3A, 0x5F)),
    EM_TRANSPORTE("Em transporte", new Color(0xD9, 0x8A, 0x00)),
    ENTREGUE("Entregue", new Color(0x1E, 0x7A, 0x3E)),
    CANCELADA("Cancelada", new Color(0xB0, 0x2A, 0x2A));

    private final String rotulo;
    private final Color cor;

    StatusConsulta(String rotulo, Color cor) {
        this.rotulo = rotulo;
        this.cor = cor;
    }

    public String getRotulo() {
        return rotulo;
    }

    public Color getCor() {
        return cor;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
