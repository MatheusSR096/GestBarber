package br.com.gestaobarbearia.model;

import java.time.LocalDateTime;

public class Servico {
	private int idServico;
	private String nomeServico;
	private String descricaoServico; 
	private int duracaoMinutosServico; 
	private float precoServico;
	private boolean ativoServico;
	private LocalDateTime createdAtServico;
	private LocalDateTime updatedAtServico; 
	
	public Servico() {} 

	public Servico(int idServico, String nomeServico, String descricaoServico, int duracaoMinutosServico, 
			float precoServico, boolean ativoServico, LocalDateTime createdAtServico, LocalDateTime updatedAtServico) {
		super();
		this.idServico = idServico;
		this.nomeServico = nomeServico;
		this.descricaoServico = descricaoServico;
		this.duracaoMinutosServico = duracaoMinutosServico;
		this.precoServico = precoServico;
		this.ativoServico = ativoServico;
		this.createdAtServico = createdAtServico;
		this.updatedAtServico = updatedAtServico;
	}

	public Servico(String nomeServico, String descricaoServico, int duracaoMinutosServico, float precoServico, 
			boolean ativoServico, LocalDateTime createdAtServico, LocalDateTime updatedAtServico) {
		super();
		this.nomeServico = nomeServico;
		this.descricaoServico = descricaoServico;
		this.duracaoMinutosServico = duracaoMinutosServico;
		this.precoServico = precoServico;
		this.ativoServico = ativoServico;
		this.createdAtServico = createdAtServico;
		this.updatedAtServico = updatedAtServico;
	}

	// --- Getters e Setters ---
	public int getIdServico() {
		return idServico;
	}

	public void setIdServico(int idServico) {
		this.idServico = idServico;
	}

	public String getNomeServico() {
		return nomeServico;
	}

	public void setNomeServico(String nomeServico) {
		this.nomeServico = nomeServico;
	}

	public String getDescricaoServico() { 
		return descricaoServico;
	}

	public void setDescricaoServico(String descricaoServico) { 
		this.descricaoServico = descricaoServico;
	}

	public int getDuracaoMinutosServico() { 
		return duracaoMinutosServico;
	}

	public void setDuracaoMinutosServico(int duracaoMinutosServico) { 
		this.duracaoMinutosServico = duracaoMinutosServico;
	}

	public float getPrecoServico() {
		return precoServico;
	}

	public void setPrecoServico(float precoServico) {
		this.precoServico = precoServico;
	}

	public boolean isAtivoServico() {
		return ativoServico;
	}

	public void setAtivoServico(boolean ativoServico) {
		this.ativoServico = ativoServico;
	}

	public LocalDateTime getCreatedAtServico() {
		return createdAtServico;
	}

	public void setCreatedAtServico(LocalDateTime createdAtServico) {
		this.createdAtServico = createdAtServico;
	}

	public LocalDateTime getUpdatedAtServico() { 
		return updatedAtServico;
	}

	public void setUpdatedAtServico(LocalDateTime updatedAtServico) { 
		this.updatedAtServico = updatedAtServico;
	}
	
	@Override
	public String toString() {
		return "Servico [ID=" + idServico + ", Nome=" + nomeServico + 
			   ", Duração=" + duracaoMinutosServico + "min, Preço=" + precoServico + 
			   ", Ativo=" + ativoServico + "]";
	}
}