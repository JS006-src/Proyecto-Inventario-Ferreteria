package com.mycompany.inventarioferreteria.datos;
/*@author alexh*/
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args){
        try (Connection connection = ConexionBD.connect()){
            System.out.println("Conexion exitosa");
        } catch (SQLException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
}