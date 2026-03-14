package br.com.gestaobarbearia.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class BloqueioHorario {
	private int idBloqueioHorario;
	private Barbeiro barbeiro; // FK
	private LocalDate dataBloqueioHorario;
	private LocalTime horaInicioBloqueioHorario;
	private LocalTime horaFimBloqueioHorario;
	
	public BloqueioHorario() {} 
	
	public BloqueioHorario(int idBloqueioHorario, Barbeiro barbeiro, LocalDate dataBloqueioHorario, 
			LocalTime horaInicioBloqueioHorario, LocalTime horaFimBloqueioHorario
		) {
		super();
		this.idBloqueioHorario = idBloqueioHorario;
		this.barbeiro = barbeiro;
		this.dataBloqueioHorario = dataBloqueioHorario;
		this.horaInicioBloqueioHorario = horaInicioBloqueioHorario;
		this.horaFimBloqueioHorario = horaFimBloqueioHorario;
	}
	
	public BloqueioHorario(LocalDate dataBloqueioHorario, LocalTime horaInicioBloqueioHorario, 
			LocalTime horaFimBloqueioHorario) {
		super();
		this.dataBloqueioHorario = dataBloqueioHorario;
		this.horaInicioBloqueioHorario = horaInicioBloqueioHorario;
		this.horaFimBloqueioHorario = horaFimBloqueioHorario;
	}

	// Getters e Setters
	public int getIdBloqueioHorario() {
		return idBloqueioHorario;
	}

	public void setIdBloqueioHorario(int idBloqueioHorario) {
		this.idBloqueioHorario = idBloqueioHorario;
	}

	public Barbeiro getBarbeiro() { 
		return barbeiro;
	}

	public void setBarbeiro(Barbeiro barbeiro) { 
		this.barbeiro = barbeiro;
	}
	
	public int getIdBarbeiro() { 
		return barbeiro != null ? barbeiro.getIdBarbeiro() : 0;
	}

	public LocalDate getDataBloqueioHorario() {
		return dataBloqueioHorario;
	}

	public void setDataBloqueioHorario(LocalDate dataBloqueioHorario) {
		this.dataBloqueioHorario = dataBloqueioHorario;
	}

	public LocalTime getHoraInicioBloqueioHorario() {
		return horaInicioBloqueioHorario;
	}

	public void setHoraInicioBloqueioHorario(LocalTime horaInicioBloqueioHorario) {
		this.horaInicioBloqueioHorario = horaInicioBloqueioHorario;
	}

	public LocalTime getHoraFimBloqueioHorario() {
		return horaFimBloqueioHorario;
	}

	public void setHoraFimBloqueioHorario(LocalTime horaFimBloqueioHorario) {
		this.horaFimBloqueioHorario = horaFimBloqueioHorario;
	}

	@Override
	public String toString() {
		return "BloqueioHorario [ID=" + idBloqueioHorario + ", Barbeiro ID=" + getIdBarbeiro() 
				+ ", Data=" + dataBloqueioHorario + ", Início=" + horaInicioBloqueioHorario 
				+ ", Fim=" + horaFimBloqueioHorario + "]";
	}
}
