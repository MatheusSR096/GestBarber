package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.BloqueioHorarioDAO;
import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.model.BloqueioHorario;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet("/BloqueioHorarioController")
public class BloqueioHorarioController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BloqueioHorarioDAO bloqueioHorarioDAO;

    public void init() throws ServletException {
        try {
            bloqueioHorarioDAO = new BloqueioHorarioDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar BloqueioHorarioDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarBloqueios(request, response);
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
                    adicionarBloqueio(request, response);
                    break;
                case "editar":
                    editarBloqueio(request, response);
                    break;
                case "deletar":
                    deletarBloqueio(request, response);
                    break;
                default:
                    listarBloqueios(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarBloqueio(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idBarbeiro = Integer.parseInt(request.getParameter("id_barbeiro"));
        boolean recorrente = request.getParameter("recorrente") != null;
        LocalDate data = recorrente ? null : parseDate(request.getParameter("data"));
        LocalTime horaInicio = LocalTime.parse(request.getParameter("hora_inicio"));
        LocalTime horaFim = LocalTime.parse(request.getParameter("hora_fim"));

        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(idBarbeiro);

        BloqueioHorario bloqueio = new BloqueioHorario();
        bloqueio.setBarbeiro(barbeiro);
        bloqueio.setDataBloqueioHorario(data);
        bloqueio.setHoraInicioBloqueioHorario(horaInicio);
        bloqueio.setHoraFimBloqueioHorario(horaFim);
        
        bloqueioHorarioDAO.adicionarBloqueioHorario(bloqueio);
        
        response.sendRedirect("horarios_dono.jsp");
    }

    private void editarBloqueio(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        int idBarbeiro = Integer.parseInt(request.getParameter("id_barbeiro"));
        boolean recorrente = request.getParameter("recorrente") != null;
        LocalDate data = recorrente ? null : parseDate(request.getParameter("data"));
        LocalTime horaInicio = LocalTime.parse(request.getParameter("hora_inicio"));
        LocalTime horaFim = LocalTime.parse(request.getParameter("hora_fim"));

        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(idBarbeiro);

        BloqueioHorario bloqueio = new BloqueioHorario();
        bloqueio.setIdBloqueioHorario(id);
        bloqueio.setBarbeiro(barbeiro);
        bloqueio.setDataBloqueioHorario(data);
        bloqueio.setHoraInicioBloqueioHorario(horaInicio);
        bloqueio.setHoraFimBloqueioHorario(horaFim);

        bloqueioHorarioDAO.atualizarBloqueioHorario(bloqueio);
        response.sendRedirect("horarios_dono.jsp");
    }

    private void deletarBloqueio(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        bloqueioHorarioDAO.excluirBloqueioHorario(id);
        response.sendRedirect("horarios_dono.jsp");
    }

    private void listarBloqueios(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<BloqueioHorario> listaBloqueios = bloqueioHorarioDAO.listarBloqueios();
        request.setAttribute("listaBloqueios", listaBloqueios);
        RequestDispatcher dispatcher = request.getRequestDispatcher("horarios_dono.jsp");
        dispatcher.forward(request, response);
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            try {
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return LocalDate.parse(value, formatter);
            } catch (Exception ignored) {
                return null;
            }
        }
    }
}
