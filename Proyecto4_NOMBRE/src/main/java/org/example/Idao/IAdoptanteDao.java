package org.example.Idao;

import org.example.modelos.Adoptante;

import java.util.List;

// Interfaz DAO: indica qué métodos debe implementar la clase correspondiente. Aquí solo se declaran, no se ejecutan.
public interface IAdoptanteDao {

    // CRUD
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    Adoptante create(Adoptante adoptante);

    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    Adoptante find(String dni);

    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    Adoptante update(Adoptante adoptante);

    // Elimina el registro después de las comprobaciones necesarias para no dejar referencias incorrectas.
    void delete(String dni);

    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    List<Adoptante> listar();

    // PREFERENCIAS
    // Añade una preferencia no vacía, evitando duplicados sin distinguir mayúsculas.
    void anadirPreferencia(String dni, String preferencia);

    // Elimina del array la preferencia que coincide con el texto indicado.
    void eliminarPreferencia(String dni, String preferencia);

    // BUSQUEDAS AVANZADAS
    // Busca coincidencias del texto dentro del nombre, sin distinguir mayúsculas y minúsculas.
    List<Adoptante> buscarPorNombre(String nombre);

    // Busca coincidencias del texto dentro de los apellidos, sin distinguir mayúsculas y minúsculas.
    List<Adoptante> buscarPorApellidos(String apellidos);

    // Busca una preferencia completa del array, sin distinguir mayúsculas y minúsculas.
    List<Adoptante> buscarPorPreferencia(String preferencia);
}