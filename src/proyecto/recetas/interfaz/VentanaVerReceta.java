package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Window;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import proyecto.recetas.logica.Etiqueta;
import proyecto.recetas.logica.Foto;
import proyecto.recetas.logica.IngredienteReceta;
import proyecto.recetas.logica.Receta;
import proyecto.recetas.logica.Utensilio;

public class VentanaVerReceta extends JDialog {

    public VentanaVerReceta(Window padre, Receta receta) {
        super(padre, "Receta: " + receta.getNombre(), Dialog.ModalityType.APPLICATION_MODAL);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel titulo = new JLabel(receta.getNombre());
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        titulo.setForeground(Estilo.ROJO_OSCURO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        String porciones = receta.getPorciones() > 0 ? String.valueOf(receta.getPorciones()) : "No indicadas";
        JLabel resumen = new JLabel("Duración: " + Formato.duracion(receta.getDuracionHoras())
                + "     Dificultad: " + Formato.dificultad(receta.getDificultad())
                + "     Porciones: " + porciones);
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(resumen);
        contenido.add(Box.createVerticalStrut(12));

        contenido.add(seccion("Ingredientes (la casilla marcada indica que está disponible)",
                tablaIngredientes(receta)));
        contenido.add(seccion("Utensilios (la casilla marcada indica que está disponible)",
                tablaUtensilios(receta)));

        StringBuilder etiquetas = new StringBuilder();
        for (Etiqueta e : receta.getEtiquetas()) {
            if (etiquetas.length() > 0) {
                etiquetas.append(", ");
            }
            etiquetas.append(e.getNombre());
        }
        if (etiquetas.length() == 0) {
            etiquetas.append("Sin etiquetas");
        }
        contenido.add(seccion("Etiquetas", areaTexto(etiquetas.toString(), 2)));

        contenido.add(seccion("Procedimiento", areaTexto(receta.getProcedimiento(), 8)));
        contenido.add(seccion("Fotos", panelFotos(receta)));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        abajo.add(btnCerrar);

        JPanel marco = new JPanel(new BorderLayout());
        marco.add(new JScrollPane(contenido), BorderLayout.CENTER);
        marco.add(abajo, BorderLayout.SOUTH);
        Estilo.enmarcar(this, marco);

        setSize(700, 760);
        setLocationRelativeTo(padre);
    }
    private JPanel seccion(String titulo, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(componente, BorderLayout.CENTER);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }
    private JScrollPane areaTexto(String texto, int filas) {
        JTextArea area = new JTextArea(texto == null ? "" : texto, filas, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        return new JScrollPane(area);
    }
    private DefaultTableModel modeloConCasilla(Object[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columna) {
                return columna == 0 ? Boolean.class : String.class;
            }
        };
    }
    private JComponent tablaDe(DefaultTableModel modelo, int filas) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(90);
        tabla.setPreferredScrollableViewportSize(
                new Dimension(500, Math.max(1, Math.min(filas, 6)) * 26));
        return new JScrollPane(tabla);
    }
    private JComponent tablaIngredientes(Receta receta) {
        DefaultTableModel modelo = modeloConCasilla(new Object[]{"Disponible", "Ingrediente", "Cantidad"});
        for (IngredienteReceta ir : receta.getIngredientes()) {
            modelo.addRow(new Object[]{
                ir.getIngrediente().isDisponible(),
                ir.getIngrediente().getNombre(),
                ir.getCantidad() == null ? "" : ir.getCantidad().trim()
            });
        }
        return tablaDe(modelo, receta.getIngredientes().size());
    }
    private JComponent tablaUtensilios(Receta receta) {
        if (receta.getUtensilios().isEmpty()) {
            JLabel vacio = new JLabel("  Esta receta no requiere utensilios específicos.");
            vacio.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
            return vacio;
        }
        DefaultTableModel modelo = modeloConCasilla(new Object[]{"Disponible", "Utensilio"});
        for (Utensilio u : receta.getUtensilios()) {
            modelo.addRow(new Object[]{u.isDisponible(), u.getNombre()});
        }
        return tablaDe(modelo, receta.getUtensilios().size());
    }
    private JScrollPane panelFotos(Receta receta) {
        JPanel fotos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        if (receta.getFotos().isEmpty()) {
            fotos.add(new JLabel("Esta receta no tiene fotos."));
        }
        for (Foto foto : receta.getFotos()) {
            File archivo = new File(foto.getRuta());
            JLabel etiqueta;
            if (archivo.exists()) {
                Image imagen = new ImageIcon(foto.getRuta()).getImage()
                        .getScaledInstance(-1, 150, Image.SCALE_SMOOTH);
                etiqueta = new JLabel(new ImageIcon(imagen));
            } else {
                etiqueta = new JLabel("No se encontró la foto: " + archivo.getName());
            }
            fotos.add(etiqueta);
        }
        JScrollPane scroll = new JScrollPane(fotos,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setPreferredSize(new Dimension(500, 190));
        return scroll;
    }
}