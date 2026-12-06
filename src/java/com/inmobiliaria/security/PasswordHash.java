package com.inmobiliaria.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {

    private static final String PREFIJO = "$pbkdf2-sha256$";
    private static final int ITERACIONES = 600_000;
    private static final int TAMANO_SAL = 16;
    private static final int TAMANO_HASH = 32;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private PasswordHash() {
    }

    public static String generar(String password) {
        byte[] sal = new byte[TAMANO_SAL];
        ALEATORIO.nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIJO + ITERACIONES + "$" + base64.encodeToString(sal)
                + "$" + base64.encodeToString(derivar(password, sal));
    }

    public static boolean tieneFormatoHash(String valor) {
        return valor.startsWith(PREFIJO);
    }

    public static boolean verificar(String password, String valor) {
        if (!tieneFormatoHash(valor)) {
            return false;
        }
        String[] partes = valor.substring(PREFIJO.length()).split("\\$", -1);
        if (partes.length != 3 || !Integer.toString(ITERACIONES).equals(partes[0])) {
            return false;
        }

        try {
            Base64.Decoder base64 = Base64.getDecoder();
            byte[] sal = base64.decode(partes[1]);
            byte[] esperado = base64.decode(partes[2]);
            return sal.length == TAMANO_SAL && esperado.length == TAMANO_HASH
                    && MessageDigest.isEqual(esperado, derivar(password, sal));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String password, byte[] sal) {
        PBEKeySpec especificacion = new PBEKeySpec(password.toCharArray(), sal, ITERACIONES, TAMANO_HASH * Byte.SIZE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 no está disponible.", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
