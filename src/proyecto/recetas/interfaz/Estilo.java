package proyecto.recetas.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.UIManager;


public final class Estilo {

    public static final Color ROJO = new Color(0xC62F3B);
    public static final Color ROJO_OSCURO = new Color(0x9E1F2B);
    public static final Color ROJO_CLARO = new Color(0xF6D5D8);
    public static final Color BLANCO = new Color(0xFFFBFB);
    public static final Color TEXTO = new Color(0x3F2327);
    public static final Color SELECCION = new Color(0xE9868F);

    private Estilo() {
    }

 
    public static void instalar() {
        UIManager.put("nimbusBase", new Color(0xD9535F));
        UIManager.put("nimbusBlueGrey", new Color(0xD8B4B8));
        UIManager.put("control", BLANCO);
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("nimbusSelectionBackground", SELECCION);
        UIManager.put("nimbusSelectedText", Color.WHITE);
        UIManager.put("nimbusFocus", ROJO);
        UIManager.put("text", TEXTO);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // Si Nimbus no está disponible se usa el aspecto por defecto
        }
    }


    public static void pintarCelda(JComponent celda, boolean seleccionada) {
        celda.setOpaque(true);
        celda.setBackground(seleccionada ? SELECCION : Color.WHITE);
        celda.setForeground(seleccionada ? Color.WHITE : TEXTO);
    }


    public static void enmarcar(RootPaneContainer ventana, JComponent contenido) {
        contenido.setOpaque(true);
        contenido.setBackground(BLANCO);
        contenido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROJO, 2),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        Cuadros fondo = new Cuadros(new BorderLayout());
        fondo.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        fondo.add(contenido, BorderLayout.CENTER);
        ventana.setContentPane(fondo);
    }


    public static class Cuadros extends JPanel {

        private static final int LADO = 40;

        public Cuadros(LayoutManager layout) {
            super(layout);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(198, 47, 59, 70));
            for (int x = 0; x < getWidth(); x += LADO * 2) {
                g.fillRect(x, 0, LADO, getHeight());
            }
            for (int y = 0; y < getHeight(); y += LADO * 2) {
                g.fillRect(0, y, getWidth(), LADO);
            }
        }
    }
}
