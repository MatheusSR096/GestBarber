package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.MovimentacaoEstoqueDAO;
import br.com.gestaobarbearia.model.MovimentacaoEstoque;
import br.com.gestaobarbearia.model.Produto;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/MovimentacaoEstoqueLegacyController")
public class MovimentacaoEstoqueController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private MovimentacaoEstoqueDAO movimentacaoDAO;

    public void init() throws ServletException {
        try {
            movimentacaoDAO = new MovimentacaoEstoqueDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar MovimentacaoEstoqueDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarMovimentacoes(request, response);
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
                    adicionarMovimentacao(request, response);
                    break;
                case "deletar":
                    deletarMovimentacao(request, response);
                    break;
                default:
                    listarMovimentacoes(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarMovimentacao(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idProduto = Integer.parseInt(request.getParameter("id_produto"));
        String tipo = request.getParameter("tipo");
        String motivo = request.getParameter("motivo");
        LocalDateTime data;
        try {
            data = LocalDateTime.parse(request.getParameter("data"));
        } catch (Exception e) {
            data = LocalDateTime.now();
        }

        int quantidade = 0;
        try { quantidade = Integer.parseInt(request.getParameter("quantidade")); } catch (NumberFormatException ignored) {}

        Produto produto = new Produto();
        produto.setIdProduto(idProduto);

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setProduto(produto);
        movimentacao.setTipoMovimentacaoEstoque(tipo);
        movimentacao.setQuantidadeMovimentacaoEstoque(quantidade);
        movimentacao.setMotivoMovimentacaoEstoque(motivo);
        movimentacao.setDataMovimentacaoEstoque(data);
        
        movimentacaoDAO.adicionarMovimentacao(movimentacao);
        
        response.sendRedirect("listaMovimentacoes.jsp");
    }

    private void deletarMovimentacao(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        movimentacaoDAO.excluirMovimentacao(id);
        response.sendRedirect("listaMovimentacoes.jsp");
    }



    private void listarMovimentacoes(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<MovimentacaoEstoque> listaMovimentacoes = movimentacaoDAO.listarMovimentacoes();
        request.setAttribute("listaMovimentacoes", listaMovimentacoes);
        RequestDispatcher dispatcher = request.getRequestDispatcher("listaMovimentacoes.jsp");
        dispatcher.forward(request, response);
    }
}
