package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.servicio.GestorProductos;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class VentanaVentas extends JFrame {
    private final GestorProductos manager;
    private final PanelProductos panel;

    public VentanaVentas(GestorProductos manager){
        super("Ferretería - Ventas");
        this.manager = manager;
        panel = new PanelProductos(manager);
        panel.addAction("Vender", e -> sell());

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

    private void sell(){
        Producto selected = panel.getSelectedProduct();
        if (selected == null){
            Mensajes.error(this, "Selecciona un producto de la tabla");
            return;
        }
        String text = JOptionPane.showInputDialog(this,
                "Cantidad a vender de \"" + selected.getName() + "\" (disponibles: " + selected.getStock() + "):");
        if (text == null){
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(text.trim());
        } catch (NumberFormatException e){
            Mensajes.error(this, "La cantidad debe ser un número entero");
            return;
        }
        try {
            if (manager.sell(selected.getId(), quantity)){
                BigDecimal total = selected.getPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2);
                panel.reload();
                Mensajes.info(this, "Venta registrada. Total: $" + total.toPlainString());
            } else {
                Mensajes.error(this, "Cantidad no válida o mayor a la existencia");
            }
        } catch (IllegalStateException e){
            Mensajes.error(this, e.getMessage());
        }
    }
}