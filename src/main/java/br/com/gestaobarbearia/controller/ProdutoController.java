package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.ProdutoDAO;
import br.com.gestaobarbearia.model.Produto;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({"/ProdutoLegacyController", "/ProdutoController"})
public class ProdutoController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ProdutoDAO produtoDAO;

    public void init() throws ServletException {
        try {
            produtoDAO = new ProdutoDAO(Conexao.getConnection());
        } catch (Exception e) {
            System.err.println("Erro ao inicializar ProdutoDAO: " + e.getMessage());
            throw new ServletException("Erro ao inicializar ProdutoDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "listar";
        }

        try {
            switch (action) {
                case "mostrarAdicao":
                    mostrarFormularioAdicao(request, response);
                    break;
                case "mostrarEdicao":
                    mostrarFormularioEdicao(request, response);
                    break;
                case "deletar":
                    deletarProduto(request, response);
                    break;
                case "listar":
                default:
                    listarProdutos(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
             action = "listar";
        }

        try {
            switch (action) {
                case "adicionar":
                    adicionarProduto(request, response);
                    break;
                case "editar":
                    editarProduto(request, response);
                    break;
                case "deletar":
                    deletarProduto(request, response);
                    break;
                default:
                    listarProdutos(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException("Erro na execução da ação: " + action, e);
        }
    }

    private void mostrarFormularioAdicao(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("adicionarProduto.jsp");
        dispatcher.forward(request, response);
    }

    private void mostrarFormularioEdicao(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        Produto produtoExistente = produtoDAO.buscarProdutoPorId(id);
        
        if (produtoExistente != null) {
             request.setAttribute("produto", produtoExistente);
             RequestDispatcher dispatcher = request.getRequestDispatcher("editarProduto.jsp");
             dispatcher.forward(request, response);
        } else {
             response.sendRedirect("ProdutoController?action=listar");
        }
    }

    private void adicionarProduto(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String nome = request.getParameter("nomeProduto");
        String descricao = request.getParameter("descricaoProduto");
        String tipo = request.getParameter("tipoProduto");
        
        float precoCusto = 0.0f;
        try { precoCusto = Float.parseFloat(request.getParameter("precoCustoProduto")); } catch (NumberFormatException ignored) {}

        float precoVenda = 0.0f;
        try { precoVenda = Float.parseFloat(request.getParameter("precoVendaProduto")); } catch (NumberFormatException ignored) {}

        int estoqueMinimo = 0;
        try { estoqueMinimo = Integer.parseInt(request.getParameter("estoqueMinimoProduto")); } catch (NumberFormatException ignored) {}
        
        int estoqueAtual = 0;
        try { estoqueAtual = Integer.parseInt(request.getParameter("estoqueAtualProduto")); } catch (NumberFormatException ignored) {}

        Produto novoProduto = new Produto();
        novoProduto.setNomeProduto(nome);
        novoProduto.setDescricaoProduto(descricao);
        novoProduto.setTipoProduto(tipo);
        novoProduto.setPrecoCustoProduto(precoCusto);
        novoProduto.setPrecoVendaProduto(precoVenda);
        novoProduto.setEstoqueMinimoProduto(estoqueMinimo);
        novoProduto.setEstoqueAtualProduto(estoqueAtual);
        
        produtoDAO.adicionarProduto(novoProduto);
        
        response.sendRedirect("produtos_dono.jsp");
    }

    private void editarProduto(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("idProduto"));
        String nome = request.getParameter("nomeProduto");
        String descricao = request.getParameter("descricaoProduto");
        String tipo = request.getParameter("tipoProduto");
        
        float precoCusto = 0.0f;
        try { precoCusto = Float.parseFloat(request.getParameter("precoCustoProduto")); } catch (NumberFormatException ignored) {}

        float precoVenda = 0.0f;
        try { precoVenda = Float.parseFloat(request.getParameter("precoVendaProduto")); } catch (NumberFormatException ignored) {}

        int estoqueMinimo = 0;
        try { estoqueMinimo = Integer.parseInt(request.getParameter("estoqueMinimoProduto")); } catch (NumberFormatException ignored) {}
        
        int estoqueAtual = 0;
        try { estoqueAtual = Integer.parseInt(request.getParameter("estoqueAtualProduto")); } catch (NumberFormatException ignored) {}
        
        Produto produtoAEditar = new Produto();
        produtoAEditar.setIdProduto(id);
        produtoAEditar.setNomeProduto(nome);
        produtoAEditar.setDescricaoProduto(descricao);
        produtoAEditar.setTipoProduto(tipo);
        produtoAEditar.setPrecoCustoProduto(precoCusto);
        produtoAEditar.setPrecoVendaProduto(precoVenda);
        produtoAEditar.setEstoqueMinimoProduto(estoqueMinimo);
        produtoAEditar.setEstoqueAtualProduto(estoqueAtual);

        produtoDAO.atualizarProduto(produtoAEditar);
        
        response.sendRedirect("produtos_dono.jsp");
    }

    private void deletarProduto(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        produtoDAO.excluirProduto(id);
        
        response.sendRedirect("produtos_dono.jsp");
    }

    private void listarProdutos(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.sendRedirect("produtos_dono.jsp");
    }
}
