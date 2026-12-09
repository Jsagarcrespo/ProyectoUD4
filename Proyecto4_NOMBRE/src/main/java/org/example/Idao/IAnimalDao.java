package org.example.Idao;

import org.bson.Document;
import org.example.modelos.Animal;

import java.util.List;

// Interfaz DAO: indica qué métodos debe implementar la clase correspondiente. Aquí solo se declaran, no se ejecutan.
public interface IAnimalDao {

    // OPERACIONES CRUD
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    Animal create(Animal animal);

    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    Animal find(int id);

    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    Animal update(Animal animal);

    // Elimina el registro después de las comprobaciones necesarias para no dejar referencias incorrectas.
    void delete(int id);

    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    List<Animal> listar();

    // HISTORIAL MEDICO
    // Añade un documento al historial médico del animal sin sustituir el resto del array.
    void anadirRegistroMedico(int id, Document registro);

    // Recupera el animal y devuelve la lista de registros médicos.
    List<Document> consultarHistorialMedico(int id);

    // BUSQUEDAS AVANZADAS
    // Busca coincidencias del texto dentro del nombre, sin distinguir mayúsculas y minúsculas.
    List<Animal> buscarPorNombre(String nombre);

    // Busca la especie completa, sin distinguir mayúsculas y minúsculas.
    List<Animal> buscarPorEspecie(String especie);

    // Busca la raza completa, sin distinguir mayúsculas y minúsculas.
    List<Animal> buscarPorRaza(String raza);

    // Busca documentos cuyo campo edad coincide exactamente con el número recibido.
    List<Animal> buscarPorEdad(int edad);

    // Busca documentos cuyo estado coincide exactamente con el texto recibido.
    List<Animal> buscarPorEstado(String estado);
}