package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import java.awt.Component;
import javax.swing.JOptionPane;

final class Mensajes {

    private Mensajes(){}

    static void error(Component parent, String message){
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message){
        JOptionPane.showMessageDialog(parent, message, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}