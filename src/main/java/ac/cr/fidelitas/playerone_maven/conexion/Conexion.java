/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.conexion;
import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {
      public static Connection getConexion() throws SQLException {

        Properties propiedades = new Properties();

        try (InputStream entrada = Conexion.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (entrada == null) {
                throw new SQLException(
                    "No se encontró el archivo db.properties"
                );
            }

            propiedades.load(entrada);

        } catch (IOException e) {
            throw new SQLException(
                "Error al leer db.properties", e
            );
        }

        String url = propiedades.getProperty("db.url");
        String usuario = propiedades.getProperty("db.usuario");
        String clave = propiedades.getProperty("db.clave");

        return DriverManager.getConnection(url, usuario, clave);
    }
}
