package br.com.gestaobarbearia.model;

import java.time.LocalDateTime;

public class Venda {
	private int idVenda;
	private String formaPagamentoVenda; 
	private String categoriaVenda; 
	private String observacoesVenda;
	private LocalDateTime createdAtVenda;
	private LocalDateTime updatedAtVenda;
	
	public Venda() {} 

	public Venda(int idVenda, String formaPagamentoVenda, String categoriaVenda,
			String observacoesVenda, LocalDateTime createdAtVenda, LocalDateTime updatedAtVenda) {
		super();
		this.idVenda = idVenda;
		this.formaPagamentoVenda = formaPagamentoVenda;
		this.categoriaVenda = categoriaVenda;
		this.observacoesVenda = observacoesVenda;
		this.createdAtVenda = createdAtVenda;
		this.updatedAtVenda = updatedAtVenda;
	}

	public Venda(String formaPagamentoVenda, String categoriaVenda,
			String observacoesVenda, LocalDateTime createdAtVenda, LocalDateTime updatedAtVenda) {
		super();
		this.formaPagamentoVenda = formaPagamentoVenda;
		this.categoriaVenda = categoriaVenda;
		this.observacoesVenda = observacoesVenda;
		this.createdAtVenda = createdAtVenda;
		this.updatedAtVenda = updatedAtVenda;
	}

	// --- Getters e Setters ---
	public int getIdVenda() {
		return idVenda;
	}

	public void setIdVenda(int idVenda) {
		this.idVenda = idVenda;
	}

	public String getFormaPagamentoVenda() { 
		return formaPagamentoVenda;
	}

	public void setFormaPagamentoVenda(String formaPagamentoVenda) { 
		this.formaPagamentoVenda = formaPagamentoVenda;
	}

	public String getCategoriaVenda() { 
		return categoriaVenda;
	}

	public void setCategoriaVenda(String categoriaVenda) { 
		this.categoriaVenda = categoriaVenda;
	}

	public String getObservacoesVenda() {
		return observacoesVenda;
	}

	public void setObservacoesVenda(String observacoesVenda) {
		this.observacoesVenda = observacoesVenda;
	}

	public LocalDateTime getCreatedAtVenda() {
		return createdAtVenda;
	}

	public void setCreatedAtVenda(LocalDateTime createdAtVenda) {
		this.createdAtVenda = createdAtVenda;
	}

	public LocalDateTime getUpdatedAtVenda() {
		return updatedAtVenda;
	}

	public void setUpdatedAtVenda(LocalDateTime updatedAtVenda) {
		this.updatedAtVenda = updatedAtVenda;
	}
	
	@Override
	public String toString() {
		return "Venda [ID=" + idVenda + ", Categoria=" + categoriaVenda
				+ ", Pagamento=" + formaPagamentoVenda + "]";
	}
}
