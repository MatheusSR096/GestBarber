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
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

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

    // GET /ServicoController -> lista todos
    // GET /ServicoController/1 -> busca servico com id 1
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Servico> servicos = servicoDAO.listarServicos();
                out.print(servicosToJson(servicos));
            } else {
                try {
                    int id = Integer.parseInt(pathInfo.substring(1));
                    Servico servico = servicoDAO.buscarServicoPorId(id);
                    if (servico != null) {
                        out.print(servicoToJson(servico));
                    } else {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        out.print("{\"message\":\"Serviço não encontrado\"}");
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print("{\"message\":\"ID de serviço inválido\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao buscar serviços: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // POST /ServicoController -> cria um novo servico
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String contentType = request.getContentType();
        boolean isJson = contentType != null && contentType.contains("application/json");
        if (action != null || !isJson) {
            handleFormPost(request, response, action);
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String jsonPayload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            Servico servico = jsonToServico(jsonPayload);
            
            servicoDAO.adicionarServico(servico);
            
            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print(servicoToJson(servico));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao adicionar serviço: " + e.getMessage() + "}");
        }
        out.flush();
    }
    
    // PUT /ServicoController/1 -> atualiza o servico com id 1
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do serviço é obrigatório\"}");
                out.flush();
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            String jsonPayload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            Servico servico = jsonToServico(jsonPayload);
            servico.setIdServico(id);

            servicoDAO.atualizarServico(servico);
            
            out.print(servicoToJson(servico));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao atualizar serviço: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // DELETE /ServicoController/1 -> deleta o servico com id 1
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do serviço é obrigatório\"}");
                out.flush();
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            servicoDAO.excluirServico(id);
            
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao deletar serviço: " + e.getMessage() + "}");
        }
        out.flush();
    }

    private String servicoToJson(Servico s) {
        return String.format("{\"id\":%d,\"nome\":\"%s\",\"descricao\":\"%s\",\"duracaoMinutos\":%d,\"preco\":%.2f,\"ativo\":%b}",
                s.getIdServico(), s.getNomeServico(), s.getDescricaoServico(), s.getDuracaoMinutosServico(), s.getPrecoServico(), s.isAtivoServico());
    }

    private String servicosToJson(List<Servico> servicos) {
        return "[" + servicos.stream().map(this::servicoToJson).collect(Collectors.joining(",")) + "]";
    }

    private Servico jsonToServico(String json) {
        Servico servico = new Servico();
        String nome = extractValue(json, "nome");
        String descricao = extractValue(json, "descricao");
        String duracao = extractValue(json, "duracaoMinutos");
        String preco = extractValue(json, "preco");
        String ativo = extractValue(json, "ativo");

        servico.setNomeServico(nome);
        servico.setDescricaoServico(descricao);
        if (duracao != null && !duracao.isEmpty()) {
            servico.setDuracaoMinutosServico(Integer.parseInt(duracao));
        }
        if (preco != null && !preco.isEmpty()) {
            servico.setPrecoServico(Float.parseFloat(preco));
        }
        servico.setAtivoServico(ativo == null || Boolean.parseBoolean(ativo));
        return servico;
    }

    private String extractValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int keyIndex = json.indexOf(searchKey);
            if (keyIndex == -1)
                return null;

            int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
            if (colonIndex == -1)
                return null;

            int valueStart = colonIndex + 1;
            while (valueStart < json.length()
                    && (Character.isWhitespace(json.charAt(valueStart)) || json.charAt(valueStart) == '\"')) {
                valueStart++;
            }

            int valueEnd = valueStart;
            while (valueEnd < json.length() && json.charAt(valueEnd) != '\"' && json.charAt(valueEnd) != ','
                    && json.charAt(valueEnd) != '}') {
                valueEnd++;
            }

            String value = json.substring(valueStart, valueEnd).trim();
            return value.isEmpty() ? null : value;
        } catch (Exception e) {
            return null;
        }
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
