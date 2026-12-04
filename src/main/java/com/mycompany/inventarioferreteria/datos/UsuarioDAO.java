package com.mycompany.inventarioferreteria.datos;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    /** Devuelve el usuario con ese nombre, o null si no existe. */
    public Usuario find(String name) throws SQLException {
        String sql = "SELECT nombre, password FROM usuarios WHERE nombre = ?";
        try (Connection connection = ConexionBD.connect();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()){
                if (result.next()){
                    return new Usuario(result.getString("nombre"), result.getString("password"));
                }
                return null;
            }
        }
    }
}