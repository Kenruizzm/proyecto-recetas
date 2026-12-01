package proyecto.recetas.control;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Comparator;

import proyecto.recetas.logica.Dificultad;
import proyecto.recetas.logica.Etiqueta;
import proyecto.recetas.logica.Foto;
import proyecto.recetas.logica.Ingrediente;
import proyecto.recetas.logica.Receta;
import proyecto.recetas.logica.RangoDuracion;
import proyecto.recetas.logica.Utensilio;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


public class Recetario {

    private String rutaArchivo;
    private List<Ingrediente> ingredientes;
    private List<Utensilio> utensilios;
    private List<Receta> recetas;

    public Recetario(String rutaArchivo) throws Exception {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new Exception("La ruta del archivo no puede estar vacía.");
        }

        this.rutaArchivo = rutaArchivo;
        this.ingredientes = new ArrayList<>();
        this.utensilios = new ArrayList<>();
        this.recetas = new ArrayList<>();

        cargarDatos();
    }

    public void cargarDatos() {
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            return;
        }

        try (ObjectInputStream entrada =
                new ObjectInputStream(new FileInputStream(archivo))) {

            Datos datos = (Datos) entrada.readObject();

            ingredientes = datos.ingredientes;
            utensilios = datos.utensilios;
            recetas = datos.recetas;

            if (ingredientes == null) ingredientes = new ArrayList<>();
            if (utensilios == null) utensilios = new ArrayList<>();
            if (recetas == null) recetas = new ArrayList<>();

        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            throw new IllegalStateException("No se pudieron cargar los datos.", ex);
        }
    }

    public void guardarDatos() {
        File archivo = new File(rutaArchivo);
        File carpeta = archivo.getAbsoluteFile().getParentFile();

        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IllegalStateException("No se pudo crear la carpeta de almacenamiento.");
        }

        Datos datos = new Datos(ingredientes, utensilios, recetas);

        try (ObjectOutputStream salida =
                new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(datos);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudieron guardar los datos.", ex);
        }
    }

    // ingredientes

    public List<Ingrediente> verListaIngredientes() {
        List<Ingrediente> copia = new ArrayList<>(ingredientes);
        copia.sort(Comparator.comparing(i -> i.getNombre().toLowerCase()));
        return copia;
    }

    public Ingrediente buscarIngrediente(String nombre) {
        if (nombre == null) return null;

        for (Ingrediente ingrediente : ingredientes) {
            if (ingrediente.getNombre().equalsIgnoreCase(nombre.trim())) {
                return ingrediente;
            }
        }
        return null;
    }

    public boolean agregarIngrediente(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()
                || buscarIngrediente(nombre) != null) {
            return false;
        }

        ingredientes.add(new Ingrediente(nombre.trim()));
        guardarDatos();
        return true;
    }

    public boolean editarIngrediente(Ingrediente ingrediente, String nuevoNombre) {
        if (ingrediente == null || !ingredientes.contains(ingrediente)
                || nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            return false;
        }

        Ingrediente existente = buscarIngrediente(nuevoNombre);
        if (existente != null && existente != ingrediente) {
            return false;
        }

        ingrediente.setNombre(nuevoNombre.trim());
        guardarDatos();
        return true;
    }

    public boolean eliminarIngrediente(Ingrediente ingrediente) {
        if (ingrediente == null || ingredienteEnUso(ingrediente)) {
            return false;
        }

        boolean eliminado = ingredientes.remove(ingrediente);
        if (eliminado) {
            guardarDatos();
        }
        return eliminado;
    }

    public void marcarIngredienteDisponible(Ingrediente ingrediente, boolean disponible) throws Exception {
        exigirIngredienteRegistrado(ingrediente);
        ingrediente.setDisponible(disponible);
        guardarDatos();
    }

    private boolean ingredienteEnUso(Ingrediente ingrediente) {
        for (Receta receta : recetas) {
            if (receta.usaIngrediente(ingrediente)) {
                return true;
            }
        }
        return false;
    }

    private void exigirIngredienteRegistrado(Ingrediente ingrediente) throws Exception {
        if (ingrediente == null || !ingredientes.contains(ingrediente)) {
            throw new Exception("El ingrediente no está registrado.");
        }
    }

    // utensilios

    public List<Utensilio> verListaUtensilios() {
        List<Utensilio> copia = new ArrayList<>(utensilios);
        copia.sort(Comparator.comparing(u -> u.getNombre().toLowerCase()));
        return copia;
    }

    public Utensilio buscarUtensilio(String nombre) {
        if (nombre == null) return null;

        for (Utensilio utensilio : utensilios) {
            if (utensilio.getNombre().equalsIgnoreCase(nombre.trim())) {
                return utensilio;
            }
        }
        return null;
    }

    public boolean agregarUtensilio(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()
                || buscarUtensilio(nombre) != null) {
            return false;
        }

        utensilios.add(new Utensilio(nombre.trim()));
        guardarDatos();
        return true;
    }

    public boolean editarUtensilio(Utensilio utensilio, String nuevoNombre) {
        if (utensilio == null || !utensilios.contains(utensilio)
                || nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            return false;
        }

        Utensilio existente = buscarUtensilio(nuevoNombre);
        if (existente != null && existente != utensilio) {
            return false;
        }

        utensilio.setNombre(nuevoNombre.trim());
        guardarDatos();
        return true;
    }

    public boolean eliminarUtensilio(Utensilio utensilio) {
        if (utensilio == null || utensilioEnUso(utensilio)) {
            return false;
        }

        boolean eliminado = utensilios.remove(utensilio);
        if (eliminado) {
            guardarDatos();
        }
        return eliminado;
    }

    public void marcarUtensilioDisponible(Utensilio utensilio, boolean disponible) throws Exception {
        exigirUtensilioRegistrado(utensilio);
        utensilio.setDisponible(disponible);
        guardarDatos();
    }

    private boolean utensilioEnUso(Utensilio utensilio) {
        for (Receta receta : recetas) {
            if (receta.usaUtensilio(utensilio)) {
                return true;
            }
        }
        return false;
    }

    private void exigirUtensilioRegistrado(Utensilio utensilio) throws Exception {
        if (utensilio == null || !utensilios.contains(utensilio)) {
            throw new Exception("El utensilio no está registrado.");
        }
    }

    // recetas

    public List<Receta> verListaRecetas() {
        List<Receta> copia = new ArrayList<>(recetas);
        copia.sort(Comparator.comparing(r -> r.getNombre().toLowerCase()));
        return copia;
    }

    public Receta verReceta(String nombre) {
        if (nombre == null) return null;

        for (Receta receta : recetas) {
            if (receta.getNombre().equalsIgnoreCase(nombre.trim())) {
                return receta;
            }
        }
        return null;
    }

    public boolean agregarReceta(Receta receta) {
        if (receta == null || !validarReceta(receta, null).isEmpty()) {
            return false;
        }

        recetas.add(receta);
        guardarDatos();
        return true;
    }

    public boolean editarReceta(Receta original, Receta modificada) {
        int indice = recetas.indexOf(original);

        if (indice == -1 || modificada == null
                || !validarReceta(modificada, original).isEmpty()) {
            return false;
        }

        recetas.set(indice, modificada);
        guardarDatos();
        return true;
    }

    public void borrarReceta(Receta receta) {
        if (recetas.remove(receta)) {
            guardarDatos();
        }
    }

    public List<String> validarReceta(Receta receta, Receta original) {
        List<String> errores = new ArrayList<>();

        if (receta == null) {
            errores.add("La receta no puede ser nula.");
            return errores;
        }

        if (receta.getNombre() == null || receta.getNombre().trim().isEmpty()) {
            errores.add("La receta debe tener un nombre.");
        } else {
            Receta existente = verReceta(receta.getNombre());
            if (existente != null && existente != original && existente != receta) {
                errores.add("Ya existe una receta con ese nombre.");
            }
        }

        if (receta.getDuracionHoras() < 0) {
            errores.add("La duración no puede ser negativa.");
        }

        if (receta.getPorciones() < 0) {
            errores.add("La cantidad de porciones no puede ser negativa.");
        }

        if (receta.getDificultad() == null) {
            errores.add("Debe seleccionar una dificultad.");
        }

        if (receta.getIngredientes().isEmpty()) {
            errores.add("La receta debe incluir al menos un ingrediente.");
        }

        if (receta.getProcedimiento() == null || receta.getProcedimiento().trim().isEmpty()) {
            errores.add("La receta debe tener un procedimiento.");
        }

        for (proyecto.recetas.logica.IngredienteReceta ingredienteReceta
                : receta.getIngredientes()) {
            if (ingredienteReceta.getIngrediente() == null
                    || !ingredientes.contains(ingredienteReceta.getIngrediente())) {
                errores.add("Todos los ingredientes deben estar registrados.");
                break;
            }
        }

        for (Utensilio utensilio : receta.getUtensilios()) {
            if (!utensilios.contains(utensilio)) {
                errores.add("Todos los utensilios deben estar registrados.");
                break;
            }
        }

        return errores;
    }

    // etiquetas
    // Estos métodos trabajan sobre la receta que se está editando en el
    // formulario; se guardan cuando se llama a agregarReceta o editarReceta.

    public void agregarEtiqueta(Receta receta, String nombre) throws Exception {
        exigirRecetaRegistrada(receta);

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El nombre de la etiqueta no puede estar vacío.");
        }

        if (!receta.tieneEtiqueta(nombre.trim())) {
            receta.agregarEtiqueta(new Etiqueta(nombre.trim()));
        }
    }

    public void borrarEtiqueta(Receta receta, Etiqueta etiqueta) throws Exception {
        exigirRecetaRegistrada(receta);
        receta.quitarEtiqueta(etiqueta);
    }

    public List<Etiqueta> listarEtiquetas() {
        List<Etiqueta> resultado = new ArrayList<>();

        for (Receta receta : recetas) {
            for (Etiqueta etiqueta : receta.getEtiquetas()) {
                boolean repetida = false;

                for (Etiqueta agregada : resultado) {
                    if (agregada.getNombre().equalsIgnoreCase(etiqueta.getNombre())) {
                        repetida = true;
                        break;
                    }
                }

                if (!repetida) resultado.add(etiqueta);
            }
        }

        return Collections.unmodifiableList(resultado);
    }

    // fotos

    public void agregarFoto(Receta receta, String ruta) throws Exception {
    exigirRecetaRegistrada(receta);

    if (ruta == null || ruta.trim().isEmpty()) {
        throw new Exception("La ruta de la foto no puede estar vacía.");
    }

    File origen = new File(ruta.trim());
    if (!origen.exists()) {
        throw new Exception("No se encontró el archivo de la foto.");
    }

    File carpeta = new File("fotos");
    if (!carpeta.exists() && !carpeta.mkdirs()) {
        throw new Exception("No se pudo crear la carpeta de fotos.");
    }

    File destino = new File(carpeta, System.currentTimeMillis() + "_" + origen.getName());
    try {
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException ex) {
        throw new Exception("No se pudo copiar la foto.");
    }

    receta.agregarFoto(new Foto("fotos/" + destino.getName()));
    
}
    
     public void borrarFoto(Receta receta, Foto foto) throws Exception {
        exigirRecetaRegistrada(receta);
        receta.quitarFoto(foto);
    }


    // consultas y filtros

    public List<Receta> queCocinar() {
        List<Receta> resultado = new ArrayList<>(recetas);
        resultado.sort(Comparator.comparingInt(Receta::contarFaltantes)
                .thenComparing(r -> r.getNombre().toLowerCase()));
        return resultado;
    }

    public List<Receta> filtrarPorDuracion(List<Receta> recetas, RangoDuracion rango) {
        List<Receta> resultado = new ArrayList<>();

        if (recetas == null || rango == null) return resultado;

        for (Receta receta : recetas) {
            if (rango.contiene(receta.getDuracionHoras())) {
                resultado.add(receta);
            }
        }

        return resultado;
    }

    public List<Receta> filtrarPorDificultad(List<Receta> recetas, Dificultad dificultad) {
        List<Receta> resultado = new ArrayList<>();

        if (recetas == null || dificultad == null) return resultado;

        for (Receta receta : recetas) {
            if (receta.getDificultad() == dificultad) {
                resultado.add(receta);
            }
        }

        return resultado;
    }

    public List<Receta> filtrarPorEtiqueta(List<Receta> recetas, Etiqueta etiqueta) {
        List<Receta> resultado = new ArrayList<>();

        if (recetas == null || etiqueta == null) return resultado;

        for (Receta receta : recetas) {
            if (receta.tieneEtiqueta(etiqueta.getNombre())) {
                resultado.add(receta);
            }
        }

        return resultado;
    }

    // Solo verifica que la receta no sea nula: puede ser un borrador que aún
    // no se ha agregado al recetario.
    private void exigirRecetaRegistrada(Receta receta) throws Exception {
        if (receta == null) {
            throw new Exception("La receta no puede ser nula.");
        }
    }

    private static class Datos implements Serializable {
        private static final long serialVersionUID = 1L;

        private final List<Ingrediente> ingredientes;
        private final List<Utensilio> utensilios;
        private final List<Receta> recetas;

        private Datos(List<Ingrediente> ingredientes, List<Utensilio> utensilios,
                List<Receta> recetas) {
            this.ingredientes = new ArrayList<>(ingredientes);
            this.utensilios = new ArrayList<>(utensilios);
            this.recetas = new ArrayList<>(recetas);
        }
    }
}