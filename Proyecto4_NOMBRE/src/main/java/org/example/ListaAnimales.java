package org.example;

import org.example.modelos.Animal;

import java.util.ArrayList;
import java.util.List;

// Clase contenedora para exportar varios objetos juntos a XML, con una única etiqueta raíz.
public class ListaAnimales {

    private List<Animal> lista = new ArrayList<>();

    // Constructor vacío: la lista se inicializa al crear el objeto.
    public ListaAnimales() {
    }

    // Añade un objeto a la lista que se utilizará para generar el XML.
    public void add(Animal animal) {
        lista.add(animal);
    }

    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public List<Animal> getListaAnimales() {
        return lista;
    }
}
