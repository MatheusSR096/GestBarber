package br.com.gestaobarbearia.model;

import java.time.LocalTime;

public class Horario {

    private int idHorario;
    private Barbeiro barbeiro; // FK
    private String diaSemanaHorario;
    private LocalTime horaInicioHorario;
    private LocalTime horaFimHorario;
    private boolean ativoHorario; 

    public Horario() {} 

    public Horario(int idHorario, Barbeiro barbeiro, String diaSemanaHorario, 
                   LocalTime horaInicioHorario, LocalTime horaFimHorario, 
                   boolean ativoHorario 
        ) {
    	super();
        this.idHorario = idHorario;
        this.barbeiro = barbeiro;
        this.diaSemanaHorario = diaSemanaHorario;
        this.horaInicioHorario = horaInicioHorario;
        this.horaFimHorario = horaFimHorario;
        this.ativoHorario = ativoHorario;
    }

    public Horario(Barbeiro barbeiro, String diaSemanaHorario,
                   LocalTime horaInicioHorario, LocalTime horaFimHorario,
                   boolean ativoHorario 
        ) {
    	super();
        this.barbeiro = barbeiro;
        this.diaSemanaHorario = diaSemanaHorario;
        this.horaInicioHorario = horaInicioHorario;
        this.horaFimHorario = horaFimHorario;
        this.ativoHorario = ativoHorario;
    }

    // --- Getters e Setters ---
    public int getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(int idHorario) {
        this.idHorario = idHorario;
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

    public String getDiaSemanaHorario() {
        return diaSemanaHorario;
    }

    public void setDiaSemanaHorario(String diaSemanaHorario) {
        this.diaSemanaHorario = diaSemanaHorario;
    }

    public LocalTime getHoraInicioHorario() {
        return horaInicioHorario;
    }

    public void setHoraInicioHorario(LocalTime horaInicioHorario) {
        this.horaInicioHorario = horaInicioHorario;
    }

    public LocalTime getHoraFimHorario() {
        return horaFimHorario;
    }

    public void setHoraFimHorario(LocalTime horaFimHorario) {
        this.horaFimHorario = horaFimHorario;
    }

    public boolean isAtivoHorario() { 
        return ativoHorario;
    }

    public void setAtivoHorario(boolean ativoHorario) {
        this.ativoHorario = ativoHorario;
    }
    
	@Override
	public String toString() {
		return "Horario [ID=" + idHorario + ", Barbeiro ID=" + getIdBarbeiro() + ", Dia=" + diaSemanaHorario 
				+ ", Início=" + horaInicioHorario + ", Fim=" + horaFimHorario + ", Ativo=" + ativoHorario + "]";
	}
}