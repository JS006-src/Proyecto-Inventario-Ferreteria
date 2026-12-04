package com.mycompany.inventarioferreteria.datos;
/*@author alexh*/
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {
    private static final String CONFIG_FILE = "db.properties";

    private ConexionBD(){}

    public static Connection connect() throws SQLException {
        Properties config = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)){
            config.load(input);
        } catch (IOException e){
            throw new SQLException("No se pudo leer " + CONFIG_FILE, e);
        }
        return DriverManager.getConnection(
                config.getProperty("url"),
                config.getProperty("user"),
                config.getProperty("password"));
    }
}