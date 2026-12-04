package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import com.mycompany.inventarioferreteria.datos.ProductoDAO;
import com.mycompany.inventarioferreteria.datos.UsuarioDAO;
import com.mycompany.inventarioferreteria.modelo.Usuario;
import com.mycompany.inventarioferreteria.servicio.Bitacora;
import com.mycompany.inventarioferreteria.servicio.GestorProductos;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class VentanaLogin extends JFrame {
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);
    private final UsuarioDAO userDao = new UsuarioDAO();

    public VentanaLogin(){
        super("Ferretería - Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        addRow(form, 0, "Usuario:", userField);
        addRow(form, 1, "Contraseña:", passField);

        JButton enter = new JButton("Entrar");
        enter.addActionListener(e -> login());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.insets = new Insets(12, 4, 4, 4);
        form.add(enter, c);

        setContentPane(form);
        getRootPane().setDefaultButton(enter);
        pack();
        setLocationRelativeTo(null);
    }

    private static void addRow(JPanel form, int row, String label, JTextField field){
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void login(){
        String name = userField.getText().trim();
        String pass = new String(passField.getPassword());
        try {
            Usuario user = userDao.find(name);
            if (user == null || !user.verifyPass(pass)){
                Mensajes.error(this, "Usuario o contraseña incorrectos");
                return;
            }
            GestorProductos manager = new GestorProductos(new Bitacora(), new ProductoDAO());
            new VentanaMenu(manager, user).setVisible(true);
            dispose();
        } catch (SQLException | IllegalStateException e){
            Mensajes.error(this, "No se pudo conectar con la base de datos: " + e.getMessage());
        }
    }
}