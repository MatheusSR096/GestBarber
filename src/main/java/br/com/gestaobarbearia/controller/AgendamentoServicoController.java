package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.AgendamentoServicoDAO;
import br.com.gestaobarbearia.dao.ServicoDAO;
import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.AgendamentoServico;
import br.com.gestaobarbearia.model.Servico;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/AgendamentoServicoController")
public class AgendamentoServicoController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AgendamentoServicoDAO agendamentoServicoDAO;
    private ServicoDAO servicoDAO;

    public void init() throws ServletException {
        try {
            agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
            servicoDAO = new ServicoDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar AgendamentoServicoDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarPorAgendamento(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("deletar".equalsIgnoreCase(action)) {
                deletarPorAgendamento(request, response);
            } else {
                adicionarItem(request, response);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarItem(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idAgendamento = Integer.parseInt(request.getParameter("id_agendamento"));
        int idServico = Integer.parseInt(request.getParameter("id_servico"));
        float valor = parseFloatOrZero(request.getParameter("valor"));
        if (valor <= 0f) {
            Servico servico = servicoDAO.buscarServicoPorId(idServico);
            if (servico != null) {
                valor = servico.getPrecoServico();
            }
        }
        Agendamento agendamento = new Agendamento();
        agendamento.setIdAgendamento(idAgendamento);
        Servico servico = new Servico();
        servico.setIdServico(idServico);

        AgendamentoServico item = new AgendamentoServico();
        item.setAgendamento(agendamento);
        item.setServico(servico);
        item.setValor(valor);
        agendamentoServicoDAO.adicionarAgendamentoServico(item);

        response.sendRedirect("agendamento_dono.jsp");
    }

    private void deletarPorAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idAgendamento = Integer.parseInt(request.getParameter("id_agendamento"));
        agendamentoServicoDAO.deletarPorAgendamento(idAgendamento);
        response.sendRedirect("agendamento_dono.jsp");
    }

    private void listarPorAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idAgendamento = Integer.parseInt(request.getParameter("id_agendamento"));
        List<AgendamentoServico> lista = agendamentoServicoDAO.listarPorAgendamento(idAgendamento);
        request.setAttribute("listaAgendamentoServicos", lista);
        RequestDispatcher dispatcher = request.getRequestDispatcher("agendamento_dono.jsp");
        dispatcher.forward(request, response);
    }

    private float parseFloatOrZero(String value) {
        if (value == null) {
            return 0f;
        }
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException ignored) {
            return 0f;
        }
    }
}
