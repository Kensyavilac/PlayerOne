/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.clases;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
  private static final SecureRandom RANDOM = new SecureRandom();

    public static String generarSalt() {

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public static String generarHash(String contrasena, String salt) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            md.update(Base64.getDecoder().decode(salt));

            byte[] hash = md.digest(
                contrasena.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                "No se pudo generar el hash", e
            );
        }
    }

    public static boolean verificarContrasena(
            String contrasena, String salt, String hashGuardado) {

        String hashCalculado = generarHash(contrasena, salt);

        return MessageDigest.isEqual(
            Base64.getDecoder().decode(hashCalculado),
            Base64.getDecoder().decode(hashGuardado)
        );
    }  
}
