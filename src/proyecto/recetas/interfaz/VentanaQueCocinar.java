package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import proyecto.recetas.control.Recetario;
import proyecto.recetas.logica.Dificultad;
import proyecto.recetas.logica.Etiqueta;
import proyecto.recetas.logica.RangoDuracion;
import proyecto.recetas.logica.Receta;

public class VentanaQueCocinar extends JDialog {

    private final Recetario recetario;

    private final JComboBox<String> cmbDuracion = new JComboBox<>(
            new String[]{"Todas", Formato.RANGOS[0], Formato.RANGOS[1], Formato.RANGOS[2]});
    private final JComboBox<String> cmbDificultad = new JComboBox<>(
            new String[]{"Todas", "Fácil", "Medio", "Difícil", "Experto"});
    private final JComboBox<Object> cmbEtiqueta = new JComboBox<>();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Receta", "Disponibilidad", "Dificultad", "Duración"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblResultado = new JLabel(" ");
    private List<Receta> lista = new ArrayList<>();

    public VentanaQueCocinar(Window padre, Recetario recetario) {
        super(padre, "¿Qué cocinar?", Dialog.ModalityType.APPLICATION_MODAL);
        this.recetario = recetario;

        JLabel titulo = new JLabel("¿Qué cocinar?");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        titulo.setForeground(Estilo.ROJO_OSCURO);

        JLabel ayuda = new JLabel("Recetas ordenadas según los ingredientes y utensilios que tiene disponibles.");

        JPanel encabezado = new JPanel(new BorderLayout(0, 4));
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(ayuda, BorderLayout.SOUTH);

        // Filtros
        cmbEtiqueta.addItem("Todas");
        for (Etiqueta etiqueta : recetario.listarEtiquetas()) {
            cmbEtiqueta.addItem(etiqueta);
        }

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        filtros.add(new JLabel("Duración:"));
        filtros.add(cmbDuracion);
        filtros.add(new JLabel("Dificultad:"));
        filtros.add(cmbDificultad);
        filtros.add(new JLabel("Etiqueta:"));
        filtros.add(cmbEtiqueta);

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        norte.add(encabezado, BorderLayout.NORTH);
        norte.add(filtros, BorderLayout.SOUTH);

        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ver();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JButton btnVer = new JButton("Ver receta");
        JButton btnCerrar = new JButton("Cerrar");
        btnVer.addActionListener(e -> ver());
        btnCerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        botones.add(btnVer);
        botones.add(btnCerrar);

        lblResultado.setBorder(BorderFactory.createEmptyBorder(6, 16, 0, 16));
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(lblResultado, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(sur, BorderLayout.SOUTH);
        Estilo.enmarcar(this, contenido);


        cmbDuracion.addActionListener(e -> actualizar());
        cmbDificultad.addActionListener(e -> actualizar());
        cmbEtiqueta.addActionListener(e -> actualizar());

        actualizar();
        setSize(760, 520);
        setLocationRelativeTo(padre);
    }
    private void actualizar() {
        lista = recetario.queCocinar();

        int duracion = cmbDuracion.getSelectedIndex();
        if (duracion > 0) {
            lista = recetario.filtrarPorDuracion(lista, RangoDuracion.values()[duracion - 1]);
        }

        int dificultad = cmbDificultad.getSelectedIndex();
        if (dificultad > 0) {
            lista = recetario.filtrarPorDificultad(lista, Dificultad.values()[dificultad - 1]);
        }
        Object etiqueta = cmbEtiqueta.getSelectedItem();
        if (etiqueta instanceof Etiqueta etiqueta1) {
            lista = recetario.filtrarPorEtiqueta(lista, etiqueta1);
        }
        modelo.setRowCount(0);
        for (Receta receta : lista) {
            int faltantes = receta.contarFaltantes();
            String disponibilidad = faltantes == 0 ? "Tiene todo" : "Faltan " + faltantes;
            modelo.addRow(new Object[]{
                receta.getNombre(),
                disponibilidad,
                Formato.dificultad(receta.getDificultad()),
                Formato.duracion(receta.getDuracionHoras())
            });
        }
        lblResultado.setText(lista.isEmpty()
                ? "No hay recetas que cumplan los criterios seleccionados."
                : lista.size() + (lista.size() == 1 ? " receta" : " recetas"));
    }
    private void ver() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta de la lista.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new VentanaVerReceta(this, lista.get(fila)).setVisible(true);
    }
}