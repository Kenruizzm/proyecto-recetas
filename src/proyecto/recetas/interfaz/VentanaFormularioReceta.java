package proyecto.recetas.interfaz;

    import java.awt.BorderLayout;
    import java.awt.Component;
    import java.awt.Dialog;
    import java.awt.FlowLayout;
    import java.awt.GridBagConstraints;
    import java.awt.GridBagLayout;
    import java.awt.Insets;
    import java.awt.Window;
    import java.io.File;
    import java.util.List;
    import javax.swing.BorderFactory;
    import javax.swing.DefaultListCellRenderer;
    import javax.swing.DefaultListModel;
    import javax.swing.JButton;
    import javax.swing.JComboBox;
    import javax.swing.JComponent;
    import javax.swing.JDialog;
    import javax.swing.JFileChooser;
    import javax.swing.JLabel;
    import javax.swing.JList;
    import javax.swing.JOptionPane;
    import javax.swing.JPanel;
    import javax.swing.JScrollPane;
    import javax.swing.JTabbedPane;
    import javax.swing.JTable;
    import javax.swing.JTextArea;
    import javax.swing.JTextField;
    import javax.swing.ListSelectionModel;
    import javax.swing.WindowConstants;
    import javax.swing.filechooser.FileNameExtensionFilter;
    import javax.swing.table.DefaultTableModel;
    import proyecto.recetas.control.Recetario;
    import proyecto.recetas.logica.Dificultad;
    import proyecto.recetas.logica.Etiqueta;
    import proyecto.recetas.logica.Foto;
    import proyecto.recetas.logica.Ingrediente;
    import proyecto.recetas.logica.IngredienteReceta;
    import proyecto.recetas.logica.Receta;
    import proyecto.recetas.logica.Utensilio;
    import java.awt.GridLayout;

    public class VentanaFormularioReceta extends JDialog {

        private final Recetario recetario;
        private final Receta original;
        private final Receta receta;

        // Datos básicos
        private final JTextField txtNombre = new JTextField(25);
        private final JComboBox<String> cmbDuracion = new JComboBox<>(Formato.RANGOS);
        private final JComboBox<Dificultad> cmbDificultad = new JComboBox<>(Dificultad.values());
        private final JTextField txtPorciones = new JTextField(10);
        private final JTextArea txtProcedimiento = new JTextArea(14, 45);

        // Ingredientes
        private final JComboBox<Ingrediente> cmbIngrediente = new JComboBox<>();
        private final JTextField txtCantidad = new JTextField(12);
        private final DefaultTableModel modeloIngredientes = new DefaultTableModel(
                new Object[]{"Ingrediente", "Cantidad"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        private final JTable tablaIngredientes = new JTable(modeloIngredientes);

        // Utensilios
        private final JComboBox<Utensilio> cmbUtensilio = new JComboBox<>();
        private final DefaultListModel<Utensilio> modeloUtensilios = new DefaultListModel<>();
        private final JList<Utensilio> listaUtensilios = new JList<>(modeloUtensilios);

        // Etiquetas
        private final JComboBox<String> cmbEtiqueta = new JComboBox<>();
        private final DefaultListModel<Etiqueta> modeloEtiquetas = new DefaultListModel<>();
        private final JList<Etiqueta> listaEtiquetas = new JList<>(modeloEtiquetas);

        // Fotos
        private final DefaultListModel<Foto> modeloFotos = new DefaultListModel<>();
        private final JList<Foto> listaFotos = new JList<>(modeloFotos);

        public VentanaFormularioReceta(Window padre, Recetario recetario, Receta original) {
            super(padre, original == null ? "Agregar receta" : "Editar receta",
                    Dialog.ModalityType.APPLICATION_MODAL);
            this.recetario = recetario;
            this.original = original;
            this.receta = original == null
                    ? new Receta("", 0, Dificultad.FACIL, 0, "")
                    : original.copiar();

            setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

            JTabbedPane pestanas = new JTabbedPane();
            pestanas.addTab("Datos", panelDatos());
            pestanas.addTab("Ingredientes", panelIngredientes());
            pestanas.addTab("Utensilios", panelUtensilios());
            pestanas.addTab("Procedimiento", panelProcedimiento());
            pestanas.addTab("Etiquetas", panelEtiquetas());
            pestanas.addTab("Fotos", panelFotos());

            JButton btnGuardar = new JButton(original == null ? "Crear receta" : "Guardar cambios");
            JButton btnCancelar = new JButton("Cancelar");
            btnGuardar.addActionListener(e -> confirmar());
            btnCancelar.addActionListener(e -> dispose());

            JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            abajo.add(btnCancelar);
            abajo.add(btnGuardar);

            JPanel contenido = new JPanel(new BorderLayout());
            contenido.add(pestanas, BorderLayout.CENTER);
            contenido.add(abajo, BorderLayout.SOUTH);
            Estilo.enmarcar(this, contenido);

            cargarDatosIniciales();

            setSize(800, 580);
            setLocationRelativeTo(padre);
        }
        private JPanel panelDatos() {
            cmbDificultad.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> lista, Object valor,
                        int indice, boolean seleccionada, boolean foco) {
                    super.getListCellRendererComponent(lista, valor, indice, seleccionada, foco);
                    setText(Formato.dificultad((Dificultad) valor));
                    Estilo.pintarCelda(this, seleccionada);
                    return this;
                }
            });

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            fila(panel, 0, "Nombre (obligatorio)", txtNombre);
            fila(panel, 1, "Duración aproximada", cmbDuracion);
            fila(panel, 2, "Dificultad", cmbDificultad);
            fila(panel, 3, "Porciones que rinde", txtPorciones);

            GridBagConstraints relleno = new GridBagConstraints();
            relleno.gridy = 4;
            relleno.weighty = 1;
            panel.add(new JPanel(), relleno);
            return panel;
        }
        private void fila(JPanel panel, int y, String texto, JComponent campo) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = y;
            c.insets = new Insets(8, 6, 8, 6);
            c.anchor = GridBagConstraints.WEST;
            c.gridx = 0;
            panel.add(new JLabel(texto), c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            panel.add(campo, c);
        }
        private JPanel panelIngredientes() {
            JButton btnAgregar = new JButton("Agregar a la receta");
            JButton btnNuevo = new JButton("Nuevo ingrediente...");
            JButton btnQuitar = new JButton("Quitar seleccionado");

            btnAgregar.addActionListener(e -> agregarIngrediente());
            btnNuevo.addActionListener(e -> nuevoIngrediente());
            btnQuitar.addActionListener(e -> quitarIngrediente());

            JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            fila1.add(new JLabel("Ingrediente:"));
            fila1.add(cmbIngrediente);
            fila1.add(btnNuevo);

            JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            fila2.add(new JLabel("Cantidad:"));
            fila2.add(txtCantidad);
            fila2.add(btnAgregar);

            JPanel arriba = new JPanel(new GridLayout(2, 1));
            arriba.add(fila1);
            arriba.add(fila2);

            tablaIngredientes.setRowHeight(26);
            tablaIngredientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            abajo.add(btnQuitar);

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            panel.add(arriba, BorderLayout.NORTH);
            panel.add(new JScrollPane(tablaIngredientes), BorderLayout.CENTER);
            panel.add(abajo, BorderLayout.SOUTH);
            return panel;
        }
        private JPanel panelUtensilios() {
            JButton btnAgregar = new JButton("Agregar a la receta");
            JButton btnNuevo = new JButton("Nuevo utensilio...");
            JButton btnQuitar = new JButton("Quitar seleccionado");

            btnAgregar.addActionListener(e -> agregarUtensilio());
            btnNuevo.addActionListener(e -> nuevoUtensilio());
            btnQuitar.addActionListener(e -> quitarUtensilio());

            JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            arriba.add(new JLabel("Utensilio:"));
            arriba.add(cmbUtensilio);
            arriba.add(btnAgregar);
            arriba.add(btnNuevo);

            listaUtensilios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            listaUtensilios.setFixedCellHeight(26);

            JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            abajo.add(btnQuitar);

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            panel.add(arriba, BorderLayout.NORTH);
            panel.add(new JScrollPane(listaUtensilios), BorderLayout.CENTER);
            panel.add(abajo, BorderLayout.SOUTH);
            return panel;
        }
        private JPanel panelProcedimiento() {
            txtProcedimiento.setLineWrap(true);
            txtProcedimiento.setWrapStyleWord(true);

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            panel.add(new JLabel("Procedimiento de preparación (obligatorio):"), BorderLayout.NORTH);
            panel.add(new JScrollPane(txtProcedimiento), BorderLayout.CENTER);
            return panel;
        }
        private JPanel panelEtiquetas() {
            cmbEtiqueta.setEditable(true);
            JButton btnAgregar = new JButton("Agregar etiqueta");
            JButton btnQuitar = new JButton("Quitar seleccionada");

            btnAgregar.addActionListener(e -> agregarEtiqueta());
            btnQuitar.addActionListener(e -> quitarEtiqueta());

            JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            arriba.add(new JLabel("Escriba una etiqueta nueva o elija una existente:"));
            arriba.add(cmbEtiqueta);
            arriba.add(btnAgregar);

            listaEtiquetas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            listaEtiquetas.setFixedCellHeight(26);

            JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            abajo.add(btnQuitar);

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            panel.add(arriba, BorderLayout.NORTH);
            panel.add(new JScrollPane(listaEtiquetas), BorderLayout.CENTER);
            panel.add(abajo, BorderLayout.SOUTH);
            return panel;
        }
        private JPanel panelFotos() {
            listaFotos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            listaFotos.setFixedCellHeight(26);
            listaFotos.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> lista, Object valor,
                        int indice, boolean seleccionada, boolean foco) {
                    super.getListCellRendererComponent(lista, valor, indice, seleccionada, foco);
                    setText(new File(((Foto) valor).getRuta()).getName());
                    Estilo.pintarCelda(this, seleccionada);
                    return this;
                }
            });

            JButton btnAgregar = new JButton("Agregar foto...");
            JButton btnQuitar = new JButton("Eliminar seleccionada");
            btnAgregar.addActionListener(e -> agregarFoto());
            btnQuitar.addActionListener(e -> quitarFoto());

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            botones.add(btnAgregar);
            botones.add(btnQuitar);

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            panel.add(botones, BorderLayout.NORTH);
            panel.add(new JScrollPane(listaFotos), BorderLayout.CENTER);
            return panel;
        }
        private void cargarDatosIniciales() {
            txtNombre.setText(receta.getNombre());
            cmbDuracion.setSelectedIndex(receta.getDuracionHoras() > 0
                    ? Formato.indiceDeRango(receta.getDuracionHoras()) : 0);
            cmbDificultad.setSelectedItem(receta.getDificultad());
            txtPorciones.setText(receta.getPorciones() > 0 ? String.valueOf(receta.getPorciones()) : "");
            txtProcedimiento.setText(receta.getProcedimiento());

            cargarComboIngredientes(null);
            cargarComboUtensilios(null);
            cargarComboEtiquetas();
            refrescarIngredientes();
            refrescarUtensilios();
            refrescarEtiquetas();
            refrescarFotos();
        }
        private void cargarComboIngredientes(Ingrediente seleccionar) {
            cmbIngrediente.removeAllItems();
            for (Ingrediente i : recetario.verListaIngredientes()) {
                cmbIngrediente.addItem(i);
            }
            if (seleccionar != null) {
                cmbIngrediente.setSelectedItem(seleccionar);
            }
        }
        private void cargarComboUtensilios(Utensilio seleccionar) {
            cmbUtensilio.removeAllItems();
            for (Utensilio u : recetario.verListaUtensilios()) {
                cmbUtensilio.addItem(u);
            }
            if (seleccionar != null) {
                cmbUtensilio.setSelectedItem(seleccionar);
            }
        }
        private void cargarComboEtiquetas() {
            cmbEtiqueta.removeAllItems();
            for (Etiqueta e : recetario.listarEtiquetas()) {
                cmbEtiqueta.addItem(e.getNombre());
            }
            cmbEtiqueta.setSelectedItem("");
        }
        private void refrescarIngredientes() {
            modeloIngredientes.setRowCount(0);
            for (IngredienteReceta ir : receta.getIngredientes()) {
                modeloIngredientes.addRow(new Object[]{ir.getIngrediente().getNombre(), ir.getCantidad()});
            }
        }
        private void refrescarUtensilios() {
            modeloUtensilios.clear();
            for (Utensilio u : receta.getUtensilios()) {
                modeloUtensilios.addElement(u);
            }
        }
        private void refrescarEtiquetas() {
            modeloEtiquetas.clear();
            for (Etiqueta e : receta.getEtiquetas()) {
                modeloEtiquetas.addElement(e);
            }
        }
        private void refrescarFotos() {
            modeloFotos.clear();
            for (Foto f : receta.getFotos()) {
                modeloFotos.addElement(f);
            }
        }
        private void agregarIngrediente() {
            Ingrediente ingrediente = (Ingrediente) cmbIngrediente.getSelectedItem();
            if (ingrediente == null) {
                aviso("No hay ingredientes registrados. Use «Nuevo ingrediente».");
                return;
            }
            receta.agregarIngrediente(ingrediente, txtCantidad.getText().trim());
            txtCantidad.setText("");
            refrescarIngredientes();
        }
        private void quitarIngrediente() {
            int fila = tablaIngredientes.getSelectedRow();
            if (fila < 0) {
                aviso("Seleccione un ingrediente de la tabla.");
                return;
            }
            receta.quitarIngrediente(receta.getIngredientes().get(fila).getIngrediente());
            refrescarIngredientes();
        }
        private void nuevoIngrediente() {
            while (true) {
                String nombre = JOptionPane.showInputDialog(this, "Nombre del nuevo ingrediente:",
                        "Nuevo ingrediente", JOptionPane.PLAIN_MESSAGE);
                if (nombre == null) {
                    return;
                }
                if (nombre.trim().isEmpty()) {
                    error("El nombre del ingrediente no puede estar vacío.");
                    continue;
                }
                if (recetario.agregarIngrediente(nombre)) {
                    cargarComboIngredientes(recetario.buscarIngrediente(nombre));
                    return;
                }
                error("El ingrediente ya se encuentra registrado.");
            }
        }
        private void agregarUtensilio() {
            Utensilio utensilio = (Utensilio) cmbUtensilio.getSelectedItem();
            if (utensilio == null) {
                aviso("No hay utensilios registrados. Use «Nuevo utensilio».");
                return;
            }
            receta.agregarUtensilio(utensilio);
            refrescarUtensilios();
        }
        private void quitarUtensilio() {
            Utensilio utensilio = listaUtensilios.getSelectedValue();
            if (utensilio == null) {
                aviso("Seleccione un utensilio de la lista.");
                return;
            }
            receta.quitarUtensilio(utensilio);
            refrescarUtensilios();
        }
        private void nuevoUtensilio() {
            while (true) {
                String nombre = JOptionPane.showInputDialog(this, "Nombre del nuevo utensilio:",
                        "Nuevo utensilio", JOptionPane.PLAIN_MESSAGE);
                if (nombre == null) {
                    return;
                }
                if (nombre.trim().isEmpty()) {
                    error("El nombre del utensilio no puede estar vacío.");
                    continue;
                }
                if (recetario.agregarUtensilio(nombre)) {
                    cargarComboUtensilios(recetario.buscarUtensilio(nombre));
                    return;
                }
                error("El utensilio ya se encuentra registrado.");
            }
        }
        private void agregarEtiqueta() {
            Object item = cmbEtiqueta.getEditor().getItem();
            String nombre = item == null ? "" : item.toString().trim();
            if (nombre.isEmpty()) {
                aviso("Escriba o elija una etiqueta.");
                return;
            }
            try {
                recetario.agregarEtiqueta(receta, nombre);
            } catch (Exception ex) {
                error(ex.getMessage());
                return;
            }
            refrescarEtiquetas();
            cmbEtiqueta.setSelectedItem("");
        }
        private void quitarEtiqueta() {
            Etiqueta etiqueta = listaEtiquetas.getSelectedValue();
            if (etiqueta == null) {
                aviso("Seleccione una etiqueta de la lista.");
                return;
            }
            try {
                recetario.borrarEtiqueta(receta, etiqueta);
            } catch (Exception ex) {
                error(ex.getMessage());
                return;
            }
            refrescarEtiquetas();
        }
        private void agregarFoto() {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Seleccione una foto");
            selector.setFileFilter(new FileNameExtensionFilter("Imágenes (jpg, png, gif)",
                    "jpg", "jpeg", "png", "gif"));
            if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                recetario.agregarFoto(receta, selector.getSelectedFile().getAbsolutePath());
            } catch (Exception ex) {
                error(ex.getMessage());
                return;
            }
            refrescarFotos();
        }
        private void quitarFoto() {
            Foto foto = listaFotos.getSelectedValue();
            if (foto == null) {
                aviso("Seleccione una foto de la lista.");
                return;
            }
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea eliminar la foto de la receta?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                recetario.borrarFoto(receta, foto);
            } catch (Exception ex) {
                error(ex.getMessage());
                return;
            }
            refrescarFotos();
        }
        private void confirmar() {
            double duracion = Formato.horasDeRango(cmbDuracion.getSelectedIndex());
            int porciones;
            try {
                String texto = txtPorciones.getText().trim();
                porciones = texto.isEmpty() ? 0 : Integer.parseInt(texto);
            } catch (NumberFormatException ex) {
                error("Las porciones deben ser un número entero.");
                return;
            }

            receta.setNombre(txtNombre.getText().trim());
            receta.setDuracionHoras(duracion);
            receta.setDificultad((Dificultad) cmbDificultad.getSelectedItem());
            receta.setPorciones(porciones);
            receta.setProcedimiento(txtProcedimiento.getText().trim());

            List<String> errores = recetario.validarReceta(receta, original);
            if (!errores.isEmpty()) {
                StringBuilder mensaje = new StringBuilder("Corrija lo siguiente:\n");
                for (String e : errores) {
                    mensaje.append("• ").append(e).append("\n");
                }
                error(mensaje.toString());
                return;
            }
            boolean exito = original == null
                    ? recetario.agregarReceta(receta)
                    : recetario.editarReceta(original, receta);
            if (!exito) {
                error("No se pudo guardar la receta.");
                return;
            }
            dispose();
        }
        private void aviso(String mensaje) {
            JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
        private void error(String mensaje) {
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }