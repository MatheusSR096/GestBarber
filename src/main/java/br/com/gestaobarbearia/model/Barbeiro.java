package br.com.gestaobarbearia.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Barbeiro {
	private int idBarbeiro;
	private String nomeBarbeiro;
	private String telefoneBarbeiro;
	private String emailBarbeiro;
	private String senhaBarbeiro;
	private LocalDate dataAdmissaoBarbeiro;
	private float salarioBaseBarbeiro;
	private float comissaoPercentualBarbeiro; 
	private boolean ehDonoBarbeiro;
	private boolean ativoBarbeiro; 
	private LocalDateTime createdAtBarbeiro;
	private LocalDateTime updatedAtBarbeiro;
	
	public Barbeiro() {} 
	
	public Barbeiro( 
			int idBarbeiro, String nomeBarbeiro, String telefoneBarbeiro,
			String emailBarbeiro, String senhaBarbeiro, LocalDate dataAdmissaoBarbeiro,
			float salarioBaseBarbeiro, float comissaoPercentualBarbeiro, boolean ehDonoBarbeiro,
			boolean ativoBarbeiro, LocalDateTime createdAtBarbeiro, LocalDateTime updatedAtBarbeiro
		) {
		super();
		this.idBarbeiro = idBarbeiro;
		this.nomeBarbeiro = nomeBarbeiro;
		this.telefoneBarbeiro = telefoneBarbeiro;
		this.emailBarbeiro = emailBarbeiro;
		this.senhaBarbeiro = senhaBarbeiro;
		this.dataAdmissaoBarbeiro = dataAdmissaoBarbeiro;
		this.salarioBaseBarbeiro = salarioBaseBarbeiro;
		this.comissaoPercentualBarbeiro = comissaoPercentualBarbeiro;
		this.ehDonoBarbeiro = ehDonoBarbeiro;
		this.ativoBarbeiro = ativoBarbeiro; 
		this.createdAtBarbeiro = createdAtBarbeiro;
		this.updatedAtBarbeiro = updatedAtBarbeiro;
	}
	
	public Barbeiro( 
			String nomeBarbeiro, String telefoneBarbeiro,
			String emailBarbeiro, String senhaBarbeiro, LocalDate dataAdmissaoBarbeiro,
			float salarioBaseBarbeiro, float comissaoPercentualBarbeiro, boolean ehDonoBarbeiro,
			boolean ativoBarbeiro, LocalDateTime createdAtBarbeiro, LocalDateTime updatedAtBarbeiro
		) {
		super();
		this.nomeBarbeiro = nomeBarbeiro;
		this.telefoneBarbeiro = telefoneBarbeiro;
		this.emailBarbeiro = emailBarbeiro;
		this.senhaBarbeiro = senhaBarbeiro;
		this.dataAdmissaoBarbeiro = dataAdmissaoBarbeiro;
		this.salarioBaseBarbeiro = salarioBaseBarbeiro;
		this.comissaoPercentualBarbeiro = comissaoPercentualBarbeiro;
		this.ehDonoBarbeiro = ehDonoBarbeiro;
		this.ativoBarbeiro = ativoBarbeiro; 
		this.createdAtBarbeiro = createdAtBarbeiro;
		this.updatedAtBarbeiro = updatedAtBarbeiro;
	}
	
	//Getters e Setters
	public int getIdBarbeiro() {
		return idBarbeiro;
	}

	public void setIdBarbeiro(int idBarbeiro) {
		this.idBarbeiro = idBarbeiro;
	}

	public String getNomeBarbeiro() {
		return nomeBarbeiro;
	}

	public void setNomeBarbeiro(String nomeBarbeiro) {
		this.nomeBarbeiro = nomeBarbeiro;
	}

	public String getTelefoneBarbeiro() {
		return telefoneBarbeiro;
	}

	public void setTelefoneBarbeiro(String telefoneBarbeiro) {
		this.telefoneBarbeiro = telefoneBarbeiro;
	}

	public String getEmailBarbeiro() {
		return emailBarbeiro;
	}

	public void setEmailBarbeiro(String emailBarbeiro) {
		this.emailBarbeiro = emailBarbeiro;
	}

	public String getSenhaBarbeiro() {
		return senhaBarbeiro;
	}

	public void setSenhaBarbeiro(String senhaBarbeiro) {
		this.senhaBarbeiro = senhaBarbeiro;
	}

	public LocalDate getDataAdmissaoBarbeiro() {
		return dataAdmissaoBarbeiro;
	}

	public void setDataAdmissaoBarbeiro(LocalDate dataAdmissaoBarbeiro) {
		this.dataAdmissaoBarbeiro = dataAdmissaoBarbeiro;
	}

	public float getSalarioBaseBarbeiro() {
		return salarioBaseBarbeiro;
	}

	public void setSalarioBaseBarbeiro(float salarioBaseBarbeiro) {
		this.salarioBaseBarbeiro = salarioBaseBarbeiro;
	}

	public float getComissaoPercentualBarbeiro() { 
		return comissaoPercentualBarbeiro;
	}

	public void setComissaoPercentualBarbeiro(float comissaoPercentualBarbeiro) { 
		this.comissaoPercentualBarbeiro = comissaoPercentualBarbeiro;
	}

	public boolean isEhDonoBarbeiro() {
		return ehDonoBarbeiro;
	}

	public void setEhDonoBarbeiro(boolean ehDonoBarbeiro) {
		this.ehDonoBarbeiro = ehDonoBarbeiro;
	}

	public boolean isAtivoBarbeiro() { 
		return ativoBarbeiro;
	}

	public void setAtivoBarbeiro(boolean ativoBarbeiro) { 
		this.ativoBarbeiro = ativoBarbeiro;
	}

	public LocalDateTime getCreatedAtBarbeiro() {
		return createdAtBarbeiro;
	}

	public void setCreatedAtBarbeiro(LocalDateTime createdAtBarbeiro) {
		this.createdAtBarbeiro = createdAtBarbeiro;
	}

	public LocalDateTime getUpdatedAtBarbeiro() {
		return updatedAtBarbeiro;
	}

	public void setUpdatedAtBarbeiro(LocalDateTime updatedAtBarbeiro) {
		this.updatedAtBarbeiro = updatedAtBarbeiro;
	}
	
	@Override
	public String toString() {
		return "Barbeiro [ID=" + idBarbeiro + ", Nome=" + nomeBarbeiro + ", Email=" + emailBarbeiro
				+ ", Dono=" + ehDonoBarbeiro + ", Ativo=" + ativoBarbeiro + ", Comissão=" + comissaoPercentualBarbeiro + "%]";
	}
}
