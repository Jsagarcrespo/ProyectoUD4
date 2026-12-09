package org.example.Idao;

import org.bson.Document;
import org.example.modelos.Adopcion;

import java.util.Date;
import java.util.List;

// Interfaz DAO: indica qué métodos debe implementar la clase correspondiente. Aquí solo se declaran, no se ejecutan.
public interface IAdopcionDao {

    // CRUD
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    Adopcion create(Adopcion adopcion);

    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    Adopcion find(int id);

    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    Adopcion update(Adopcion adopcion);

    // Elimina el registro después de las comprobaciones necesarias para no dejar referencias incorrectas.
    void delete(int id);

    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    List<Adopcion> listar();

    // SEGUIMIENTO
    // Comprueba que la adopción está aprobada y añade un registro a su seguimiento.
    void anadirSeguimiento(int id, Document registro);

    // Devuelve los registros de seguimiento de la adopción indicada.
    List<Document> consultarSeguimiento(int id);

    // BUSQUEDAS AVANZADAS
    // Busca adopciones que tienen guardado el ID del animal indicado.
    List<Adopcion> buscarPorAnimal(int idAnimal);

    // Busca adopciones que tienen guardado el DNI del adoptante indicado.
    List<Adopcion> buscarPorAdoptante(String dni);

    // Devuelve solicitudes cuya fecha de solicitud está dentro del intervalo (ambos extremos incluidos).
    List<Adopcion> buscarPorFecha(Date desde, Date hasta);

    // Busca documentos cuyo estado coincide exactamente con el texto recibido.
    List<Adopcion> buscarPorEstado(String estado);

    // Filtra por DNI y por solicitud o resolución dentro del intervalo indicado.
    List<Adopcion> buscarPorAdoptanteYFecha(String dni, Date desde, Date hasta);
}
