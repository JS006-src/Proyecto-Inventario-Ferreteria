package com.mycompany.inventarioferreteria.vista;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Producto;
import com.mycompany.inventarioferreteria.servicio.GestorProductos;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class PanelProductos extends JPanel {
    private static final String[] COLUMNS = {"Clave", "Nombre", "Stock", "Anaquel", "Precio"};
    private static final String DEFAULT_VIEW = "Inorden por clave (ABB)";
    private static final int IMAGE_SIZE = 220;

    private final GestorProductos manager;
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0){
        @Override
        public boolean isCellEditable(int row, int column){
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel imageLabel = new JLabel("Sin imagen", SwingConstants.CENTER);
    private final JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private List<Producto> shown = List.of();
    private String viewName = "";
    private Supplier<List<Producto>> view = List::of;

    public PanelProductos(GestorProductos manager){
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()){
                showImage();
            }
        });

        imageLabel.setPreferredSize(new Dimension(IMAGE_SIZE + 20, IMAGE_SIZE + 20));
        imageLabel.setBorder(BorderFactory.createTitledBorder("Foto"));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(actionsPanel, BorderLayout.CENTER);

        add(buildSearchBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(imageLabel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        setView(DEFAULT_VIEW, manager::show);
    }

    private JPanel buildSearchBar(){
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Buscar:"));
        search.add(searchField);
        search.add(button("Por clave", e -> searchById()));
        search.add(button("Por nombre", e -> searchByName()));
        search.add(button("Mostrar todo", e -> setView(DEFAULT_VIEW, manager::show)));

        JPanel sort = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sort.add(new JLabel("Ordenar:"));
        sort.add(button("Por nombre (QuickSort)",
                e -> setView("Ordenado por nombre (QuickSort)", manager::sortByName)));
        sort.add(button("Por precio (MergeSort)",
                e -> setView("Ordenado por precio (MergeSort)", manager::sortByPrice)));

        JPanel bar = new JPanel(new GridLayout(2, 1));
        bar.add(search);
        bar.add(sort);
        return bar;
    }

    private static JButton button(String text, ActionListener listener){
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    public JButton addAction(String text, ActionListener listener){
        JButton button = button(text, listener);
        actionsPanel.add(button);
        return button;
    }

    private void searchById(){
        String id = searchField.getText().trim();
        if (id.isEmpty()){
            Mensajes.error(this, "Escribe una clave para buscar");
            return;
        }
        setView("Búsqueda por clave \"" + id + "\" (ABB)", () -> {
            Producto found = manager.searchById(id);
            if (found == null){
                return List.of();
            }
            return List.of(found);
        });
    }

    private void searchByName(){
        String name = searchField.getText().trim();
        if (name.isEmpty()){
            Mensajes.error(this, "Escribe un nombre para buscar");
            return;
        }
        setView("Búsqueda por nombre \"" + name + "\" (ABB)", () -> manager.searchByName(name));
    }

    private void setView(String name, Supplier<List<Producto>> newView){
        viewName = name;
        view = newView;
        reload();
    }

    public void reload(){
        Producto previous = getSelectedProduct();
        shown = view.get();
        model.setRowCount(0);
        for (Producto product : shown){
            model.addRow(new Object[]{
                product.getId(),
                product.getName(),
                product.getStock(),
                product.getRack(),
                product.getPrice().setScale(2).toPlainString()});
        }
        statusLabel.setText(shown.size() + " producto(s) - " + viewName);
        restoreSelection(previous);
        showImage();
    }

    private void restoreSelection(Producto previous){
        if (previous == null){
            return;
        }
        for (int i = 0; i < shown.size(); i++){
            if (shown.get(i).getId().equals(previous.getId())){
                table.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    public Producto getSelectedProduct(){
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()){
            return null;
        }
        return shown.get(row);
    }

    private void showImage(){
        imageLabel.setIcon(null);
        imageLabel.setText("Sin imagen");
        Producto product = getSelectedProduct();
        if (product == null){
            return;
        }
        try {
            BufferedImage image = ImageIO.read(new File(product.getImage()));
            if (image != null){
                imageLabel.setIcon(new ImageIcon(scale(image)));
                imageLabel.setText(null);
            }
        } catch (IOException e){
            // si el archivo no existe o no se puede leer, se queda el texto "Sin imagen"
        }
    }

    private Image scale(BufferedImage image){
        double ratio = Math.min((double) IMAGE_SIZE / image.getWidth(), (double) IMAGE_SIZE / image.getHeight());
        int width = Math.max(1, (int) (image.getWidth() * ratio));
        int height = Math.max(1, (int) (image.getHeight() * ratio));
        return image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }
}