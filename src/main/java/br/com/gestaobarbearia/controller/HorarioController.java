package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.HorarioDAO;
import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.model.Horario;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

@WebServlet("/HorarioLegacyController")
public class HorarioController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private HorarioDAO horarioDAO;

    public void init() throws ServletException {
        try {
            horarioDAO = new HorarioDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar HorarioDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarHorarios(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if (action == null) {
                action = "listar";
            }
            switch (action) {
                case "adicionar":
                    adicionarHorario(request, response);
                    break;
                case "deletar":
                    deletarHorario(request, response);
                    break;
                default:
                    listarHorarios(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarHorario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idBarbeiro = Integer.parseInt(request.getParameter("id_barbeiro"));
        LocalTime horaInicio = LocalTime.parse(request.getParameter("hora_inicio"));
        LocalTime horaFim = LocalTime.parse(request.getParameter("hora_fim"));
        boolean ativo = Boolean.parseBoolean(request.getParameter("ativo"));

        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(idBarbeiro);

        String[] diasSemana = request.getParameterValues("diasSemana");
        if (diasSemana != null && diasSemana.length > 0) {
            for (String dia : diasSemana) {
                Horario horario = new Horario();
                horario.setBarbeiro(barbeiro);
                horario.setDiaSemanaHorario(dia);
                horario.setHoraInicioHorario(horaInicio);
                horario.setHoraFimHorario(horaFim);
                horario.setAtivoHorario(ativo);
                horarioDAO.adicionarHorario(horario);
            }
        } else {
            String diaSemana = request.getParameter("dia_semana");
            Horario horario = new Horario();
            horario.setBarbeiro(barbeiro);
            horario.setDiaSemanaHorario(diaSemana);
            horario.setHoraInicioHorario(horaInicio);
            horario.setHoraFimHorario(horaFim);
            horario.setAtivoHorario(ativo);
            horarioDAO.adicionarHorario(horario);
        }
        
        response.sendRedirect("horarios_dono.jsp");
    }

    private void deletarHorario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        horarioDAO.ExcluirHorario(id);
        response.sendRedirect("horarios_dono.jsp");
    }

    private void listarHorarios(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Horario> listaHorarios = horarioDAO.listarHorarios();
        request.setAttribute("listaHorarios", listaHorarios);
        RequestDispatcher dispatcher = request.getRequestDispatcher("horarios_dono.jsp");
        dispatcher.forward(request, response);
    }
}
