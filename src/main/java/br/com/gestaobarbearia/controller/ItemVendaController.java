package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.ItemVendaDAO;
import br.com.gestaobarbearia.model.ItemVenda;
import br.com.gestaobarbearia.model.Produto;
import br.com.gestaobarbearia.model.Servico;
import br.com.gestaobarbearia.model.Venda;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/ItemVendaController")
public class ItemVendaController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ItemVendaDAO itemVendaDAO;

    public void init() throws ServletException {
        try {
            itemVendaDAO = new ItemVendaDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar ItemVendaDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // Default action for GET is to list items for a specific sale
            String idVendaStr = request.getParameter("id_venda");
            if (idVendaStr != null) {
                listarItensPorVenda(request, response);
            }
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
                    adicionarItemVenda(request, response);
                    break;
                case "deletar":
                    deletarItemVenda(request, response);
                    break;
                case "listarPorVenda":
                    listarItensPorVenda(request, response);
                    break;
                default:
                    // No default listing for all items, requires a sale context
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarItemVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idVenda = Integer.parseInt(request.getParameter("id_venda"));
        int quantidade = Integer.parseInt(request.getParameter("quantidade"));
        float valorUnitario = Float.parseFloat(request.getParameter("valor_unitario"));
        
        String idProdutoStr = request.getParameter("id_produto");
        String idServicoStr = request.getParameter("id_servico");

        Venda venda = new Venda();
        venda.setIdVenda(idVenda);

        ItemVenda itemVenda = new ItemVenda();
        itemVenda.setVenda(venda);
        itemVenda.setQuantidadeItemVenda(quantidade);
        itemVenda.setValorUnitarioItemVenda(valorUnitario);

        if (idProdutoStr != null && !idProdutoStr.isEmpty()) {
            Produto produto = new Produto();
            produto.setIdProduto(Integer.parseInt(idProdutoStr));
            itemVenda.setProduto(produto);
        }

        if (idServicoStr != null && !idServicoStr.isEmpty()) {
            Servico servico = new Servico();
            servico.setIdServico(Integer.parseInt(idServicoStr));
            itemVenda.setServico(servico);
        }
        
        itemVendaDAO.adicionarItemVenda(itemVenda);
        
        response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
    }

    private void deletarItemVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idVenda = Integer.parseInt(request.getParameter("id_venda"));
        Integer idProduto = null;
        Integer idServico = null;
        try {
            String idProdutoStr = request.getParameter("id_produto");
            if (idProdutoStr != null && !idProdutoStr.isEmpty()) {
                idProduto = Integer.parseInt(idProdutoStr);
            }
        } catch (NumberFormatException ignored) {}
        try {
            String idServicoStr = request.getParameter("id_servico");
            if (idServicoStr != null && !idServicoStr.isEmpty()) {
                idServico = Integer.parseInt(idServicoStr);
            }
        } catch (NumberFormatException ignored) {}

        itemVendaDAO.excluirItemVenda(idVenda, idProduto, idServico);
        response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
    }

    private void listarItensPorVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idVenda = Integer.parseInt(request.getParameter("id_venda"));
        List<ItemVenda> listaItens = itemVendaDAO.listarItensPorVenda(idVenda);
        request.setAttribute("listaItensVenda", listaItens);
        // This might forward to a details page that shows all items for a sale
        RequestDispatcher dispatcher = request.getRequestDispatcher("venda_detalhe.jsp");
        dispatcher.forward(request, response);
    }
}
