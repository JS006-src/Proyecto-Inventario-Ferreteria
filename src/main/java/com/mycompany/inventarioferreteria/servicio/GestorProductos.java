package com.mycompany.inventarioferreteria.servicio;
/*@author alexh*/
import com.mycompany.inventarioferreteria.algoritmos.MergeSort;
import com.mycompany.inventarioferreteria.algoritmos.QuickSort;
import com.mycompany.inventarioferreteria.datos.ProductoDAO;
import com.mycompany.inventarioferreteria.estructuras.ArbolBinario;
import com.mycompany.inventarioferreteria.modelo.Baja;
import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.modelo.Usuario;
import com.mycompany.inventarioferreteria.util.Validador;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class GestorProductos {
    private final ArbolBinario tree = new ArbolBinario();
    private final Bitacora log;
    private final ProductoDAO dao;

    public GestorProductos(Bitacora log, ProductoDAO dao){
        this.log = log;
        this.dao = dao;
        loadFromDatabase();
    }

    private void loadFromDatabase(){
        try {
            List<Producto> products = dao.findAll();
            Collections.shuffle(products);
            for (Producto product : products){
                tree.insert(product);
            }
        } catch (SQLException e){
            throw new IllegalStateException("No se pudo cargar el inventario: " + e.getMessage(), e);
        }
    }

    public boolean add(Producto product){
        Validador.validateProduct(product);
        if (tree.searchById(product.getId()) != null){
            return false;
        }
        try {
            dao.insert(product);
        } catch (SQLException e){
            throw new IllegalStateException("No se pudo guardar el producto: " + e.getMessage(), e);
        }
        return tree.insert(product);
    }

    public List<Producto> show(){
        return tree.inOrder();
    }

    public Producto searchById(String id){
        return tree.searchById(id);
    }

    public List<Producto> searchByName(String name){
        return tree.searchByName(name);
    }

    public List<Producto> sortByName(){
        List<Producto> list = tree.inOrder();
        QuickSort.sortByName(list);
        return list;
    }

    public List<Producto> sortByPrice(){
        List<Producto> list = tree.inOrder();
        MergeSort.sortByPrice(list);
        return list;
    }

    public boolean edit(String id, String name, int stock, String rack, BigDecimal price, String image){
        Producto product = tree.searchById(id);
        if (product == null){
            return false;
        }
        Producto updated = new Producto(id, name, stock, rack, price, image);
        Validador.validateProduct(updated);
        try {
            dao.update(updated);
        } catch (SQLException e){
            throw new IllegalStateException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
        product.setName(name);
        product.setStock(stock);
        product.setRack(rack);
        product.setPrice(price);
        product.setImage(image);
        return true;
    }

    public boolean delete(String id, String reason, Usuario user){
        Producto product = tree.searchById(id);
        if (product == null){
            return false;
        }
        Validador.requireText(reason, 255, "razón");
        Validador.requireNotNull(user, "usuario");
        Baja baja = new Baja(product, reason, user);
        try {
            dao.deleteWithLog(baja);
        } catch (SQLException e){
            throw new IllegalStateException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }
        tree.delete(id);
        log.addBaja(baja);
        return true;
    }

    public boolean sell(String id, int quantity){
        Producto product = tree.searchById(id);
        if (product == null || quantity <= 0 || quantity > product.getStock()){
            return false;
        }
        int newStock = product.getStock() - quantity;
        try {
            dao.updateStock(id, newStock);
        } catch (SQLException e){
            throw new IllegalStateException("No se pudo registrar la venta: " + e.getMessage(), e);
        }
        product.setStock(newStock);
        return true;
    }
}