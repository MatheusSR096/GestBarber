package br.com.gestaobarbearia.utils;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AuthFilter implements Filter {
    private final Set<String> publicPaths = new HashSet<>();

    @Override
    public void init(javax.servlet.FilterConfig filterConfig) throws ServletException {
        publicPaths.add("/");
        publicPaths.add("/index.jsp");
        publicPaths.add("/index.html");
        publicPaths.add("/index.htm");
        publicPaths.add("/LoginController");
        publicPaths.add("/api/login");
        publicPaths.add("/LogoutController");
        publicPaths.add("/login_cliente.jsp");
        publicPaths.add("/login_barbeiro.jsp");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String contextPath = httpRequest.getContextPath();
        String requestUri = httpRequest.getRequestURI();
        String path = requestUri.startsWith(contextPath) ? requestUri.substring(contextPath.length()) : requestUri;

        if (isPublicPath(path) || isStaticAsset(path) || isPublicSignup(path, httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);

        if (role == null) {
            handleUnauthorized(httpRequest, httpResponse);
            return;
        }

        if (!isAllowed(role, path, httpRequest)) {
            handleForbidden(httpRequest, httpResponse);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return publicPaths.contains(path);
    }

    private boolean isStaticAsset(String path) {
        return path.startsWith("/assets/");
    }

    private boolean isPublicSignup(String path, HttpServletRequest request) {
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            if (path.startsWith("/ClienteController")) {
                return true;
            }
            if (path.startsWith("/BarbeiroController")) {
                return true;
            }
        }
        return false;
    }

    private boolean isAllowed(String role, String path, HttpServletRequest request) {
        if (AuthRoles.ROLE_DONO.equals(role)) {
            return true;
        }

        if (AuthRoles.ROLE_BARBEIRO.equals(role)) {
            if (path.startsWith("/BarbeiroController")) {
                if (path.equals("/BarbeiroController/me")) {
                    return "GET".equalsIgnoreCase(request.getMethod())
                            || "PUT".equalsIgnoreCase(request.getMethod());
                }
                return false;
            }
            if (path.startsWith("/HorarioController")) {
                return false;
            }
            if (path.startsWith("/ServicoController") && !"GET".equalsIgnoreCase(request.getMethod())) {
                return false;
            }
            if (path.startsWith("/ClienteController") && !"GET".equalsIgnoreCase(request.getMethod())) {
                return false;
            }
            if (path.startsWith("/VendaController") || path.startsWith("/ItemVendaController")) {
                return true;
            }
            if (path.equals("/barbeiros_dono.jsp")
                    || path.equals("/dashboard_dono.jsp")) {
                return false;
            }
            if (path.equals("/servicos_dono.jsp") || path.equals("/agendamento_dono.jsp") || path.equals("/clientes_dono.jsp")
                    || path.equals("/horarios_dono.jsp")) {
                return false;
            }
            if (path.equals("/vendas_dono.jsp") || path.equals("/venda_detalhe.jsp")) {
                return true;
            }
            return true;
        }

        if (AuthRoles.ROLE_USUARIO.equals(role)) {
            if (path.startsWith("/ClienteController")
                    || path.startsWith("/ProdutoController")
                    || path.startsWith("/MovimentacaoEstoqueController")) {
                return false;
            }
            if (path.startsWith("/HorarioController")) {
                return false;
            }
            if (path.startsWith("/BarbeiroController") && !"GET".equalsIgnoreCase(request.getMethod())) {
                return false;
            }
            if (path.startsWith("/ServicoController") && !"GET".equalsIgnoreCase(request.getMethod())) {
                return false;
            }
            if (path.startsWith("/ProdutoController")
                    || path.startsWith("/MovimentacaoEstoqueController")
                    || path.startsWith("/VendaController")
                    || path.startsWith("/ItemVendaController")) {
                return false;
            }
            if (path.equals("/clientes_dono.jsp") || path.equals("/barbeiros_dono.jsp") || path.equals("/servicos_dono.jsp")
                    || path.equals("/produtos_dono.jsp") || path.equals("/estoque_dono.jsp")
                    || path.equals("/dashboard_dono.jsp") || path.equals("/horarios_dono.jsp")
                    || path.equals("/agendamento_dono.jsp")) {
                return false;
            }
            return true;
        }

        return false;
    }

    private void handleUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().print("{\"message\":\"Nao autenticado\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    private void handleForbidden(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().print("{\"message\":\"Sem permissao\"}");
        } else {
            HttpSession session = request.getSession(false);
            String role = session == null ? null : (String) session.getAttribute(AuthRoles.SESSION_ROLE);
            if (AuthRoles.ROLE_USUARIO.equals(role)) {
                response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
            } else if (AuthRoles.ROLE_BARBEIRO.equals(role)) {
                response.sendRedirect(request.getContextPath() + "/dashboard_barbeiro.jsp");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard_dono.jsp");
            }
        }
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.endsWith("Controller");
    }
}
