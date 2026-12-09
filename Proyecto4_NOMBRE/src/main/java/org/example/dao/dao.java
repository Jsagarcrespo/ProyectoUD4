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
// DAO genérico: T representa el tipo de objeto que maneja cada DAO hijo. Reúne las operaciones comunes para no repetir código.
public abstract class dao<T> {

    protected MongoDatabase db;
    protected MongoCollection<Document> coleccion;

    /** Selecciona la colección que utilizarán las operaciones de este DAO. */
    // Constructor: prepara el acceso a la colección de MongoDB que corresponde a este DAO.
    public dao(MongoDatabase db, String nombreColeccion) {

        this.db = db;

        // Obtiene una referencia a la colección donde trabajará este DAO.
        coleccion = db.getCollection(nombreColeccion);
    }

    /** Convierte un documento MongoDB al modelo manejado por el DAO concreto. */
    // MongoDB devuelve un Document (campos y valores). Aquí lo transformamos en un objeto Java del modelo.
    protected abstract T convertir(Document documento);

    /** Inserta un documento y rechaza el identificador si ya existe en la colección. */
    // Guarda un documento nuevo después de comprobar que su identificador no está repetido.
    protected void insertar(Document documento) {

        if (coleccion.find(new Document("_id", documento.get("_id"))).first() != null) {

            throw new IllegalArgumentException("El identificador " + documento.get("_id") + " ya existe");
        }

        coleccion.insertOne(documento);
    }

    /** Busca y convierte un documento; devuelve {@code null} si no existe ese ID. */
    // Busca por _id y devuelve el objeto convertido, o null si no existe.
    protected T buscarUno(Object id) {

        Document documento = coleccion.find(new Document("_id", id)).first();

        if (documento == null) {
            return null;
        }

        return convertir(documento);
    }

    /** Aplica los operadores de actualización y avisa si ningún documento coincide. */
    // Aplica los cambios al documento con ese _id. Si no encuentra ninguno, lanza una excepción.
    protected void actualizar(Object id, Document cambios) {

        Document filtro = new Document("_id", id);

        // getMatchedCount indica cuántos documentos coinciden, aunque sus valores ya fueran iguales.
        if (coleccion.updateOne(filtro, cambios).getMatchedCount() == 0) {

            throw new IllegalArgumentException("El documento no existe");
        }
    }

    /** Elimina un documento y avisa si el ID solicitado no existe. */
    // Borra el registro indicado; comprueba el resultado de MongoDB para saber si existía.
    protected void eliminar(Object id) {

        Document filtro = new Document("_id", id);

        // getDeletedCount indica cuántos documentos se han eliminado realmente.
        if (coleccion.deleteOne(filtro).getDeletedCount() == 0) {

            throw new IllegalArgumentException("El documento no existe");
        }
    }

    /** Convierte en modelos todos los documentos que coinciden con el filtro. */
    // Ejecuta find con el filtro recibido. Recorre los documentos encontrados y convierte cada uno a T.
    protected List<T> buscar(Document filtro) {

        List<T> lista = new ArrayList<>();

        // Recorre los resultados de la consulta uno a uno y los transforma en objetos Java.
        for (Document documento : coleccion.find(filtro)) {

            lista.add(convertir(documento));
        }

        return lista;
    }
}