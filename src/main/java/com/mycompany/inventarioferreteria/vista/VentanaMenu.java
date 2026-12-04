package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Usuario;
import com.mycompany.inventarioferreteria.servicio.GestorProductos;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class VentanaMenu extends JFrame {
    private final GestorProductos manager;
    private final Usuario user;
    private VentanaInventario inventory;
    private VentanaVentas sales;

    public VentanaMenu(GestorProductos manager, Usuario user){
        super("Ferretería - Menú principal");
        this.manager = manager;
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel content = new JPanel(new GridLayout(4, 1, 0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        content.add(new JLabel("Bienvenido, " + user.getName(), SwingConstants.CENTER));

        JButton inventoryButton = new JButton("Inventario");
        inventoryButton.addActionListener(e -> openInventory());
        content.add(inventoryButton);

        JButton salesButton = new JButton("Ventas");
        salesButton.addActionListener(e -> openSales());
        content.add(salesButton);

        JButton logout = new JButton("Cerrar sesión");
        logout.addActionListener(e -> logout());
        content.add(logout);

        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private void openInventory(){
        if (inventory == null || !inventory.isDisplayable()){
            inventory = new VentanaInventario(manager, user);
        }
        inventory.setVisible(true);
        inventory.toFront();
    }

    private void openSales(){
        if (sales == null || !sales.isDisplayable()){
            sales = new VentanaVentas(manager);
        }
        sales.setVisible(true);
        sales.toFront();
    }

    private void logout(){
        for (Window window : Window.getWindows()){
            window.dispose();
        }
        new VentanaLogin().setVisible(true);
    }
}