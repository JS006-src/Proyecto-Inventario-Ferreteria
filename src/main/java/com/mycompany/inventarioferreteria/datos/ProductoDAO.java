package com.mycompany.inventarioferreteria.datos;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Baja;
import com.mycompany.inventarioferreteria.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> findAll() throws SQLException {
        String sql = "SELECT clave, nombre, stock, anaquel, precio, imagen FROM productos";
        List<Producto> products = new ArrayList<>();
        try (Connection connection = ConexionBD.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()){
            while (result.next()){
                products.add(new Producto(
                        result.getString("clave"),
                        result.getString("nombre"),
                        result.getInt("stock"),
                        result.getString("anaquel"),
                        result.getBigDecimal("precio"),
                        result.getString("imagen")));
            }
        }
        return products;
    }

    public void insert(Producto product) throws SQLException {
        String sql = "INSERT INTO productos (clave, nombre, stock, anaquel, precio, imagen) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConexionBD.connect();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, product.getId());
            statement.setString(2, product.getName());
            statement.setInt(3, product.getStock());
            statement.setString(4, product.getRack());
            statement.setBigDecimal(5, product.getPrice());
            statement.setString(6, product.getImage());
            statement.executeUpdate();
        }
    }

    public void update(Producto product) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, stock = ?, anaquel = ?, precio = ?, imagen = ? WHERE clave = ?";
        try (Connection connection = ConexionBD.connect();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, product.getName());
            statement.setInt(2, product.getStock());
            statement.setString(3, product.getRack());
            statement.setBigDecimal(4, product.getPrice());
            statement.setString(5, product.getImage());
            statement.setString(6, product.getId());
            statement.executeUpdate();
        }
    }

    public void updateStock(String id, int stock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE clave = ?";
        try (Connection connection = ConexionBD.connect();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, stock);
            statement.setString(2, id);
            statement.executeUpdate();
        }
    }

    public void deleteWithLog(Baja baja) throws SQLException {
        String logSql = "INSERT INTO bitacora (clave, nombre, stock, anaquel, precio, imagen, razon, fecha, usuario) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String deleteSql = "DELETE FROM productos WHERE clave = ?";
        Producto item = baja.getItem();
        try (Connection connection = ConexionBD.connect()){
            connection.setAutoCommit(false);
            try (PreparedStatement log = connection.prepareStatement(logSql);
                 PreparedStatement delete = connection.prepareStatement(deleteSql)){
                log.setString(1, item.getId());
                log.setString(2, item.getName());
                log.setInt(3, item.getStock());
                log.setString(4, item.getRack());
                log.setBigDecimal(5, item.getPrice());
                log.setString(6, item.getImage());
                log.setString(7, baja.getReason());
                log.setTimestamp(8, Timestamp.valueOf(baja.getDate()));
                log.setString(9, baja.getUser().getName());
                log.executeUpdate();

                delete.setString(1, item.getId());
                delete.executeUpdate();
                connection.commit();
            } catch (SQLException e){
                connection.rollback();
                throw e;
            }
        }
    }
}