package br.com.gestaobarbearia.model;

import java.time.LocalDateTime;

public class MovimentacaoEstoque {
	private int idMovimentacaoEstoque;
	private Produto produto; 
	private String tipoMovimentacaoEstoque;
	private int quantidadeMovimentacaoEstoque;
	private String motivoMovimentacaoEstoque;
	private LocalDateTime dataMovimentacaoEstoque;
	
	public MovimentacaoEstoque() {} 
	
	public MovimentacaoEstoque(int idMovimentacaoEstoque, Produto produto, String tipoMovimentacaoEstoque, // Construtor completo
			int quantidadeMovimentacaoEstoque, String motivoMovimentacaoEstoque, LocalDateTime dataMovimentacaoEstoque) {
		
		this.idMovimentacaoEstoque = idMovimentacaoEstoque;
		this.produto = produto; 
		this.tipoMovimentacaoEstoque = tipoMovimentacaoEstoque;
		this.quantidadeMovimentacaoEstoque = quantidadeMovimentacaoEstoque;
		this.motivoMovimentacaoEstoque = motivoMovimentacaoEstoque;
		this.dataMovimentacaoEstoque = dataMovimentacaoEstoque;
	}

	public MovimentacaoEstoque(String tipoMovimentacaoEstoque, String motivoMovimentacaoEstoque, // Construtor simplificado
			LocalDateTime dataMovimentacaoEstoque) {
		super();
		this.tipoMovimentacaoEstoque = tipoMovimentacaoEstoque;
		this.motivoMovimentacaoEstoque = motivoMovimentacaoEstoque;
		this.dataMovimentacaoEstoque = dataMovimentacaoEstoque;
	}

	// --- Getters e Setters ---
	public int getIdMovimentacaoEstoque() {
		return idMovimentacaoEstoque;
	}

	public void setIdMovimentacaoEstoque(int idMovimentacaoEstoque) {
		this.idMovimentacaoEstoque = idMovimentacaoEstoque;
	}

	public Produto getProduto() { 
		return produto;
	}

	public void setProduto(Produto produto) { 
		this.produto = produto;
	}

	public String getTipoMovimentacaoEstoque() {
		return tipoMovimentacaoEstoque;
	}

	public void setTipoMovimentacaoEstoque(String tipoMovimentacaoEstoque) {
		this.tipoMovimentacaoEstoque = tipoMovimentacaoEstoque;
	}

	public int getQuantidadeMovimentacaoEstoque() {
		return quantidadeMovimentacaoEstoque;
	}

	public void setQuantidadeMovimentacaoEstoque(int quantidadeMovimentacaoEstoque) {
		this.quantidadeMovimentacaoEstoque = quantidadeMovimentacaoEstoque;
	}

	public String getMotivoMovimentacaoEstoque() {
		return motivoMovimentacaoEstoque;
	}

	public void setMotivoMovimentacaoEstoque(String motivoMovimentacaoEstoque) {
		this.motivoMovimentacaoEstoque = motivoMovimentacaoEstoque;
	}

	public LocalDateTime getDataMovimentacaoEstoque() {
		return dataMovimentacaoEstoque;
	}

	public void setDataMovimentacaoEstoque(LocalDateTime dataMovimentacaoEstoque) {
		this.dataMovimentacaoEstoque = dataMovimentacaoEstoque;
	}
	
	@Override
	public String toString() {
		return "MovimentacaoEstoque [ID=" + idMovimentacaoEstoque + ", Produto=" 
				+ (produto != null ? "ID: " + produto.getIdProduto() : "N/A") 
				+ ", Tipo=" + tipoMovimentacaoEstoque + ", Qtd=" + quantidadeMovimentacaoEstoque
				+ ", Motivo=" + motivoMovimentacaoEstoque
				+ ", Data=" + dataMovimentacaoEstoque + "]";
	}
}
