package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import proyecto.recetas.control.Recetario;

public class VentanaPrincipal extends JFrame {

    private final Recetario recetario;

    public VentanaPrincipal(Recetario recetario) {
        super("Recetario");
        this.recetario = recetario;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardar();
            }
        });

        JLabel titulo = new JLabel("Recetario", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 32f));
        titulo.setForeground(Estilo.ROJO_OSCURO);

        JLabel subtitulo = new JLabel("Administre sus recetas y descubra qué cocinar hoy", SwingConstants.CENTER);

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        JButton btnQueCocinar = crearBoton("¿Qué cocinar?");
        JButton btnRecetas = crearBoton("Recetas");
        JButton btnAlacena = crearBoton("Alacena (ingredientes)");
        JButton btnUtensilios = crearBoton("Utensilios");

        btnQueCocinar.addActionListener(e -> new VentanaQueCocinar(this, recetario).setVisible(true));
        btnRecetas.addActionListener(e -> new VentanaRecetas(this, recetario).setVisible(true));
        btnAlacena.addActionListener(e -> new VentanaIngredientes(this, recetario).setVisible(true));
        btnUtensilios.addActionListener(e -> new VentanaUtensilios(this, recetario).setVisible(true));

        JPanel botones = new JPanel(new GridLayout(4, 1, 0, 14));
        botones.setOpaque(false);
        botones.add(btnQueCocinar);
        botones.add(btnRecetas);
        botones.add(btnAlacena);
        botones.add(btnUtensilios);


        JPanel tarjeta = new JPanel(new BorderLayout(0, 24));
        tarjeta.setBackground(Estilo.BLANCO);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.ROJO, 3),
                BorderFactory.createEmptyBorder(26, 40, 30, 40)));
        tarjeta.add(encabezado, BorderLayout.NORTH);
        tarjeta.add(botones, BorderLayout.CENTER);

        Estilo.Cuadros fondo = new Estilo.Cuadros(new GridBagLayout());
        fondo.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        fondo.add(tarjeta);

        setContentPane(fondo);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }
    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(boton.getFont().deriveFont(Font.BOLD, 16f));
        boton.setPreferredSize(new Dimension(300, 54));
        return boton;
    }
    private void guardar() {
        try {
            recetario.guardarDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron guardar los datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}