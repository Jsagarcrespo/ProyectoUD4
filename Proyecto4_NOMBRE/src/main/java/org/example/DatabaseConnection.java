package org.example;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoDatabase;

public class DatabaseConnection implements AutoCloseable {

    private MongoClient mongo;
    private MongoDatabase db;

    /** Abre la base de datos MongoDB predeterminada de la aplicación. */
    public DatabaseConnection() {

        this("refugio");
    }

    /**
     * Crea un cliente para el servidor MongoDB local y selecciona la base de datos indicada.
     * MongoDB crea la base de datos cuando se realiza la primera escritura.
     */
    public DatabaseConnection(String nombreBD) {

        MongoClientOptions opciones = MongoClientOptions.builder()
                .serverSelectionTimeout(5000)
                .connectTimeout(3000)
                .socketTimeout(5000)
                .build();
        mongo = new MongoClient(new ServerAddress("localhost", 27017), opciones);

        db = mongo.getDatabase(nombreBD);
    }

    /** Devuelve la base seleccionada para que los DAO y las ventanas ejecuten consultas. */
    public MongoDatabase getDatabase() {

        return db;
    }

    /** Cierra el cliente MongoDB y libera los recursos de red asociados. */
    @Override
    public void close() {

        mongo.close();
    }
}