package br.com.gestaobarbearia.model;

public class ItemVenda {
	private Venda venda; // FK
	private Produto produto; // FK
	private Servico servico; // FK 
	private int quantidadeItemVenda;
	private float valorUnitarioItemVenda;

	// Construtor padrão
	public ItemVenda() {}

	// Construtor completo
	public ItemVenda(Venda venda, Produto produto, Servico servico, int quantidadeItemVenda, float valorUnitarioItemVenda) {
		this.venda = venda;
		this.produto = produto;
		this.servico = servico;
		this.quantidadeItemVenda = quantidadeItemVenda;
		this.valorUnitarioItemVenda = valorUnitarioItemVenda;
	}
    
    // Construtor simplificado 
	public ItemVenda(int quantidadeItemVenda, float valorUnitarioItemVenda) {
		this.quantidadeItemVenda = quantidadeItemVenda;
		this.valorUnitarioItemVenda = valorUnitarioItemVenda;
	}

	// --- Getters e Setters ---
	public Venda getVenda() {
		return venda;
	}

	public void setVenda(Venda venda) {
		this.venda = venda;
	}

	public Produto getProduto() {
		return produto;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}

	public Servico getServico() {
		return servico;
	}

	public void setServico(Servico servico) {
		this.servico = servico;
	}

	public int getQuantidadeItemVenda() {
		return quantidadeItemVenda;
	}

	public void setQuantidadeItemVenda(int quantidadeItemVenda) {
		this.quantidadeItemVenda = quantidadeItemVenda;
	}

	public float getValorUnitarioItemVenda() {
		return valorUnitarioItemVenda;
	}

	public void setValorUnitarioItemVenda(float valorUnitarioItemVenda) {
		this.valorUnitarioItemVenda = valorUnitarioItemVenda;
	}
	
	public float calcularSubtotal() {
		return this.quantidadeItemVenda * this.valorUnitarioItemVenda;
	}
	
	@Override
	public String toString() {
		String nomeItem = (produto != null) ? produto.getNomeProduto() : (servico != null) ? servico.getNomeServico() : "N/A";
		
		return "ItemVenda [Item=" + nomeItem + 
		       ", Qtd=" + quantidadeItemVenda + ", Valor Unitário=" + valorUnitarioItemVenda + 
		       ", Subtotal=" + calcularSubtotal() + "]";
	}
	
}
