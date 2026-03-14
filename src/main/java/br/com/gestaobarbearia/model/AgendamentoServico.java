package br.com.gestaobarbearia.model;

public class AgendamentoServico {
    private int idAgendamentoServico;
    private Agendamento agendamento;
    private Servico servico;
    private float valor;

    public AgendamentoServico() {
    }

    public AgendamentoServico(int idAgendamentoServico, Agendamento agendamento, Servico servico, float valor) {
        this.idAgendamentoServico = idAgendamentoServico;
        this.agendamento = agendamento;
        this.servico = servico;
        this.valor = valor;
    }

    public AgendamentoServico(Agendamento agendamento, Servico servico, float valor) {
        this.agendamento = agendamento;
        this.servico = servico;
        this.valor = valor;
    }

    public int getIdAgendamentoServico() {
        return idAgendamentoServico;
    }

    public void setIdAgendamentoServico(int idAgendamentoServico) {
        this.idAgendamentoServico = idAgendamentoServico;
    }

    public Agendamento getAgendamento() {
        return agendamento;
    }

    public void setAgendamento(Agendamento agendamento) {
        this.agendamento = agendamento;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public float getValor() {
        return valor;
    }

    public void setValor(float valor) {
        this.valor = valor;
    }
}
