package br.com.gestaobarbearia.controller;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import br.com.gestaobarbearia.dao.BarbeiroDAO;
import br.com.gestaobarbearia.dao.ClienteDAO;
import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.model.Cliente;
import br.com.gestaobarbearia.utils.AuthRoles;
import br.com.gestaobarbearia.utils.Conexao;

public class LoginController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ClienteDAO clienteDAO;
    private BarbeiroDAO barbeiroDAO;

    public void init() throws ServletException {
        try {
            clienteDAO = new ClienteDAO(Conexao.getConnection());
            barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar DAOs", e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String email = null;
        String senha = null;

        try {
            String contentType = request.getContentType();
            boolean isJson = contentType != null && contentType.contains("application/json");

            if (isJson) {
                // Modo JSON (AJAX/Fetch)
                java.util.Scanner s = new java.util.Scanner(request.getInputStream(), "UTF-8").useDelimiter("\\A");
                String jsonPayload = s.hasNext() ? s.next() : "";
                email = extractValue(jsonPayload, "email");
                senha = extractValue(jsonPayload, "senha");
            } else {
                // Modo Formulário Tradicional
                email = request.getParameter("email");
                senha = request.getParameter("senha");
            }

            if (email == null || senha == null || email.trim().isEmpty() || senha.trim().isEmpty()) {
                if (isJson) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print("{\"message\":\"Email e senha são obrigatórios\"}");
                    out.flush();
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/index.jsp");
                return;
            }

            Cliente cliente = clienteDAO.validarLogin(email, senha);
            if (cliente != null) {
                createSession(request, cliente.getIdCliente(), cliente.getNomeCliente(), cliente.getEmailCliente(),
                        AuthRoles.ROLE_USUARIO);
                if (isJson) {
                    out.print(authToJson(AuthRoles.ROLE_USUARIO));
                    out.flush();
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
                return;
            }

            Barbeiro barbeiro = barbeiroDAO.validarLogin(email, senha);
            if (barbeiro != null) {
                String role = barbeiro.isEhDonoBarbeiro() ? AuthRoles.ROLE_DONO : AuthRoles.ROLE_BARBEIRO;
                createSession(request, barbeiro.getIdBarbeiro(), barbeiro.getNomeBarbeiro(), barbeiro.getEmailBarbeiro(), role);
                if (isJson) {
                    out.print(authToJson(role));
                    out.flush();
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/dashboard_dono.jsp");
                return;
            }

            if (isJson) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print("{\"message\":\"Email ou senha incorretos\"}");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/index.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro no servidor: " + e.getMessage().replace("\"", "'") + "\"}");
        }
        out.flush();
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

    private String authToJson(String userType) {
        return String.format("{\"userType\":\"%s\",\"message\":\"OK\"}", userType);
    }

    private void createSession(HttpServletRequest request, int id, String nome, String email, String role) {
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthRoles.SESSION_ID, id);
        session.setAttribute(AuthRoles.SESSION_NAME, nome);
        session.setAttribute(AuthRoles.SESSION_EMAIL, email);
        session.setAttribute(AuthRoles.SESSION_ROLE, role);
    }

}
