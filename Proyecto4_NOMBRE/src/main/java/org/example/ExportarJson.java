package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.MongoDatabase;

import org.example.dao.AnimalDao;
import org.example.dao.AdoptanteDao;
import org.example.dao.AdopcionDao;

import org.example.modelos.Animal;
import org.example.modelos.Adoptante;
import org.example.modelos.Adopcion;

import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Exporta cada tipo de entidad del refugio como una lista JSON formateada. */
// Lee los objetos desde MongoDB y los guarda como JSON en la carpeta ficheros.
public class ExportarJson {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

    /** Carga todos los animales y los escribe en {@code ficheros/animales.json}. */
    // Recupera todos los animales, incluidos sus historiales, y los escribe en el fichero de exportación.
    public static void exportarAnimales(MongoDatabase db) throws IOException {

        AnimalDao animalDao = new AnimalDao(db);

        List<Animal> lista = animalDao.listar();

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Try con recursos cierra el archivo automáticamente al terminar, incluso si hay un error.
        try (FileWriter writer = new FileWriter("ficheros/animales.json", StandardCharsets.UTF_8)) {
            // Gson convierte el objeto Java a JSON y escribe el resultado en el archivo.
            gson.toJson(lista, writer);
        }
    }

    /** Carga todos los adoptantes y los escribe en {@code ficheros/adoptantes.json}. */
    // Recupera todos los adoptantes, incluidas sus preferencias, y los escribe en el fichero de exportación.
    public static void exportarAdoptantes(MongoDatabase db) throws IOException {

        AdoptanteDao adoptanteDao = new AdoptanteDao(db);

        List<Adoptante> lista = adoptanteDao.listar();

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Try con recursos cierra el archivo automáticamente al terminar, incluso si hay un error.
        try (FileWriter writer = new FileWriter("ficheros/adoptantes.json", StandardCharsets.UTF_8)) {
            // Gson convierte el objeto Java a JSON y escribe el resultado en el archivo.
            gson.toJson(lista, writer);
        }
    }

    /** Carga todas las solicitudes y las escribe en {@code ficheros/adopciones.json}. */
    // Recupera todas las adopciones, incluidos sus seguimientos, y las escribe en el fichero de exportación.
    public static void exportarAdopciones(MongoDatabase db) throws IOException {

        AdopcionDao adopcionDao = new AdopcionDao(db);

        List<Adopcion> lista = adopcionDao.listar();

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Try con recursos cierra el archivo automáticamente al terminar, incluso si hay un error.
        try (FileWriter writer = new FileWriter("ficheros/adopciones.json", StandardCharsets.UTF_8)) {
            // Gson convierte el objeto Java a JSON y escribe el resultado en el archivo.
            gson.toJson(lista, writer);
        }
    }
}
