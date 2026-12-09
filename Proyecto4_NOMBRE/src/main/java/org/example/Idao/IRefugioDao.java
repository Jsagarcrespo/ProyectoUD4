package org.example.Idao;

import org.example.modelos.Refugio;

// Interfaz DAO: indica qué métodos debe implementar la clase correspondiente. Aquí solo se declaran, no se ejecutan.
public interface IRefugioDao {

    // CREAR LOS DATOS INICIALES DEL REFUGIO
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    Refugio create(Refugio refugio);

    // CONSULTAR LOS DATOS
    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    Refugio find();

    // MODIFICAR LOS DATOS
    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    Refugio update(Refugio refugio);
}