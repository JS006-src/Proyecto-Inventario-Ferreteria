package com.mycompany.inventarioferreteria;
/*@author alexh*/
import com.mycompany.inventarioferreteria.vista.VentanaLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class InventarioFerreteria {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e){
            // si falla, se usa el aspecto por defecto de Swing
        }
        SwingUtilities.invokeLater(() -> new VentanaLogin().setVisible(true));
    }
}