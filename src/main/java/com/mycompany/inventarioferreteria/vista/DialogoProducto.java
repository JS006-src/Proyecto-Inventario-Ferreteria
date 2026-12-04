package com.mycompany.inventarioferreteria.vista;

import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
/*@author alexh*/
public class DialogoProducto extends JDialog {
    private final JTextField idField = new JTextField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField stockField = new JTextField(20);
    private final JTextField rackField = new JTextField(20);
    private final JTextField priceField = new JTextField(20);
    private final JTextField imageField = new JTextField(20);
    private Producto result;

    public DialogoProducto(Frame owner, Producto existing){
        super(owner, existing == null ? "Agregar producto" : "Editar producto", true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addRow(form, 0, "Clave (9 dígitos):", idField);
        addRow(form, 1, "Nombre:", nameField);
        addRow(form, 2, "Existencia:", stockField);
        addRow(form, 3, "Anaquel:", rackField);
        addRow(form, 4, "Precio:", priceField);

        JButton choose = new JButton("Elegir...");
        choose.addActionListener(e -> chooseImage());
        JPanel imageRow = new JPanel(new BorderLayout(4, 0));
        imageRow.add(imageField, BorderLayout.CENTER);
        imageRow.add(choose, BorderLayout.EAST);
        addRow(form, 5, "Imagen:", imageRow);

        if (existing != null){
            idField.setText(existing.getId());
            idField.setEditable(false);
            nameField.setText(existing.getName());
            stockField.setText(String.valueOf(existing.getStock()));
            rackField.setText(existing.getRack());
            priceField.setText(existing.getPrice().toPlainString());
            imageField.setText(existing.getImage());
        }

        JButton save = new JButton("Guardar");
        save.addActionListener(e -> save());
        JButton cancel = new JButton("Cancelar");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    private static void addRow(JPanel form, int row, String label, JComponent field){
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }

    private void chooseImage(){
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (jpg, jpeg, png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION){
            imageField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void save(){
        int stock;
        BigDecimal price;
        try {
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException e){
            Mensajes.error(this, "La existencia debe ser un número entero");
            return;
        }
        try {
            price = new BigDecimal(priceField.getText().trim());
        } catch (NumberFormatException e){
            Mensajes.error(this, "El precio debe ser un número, por ejemplo 25.50");
            return;
        }
        try {
            Producto product = new Producto(idField.getText().trim(), nameField.getText().trim(), stock,
                    rackField.getText().trim(), price, imageField.getText().trim());
            Validador.validateProduct(product);
            result = product;
            dispose();
        } catch (IllegalArgumentException e){
            Mensajes.error(this, e.getMessage());
        }
    }

    public Producto showDialog(){
        setVisible(true);
        return result;
    }
}