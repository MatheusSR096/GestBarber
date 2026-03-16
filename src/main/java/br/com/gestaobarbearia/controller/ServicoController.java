package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.ServicoDAO;
import br.com.gestaobarbearia.model.Servico;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/ServicoController/*")
public class ServicoController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ServicoDAO servicoDAO;

    public void init() throws ServletException {
        try {
            servicoDAO = new ServicoDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar ServicoDAO", e);
        }
    }

    // GET /ServicoController -> redireciona para a tela de servicos (uso por formulario)
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/servicos_dono.jsp");
    }

    // POST /ServicoController -> cria/edita/exclui servico via formulario
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        handleFormPost(request, response, action);
    }

    private void handleFormPost(HttpServletRequest request, HttpServletResponse response, String action)
            throws IOException {
        String resolvedAction = action == null ? "adicionar" : action;
        try {
            switch (resolvedAction) {
                case "deletar": {
                    int id = Integer.parseInt(request.getParameter("idServico"));
                    servicoDAO.excluirServico(id);
                    break;
                }
                case "editar": {
                    int id = Integer.parseInt(request.getParameter("idServico"));
                    Servico servico = new Servico();
                    servico.setIdServico(id);
                    servico.setNomeServico(request.getParameter("nomeServico"));
                    servico.setDescricaoServico(request.getParameter("descricaoServico"));
                    servico.setDuracaoMinutosServico(parseIntOrZero(request.getParameter("duracaoMinutosServico")));
                    servico.setPrecoServico(parseFloatOrZero(request.getParameter("precoServico")));
                    servico.setAtivoServico(true);
                    servicoDAO.atualizarServico(servico);
                    break;
                }
                case "adicionar":
                default: {
                    Servico servico = new Servico();
                    servico.setNomeServico(request.getParameter("nomeServico"));
                    servico.setDescricaoServico(request.getParameter("descricaoServico"));
                    servico.setDuracaoMinutosServico(parseIntOrZero(request.getParameter("duracaoMinutosServico")));
                    servico.setPrecoServico(parseFloatOrZero(request.getParameter("precoServico")));
                    servico.setAtivoServico(true);
                    servicoDAO.adicionarServico(servico);
                }
            }
        } catch (Exception ignored) {
        }
        response.sendRedirect(request.getContextPath() + "/servicos_dono.jsp");
    }

    private int parseIntOrZero(String value) {
        try {
            return value == null || value.isEmpty() ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private float parseFloatOrZero(String value) {
        try {
            return value == null || value.isEmpty() ? 0f : Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }
}
