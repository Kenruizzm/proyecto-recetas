package proyecto.recetas.interfaz;

import proyecto.recetas.logica.Dificultad;
import proyecto.recetas.logica.RangoDuracion;


public class Formato {


    public static final String[] RANGOS = {
        "De 0 a 30 min", "De 30 min a 1 hora", "De 1 hora a más"
    };


    private static final double[] HORAS_POR_RANGO = {0.25, 0.75, 1.5};

    private Formato() {
    }

    public static double horasDeRango(int indice) {
        return HORAS_POR_RANGO[indice];
    }

    public static int indiceDeRango(double horas) {
        RangoDuracion[] rangos = RangoDuracion.values();
        for (int i = 0; i < rangos.length; i++) {
            if (rangos[i].contiene(horas)) {
                return i;
            }
        }
        return 0;
    }

    public static String duracion(double horas) {
        if (horas <= 0) {
            return "No indicada";
        }
        return RANGOS[indiceDeRango(horas)];
    }

    public static String dificultad(Dificultad dificultad) {
        if (dificultad == null) {
            return "";
        }
        switch (dificultad) {
            case FACIL:
                return "Fácil";
            case MEDIO:
                return "Medio";
            case DIFICIL:
                return "Difícil";
            default:
                return "Experto";
        }
    }
}
