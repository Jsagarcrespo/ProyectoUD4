package org.example;

import com.mongodb.client.MongoDatabase;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.collections.MapConverter;
import org.bson.Document;
import org.example.dao.AnimalDao;
import org.example.dao.AdoptanteDao;
import org.example.dao.AdopcionDao;
import org.example.modelos.Animal;
import org.example.modelos.Adoptante;
import org.example.modelos.Adopcion;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Exporta entidades del refugio a XML, agrupando cada lista bajo un elemento raíz.
 */
// Lee los objetos desde MongoDB y los transforma a XML usando XStream y las clases Lista.
public class ExportarXml {

    /**
     * Convierte todos los animales y los guarda bajo el elemento raíz {@code Animales}.
     */
    // Recupera todos los animales, incluidos sus historiales, y los escribe en el fichero de exportación.
    public static void exportarAnimales(MongoDatabase db) throws IOException {

        AnimalDao animalDao = new AnimalDao(db);

        ListaAnimales lista = new ListaAnimales();

        for (Animal animal : animalDao.listar()) {
            lista.add(animal);
        }

        XStream xstream = new XStream();

        xstream.alias("Animales", ListaAnimales.class);
        xstream.alias("Animal", Animal.class);

        // Evita una etiqueta extra para la lista: los objetos aparecen directamente dentro de la raíz XML.
        xstream.addImplicitCollection(ListaAnimales.class, "lista");

        // Indica a XStream cómo representar los Document de MongoDB que hay dentro de los arrays.
        xstream.registerConverter(new MapConverter(xstream.getMapper(), Document.class));

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Abre un flujo de escritura y lo cierra automáticamente al salir del try.
        try (FileOutputStream fichero = new FileOutputStream("ficheros/animales.xml")) {

            // Transforma el objeto y sus elementos a XML y escribe el resultado.
            xstream.toXML(lista, fichero);
        }
    }

    /**
     * Convierte todos los adoptantes y los guarda bajo el elemento raíz {@code Adoptantes}.
     */
    // Recupera todos los adoptantes, incluidas sus preferencias, y los escribe en el fichero de exportación.
    public static void exportarAdoptantes(MongoDatabase db) throws IOException {

        AdoptanteDao adoptanteDao = new AdoptanteDao(db);

        ListaAdoptantes lista = new ListaAdoptantes();

        for (Adoptante adoptante : adoptanteDao.listar()) {
            lista.add(adoptante);
        }

        XStream xstream = new XStream();

        xstream.alias("Adoptantes", ListaAdoptantes.class);
        xstream.alias("Adoptante", Adoptante.class);

        // Evita una etiqueta extra para la lista: los objetos aparecen directamente dentro de la raíz XML.
        xstream.addImplicitCollection(ListaAdoptantes.class, "lista");

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Abre un flujo de escritura y lo cierra automáticamente al salir del try.
        try (FileOutputStream fichero = new FileOutputStream("ficheros/adoptantes.xml")) {

            // Transforma el objeto y sus elementos a XML y escribe el resultado.
            xstream.toXML(lista, fichero);
        }
    }

    /**
     * Convierte las solicitudes y las guarda bajo el elemento raíz {@code Adopciones}.
     */
    // Recupera todas las adopciones, incluidos sus seguimientos, y las escribe en el fichero de exportación.
    public static void exportarAdopciones(MongoDatabase db) throws IOException {

        AdopcionDao adopcionDao = new AdopcionDao(db);

        ListaAdopciones lista = new ListaAdopciones();

        for (Adopcion adopcion : adopcionDao.listar()) {
            lista.add(adopcion);
        }

        XStream xstream = new XStream();

        xstream.alias("Adopciones", ListaAdopciones.class);
        xstream.alias("Adopcion", Adopcion.class);

        // Evita una etiqueta extra para la lista: los objetos aparecen directamente dentro de la raíz XML.
        xstream.addImplicitCollection(ListaAdopciones.class, "lista");

        // Indica a XStream cómo representar los Document de MongoDB que hay dentro de los arrays.
        xstream.registerConverter(new MapConverter(xstream.getMapper(), Document.class));

        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();

        // Abre un flujo de escritura y lo cierra automáticamente al salir del try.
        try (FileOutputStream fichero = new FileOutputStream("ficheros/adopciones.xml")) {

            // Transforma el objeto y sus elementos a XML y escribe el resultado.
            xstream.toXML(lista, fichero);
        }
    }
}
