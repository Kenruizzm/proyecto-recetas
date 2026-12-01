package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import proyecto.recetas.control.Recetario;
import proyecto.recetas.logica.Utensilio;

public class VentanaUtensilios extends JDialog {

    private final Recetario recetario;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Utensilio> lista;

    public VentanaUtensilios(Window padre, Recetario recetario) {
        super(padre, "Utensilios", Dialog.ModalityType.APPLICATION_MODAL);
        this.recetario = recetario;

        modelo = new DefaultTableModel(new Object[]{"Utensilio", "En la cocina"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columna) {
                return columna == 1 ? Boolean.class : String.class;
            }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(1).setMaxWidth(130);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && fila >= 0) {
                    tabla.setRowSelectionInterval(fila, fila);
                    cambiarDisponibilidad();
                }
            }
        });

        JLabel titulo = new JLabel("Utensilios registrados");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        titulo.setForeground(Estilo.ROJO_OSCURO);
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 14, 4, 14));

        JLabel ayuda = new JLabel("  Doble clic sobre un utensilio para marcarlo como disponible o no disponible.");
        ayuda.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(titulo, BorderLayout.NORTH);
        norte.add(ayuda, BorderLayout.SOUTH);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnDisponible = new JButton("Disponible / No disponible");
        JButton btnCerrar = new JButton("Cerrar");

        btnAgregar.addActionListener(e -> agregar());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnDisponible.addActionListener(e -> cambiarDisponibilidad());
        btnCerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnDisponible);
        botones.add(btnCerrar);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        Estilo.enmarcar(this, contenido);

        cargar(null);
        setSize(640, 460);
        setLocationRelativeTo(padre);
    }

    private void cargar(Utensilio seleccionar) {
        lista = recetario.verListaUtensilios();
        modelo.setRowCount(0);
        for (Utensilio u : lista) {
            modelo.addRow(new Object[]{u.getNombre(), u.isDisponible()});
        }
        int indice = lista.indexOf(seleccionar);
        if (indice >= 0) {
            tabla.setRowSelectionInterval(indice, indice);
        }
    }

    private Utensilio seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un utensilio de la lista.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return lista.get(fila);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void agregar() {
        while (true) {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del utensilio:",
                    "Agregar utensilio", JOptionPane.PLAIN_MESSAGE);
            if (nombre == null) {
                return;
            }
            if (nombre.trim().isEmpty()) {
                error("El nombre del utensilio no puede estar vacío.");
                continue;
            }
            if (recetario.agregarUtensilio(nombre)) {
                cargar(recetario.buscarUtensilio(nombre));
                return;
            }
            error("El utensilio ya se encuentra registrado.");
        }
    }

    private void editar() {
        Utensilio seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        String propuesta = seleccionado.getNombre();
        while (true) {
            String nuevo = JOptionPane.showInputDialog(this, "Nuevo nombre del utensilio:", propuesta);
            if (nuevo == null) {
                return;
            }
            propuesta = nuevo;
            if (nuevo.trim().isEmpty()) {
                error("El nombre del utensilio no puede estar vacío.");
                continue;
            }
            if (recetario.editarUtensilio(seleccionado, nuevo)) {
                cargar(seleccionado);
                return;
            }
            error("El nombre del utensilio ya está siendo utilizado.");
        }
    }

    private void eliminar() {
        Utensilio seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar el utensilio \"" + seleccionado.getNombre() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!recetario.eliminarUtensilio(seleccionado)) {
            error("El utensilio no puede ser eliminado porque está siendo usado en una receta.");
            return;
        }
        cargar(null);
    }

    private void cambiarDisponibilidad() {
        Utensilio seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            recetario.marcarUtensilioDisponible(seleccionado, !seleccionado.isDisponible());
            cargar(seleccionado);
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }
}
