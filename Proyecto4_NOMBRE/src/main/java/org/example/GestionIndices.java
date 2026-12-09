package org.example;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

// Crea índices sobre los campos que se consultan con frecuencia. MongoDB decide si usa el índice en cada consulta.
public class GestionIndices {

    // Selecciona cada colección y crea índices ascendentes en los campos de búsqueda. Un índice idéntico ya existente no se duplica.
    public static void crearIndices(MongoDatabase db) {

        MongoCollection<Document> animales = db.getCollection("animales");

        // El valor 1 indica orden ascendente. Los índices ocupan espacio y pueden acelerar las búsquedas compatibles.
        animales.createIndex(new Document("especie", 1));
        animales.createIndex(new Document("raza", 1));
        animales.createIndex(new Document("edad", 1));
        animales.createIndex(new Document("estado", 1));


        MongoCollection<Document> adoptantes = db.getCollection("adoptantes");

        adoptantes.createIndex(new Document("preferencias", 1));


        MongoCollection<Document> adopciones = db.getCollection("adopciones");

        adopciones.createIndex(new Document("idAnimal", 1));
        adopciones.createIndex(new Document("dniAdoptante", 1));
        adopciones.createIndex(new Document("fechaSolicitud", 1));
        adopciones.createIndex(new Document("fechaResolucion", 1));
        adopciones.createIndex(new Document("estado", 1));
    }
}