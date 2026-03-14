package br.com.gestaobarbearia.utils;

public final class AuthRoles {
    private AuthRoles() {}

    public static final String ROLE_USUARIO = "usuario";
    public static final String ROLE_BARBEIRO = "barbeiro";
    public static final String ROLE_DONO = "dono";

    public static final String SESSION_ROLE = "userRole";
    public static final String SESSION_ID = "userId";
    public static final String SESSION_NAME = "userName";
    public static final String SESSION_EMAIL = "userEmail";
}
