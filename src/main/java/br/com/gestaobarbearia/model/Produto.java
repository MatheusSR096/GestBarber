package br.com.gestaobarbearia.model;

import java.time.LocalDateTime;

public class Produto {
	private int idProduto;
	private String nomeProduto;
	private String descricaoProduto; 
	private String tipoProduto;
	private float precoCustoProduto;
	private float precoVendaProduto;
	private int estoqueMinimoProduto;
	private int estoqueAtualProduto;
	private LocalDateTime createdAtProduto; 
	private LocalDateTime updatedAtProduto;
	
	public Produto() {} 

	public Produto(int idProduto, String nomeProduto, String descricaoProduto, String tipoProduto,
			float precoCustoProduto, float precoVendaProduto, int estoqueMinimoProduto, int estoqueAtualProduto,
			LocalDateTime createdAtProduto, LocalDateTime updatedAtProduto) {
		super();
		this.idProduto = idProduto;
		this.nomeProduto = nomeProduto;
		this.descricaoProduto = descricaoProduto;
		this.tipoProduto = tipoProduto;
		this.precoCustoProduto = precoCustoProduto;
		this.precoVendaProduto = precoVendaProduto;
		this.estoqueMinimoProduto = estoqueMinimoProduto;
		this.estoqueAtualProduto = estoqueAtualProduto;
		this.createdAtProduto = createdAtProduto;
		this.updatedAtProduto = updatedAtProduto;
	}

	public Produto(String nomeProduto, String descricaoProduto, String tipoProduto, float precoCustoProduto, // Construtor sem ID
			float precoVendaProduto, int estoqueMinimoProduto, int estoqueAtualProduto, LocalDateTime createdAtProduto,
			LocalDateTime updatedAtProduto) {
		super();
		this.nomeProduto = nomeProduto;
		this.descricaoProduto = descricaoProduto;
		this.tipoProduto = tipoProduto;
		this.precoCustoProduto = precoCustoProduto;
		this.precoVendaProduto = precoVendaProduto;
		this.estoqueMinimoProduto = estoqueMinimoProduto;
		this.estoqueAtualProduto = estoqueAtualProduto;
		this.createdAtProduto = createdAtProduto;
		this.updatedAtProduto = updatedAtProduto;
	}

	// --- Getters e Setters ---
	public int getIdProduto() {
		return idProduto;
	}

	public void setIdProduto(int idProduto) {
		this.idProduto = idProduto;
	}

	public String getNomeProduto() {
		return nomeProduto;
	}

	public void setNomeProduto(String nomeProduto) {
		this.nomeProduto = nomeProduto;
	}

	public String getDescricaoProduto() { 
		return descricaoProduto;
	}

	public void setDescricaoProduto(String descricaoProduto) { 
		this.descricaoProduto = descricaoProduto;
	}

	public String getTipoProduto() {
		return tipoProduto;
	}

	public void setTipoProduto(String tipoProduto) {
		this.tipoProduto = tipoProduto;
	}

	public float getPrecoCustoProduto() {
		return precoCustoProduto;
	}

	public void setPrecoCustoProduto(float precoCustoProduto) {
		this.precoCustoProduto = precoCustoProduto;
	}

	public float getPrecoVendaProduto() {
		return precoVendaProduto;
	}

	public void setPrecoVendaProduto(float precoVendaProduto) {
		this.precoVendaProduto = precoVendaProduto;
	}

	public int getEstoqueMinimoProduto() {
		return estoqueMinimoProduto;
	}

	public void setEstoqueMinimoProduto(int estoqueMinimoProduto) {
		this.estoqueMinimoProduto = estoqueMinimoProduto;
	}

	public int getEstoqueAtualProduto() {
		return estoqueAtualProduto;
	}

	public void setEstoqueAtualProduto(int estoqueAtualProduto) {
		this.estoqueAtualProduto = estoqueAtualProduto;
	}

	public LocalDateTime getCreatedAtProduto() { 
		return createdAtProduto;
	}

	public void setCreatedAtProduto(LocalDateTime createdAtProduto) { 
		this.createdAtProduto = createdAtProduto;
	}

	public LocalDateTime getUpdatedAtProduto() {
		return updatedAtProduto;
	}

	public void setUpdatedAtProduto(LocalDateTime updatedAtProduto) {
		this.updatedAtProduto = updatedAtProduto;
	}
	
	@Override
	public String toString() {
		return "Produto [ID=" + idProduto + ", Nome=" + nomeProduto + ", Tipo=" + tipoProduto + 
			   ", Preço Custo=" + precoCustoProduto + ", Preço Venda=" + precoVendaProduto + 
			   ", Estoque Atual=" + estoqueAtualProduto + "]";
	}
}
