package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.VendaDAO;
import br.com.gestaobarbearia.dao.AgendamentoDAO;
import br.com.gestaobarbearia.dao.AgendamentoServicoDAO;
import br.com.gestaobarbearia.dao.ItemVendaDAO;
import br.com.gestaobarbearia.dao.ProdutoDAO;
import br.com.gestaobarbearia.dao.MovimentacaoEstoqueDAO;
import br.com.gestaobarbearia.model.Venda;
import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.AgendamentoServico;
import br.com.gestaobarbearia.model.ItemVenda;
import br.com.gestaobarbearia.model.Servico;
import br.com.gestaobarbearia.model.Produto;
import br.com.gestaobarbearia.model.MovimentacaoEstoque;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/VendaController")
public class VendaController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private VendaDAO vendaDAO;
    private AgendamentoDAO agendamentoDAO;
    private AgendamentoServicoDAO agendamentoServicoDAO;
    private ItemVendaDAO itemVendaDAO;
    private ProdutoDAO produtoDAO;
    private MovimentacaoEstoqueDAO movimentacaoEstoqueDAO;

    public void init() throws ServletException {
        try {
            vendaDAO = new VendaDAO(Conexao.getConnection());
            agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
            agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
            itemVendaDAO = new ItemVendaDAO(Conexao.getConnection());
            produtoDAO = new ProdutoDAO(Conexao.getConnection());
            movimentacaoEstoqueDAO = new MovimentacaoEstoqueDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar VendaDAO", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            listarVendas(request, response);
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
                    adicionarVenda(request, response);
                    break;
                case "criarComItens":
                    criarComItens(request, response);
                    break;
                case "criarPorAgendamento":
                    criarPorAgendamento(request, response);
                    break;
                case "editar":
                    editarVenda(request, response);
                    break;
                case "deletar":
                    deletarVenda(request, response);
                    break;
                default:
                    listarVendas(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void adicionarVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String formaPagamento = request.getParameter("formaPagamento");
        String categoria = request.getParameter("categoria");
        String observacoes = request.getParameter("observacoes");

        Venda venda = new Venda();
        venda.setFormaPagamentoVenda(formaPagamento);
        venda.setCategoriaVenda(categoria);
        venda.setObservacoesVenda(observacoes);
        
        int idVenda = vendaDAO.adicionarVenda(venda);
        if (idVenda > 0) {
            response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
            return;
        }
        response.sendRedirect("vendas_dono.jsp");
    }

    private void editarVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        String formaPagamento = request.getParameter("formaPagamento");
        String categoria = request.getParameter("categoria");
        String observacoes = request.getParameter("observacoes");

        Venda venda = new Venda();
        venda.setIdVenda(id);
        venda.setFormaPagamentoVenda(formaPagamento);
        venda.setCategoriaVenda(categoria);
        venda.setObservacoesVenda(observacoes);

        vendaDAO.atualizarVenda(venda);
        response.sendRedirect("venda_detalhe.jsp?id=" + id);
    }

    private void deletarVenda(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = Integer.parseInt(request.getParameter("id"));
        vendaDAO.excluirVenda(id);
        response.sendRedirect("vendas_dono.jsp");
    }

    private void listarVendas(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.sendRedirect("vendas_dono.jsp");
    }

    private void criarPorAgendamento(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int idAgendamento = Integer.parseInt(request.getParameter("id_agendamento"));
        String formaPagamento = request.getParameter("formaPagamento");
        String categoria = request.getParameter("categoria");
        String observacoes = request.getParameter("observacoes");

        String role = (String) request.getSession().getAttribute("userRole");
        Integer sessionId = (Integer) request.getSession().getAttribute("userId");
        Agendamento agendamentoRef = agendamentoDAO.buscarAgendamentoPorId(idAgendamento);
        if ("barbeiro".equalsIgnoreCase(role) && sessionId != null) {
            if (agendamentoRef == null || agendamentoRef.getIdBarbeiro() != sessionId) {
                response.sendRedirect("vendas_dono.jsp");
                return;
            }
        }

        List<AgendamentoServico> itens = agendamentoServicoDAO.listarPorAgendamento(idAgendamento);
        if (itens == null || itens.isEmpty()) {
            response.sendRedirect("vendas_dono.jsp");
            return;
        }

        float total = 0f;
        int idServicoBase = 0;
        for (AgendamentoServico item : itens) {
            total += item.getValor();
            if (idServicoBase == 0 && item.getServico() != null) {
                idServicoBase = item.getServico().getIdServico();
            }
        }
        if (idServicoBase == 0) {
            response.sendRedirect("vendas_dono.jsp");
            return;
        }

        String obsFinal = (observacoes == null ? "" : observacoes.trim());
        String marcador = "Agendamento:" + idAgendamento;
        if (obsFinal.isEmpty()) {
            obsFinal = marcador;
        } else if (!obsFinal.contains(marcador)) {
            obsFinal = obsFinal + " | " + marcador;
        }

        Venda venda = new Venda();
        venda.setFormaPagamentoVenda(formaPagamento);
        venda.setCategoriaVenda(categoria);
        venda.setObservacoesVenda(obsFinal);

        int idVenda = vendaDAO.adicionarVenda(venda);
        if (idVenda > 0) {
            ItemVenda itemVenda = new ItemVenda();
            Venda vref = new Venda();
            vref.setIdVenda(idVenda);
            itemVenda.setVenda(vref);
            Servico sref = new Servico();
            sref.setIdServico(idServicoBase);
            itemVenda.setServico(sref);
            itemVenda.setQuantidadeItemVenda(1);
            itemVenda.setValorUnitarioItemVenda(total);
            itemVendaDAO.adicionarItemVenda(itemVenda);

            if (agendamentoRef != null) {
                agendamentoDAO.atualizarStatus(idAgendamento, "Concluido");
            }
            response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
            return;
        }

        response.sendRedirect("vendas_dono.jsp");
    }

    private void criarComItens(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String formaPagamento = request.getParameter("formaPagamento");
        String categoria = request.getParameter("categoria");
        String observacoes = request.getParameter("observacoes");

        int idAgendamento = parseIntOrZero(request.getParameter("id_agendamento"));
        int idProduto = parseIntOrZero(request.getParameter("id_produto"));
        int quantidade = parseIntOrZero(request.getParameter("quantidade"));
        float valorUnitario = parseFloatOrZero(request.getParameter("valor_unitario"));

        String role = (String) request.getSession().getAttribute("userRole");
        Integer sessionId = (Integer) request.getSession().getAttribute("userId");
        Agendamento agendamentoRef = null;
        if (idAgendamento > 0) {
            agendamentoRef = agendamentoDAO.buscarAgendamentoPorId(idAgendamento);
            if ("barbeiro".equalsIgnoreCase(role) && sessionId != null) {
                if (agendamentoRef == null || agendamentoRef.getIdBarbeiro() != sessionId) {
                    response.sendRedirect("vendas_dono.jsp");
                    return;
                }
            }
        }

        String obsFinal = observacoes == null ? "" : observacoes.trim();
        if (agendamentoRef != null) {
            String marcador = "Agendamento:" + idAgendamento;
            if (obsFinal.isEmpty()) {
                obsFinal = marcador;
            } else if (!obsFinal.contains(marcador)) {
                obsFinal = obsFinal + " | " + marcador;
            }
        }

        Venda venda = new Venda();
        venda.setFormaPagamentoVenda(formaPagamento);
        venda.setCategoriaVenda(categoria);
        venda.setObservacoesVenda(obsFinal);

        int idVenda = vendaDAO.adicionarVenda(venda);
        if (idVenda <= 0) {
            response.sendRedirect("vendas_dono.jsp");
            return;
        }

        boolean adicionouItem = false;

        if (idProduto > 0 && quantidade > 0 && valorUnitario > 0f) {
            Produto produtoDbCheck = produtoDAO.buscarProdutoPorId(idProduto);
            if (produtoDbCheck == null || produtoDbCheck.getEstoqueAtualProduto() < quantidade) {
                response.sendRedirect("vendas_dono.jsp?erro=estoque_insuficiente");
                return;
            }
            ItemVenda itemProduto = new ItemVenda();
            Venda vref = new Venda();
            vref.setIdVenda(idVenda);
            itemProduto.setVenda(vref);
            Produto pref = new Produto();
            pref.setIdProduto(idProduto);
            itemProduto.setProduto(pref);
            itemProduto.setQuantidadeItemVenda(quantidade);
            itemProduto.setValorUnitarioItemVenda(valorUnitario);
            itemVendaDAO.adicionarItemVenda(itemProduto);
            adicionouItem = true;

            Produto produtoDb = produtoDbCheck;
            if (produtoDb != null) {
                int novoEstoque = produtoDb.getEstoqueAtualProduto() - quantidade;
                if (novoEstoque < 0) {
                    novoEstoque = 0;
                }
                produtoDAO.atualizarEstoque(idProduto, novoEstoque);

                MovimentacaoEstoque mov = new MovimentacaoEstoque();
                mov.setProduto(produtoDb);
                mov.setTipoMovimentacaoEstoque("Saida");
                mov.setQuantidadeMovimentacaoEstoque(quantidade);
                mov.setMotivoMovimentacaoEstoque("Venda");
                mov.setDataMovimentacaoEstoque(java.time.LocalDateTime.now());
                movimentacaoEstoqueDAO.adicionarMovimentacao(mov);
            }
        }

        if (agendamentoRef != null) {
            List<AgendamentoServico> itens = agendamentoServicoDAO.listarPorAgendamento(idAgendamento);
            if (itens != null && !itens.isEmpty()) {
                float total = 0f;
                int idServicoBase = 0;
                for (AgendamentoServico item : itens) {
                    total += item.getValor();
                    if (idServicoBase == 0 && item.getServico() != null) {
                        idServicoBase = item.getServico().getIdServico();
                    }
                }
                if (idServicoBase > 0 && total > 0f) {
                    ItemVenda itemServico = new ItemVenda();
                    Venda vref = new Venda();
                    vref.setIdVenda(idVenda);
                    itemServico.setVenda(vref);
                    Servico sref = new Servico();
                    sref.setIdServico(idServicoBase);
                    itemServico.setServico(sref);
                    itemServico.setQuantidadeItemVenda(1);
                    itemServico.setValorUnitarioItemVenda(total);
                    itemVendaDAO.adicionarItemVenda(itemServico);
                    agendamentoDAO.atualizarStatus(idAgendamento, "Concluido");
                    adicionouItem = true;
                }
            }
        }

        if (!adicionouItem) {
            response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
            return;
        }
        response.sendRedirect("venda_detalhe.jsp?id=" + idVenda);
    }

    private int parseIntOrZero(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private float parseFloatOrZero(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0f;
        }
        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException ignored) {
            return 0f;
        }
    }
}
