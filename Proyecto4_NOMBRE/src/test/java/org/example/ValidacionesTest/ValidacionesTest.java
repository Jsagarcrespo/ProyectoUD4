package org.example;

import org.example.modelos.*;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

// Pruebas de los métodos validar() de los modelos, sin abrir ventanas ni conectar a MongoDB.
public class ValidacionesTest {

    // ANIMAL CORRECTO
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void animalCorrecto() {

        Animal animal = new Animal(1, "Luna", "Perro", "Labrador", 3, "Hembra", "Animal tranquilo", new Date(), "disponible");

        // La prueba es correcta si la validación termina sin lanzar excepciones.
        assertDoesNotThrow(animal::validar);
    }

    // ANIMAL CON EDAD INCORRECTA
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void animalEdadNegativa() {

        Animal animal = new Animal(1, "Luna", "Perro", "Labrador", -3, "Hembra", "Animal tranquilo", new Date(), "disponible");

        // La prueba es correcta si se lanza la excepción indicada.
        assertThrows(IllegalArgumentException.class, animal::validar);
    }

    // ANIMAL CON ESTADO INCORRECTO
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void animalEstadoIncorrecto() {

        Animal animal = new Animal(1, "Luna", "Perro", "Labrador", 3, "Hembra", "Animal tranquilo", new Date(), "incorrecto");

        // La prueba es correcta si se lanza la excepción indicada.
        assertThrows(IllegalArgumentException.class, animal::validar);
    }

    // ADOPTANTE CORRECTO
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void adoptanteCorrecto() {

        Adoptante adoptante = new Adoptante("12345678Z", "Adoptante 1", "Apellido 1", "600000001", "Calle A", "adoptante@example.com", new Date());

        // La prueba es correcta si la validación termina sin lanzar excepciones.
        assertDoesNotThrow(adoptante::validar);
    }

    // DNI INCORRECTO
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void adoptanteDniIncorrecto() {

        Adoptante adoptante = new Adoptante("123ABC", "Adoptante 1", "Apellido 1", "600000001", "Calle A", "adoptante@example.com", new Date());

        // La prueba es correcta si se lanza la excepción indicada.
        assertThrows(IllegalArgumentException.class, adoptante::validar);
    }

    // ADOPCION CORRECTA
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void adopcionCorrecta() {

        Adopcion adopcion = new Adopcion(1, 1, "12345678Z", new Date(), null, "pendiente", "Solicitud recibida");

        // La prueba es correcta si la validación termina sin lanzar excepciones.
        assertDoesNotThrow(adopcion::validar);
    }

    // ADOPCION APROBADA SIN FECHA DE RESOLUCION
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void adopcionSinFechaResolucion() {

        Adopcion adopcion = new Adopcion(1, 1, "12345678Z", new Date(), null, "aprobada", "Solicitud aprobada");

        // La prueba es correcta si se lanza la excepción indicada.
        assertThrows(IllegalArgumentException.class, adopcion::validar);
    }

    // REFUGIO CORRECTO
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void refugioCorrecto() {

        Refugio refugio = new Refugio("Refugio Animal", "Asociacion Animal", "G00000000", "Calle A", "600000000", "refugio@example.com", new Date());

        // La prueba es correcta si la validación termina sin lanzar excepciones.
        assertDoesNotThrow(refugio::validar);
    }

    // REFUGIO SIN NOMBRE
    @Test
    // Construye un objeto de prueba y comprueba si validar() acepta o rechaza los datos según el caso.
    void refugioSinNombre() {

        Refugio refugio = new Refugio("", "Asociacion Animal", "G00000000", "Calle A", "600000000", "refugio@example.com", new Date());

        // La prueba es correcta si se lanza la excepción indicada.
        assertThrows(IllegalArgumentException.class, refugio::validar);
    }
}