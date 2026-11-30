package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Reúne las operaciones MongoDB comunes a los DAO de cada entidad.
 * Cada subclase convierte los documentos almacenados a su tipo de modelo.
 */
public abstract class dao<T> {

    protected MongoDatabase db;
    protected MongoCollection<Document> coleccion;

    /** Selecciona la colección que utilizarán las operaciones de este DAO. */
    public dao(MongoDatabase db, String nombreColeccion) {

        this.db = db;

        coleccion = db.getCollection(nombreColeccion);
    }

    /** Convierte un documento MongoDB al modelo manejado por el DAO concreto. */
    protected abstract T convertir(Document documento);

    /** Inserta un documento y rechaza el identificador si ya existe en la colección. */
    protected void insertar(Document documento) {

        if (coleccion.find(new Document("_id", documento.get("_id"))).first() != null) {

            throw new IllegalArgumentException("El identificador " + documento.get("_id") + " ya existe");
        }

        coleccion.insertOne(documento);
    }

    /** Busca y convierte un documento; devuelve {@code null} si no existe ese ID. */
    protected T buscarUno(Object id) {

        Document documento = coleccion.find(new Document("_id", id)).first();

        if (documento == null) {
            return null;
        }

        return convertir(documento);
    }

    /** Aplica los operadores de actualización y avisa si ningún documento coincide. */
    protected void actualizar(Object id, Document cambios) {

        Document filtro = new Document("_id", id);

        if (coleccion.updateOne(filtro, cambios).getMatchedCount() == 0) {

            throw new IllegalArgumentException("El documento no existe");
        }
    }

    /** Elimina un documento y avisa si el ID solicitado no existe. */
    protected void eliminar(Object id) {

        Document filtro = new Document("_id", id);

        if (coleccion.deleteOne(filtro).getDeletedCount() == 0) {

            throw new IllegalArgumentException("El documento no existe");
        }
    }

    /** Convierte en modelos todos los documentos que coinciden con el filtro. */
    protected List<T> buscar(Document filtro) {

        List<T> lista = new ArrayList<>();

        for (Document documento : coleccion.find(filtro)) {

            lista.add(convertir(documento));
        }

        return lista;
    }
}