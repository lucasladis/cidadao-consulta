package com.cidadaoconsulta.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Consulta {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int id;
    private String paciente;
    private String unidade;
    private String profissionalResponsavel;
    private LocalDate dataSolicitacao;
    private StatusConsulta status;
    private final List<Movimentacao> historico = new ArrayList<>();

    public Consulta(int id, String paciente, String unidade, String profissionalResponsavel,
                     LocalDate dataSolicitacao, StatusConsulta status) {
        this.id = id;
        this.paciente = paciente;
        this.unidade = unidade;
        this.profissionalResponsavel = profissionalResponsavel;
        this.dataSolicitacao = dataSolicitacao;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getUnidade() {
        return unidade;
    }

    public String getProfissionalResponsavel() {
        return profissionalResponsavel;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public String getDataSolicitacaoFormatada() {
        return dataSolicitacao.format(FORMATO);
    }

    public StatusConsulta getStatus() {
        return status;
    }

    public void setStatus(StatusConsulta status) {
        this.status = status;
    }

    public List<Movimentacao> getHistorico() {
        return historico;
    }

    public void adicionarMovimentacao(Movimentacao movimentacao) {
        this.historico.add(movimentacao);
        this.status = movimentacao.getStatus();
    }

    public String getCodigoGuia() {
        return String.format("GUIA-%04d", id);
    }
}
