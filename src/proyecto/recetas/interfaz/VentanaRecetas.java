package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import proyecto.recetas.control.Recetario;
import proyecto.recetas.logica.Receta;

public class VentanaRecetas extends JDialog {

    private final Recetario recetario;
    private final DefaultListModel<Receta> modelo = new DefaultListModel<>();
    private final JList<Receta> lista = new JList<>(modelo);

    public VentanaRecetas(Window padre, Recetario recetario) {
        super(padre, "Recetas", Dialog.ModalityType.APPLICATION_MODAL);
        this.recetario = recetario;

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(34);
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor,
                    int indice, boolean seleccionada, boolean foco) {
                super.getListCellRendererComponent(l, valor, indice, seleccionada, foco);
                setText(((Receta) valor).getNombre());
                Estilo.pintarCelda(this, seleccionada);
                setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
                return this;
            }
        });
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) {
                    ver();
                }
            }
        });
        JLabel titulo = new JLabel("Mis recetas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        titulo.setForeground(Estilo.ROJO_OSCURO);
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 14, 4, 14));

        JLabel ayuda = new JLabel("  Ordenadas alfabéticamente. Doble clic para ver una receta.");
        ayuda.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(titulo, BorderLayout.NORTH);
        norte.add(ayuda, BorderLayout.SOUTH);

        JButton btnVer = new JButton("Ver");
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnCerrar = new JButton("Cerrar");

        btnVer.addActionListener(e -> ver());
        btnAgregar.addActionListener(e -> agregar());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        botones.add(btnVer);
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnCerrar);

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        Estilo.enmarcar(this, contenido);

        cargar();
        setSize(560, 500);
        setLocationRelativeTo(padre);
    }
    private void cargar() {
        modelo.clear();
        for (Receta receta : recetario.verListaRecetas()) {
            modelo.addElement(receta);
        }
    }
    private Receta seleccionada() {
        Receta receta = lista.getSelectedValue();
        if (receta == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta de la lista.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
        return receta;
    }
    private void ver() {
        Receta receta = seleccionada();
        if (receta != null) {
            new VentanaVerReceta(this, receta).setVisible(true);
        }
    }
    private void agregar() {
        new VentanaFormularioReceta(this, recetario, null).setVisible(true);
        cargar();
    }
    private void editar() {
        Receta receta = seleccionada();
        if (receta != null) {
            new VentanaFormularioReceta(this, recetario, receta).setVisible(true);
            cargar(); // editarReceta reemplaza el objeto, se vuelve a pedir la lista
        }
    }
    private void eliminar() {
        Receta receta = seleccionada();
        if (receta == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "La receta \"" + receta.getNombre() + "\" será eliminada permanentemente.\n¿Desea continuar?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            recetario.borrarReceta(receta);
            cargar();
        }
    }
}