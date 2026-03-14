package br.com.gestaobarbearia.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class Agendamento {
	private int idAgendamento;
	private Barbeiro barbeiro; 
	private Cliente cliente;
	private LocalDate dataAgendamento;
	private LocalTime horaInicioAgendamento;
	private LocalTime horaFimAgendamento;
	private String statusAgendamento;
	private String observacoesAgendamento;
	private LocalDateTime dataCriacaoAgendamento;
	private LocalDateTime createdAtAgendamento; 
	private LocalDateTime updatedAtAgendamento;
	
	public Agendamento() {}

	public Agendamento(
			int idAgendamento, Barbeiro barbeiro, Cliente cliente,
			LocalDate dataAgendamento, LocalTime horaInicioAgendamento, LocalTime horaFimAgendamento,
			String statusAgendamento, String observacoesAgendamento,
			LocalDateTime dataCriacaoAgendamento, LocalDateTime createdAtAgendamento, LocalDateTime updatedAtAgendamento
			) {
		super();
		this.idAgendamento = idAgendamento;
		this.barbeiro = barbeiro;
		this.cliente = cliente;
		this.dataAgendamento = dataAgendamento;
		this.horaInicioAgendamento = horaInicioAgendamento;
		this.horaFimAgendamento = horaFimAgendamento;
		this.statusAgendamento = statusAgendamento;
		this.observacoesAgendamento = observacoesAgendamento;
		this.dataCriacaoAgendamento = dataCriacaoAgendamento;
		this.createdAtAgendamento = createdAtAgendamento;
		this.updatedAtAgendamento = updatedAtAgendamento;
	}
	
	public Agendamento(
			LocalDate dataAgendamento, LocalTime horaInicioAgendamento, LocalTime horaFimAgendamento,
			String statusAgendamento, String observacoesAgendamento,
			LocalDateTime dataCriacaoAgendamento, LocalDateTime createdAtAgendamento, LocalDateTime updatedAtAgendamento 
			) {
		super();
		this.dataAgendamento = dataAgendamento;
		this.horaInicioAgendamento = horaInicioAgendamento;
		this.horaFimAgendamento = horaFimAgendamento;
		this.statusAgendamento = statusAgendamento;
		this.observacoesAgendamento = observacoesAgendamento;
		this.dataCriacaoAgendamento = dataCriacaoAgendamento;
		this.createdAtAgendamento = createdAtAgendamento;
		this.updatedAtAgendamento = updatedAtAgendamento;
	}
	
	// Getters e Setters
	public int getIdAgendamento() {
		return idAgendamento;
	}

	public void setIdAgendamento(int idAgendamento) {
		this.idAgendamento = idAgendamento;
	}

	public Barbeiro getBarbeiro() { 
		return barbeiro;
	}

	public void setBarbeiro(Barbeiro barbeiro) { 
		this.barbeiro = barbeiro;
	}
	
	public Cliente getCliente() { 
		return cliente;
	}

	public void setCliente(Cliente cliente) { 
		this.cliente = cliente;
	}

	public int getIdBarbeiro() {
		return barbeiro != null ? barbeiro.getIdBarbeiro() : 0;
	}

	public int getIdCliente() {
		return cliente != null ? cliente.getIdCliente() : 0;
	}
	
	public LocalDate getDataAgendamento() {
		return dataAgendamento;
	}

	public void setDataAgendamento(LocalDate dataAgendamento) {
		this.dataAgendamento = dataAgendamento;
	}

	public LocalTime getHoraInicioAgendamento() {
		return horaInicioAgendamento;
	}

	public void setHoraInicioAgendamento(LocalTime horaInicioAgendamento) {
		this.horaInicioAgendamento = horaInicioAgendamento;
	}

	public LocalTime getHoraFimAgendamento() {
		return horaFimAgendamento;
	}

	public void setHoraFimAgendamento(LocalTime horaFimAgendamento) {
		this.horaFimAgendamento = horaFimAgendamento;
	}

	public String getStatusAgendamento() {
		return statusAgendamento;
	}

	public void setStatusAgendamento(String statusAgendamento) {
		this.statusAgendamento = statusAgendamento;
	}

	public String getObservacoesAgendamento() {
		return observacoesAgendamento;
	}

	public void setObservacoesAgendamento(String observacoesAgendamento) {
		this.observacoesAgendamento = observacoesAgendamento;
	}

	public LocalDateTime getDataCriacaoAgendamento() {
		return dataCriacaoAgendamento;
	}

	public void setDataCriacaoAgendamento(LocalDateTime dataCriacaoAgendamento) {
		this.dataCriacaoAgendamento = dataCriacaoAgendamento;
	}

	public LocalDateTime getCreatedAtAgendamento() {
		return createdAtAgendamento;
	}

	public void setCreatedAtAgendamento(LocalDateTime createdAtAgendamento) {
		this.createdAtAgendamento = createdAtAgendamento;
	}

	public LocalDateTime getUpdatedAtAgendamento() {
		return updatedAtAgendamento;
	}

	public void setUpdatedAtAgendamento(LocalDateTime updatedAtAgendamento) {
		this.updatedAtAgendamento = updatedAtAgendamento;
	}
	
	@Override
	public String toString() {
		return "Agendamento [ID=" + idAgendamento + 
			   ", Data=" + dataAgendamento + ", Hora=" + horaInicioAgendamento + 
			   ", Barbeiro ID=" + getIdBarbeiro() + ", Cliente ID=" + getIdCliente() + 
			   ", Status=" + statusAgendamento + "]";
	}
}
