package proyecto.recetas;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import proyecto.recetas.control.Recetario;
import proyecto.recetas.interfaz.Estilo;
import proyecto.recetas.interfaz.VentanaPrincipal;

public class ProyectoRecetas {

    public static void main(String[] args) {

        Estilo.instalar();

        SwingUtilities.invokeLater(() -> {
            try {

                Recetario recetario = new Recetario("datos/recetario.dat");
                new VentanaPrincipal(recetario).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo iniciar la aplicación: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}