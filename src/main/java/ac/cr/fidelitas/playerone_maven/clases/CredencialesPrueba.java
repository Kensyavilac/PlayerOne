/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.clases;


public class CredencialesPrueba {
    public static void main(String[] args) {

        String contrasena = "PlayerOne123";

        String salt = PasswordUtil.generarSalt();
        String hash = PasswordUtil.generarHash(contrasena, salt);

        System.out.println("SALT: " + salt);
        System.out.println("HASH: " + hash);
    } 
}
