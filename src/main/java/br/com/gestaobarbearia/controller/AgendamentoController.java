package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.AgendamentoDAO;
import br.com.gestaobarbearia.dao.AgendamentoServicoDAO;
import br.com.gestaobarbearia.dao.ServicoDAO;
import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.AgendamentoServico;
import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.model.Cliente;
import br.com.gestaobarbearia.model.Servico;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/AgendamentoLegacyController")
public class AgendamentoController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AgendamentoDAO agendamentoDAO;
    private AgendamentoServicoDAO agendamentoServicoDAO;
    private ServicoDAO servicoDAO;

    public void init() throws ServletException {
        try {
            agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
            agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
            servicoDAO = new ServicoDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar AgendamentoDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarAgendamentos(request, response);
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
                    adicionarAgendamento(request, response);
                    break;
                case "editar":
                    editarAgendamento(request, response);
                    break;
                case "deletar":
                    deletarAgendamento(request, response);
                    break;
                case "atualizarStatus":
                    atualizarStatus(request, response);
                    break;
                default:
                    listarAgendamentos(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idBarbeiro = Integer.parseInt(request.getParameter("id_barbeiro"));
        int idCliente = Integer.parseInt(request.getParameter("id_cliente"));
        LocalDate data = parseDate(request.getParameter("data"));
        LocalTime hora = LocalTime.parse(request.getParameter("hora"));
        LocalTime horaFim;
        try {
            horaFim = LocalTime.parse(request.getParameter("hora_fim"));
        } catch (Exception e) {
            horaFim = hora;
        }
        String status = request.getParameter("status");
        String observacoes = request.getParameter("observacoes");
        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(idBarbeiro);

        Cliente cliente = new Cliente();
        cliente.setIdCliente(idCliente);

        Agendamento agendamento = new Agendamento();
        agendamento.setBarbeiro(barbeiro);
        agendamento.setCliente(cliente);
        agendamento.setDataAgendamento(data);
        agendamento.setHoraInicioAgendamento(hora);
        agendamento.setHoraFimAgendamento(horaFim);
        agendamento.setStatusAgendamento(status);
        agendamento.setObservacoesAgendamento(observacoes);
        if (isPastSchedule(data, hora)) {
            response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp") + "?erro=horario_passado");
            return;
        }
        int idAgendamento = agendamentoDAO.adicionarAgendamentoRetornandoId(agendamento);
        if (idAgendamento > 0) {
            salvarServicos(idAgendamento, parseServicoIds(request));
        }
        response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp"));
    }

    private void editarAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        int idBarbeiro = Integer.parseInt(request.getParameter("id_barbeiro"));
        int idCliente = Integer.parseInt(request.getParameter("id_cliente"));
        LocalDate data = parseDate(request.getParameter("data"));
        LocalTime hora = LocalTime.parse(request.getParameter("hora"));
        LocalTime horaFim;
        try {
            horaFim = LocalTime.parse(request.getParameter("hora_fim"));
        } catch (Exception e) {
            horaFim = hora;
        }
        String status = request.getParameter("status");
        String observacoes = request.getParameter("observacoes");
        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(idBarbeiro);

        Cliente cliente = new Cliente();
        cliente.setIdCliente(idCliente);

        Agendamento agendamento = new Agendamento();
        agendamento.setIdAgendamento(id);
        agendamento.setBarbeiro(barbeiro);
        agendamento.setCliente(cliente);
        agendamento.setDataAgendamento(data);
        agendamento.setHoraInicioAgendamento(hora);
        agendamento.setHoraFimAgendamento(horaFim);
        agendamento.setStatusAgendamento(status);
        agendamento.setObservacoesAgendamento(observacoes);

        if (isPastSchedule(data, hora)) {
            response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp") + "?erro=horario_passado");
            return;
        }
        agendamentoDAO.atualizarAgendamento(agendamento);
        List<Integer> servicoIds = parseServicoIds(request);
        if (servicoIds != null) {
            agendamentoServicoDAO.deletarPorAgendamento(id);
            salvarServicos(id, servicoIds);
        }
        response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp"));
    }

    private void deletarAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        String role = (String) request.getSession().getAttribute("userRole");
        Integer sessionId = (Integer) request.getSession().getAttribute("userId");
        if ("cliente".equalsIgnoreCase(role) && sessionId != null) {
            Agendamento agendamento = agendamentoDAO.buscarAgendamentoPorId(id);
            if (agendamento == null || agendamento.getIdCliente() != sessionId) {
                response.sendRedirect(resolveRedirect(request, "agendamento_cliente.jsp"));
                return;
            }
        }
        agendamentoServicoDAO.deletarPorAgendamento(id);
        agendamentoDAO.deletarAgendamento(id);
        response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp"));
    }

    private void atualizarStatus(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        String status = request.getParameter("status");
        String role = (String) request.getSession().getAttribute("userRole");
        Integer sessionId = (Integer) request.getSession().getAttribute("userId");
        if ("cliente".equalsIgnoreCase(role)) {
            response.sendRedirect(resolveRedirect(request, "agendamento_cliente.jsp"));
            return;
        }
        Agendamento agendamento = agendamentoDAO.buscarAgendamentoPorId(id);
        if ("barbeiro".equalsIgnoreCase(role) && sessionId != null) {
            if (agendamento == null || agendamento.getIdBarbeiro() != sessionId) {
                response.sendRedirect(resolveRedirect(request, "dashboard_barbeiro.jsp"));
                return;
            }
            if (isConcluido(status) && !agendamentoConcluidoPermitido(agendamento)) {
                response.sendRedirect(resolveRedirect(request, "dashboard_barbeiro.jsp"));
                return;
            }
        }
        agendamentoDAO.atualizarStatus(id, status);
        response.sendRedirect(resolveRedirect(request, "agendamento_dono.jsp"));
    }

    private void listarAgendamentos(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Agendamento> listaAgendamentos = agendamentoDAO.listarTodosAgendamentos();
        request.setAttribute("listaAgendamentos", listaAgendamentos);
        RequestDispatcher dispatcher = request.getRequestDispatcher("agendamento_dono.jsp");
        dispatcher.forward(request, response);
    }

    private String resolveRedirect(HttpServletRequest request, String fallback) {
        String target = request.getParameter("redirect");
        if (target == null || target.trim().isEmpty()) {
            String role = (String) request.getSession().getAttribute("userRole");
            if ("cliente".equalsIgnoreCase(role)) {
                return "agendamento_cliente.jsp";
            }
            if ("barbeiro".equalsIgnoreCase(role)) {
                return "dashboard_barbeiro.jsp";
            }
            return fallback;
        }
        if ("agendamento_cliente.jsp".equals(target) || "dashboard_cliente.jsp".equals(target)
                || "agendamento_dono.jsp".equals(target) || "dashboard_dono.jsp".equals(target)
                || "dashboard_barbeiro.jsp".equals(target)) {
            return target;
        }
        return fallback;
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

    private List<Integer> parseServicoIds(HttpServletRequest request) {
        String[] values = request.getParameterValues("servicoIds");
        if (values == null || values.length == 0) {
            return new ArrayList<>();
        }
        List<Integer> ids = new ArrayList<>();
        for (String v : values) {
            if (v == null || v.trim().isEmpty()) {
                continue;
            }
            try {
                ids.add(Integer.parseInt(v.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }

    private void salvarServicos(int idAgendamento, List<Integer> servicoIds) throws Exception {
        if (servicoIds == null || servicoIds.isEmpty()) {
            return;
        }
        Agendamento agendamento = new Agendamento();
        agendamento.setIdAgendamento(idAgendamento);
        for (Integer idServico : servicoIds) {
            Servico servico = servicoDAO.buscarServicoPorId(idServico);
            if (servico == null) {
                continue;
            }
            AgendamentoServico item = new AgendamentoServico();
            item.setAgendamento(agendamento);
            item.setServico(servico);
            item.setValor(servico.getPrecoServico());
            agendamentoServicoDAO.adicionarAgendamentoServico(item);
        }
    }

    private boolean agendamentoConcluidoPermitido(Agendamento agendamento) {
        if (agendamento == null || agendamento.getDataAgendamento() == null) {
            return false;
        }
        java.time.LocalDateTime agora = java.time.LocalDateTime.now();
        java.time.LocalTime horaFim = agendamento.getHoraFimAgendamento();
        if (horaFim == null) {
            horaFim = agendamento.getHoraInicioAgendamento();
        }
        if (horaFim == null) {
            return false;
        }
        java.time.LocalDateTime fim = java.time.LocalDateTime.of(agendamento.getDataAgendamento(), horaFim);
        return !fim.isAfter(agora);
    }

    private boolean isConcluido(String status) {
        if (status == null) {
            return false;
        }
        return "Concluído".equalsIgnoreCase(status) || "Concluido".equalsIgnoreCase(status);
    }

    private boolean isPastSchedule(LocalDate data, LocalTime hora) {
        if (data == null || hora == null) {
            return true;
        }
        java.time.LocalDate hoje = java.time.LocalDate.now();
        if (data.isBefore(hoje)) {
            return true;
        }
        if (data.isEqual(hoje)) {
            java.time.LocalTime agora = java.time.LocalTime.now().withSecond(0).withNano(0);
            return hora.isBefore(agora);
        }
        return false;
    }
}
