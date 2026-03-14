package br.com.gestaobarbearia.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilitário para hash de senhas usando PBKDF2 com Salt.
 */
public class SenhaUtils {

    private static final int ITERACOES = 1000;
    private static final int TAMANHO_KEY = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    /**
     * Gera um hash seguro para uma senha em texto simples.
     * Retorna o formato: iteracoes:salt:hash
     */
    public static String gerarHash(String senha) throws NoSuchAlgorithmException, InvalidKeySpecException {
        char[] chars = senha.toCharArray();
        byte[] salt = getSalt();

        PBEKeySpec spec = new PBEKeySpec(chars, salt, ITERACOES, TAMANHO_KEY);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
        byte[] hash = skf.generateSecret(spec).getEncoded();

        return ITERACOES + ":" + toBase64(salt) + ":" + toBase64(hash);
    }

    /**
     * Verifica se a senha em texto simples corresponde ao hash armazenado.
     */
    public static boolean verificarSenha(String senha, String hashArmazenado)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        if (hashArmazenado == null || hashArmazenado.trim().isEmpty()) {
            return false;
        }
        if (!hashArmazenado.contains(":")) {
            return senha != null && senha.equals(hashArmazenado);
        }
        String[] partes = hashArmazenado.split(":");
        int iteracoes = Integer.parseInt(partes[0]);
        byte[] salt = fromBase64(partes[1]);
        byte[] hash = fromBase64(partes[2]);

        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, hash.length * 8);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
        byte[] hashTeste = skf.generateSecret(spec).getEncoded();

        int diff = hash.length ^ hashTeste.length;
        for (int i = 0; i < hash.length && i < hashTeste.length; i++) {
            diff |= hash[i] ^ hashTeste[i];
        }
        return diff == 0;
    }

    private static byte[] getSalt() throws NoSuchAlgorithmException {
        SecureRandom sr = SecureRandom.getInstance("SHA1PRNG");
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return salt;
    }

    private static String toBase64(byte[] array) {
        return Base64.getEncoder().encodeToString(array);
    }

    private static byte[] fromBase64(String str) {
        return Base64.getDecoder().decode(str);
    }
}
