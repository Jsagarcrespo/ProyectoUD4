package org.example;

import org.example.modelos.Adoptante;

import java.util.ArrayList;
import java.util.List;

// Clase contenedora para exportar varios objetos juntos a XML, con una única etiqueta raíz.
public class ListaAdoptantes {

    private List<Adoptante> lista = new ArrayList<>();

    // Constructor vacío: la lista se inicializa al crear el objeto.
    public ListaAdoptantes() {
    }

    // Añade un objeto a la lista que se utilizará para generar el XML.
    public void add(Adoptante adoptante) {
        lista.add(adoptante);
    }

    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public List<Adoptante> getListaAdoptantes() {
        return lista;
    }
}
