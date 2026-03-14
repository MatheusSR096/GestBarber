package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.BarbeiroDAO;
import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.utils.AuthRoles;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/BarbeiroController/*")
public class BarbeiroController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BarbeiroDAO barbeiroDAO;

    public void init() throws ServletException {
        try {
            barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar BarbeiroDAO", e);
        }
    }

    // GET /BarbeiroController -> lista todos
    // GET /BarbeiroController/1 -> busca barbeiro com id 1
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if ("/me".equals(pathInfo)) {
                HttpSession session = request.getSession(false);
                Integer userId = session == null ? null : (Integer) session.getAttribute(AuthRoles.SESSION_ID);
                if (userId == null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.print("{\"message\":\"Nao autenticado\"}");
                    out.flush();
                    return;
                }
                Barbeiro barbeiro = barbeiroDAO.buscarBarbeiroPorId(userId);
                if (barbeiro != null) {
                    out.print(barbeiroToJson(barbeiro));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"message\":\"Barbeiro nao encontrado\"}");
                }
            } else if (pathInfo == null || pathInfo.equals("/")) {
                List<Barbeiro> barbeiros = barbeiroDAO.listarTodosBarbeiros();
                out.print(barbeirosToJson(barbeiros));
            } else {
                try {
                    int id = Integer.parseInt(pathInfo.substring(1));
                    Barbeiro barbeiro = barbeiroDAO.buscarBarbeiroPorId(id);
                    if (barbeiro != null) {
                        out.print(barbeiroToJson(barbeiro));
                    } else {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        out.print("{\"message\":\"Barbeiro não encontrado\"}");
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print("{\"message\":\"ID de barbeiro inválido\"}");
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao buscar barbeiros: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // POST /BarbeiroController -> cria um novo barbeiro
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
            Barbeiro barbeiro = jsonToBarbeiro(jsonPayload);

            if (barbeiro.getNomeBarbeiro() == null || barbeiro.getNomeBarbeiro().trim().isEmpty()
                    || barbeiro.getTelefoneBarbeiro() == null || barbeiro.getTelefoneBarbeiro().trim().isEmpty()
                    || barbeiro.getEmailBarbeiro() == null || barbeiro.getEmailBarbeiro().trim().isEmpty()
                    || barbeiro.getSenhaBarbeiro() == null || barbeiro.getSenhaBarbeiro().trim().isEmpty()
                    || barbeiro.getDataAdmissaoBarbeiro() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"Campos obrigatorios: nome, telefone, email, senha, dataAdmissao\"}");
                out.flush();
                return;
            }

            barbeiroDAO.adicionarBarbeiro(barbeiro);
            
            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print(barbeiroToJson(barbeiro));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao adicionar barbeiro: " + e.getMessage() + "}");
        }
        out.flush();
    }
    
    // PUT /BarbeiroController/1 -> atualiza o barbeiro com id 1
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            HttpSession session = request.getSession(false);
            String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);
            Integer sessionId = session == null ? null : (Integer) session.getAttribute(AuthRoles.SESSION_ID);
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do barbeiro é obrigatório\"}");
                out.flush();
                return;
            }

            if ("/me".equals(pathInfo)) {
                if (sessionId == null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.print("{\"message\":\"Nao autenticado\"}");
                    out.flush();
                    return;
                }
                Barbeiro existente = barbeiroDAO.buscarBarbeiroPorId(sessionId);
                if (existente == null) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"message\":\"Barbeiro nao encontrado\"}");
                    out.flush();
                    return;
                }
                String jsonPayload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
                Barbeiro entrada = jsonToBarbeiro(jsonPayload);
                Barbeiro atualizado = mergeSelfUpdate(existente, entrada);
                atualizado.setIdBarbeiro(sessionId);
                barbeiroDAO.atualizarBarbeiro(atualizado);
                out.print(barbeiroToJson(atualizado));
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            String jsonPayload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            Barbeiro barbeiro = jsonToBarbeiro(jsonPayload);
            Barbeiro existente = barbeiroDAO.buscarBarbeiroPorId(id);
            if (existente == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"message\":\"Barbeiro nao encontrado\"}");
                out.flush();
                return;
            }
            if (!AuthRoles.ROLE_DONO.equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                out.print("{\"message\":\"Sem permissao\"}");
                out.flush();
                return;
            }
            Barbeiro atualizado = mergeOwnerCommission(existente, barbeiro);
            atualizado.setIdBarbeiro(id);
            barbeiroDAO.atualizarBarbeiro(atualizado);
            out.print(barbeiroToJson(atualizado));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao atualizar barbeiro: " + e.getMessage() + "}");
        }
        out.flush();
    }

    // DELETE /BarbeiroController/1 -> deleta o barbeiro com id 1
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"ID do barbeiro é obrigatório\"}");
                out.flush();
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            barbeiroDAO.deletarBarbeiro(id);
            
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao deletar barbeiro: " + e.getMessage() + "}");
        }
        out.flush();
    }

    private String barbeiroToJson(Barbeiro b) {
        String dataAdmissao = b.getDataAdmissaoBarbeiro() != null ? b.getDataAdmissaoBarbeiro().toString() : "";
        return String.format("{\"id\":%d,\"nome\":\"%s\",\"telefone\":\"%s\",\"email\":\"%s\",\"dataAdmissao\":\"%s\",\"salarioBase\":%.2f,\"comissaoPercentual\":%.2f,\"ehDono\":%b,\"ativo\":%b}",
                b.getIdBarbeiro(), b.getNomeBarbeiro(), b.getTelefoneBarbeiro(), b.getEmailBarbeiro(), dataAdmissao,
                b.getSalarioBaseBarbeiro(), b.getComissaoPercentualBarbeiro(), b.isEhDonoBarbeiro(), b.isAtivoBarbeiro());
    }

    private String barbeirosToJson(List<Barbeiro> barbeiros) {
        return "[" + barbeiros.stream().map(this::barbeiroToJson).collect(Collectors.joining(",")) + "]";
    }

    private Barbeiro jsonToBarbeiro(String json) {
        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setNomeBarbeiro(extractValue(json, "nome"));
        barbeiro.setTelefoneBarbeiro(extractValue(json, "telefone"));
        barbeiro.setEmailBarbeiro(extractValue(json, "email"));
        barbeiro.setSenhaBarbeiro(extractValue(json, "senha"));

        String dataAdmissao = extractValue(json, "dataAdmissao");
        if (dataAdmissao != null && !dataAdmissao.isEmpty()) {
            barbeiro.setDataAdmissaoBarbeiro(parseDate(dataAdmissao));
        }

        String comissao = extractValue(json, "comissaoPercentual");
        if (comissao != null && !comissao.isEmpty()) {
            try {
                barbeiro.setComissaoPercentualBarbeiro(Float.parseFloat(comissao));
            } catch (NumberFormatException ignored) {
                barbeiro.setComissaoPercentualBarbeiro(0f);
            }
        } else {
            barbeiro.setComissaoPercentualBarbeiro(0f);
        }

        String salarioBase = extractValue(json, "salarioBase");
        if (salarioBase != null && !salarioBase.isEmpty()) {
            try {
                barbeiro.setSalarioBaseBarbeiro(Float.parseFloat(salarioBase));
            } catch (NumberFormatException ignored) {
                barbeiro.setSalarioBaseBarbeiro(0f);
            }
        } else {
            barbeiro.setSalarioBaseBarbeiro(0f);
        }

        String ehDono = extractValue(json, "ehDono");
        barbeiro.setEhDonoBarbeiro(ehDono != null && ehDono.equalsIgnoreCase("true"));

        String ativo = extractValue(json, "ativo");
        barbeiro.setAtivoBarbeiro(ativo == null || ativo.equalsIgnoreCase("true"));

        return barbeiro;
    }

    private Barbeiro mergeSelfUpdate(Barbeiro existente, Barbeiro entrada) {
        Barbeiro atualizado = new Barbeiro();
        atualizado.setNomeBarbeiro(
                entrada.getNomeBarbeiro() != null ? entrada.getNomeBarbeiro() : existente.getNomeBarbeiro()
        );
        atualizado.setTelefoneBarbeiro(
                entrada.getTelefoneBarbeiro() != null ? entrada.getTelefoneBarbeiro() : existente.getTelefoneBarbeiro()
        );
        atualizado.setEmailBarbeiro(
                entrada.getEmailBarbeiro() != null ? entrada.getEmailBarbeiro() : existente.getEmailBarbeiro()
        );
        if (entrada.getSenhaBarbeiro() != null && !entrada.getSenhaBarbeiro().trim().isEmpty()) {
            atualizado.setSenhaBarbeiro(entrada.getSenhaBarbeiro());
        } else {
            atualizado.setSenhaBarbeiro(existente.getSenhaBarbeiro());
        }
        atualizado.setDataAdmissaoBarbeiro(existente.getDataAdmissaoBarbeiro());
        atualizado.setSalarioBaseBarbeiro(existente.getSalarioBaseBarbeiro());
        atualizado.setComissaoPercentualBarbeiro(existente.getComissaoPercentualBarbeiro());
        atualizado.setEhDonoBarbeiro(existente.isEhDonoBarbeiro());
        atualizado.setAtivoBarbeiro(existente.isAtivoBarbeiro());
        return atualizado;
    }

    private Barbeiro mergeOwnerCommission(Barbeiro existente, Barbeiro entrada) {
        Barbeiro atualizado = new Barbeiro();
        atualizado.setNomeBarbeiro(existente.getNomeBarbeiro());
        atualizado.setTelefoneBarbeiro(existente.getTelefoneBarbeiro());
        atualizado.setEmailBarbeiro(existente.getEmailBarbeiro());
        atualizado.setSenhaBarbeiro(existente.getSenhaBarbeiro());
        atualizado.setDataAdmissaoBarbeiro(existente.getDataAdmissaoBarbeiro());
        atualizado.setSalarioBaseBarbeiro(existente.getSalarioBaseBarbeiro());
        atualizado.setEhDonoBarbeiro(existente.isEhDonoBarbeiro());
        atualizado.setAtivoBarbeiro(existente.isAtivoBarbeiro());
        if (entrada.getComissaoPercentualBarbeiro() > 0) {
            atualizado.setComissaoPercentualBarbeiro(entrada.getComissaoPercentualBarbeiro());
        } else {
            atualizado.setComissaoPercentualBarbeiro(existente.getComissaoPercentualBarbeiro());
        }
        return atualizado;
    }

    private String extractValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int keyIndex = json.indexOf(searchKey);
            if (keyIndex == -1) {
                return null;
            }
            int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
            if (colonIndex == -1) {
                return null;
            }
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

    private void handleFormPost(HttpServletRequest request, HttpServletResponse response, String action) throws IOException {
        String resolvedAction = action == null ? "adicionar" : action;
        try {
            switch (resolvedAction) {
                case "deletar": {
                    int id = Integer.parseInt(request.getParameter("idBarbeiro"));
                    barbeiroDAO.deletarBarbeiro(id);
                    break;
                }
                case "editar": {
                    HttpSession session = request.getSession(false);
                    String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);
                    if (!AuthRoles.ROLE_DONO.equals(role)) {
                        response.sendRedirect(request.getContextPath() + "/barbeiros_dono.jsp");
                        return;
                    }
                    int id = Integer.parseInt(request.getParameter("idBarbeiro"));
                    Barbeiro existente = barbeiroDAO.buscarBarbeiroPorId(id);
                    if (existente == null) {
                        break;
                    }
                    String comissaoStr = request.getParameter("comissaoPercentualBarbeiro");
                    String salarioStr = request.getParameter("salarioBaseBarbeiro");
                    Barbeiro entrada = new Barbeiro();
                    try {
                        if (comissaoStr != null && !comissaoStr.isEmpty()) {
                            entrada.setComissaoPercentualBarbeiro(Float.parseFloat(comissaoStr));
                        }
                    } catch (NumberFormatException ignored) {
                        entrada.setComissaoPercentualBarbeiro(0f);
                    }
                    boolean salarioDefinido = false;
                    try {
                        if (salarioStr != null && !salarioStr.isEmpty()) {
                            entrada.setSalarioBaseBarbeiro(Float.parseFloat(salarioStr));
                            salarioDefinido = true;
                        }
                    } catch (NumberFormatException ignored) {
                        entrada.setSalarioBaseBarbeiro(0f);
                        salarioDefinido = true;
                    }
                    Barbeiro atualizado = mergeOwnerCommission(existente, entrada);
                    if (salarioDefinido) {
                        atualizado.setSalarioBaseBarbeiro(entrada.getSalarioBaseBarbeiro());
                    }
                    atualizado.setIdBarbeiro(id);
                    barbeiroDAO.atualizarBarbeiro(atualizado);
                    break;
                }
                case "editarPerfil": {
                    HttpSession session = request.getSession(false);
                    String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);
                    Integer sessionId = session == null ? null : (Integer) session.getAttribute(AuthRoles.SESSION_ID);
                    if ((role == null || (!AuthRoles.ROLE_BARBEIRO.equals(role) && !AuthRoles.ROLE_DONO.equals(role))) || sessionId == null) {
                        response.sendRedirect(request.getContextPath() + "/dashboard_barbeiro.jsp");
                        return;
                    }
                    Barbeiro existente = barbeiroDAO.buscarBarbeiroPorId(sessionId);
                    if (existente == null) {
                        response.sendRedirect(request.getContextPath() + "/dashboard_barbeiro.jsp");
                        return;
                    }
                    Barbeiro atualizado = new Barbeiro();
                    atualizado.setIdBarbeiro(sessionId);
                    atualizado.setNomeBarbeiro(request.getParameter("nomeBarbeiro"));
                    atualizado.setTelefoneBarbeiro(request.getParameter("telefoneBarbeiro"));
                    atualizado.setEmailBarbeiro(existente.getEmailBarbeiro());
                    String senha = request.getParameter("senhaBarbeiro");
                    if (senha != null && !senha.trim().isEmpty()) {
                        atualizado.setSenhaBarbeiro(senha);
                    } else {
                        atualizado.setSenhaBarbeiro(null);
                    }
                    atualizado.setDataAdmissaoBarbeiro(existente.getDataAdmissaoBarbeiro());
                    atualizado.setSalarioBaseBarbeiro(existente.getSalarioBaseBarbeiro());
                    atualizado.setComissaoPercentualBarbeiro(existente.getComissaoPercentualBarbeiro());
                    atualizado.setEhDonoBarbeiro(existente.isEhDonoBarbeiro());
                    atualizado.setAtivoBarbeiro(existente.isAtivoBarbeiro());
                    barbeiroDAO.atualizarBarbeiro(atualizado);
                    response.sendRedirect(request.getContextPath() + "/dashboard_barbeiro.jsp");
                    return;
                }
                case "adicionar":
                default: {
                    Barbeiro barbeiro = new Barbeiro();
                    barbeiro.setNomeBarbeiro(request.getParameter("nomeBarbeiro"));
                    barbeiro.setTelefoneBarbeiro(request.getParameter("telefoneBarbeiro"));
                    barbeiro.setEmailBarbeiro(request.getParameter("emailBarbeiro"));
                    barbeiro.setSenhaBarbeiro(request.getParameter("senhaBarbeiro"));
                    barbeiro.setComissaoPercentualBarbeiro(parseFloatOrZero(request.getParameter("comissaoPercentualBarbeiro")));
                    barbeiro.setSalarioBaseBarbeiro(parseFloatOrZero(request.getParameter("salarioBaseBarbeiro")));
                    barbeiro.setEhDonoBarbeiro("true".equalsIgnoreCase(request.getParameter("ehDonoBarbeiro")));
                    barbeiro.setAtivoBarbeiro(!"false".equalsIgnoreCase(request.getParameter("ativoBarbeiro")));
                    String dataAdmissao = request.getParameter("dataAdmissaoBarbeiro");
                    if (dataAdmissao != null && !dataAdmissao.isEmpty()) {
                        barbeiro.setDataAdmissaoBarbeiro(parseDate(dataAdmissao));
                    }
                    barbeiroDAO.adicionarBarbeiro(barbeiro);
                }
            }
        } catch (Exception ignored) {
        }
        response.sendRedirect(request.getContextPath() + "/barbeiros_dono.jsp");
    }

    private float parseFloatOrZero(String value) {
        try {
            return value == null || value.isEmpty() ? 0f : Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private LocalDate parseDate(String value) {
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
}
