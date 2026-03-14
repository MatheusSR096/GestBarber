package br.com.gestaobarbearia.model;

import java.time.LocalDateTime;

public class Cliente {
	private int idCliente;
	private String nomeCliente;
	private String telefoneCliente;
	private String emailCliente;
	private String senhaCliente;
	private boolean ativoCliente; 
	private LocalDateTime createdAtCliente;
	private LocalDateTime updatedAtCliente;
	
	public Cliente() {} 
	
	public Cliente(int idCliente, String nomeCliente, String telefoneCliente, 
			String emailCliente, String senhaCliente, boolean ativoCliente,
			LocalDateTime createdAtCliente, LocalDateTime updatedAtCliente
		) {
		super();
		this.idCliente = idCliente;
		this.nomeCliente = nomeCliente;
		this.telefoneCliente = telefoneCliente;
		this.emailCliente = emailCliente;
		this.senhaCliente = senhaCliente;
		this.ativoCliente = ativoCliente;
		this.createdAtCliente = createdAtCliente;
		this.updatedAtCliente = updatedAtCliente;
	}
	
	public Cliente(String nomeCliente, String telefoneCliente, 
			String emailCliente, String senhaCliente, boolean ativoCliente,
			LocalDateTime createdAtCliente, LocalDateTime updatedAtCliente
		) {
		super();
		this.nomeCliente = nomeCliente;
		this.telefoneCliente = telefoneCliente;
		this.emailCliente = emailCliente;
		this.senhaCliente = senhaCliente;
		this.ativoCliente = ativoCliente;
		this.createdAtCliente = createdAtCliente;
		this.updatedAtCliente = updatedAtCliente;
	}
	
	// Getters e Setters
	public int getIdCliente() {
		return idCliente;
	}

	public void setIdCliente(int idCliente) {
		this.idCliente = idCliente;
	}

	public String getNomeCliente() {
		return nomeCliente;
	}

	public void setNomeCliente(String nomeCliente) {
		this.nomeCliente = nomeCliente;
	}

	public String getTelefoneCliente() {
		return telefoneCliente;
	}

	public void setTelefoneCliente(String telefoneCliente) {
		this.telefoneCliente = telefoneCliente;
	}

	public String getEmailCliente() {
		return emailCliente;
	}

	public void setEmailCliente(String emailCliente) {
		this.emailCliente = emailCliente;
	}

	public String getSenhaCliente() {
		return senhaCliente;
	}

	public void setSenhaCliente(String senhaCliente) {
		this.senhaCliente = senhaCliente;
	}

	public boolean isAtivoCliente() {
		return ativoCliente;
	}

	public void setAtivoCliente(boolean ativoCliente) { 
		this.ativoCliente = ativoCliente;
	}

	public LocalDateTime getCreatedAtCliente() {
		return createdAtCliente;
	}

	public void setCreatedAtCliente(LocalDateTime createdAtCliente) {
		this.createdAtCliente = createdAtCliente;
	}

	public LocalDateTime getUpdatedAtCliente() {
		return updatedAtCliente;
	}

	public void setUpdatedAtCliente(LocalDateTime updatedAtCliente) {
		this.updatedAtCliente = updatedAtCliente;
	}
	
	@Override
	public String toString() {
		return "Cliente [ID=" + idCliente + ", Nome=" + nomeCliente + ", Telefone=" + telefoneCliente
				+ ", Email=" + emailCliente + ", Ativo=" + ativoCliente + "]";
	}
}
