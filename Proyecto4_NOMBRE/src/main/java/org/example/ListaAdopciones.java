package org.example;

import org.example.modelos.Adopcion;

import java.util.ArrayList;
import java.util.List;

// Clase contenedora para exportar varios objetos juntos a XML, con una única etiqueta raíz.
public class ListaAdopciones {

    private List<Adopcion> lista = new ArrayList<>();

    // Constructor vacío: la lista se inicializa al crear el objeto.
    public ListaAdopciones() {
    }

    // Añade un objeto a la lista que se utilizará para generar el XML.
    public void add(Adopcion adopcion) {
        lista.add(adopcion);
    }

    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public List<Adopcion> getListaAdopciones() {
        return lista;
    }
}
