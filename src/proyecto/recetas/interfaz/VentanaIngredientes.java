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
import proyecto.recetas.logica.Ingrediente;

public class VentanaIngredientes extends JDialog {

    private final Recetario recetario;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Ingrediente> lista;

    public VentanaIngredientes(Window padre, Recetario recetario) {
        super(padre, "Alacena: ingredientes", Dialog.ModalityType.APPLICATION_MODAL);
        this.recetario = recetario;

        modelo = new DefaultTableModel(new Object[]{"Ingrediente", "En la alacena"}, 0) {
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

        JLabel titulo = new JLabel("Ingredientes registrados");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        titulo.setForeground(Estilo.ROJO_OSCURO);
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 14, 4, 14));

        JLabel ayuda = new JLabel("  Doble clic sobre un ingrediente para marcarlo como disponible o no disponible.");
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

    private void cargar(Ingrediente seleccionar) {
        lista = recetario.verListaIngredientes();
        modelo.setRowCount(0);
        for (Ingrediente i : lista) {
            modelo.addRow(new Object[]{i.getNombre(), i.isDisponible()});
        }
        int indice = lista.indexOf(seleccionar);
        if (indice >= 0) {
            tabla.setRowSelectionInterval(indice, indice);
        }
    }

    private Ingrediente seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un ingrediente de la lista.",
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
            String nombre = JOptionPane.showInputDialog(this, "Nombre del ingrediente:",
                    "Agregar ingrediente", JOptionPane.PLAIN_MESSAGE);
            if (nombre == null) {
                return;
            }
            if (nombre.trim().isEmpty()) {
                error("El nombre del ingrediente no puede estar vacío.");
                continue;
            }
            if (recetario.agregarIngrediente(nombre)) {
                cargar(recetario.buscarIngrediente(nombre));
                return;
            }
            error("El ingrediente ya se encuentra registrado.");
        }
    }

    private void editar() {
        Ingrediente seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        String propuesta = seleccionado.getNombre();
        while (true) {
            String nuevo = JOptionPane.showInputDialog(this, "Nuevo nombre del ingrediente:", propuesta);
            if (nuevo == null) {
                return;
            }
            propuesta = nuevo;
            if (nuevo.trim().isEmpty()) {
                error("El nombre del ingrediente no puede estar vacío.");
                continue;
            }
            if (recetario.editarIngrediente(seleccionado, nuevo)) {
                cargar(seleccionado);
                return;
            }
            error("El nombre del ingrediente ya está siendo utilizado.");
        }
    }

    private void eliminar() {
        Ingrediente seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar el ingrediente \"" + seleccionado.getNombre() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!recetario.eliminarIngrediente(seleccionado)) {
            error("El ingrediente no puede ser eliminado porque está siendo usado en una receta.");
            return;
        }
        cargar(null);
    }

    private void cambiarDisponibilidad() {
        Ingrediente seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            recetario.marcarIngredienteDisponible(seleccionado, !seleccionado.isDisponible());
            cargar(seleccionado);
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }
}
