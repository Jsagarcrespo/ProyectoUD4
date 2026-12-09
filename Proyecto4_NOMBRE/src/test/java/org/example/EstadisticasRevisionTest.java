package org.example;

import org.bson.Document;
import org.example.modelos.Adopcion;
import org.example.modelos.Adoptante;
import org.example.modelos.Animal;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Pruebas del cálculo de estadísticas con listas de datos conocidas, sin necesidad de conectar a MongoDB.
public class EstadisticasRevisionTest {

    // Método auxiliar del test: convierte una fecha de ejemplo a Date usando el formato del proyecto.
    private Date fecha(String texto) throws Exception {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        // Desactiva las fechas flexibles: por ejemplo, 31/02 no se convierte en una fecha de marzo.
        formato.setLenient(false);
        return formato.parse(texto);
    }

    @Test
    // Prepara datos de ejemplo y comprueba los contadores, porcentajes y media contra valores calculados a mano.
    void comprobarEstadisticasConDatosConocidos() throws Exception {
        List<Animal> animales = new ArrayList<>();
        animales.add(new Animal(1, "Luna", "Perro", "Mestizo", 2, "Hembra", "", fecha("01/10/2025"), "adoptado"));
        animales.add(new Animal(2, "Rocky", "PERRO", "Mestizo", 3, "Macho", "", fecha("01/10/2025"), "adoptado"));
        animales.add(new Animal(3, "Nube", "Gato", "Mestizo", 1, "Hembra", "", fecha("01/09/2025"), "en tratamiento"));
        List<Adoptante> adoptantes = new ArrayList<>();
        adoptantes.add(new Adoptante("12345678Z", "Ana", "García", "612345678", "Calle A", "ana@example.com", fecha("01/09/2025")));
        List<Adopcion> adopciones = new ArrayList<>();
        adopciones.add(new Adopcion(1, 1, "12345678Z", fecha("02/10/2025"), fecha("11/10/2025"), "aprobada", ""));
        adopciones.add(new Adopcion(2, 2, "12345678Z", fecha("05/10/2025"), fecha("21/10/2025"), "aprobada", ""));
        adopciones.add(new Adopcion(3, 3, "12345678Z", fecha("10/10/2025"), fecha("12/10/2025"), "rechazada", ""));
        adopciones.add(new Adopcion(4, 3, "12345678Z", fecha("31/10/2025"), null, "pendiente", ""));

        Document datos = Estadisticas.calcularEstadisticas(animales, adoptantes, adopciones,
                fecha("01/10/2025"), fecha("31/10/2025"));

        assertEquals(3, datos.getInteger("totalAnimales").intValue());
        assertEquals(2, datos.getInteger("animalesIngresados").intValue());
        assertEquals(1, datos.getInteger("pendientesDeAdopcionActuales").intValue());
        assertEquals(4, datos.getInteger("solicitudes").intValue());
        assertEquals(2, datos.getInteger("adopcionesRealizadas").intValue());
        assertEquals(2, datos.getInteger("adopcionesConFecha").intValue());
        assertEquals(50.0, datos.getDouble("porcentajeAprobadas"), 0.001);
        assertEquals(25.0, datos.getDouble("porcentajeRechazadas"), 0.001);
        assertEquals(15.0, datos.getDouble("mediaDiasAdopcion"), 0.001);
        assertEquals(2, datos.get("especiesIngresadasPeriodo", Document.class).getInteger("perro").intValue());
    }

    @Test
    // Comprueba que un periodo vacío no causa división por cero y que los valores sin datos son null.
    void comprobarPeriodoSinDatos() throws Exception {
        Document datos = Estadisticas.calcularEstadisticas(new ArrayList<Animal>(), new ArrayList<Adoptante>(),
                new ArrayList<Adopcion>(), fecha("01/10/2025"), fecha("31/10/2025"));
        assertEquals(0, datos.getInteger("solicitudes").intValue());
        assertNull(datos.getDouble("porcentajeAprobadas"));
        assertNull(datos.getDouble("mediaDiasAdopcion"));
    }

    @Test
    // Comprueba que una adopción resuelta en el periodo cuenta aunque la solicitud se haya realizado antes.
    void resolucionDeSolicitudAnteriorAlPeriodo() throws Exception {
        List<Animal> animales = new ArrayList<>();
        animales.add(new Animal(1, "Luna", "Perro", "Mestizo", 2, "Hembra", "", fecha("01/09/2025"), "adoptado"));
        List<Adopcion> adopciones = new ArrayList<>();
        adopciones.add(new Adopcion(1, 1, "12345678Z", fecha("20/09/2025"), fecha("01/10/2025"), "aprobada", ""));
        Document datos = Estadisticas.calcularEstadisticas(animales, new ArrayList<Adoptante>(), adopciones,
                fecha("01/10/2025"), fecha("31/10/2025"));
        assertEquals(0, datos.getInteger("solicitudes").intValue());
        assertEquals(1, datos.getInteger("adopcionesRealizadas").intValue());
        assertEquals(30.0, datos.getDouble("mediaDiasAdopcion"), 0.001);
    }
}
