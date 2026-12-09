package org.example;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoDatabase;

// Centraliza la conexión a MongoDB para que todas las ventanas y DAO usen la misma base de datos.
public class DatabaseConnection implements AutoCloseable {

    private MongoClient mongo;
    private MongoDatabase db;

    /**
     * Abre la base de datos MongoDB predeterminada de la aplicación.
     */
    // Constructor: usa refugio por defecto o configura el cliente local si se recibe otro nombre de base.
    public DatabaseConnection() {

        this("refugio");
    }

    /**
     * Crea un cliente para el servidor MongoDB local y selecciona la base de datos indicada.
     * MongoDB crea la base de datos cuando se realiza la primera escritura.
     */
    // Constructor: usa refugio por defecto o configura el cliente local si se recibe otro nombre de base.
    public DatabaseConnection(String nombreBD) {

        MongoClientOptions opciones = MongoClientOptions.builder()
                // Tiempo máximo para encontrar un servidor MongoDB, en milisegundos.
                .serverSelectionTimeout(5000)
                // Tiempo máximo para establecer la conexión de red.
                .connectTimeout(3000)
                // Tiempo de espera de las operaciones de red; no convierte la consulta en asíncrona.
                .socketTimeout(5000).build();
        mongo = new MongoClient(new ServerAddress("localhost", 27017), opciones);

        db = mongo.getDatabase(nombreBD);
    }

    /**
     * Devuelve la base seleccionada para que los DAO y las ventanas ejecuten consultas.
     */
    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public MongoDatabase getDatabase() {

        return db;
    }

    /**
     * Cierra el cliente MongoDB y libera los recursos de red asociados.
     */
    @Override
    // Libera la conexión y los recursos de red cuando ya no se necesitan.
    public void close() {

        mongo.close();
    }
}