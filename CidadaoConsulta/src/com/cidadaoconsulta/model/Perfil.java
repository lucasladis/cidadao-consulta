package com.cidadaoconsulta.model;

/**
 * Perfis de usuário previstos no sistema CIDADÃO CONSULTA (Etapa 1/2).
 */
public enum Perfil {
    ADMINISTRADOR("Administrador"),
    ENFERMEIRO("Enfermeiro"),
    RECEPCIONISTA("Recepcionista"),
    AGENTE_SAUDE("Agente de Saúde");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
