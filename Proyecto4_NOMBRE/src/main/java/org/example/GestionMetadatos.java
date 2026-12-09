package org.example;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Genera y exporta un resumen legible de las colecciones e índices de la base de datos.
 */
// Obtiene información sobre la base de datos, sus colecciones y sus índices, sin cambiar los datos.
public class GestionMetadatos {

    /**
     * Obtiene el número de documentos y las definiciones de índices de cada colección.
     */
    // Recorre las colecciones y sus índices para preparar un informe de nombres, cantidades, campos y tipos de índice.
    public static String obtenerMetadatos(MongoDatabase db) {

        // StringBuilder permite ir añadiendo texto con append() sin crear un String nuevo en cada vuelta.
        StringBuilder texto = new StringBuilder();

        texto.append("===== INFORMACION DE LA BASE DE DATOS =====\n\n");

        texto.append("Base de datos: ").append(db.getName()).append("\n");
        texto.append("Gestor: MongoDB\n");

        texto.append("\n===== COLECCIONES =====\n");

        for (String nombre : db.listCollectionNames()) {

            MongoCollection<Document> coleccion = db.getCollection(nombre);

            texto.append("\n---------------------------------\n");

            texto.append("Coleccion: ").append(nombre).append("\n");

            texto.append("Numero de documentos: ").append(coleccion.countDocuments()).append("\n");

            texto.append("\nINDICES:\n");

            // listIndexes devuelve los índices de la colección, incluido el índice automático _id_.
            for (Document indice : coleccion.listIndexes()) {

                texto.append("\nNombre: ").append(indice.getString("name")).append("\n");

                Document campos = indice.get("key", Document.class);

                // Un índice puede agrupar uno o varios campos (índice compuesto).
                for (String campo : campos.keySet()) {

                    texto.append("Campo: ").append(campo).append("\n");

                    String tipo = campos.get(campo).toString();

                    if (tipo.equals("1")) {

                        texto.append("Tipo: Ascendente\n");

                    } else if (tipo.equals("-1")) {

                        texto.append("Tipo: Descendente\n");

                    } else {

                        texto.append("Tipo: ").append(tipo).append("\n");
                    }
                }

                if (campos.size() > 1) {

                    texto.append("Indice compuesto\n");
                }
            }
        }

        return texto.toString();
    }

    /**
     * Guarda el informe como UTF-8 y crea la carpeta de salida si todavía no existe.
     */
    // Crea la carpeta ficheros si hace falta y guarda el informe en un archivo de texto UTF-8.
    public static void exportar(String texto) throws IOException {

        Files.createDirectories(Path.of("ficheros"));

        Files.writeString(Path.of("ficheros", "Metadatos.txt"), texto, StandardCharsets.UTF_8);
    }
}