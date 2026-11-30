package com.mycompany.inventarioferreteria.servicio;
/*@authos alexh*/
import com.mycompany.inventarioferreteria.algoritmos.MergeSort;
import com.mycompany.inventarioferreteria.algoritmos.QuickSort;
import com.mycompany.inventarioferreteria.estructuras.ArbolBinario;
import com.mycompany.inventarioferreteria.modelo.Baja;
import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.modelo.Usuario;
import java.math.BigDecimal;
import java.util.List;

public class GestorProductos {
    private final ArbolBinario tree = new ArbolBinario();
    private final Bitacora log;

    public GestorProductos(Bitacora log){
        this.log = log;
    }

    public boolean add(Producto product){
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
        new Producto(id, name, stock, rack, price, image);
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
        Baja baja = new Baja(product, reason, user); 
        tree.delete(id);
        log.addBaja(baja);
        return true;
    }

    public boolean sell(String id, int quantity){
        Producto product = tree.searchById(id);
        if (product == null || quantity <= 0 || quantity > product.getStock()){
            return false;
        }
        product.setStock(product.getStock() - quantity);
        return true;
    }
}