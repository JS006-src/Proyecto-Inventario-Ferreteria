package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.modelo.Usuario;
import com.mycompany.inventarioferreteria.servicio.GestorProductos;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class VentanaInventario extends JFrame {
    private final GestorProductos manager;
    private final Usuario user;
    private final PanelProductos panel;

    public VentanaInventario(GestorProductos manager, Usuario user){
        super("Ferretería - Inventario");
        this.manager = manager;
        this.user = user;
        panel = new PanelProductos(manager);
        panel.addAction("Agregar", e -> add());
        panel.addAction("Editar", e -> edit());
        panel.addAction("Eliminar", e -> delete());

        setContentPane(panel);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 560);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowActivated(WindowEvent e){
                panel.reload();
            }
        });
    }

    private void add(){
        Producto product = new DialogoProducto(this, null).showDialog();
        if (product == null){
            return;
        }
        try {
            if (manager.add(product)){
                panel.reload();
                Mensajes.info(this, "Producto agregado");
            } else {
                Mensajes.error(this, "Ya existe un producto con la clave " + product.getId());
            }
        } catch (IllegalArgumentException | IllegalStateException e){
            Mensajes.error(this, e.getMessage());
        }
    }

    private void edit(){
        Producto selected = panel.getSelectedProduct();
        if (selected == null){
            Mensajes.error(this, "Selecciona un producto de la tabla");
            return;
        }
        Producto data = new DialogoProducto(this, selected).showDialog();
        if (data == null){
            return;
        }
        try {
            manager.edit(data.getId(), data.getName(), data.getStock(), data.getRack(), data.getPrice(), data.getImage());
            panel.reload();
            Mensajes.info(this, "Producto actualizado");
        } catch (IllegalArgumentException | IllegalStateException e){
            Mensajes.error(this, e.getMessage());
        }
    }

    private void delete(){
        Producto selected = panel.getSelectedProduct();
        if (selected == null){
            Mensajes.error(this, "Selecciona un producto de la tabla");
            return;
        }
        int option = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + selected.getName() + "\" (clave " + selected.getId() + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (option != JOptionPane.YES_OPTION){
            return;
        }
        String reason = JOptionPane.showInputDialog(this, "Razón de la eliminación:");
        if (reason == null){
            return;
        }
        try {
            manager.delete(selected.getId(), reason.trim(), user);
            panel.reload();
            Mensajes.info(this, "Producto eliminado y registrado en la bitácora");
        } catch (IllegalArgumentException | IllegalStateException e){
            Mensajes.error(this, e.getMessage());
        }
    }
}