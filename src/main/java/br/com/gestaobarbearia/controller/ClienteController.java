package br.com.gestaobarbearia.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import br.com.gestaobarbearia.dao.ClienteDAO;
import br.com.gestaobarbearia.model.Cliente;
import br.com.gestaobarbearia.utils.AuthRoles;
import br.com.gestaobarbearia.utils.Conexao;

@WebServlet("/ClienteController/*")
public class ClienteController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ClienteDAO clienteDAO;

    public void init() throws ServletException {
        try {
            clienteDAO = new ClienteDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar ClienteDAO", e);
        }
    }

    // GET /ClienteController -> lista todos
    // GET /ClienteController/1 -> busca cliente com id 1
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Cliente> clientes = clienteDAO.listarClientes();
                out.print(clientesToJson(clientes));
            } else {
                try {
                    int id = Integer.parseInt(pathInfo.substring(1));
                    Cliente cliente = clienteDAO.buscarClientePorId(id);
                    if (cliente != null) {
                        out.print(clienteToJson(cliente));
                    } else {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        out.print("{\"message\":\"Cliente não encontrado\"}");
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print("{\"message\":\"ID de cliente inválido\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao buscar clientes: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // POST /ClienteController -> cria um novo cliente
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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

        String jsonPayload = "";
        try {
            Cliente cliente = new Cliente();
            if (isJson) {
                java.util.Scanner s = new java.util.Scanner(request.getInputStream(), "UTF-8").useDelimiter("\\A");
                jsonPayload = s.hasNext() ? s.next() : "";
                cliente = jsonToCliente(jsonPayload);
            }

            if (cliente.getNomeCliente() == null || cliente.getNomeCliente().trim().isEmpty()) {
                throw new Exception("O campo 'nome' não foi encontrado nos dados enviados.");
            }
            if (cliente.getTelefoneCliente() == null || cliente.getTelefoneCliente().trim().isEmpty()
                    || cliente.getEmailCliente() == null || cliente.getEmailCliente().trim().isEmpty()
                    || cliente.getSenhaCliente() == null || cliente.getSenhaCliente().trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"Campos obrigatorios: nome, telefone, email e senha\"}");
                out.flush();
                return;
            }

            clienteDAO.adicionarCliente(cliente);

            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print(clienteToJson(cliente));

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao adicionar cliente: " + e.getMessage().replace("\"", "'") + "\"}");
        }
        out.flush();
    }

    // PUT /ClienteController/1 -> atualiza o cliente com id 1
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do cliente é obrigatório\"}");
                out.flush();
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            String jsonPayload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            Cliente cliente = jsonToCliente(jsonPayload);
            cliente.setIdCliente(id);

            clienteDAO.atualizarCliente(cliente);

            out.print(clienteToJson(cliente));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao atualizar cliente: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // DELETE /ClienteController/1 -> deleta o cliente com id 1
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do cliente é obrigatório\"}");
                out.flush();
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            clienteDAO.excluirCliente(id);

            response.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao deletar cliente: " + e.getMessage() + "}");
        }
        out.flush();
    }

    private String clienteToJson(Cliente c) {
        return String.format("{\"id\":%d,\"nome\":\"%s\",\"telefone\":\"%s\",\"email\":\"%s\",\"ativo\":%b}",
                c.getIdCliente(), c.getNomeCliente(), c.getTelefoneCliente(), c.getEmailCliente(), c.isAtivoCliente());
    }

    private String clientesToJson(List<Cliente> clientes) {
        return "[" + clientes.stream().map(this::clienteToJson).collect(Collectors.joining(",")) + "]";
    }

    private Cliente jsonToCliente(String json) {
        Cliente cliente = new Cliente();
        cliente.setNomeCliente(extractValue(json, "nome"));
        cliente.setTelefoneCliente(extractValue(json, "telefone"));
        cliente.setEmailCliente(extractValue(json, "email"));
        cliente.setSenhaCliente(extractValue(json, "senha"));

        String ativo = extractValue(json, "ativo");
        cliente.setAtivoCliente(ativo == null || ativo.equalsIgnoreCase("true"));

        return cliente;
    }

    private String extractValue(String json, String key) {
        try {
            // Procura a chave: "key"
            String searchKey = "\"" + key + "\"";
            int keyIndex = json.indexOf(searchKey);
            if (keyIndex == -1)
                return null;

            // Procura o dois pontos após a chave
            int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
            if (colonIndex == -1)
                return null;

            // Procura o início do valor (pula espaços e aspas)
            int valueStart = colonIndex + 1;
            while (valueStart < json.length()
                    && (Character.isWhitespace(json.charAt(valueStart)) || json.charAt(valueStart) == '\"')) {
                valueStart++;
            }

            // Procura o fim do valor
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
                    int id = Integer.parseInt(request.getParameter("idCliente"));
                    clienteDAO.excluirCliente(id);
                    break;
                }
                case "editar": {
                    response.sendRedirect(request.getContextPath() + "/clientes_dono.jsp");
                    break;
                }
                case "editarPerfil": {
                    HttpSession session = request.getSession(false);
                    String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);
                    Integer sessionId = session == null ? null : (Integer) session.getAttribute(AuthRoles.SESSION_ID);
                    if ((role == null || (!AuthRoles.ROLE_USUARIO.equals(role) && !"cliente".equals(role))) || sessionId == null) {
                        response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
                        return;
                    }
                    Cliente existente = clienteDAO.buscarClientePorId(sessionId);
                    if (existente == null) {
                        response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
                        return;
                    }
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(sessionId);
                    cliente.setNomeCliente(request.getParameter("nomeCliente"));
                    cliente.setTelefoneCliente(request.getParameter("telefoneCliente"));
                    cliente.setEmailCliente(existente.getEmailCliente());
                    String senha = request.getParameter("senhaCliente");
                    if (senha != null && !senha.trim().isEmpty()) {
                        cliente.setSenhaCliente(senha);
                    } else {
                        cliente.setSenhaCliente(null);
                    }
                    cliente.setAtivoCliente(existente.isAtivoCliente());
                    clienteDAO.atualizarCliente(cliente);
                    response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
                    return;
                }
                case "adicionar":
                default: {
                    Cliente cliente = new Cliente();
                    cliente.setNomeCliente(request.getParameter("nomeCliente"));
                    cliente.setTelefoneCliente(request.getParameter("telefoneCliente"));
                    cliente.setEmailCliente(request.getParameter("emailCliente"));
                    cliente.setSenhaCliente(request.getParameter("senhaCliente"));
                    cliente.setAtivoCliente(!"false".equalsIgnoreCase(request.getParameter("ativoCliente")));
                    clienteDAO.adicionarCliente(cliente);
                }
            }
        } catch (Exception ignored) {
        }
        response.sendRedirect(request.getContextPath() + "/clientes_dono.jsp");
    }
}
