package org.example;

import com.mongodb.client.MongoDatabase;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.example.dao.AnimalDao;
import org.example.dao.AdopcionDao;
import org.example.dao.AdoptanteDao;
import org.example.modelos.Animal;
import org.example.modelos.Adopcion;
import org.example.modelos.Adoptante;
import org.bson.Document;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcula estadísticas del refugio y muestra o exporta los resultados.
 */
// Recoge los datos del refugio, calcula contadores y medias, muestra un informe y permite exportarlo.
public class Estadisticas {

    // Pide el intervalo al usuario, carga las listas desde los DAO, calcula los resultados y ofrece exportarlos.
    public static void mostrarEstadisticas(MongoDatabase db) {
        try {
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
            // Desactiva las fechas flexibles: por ejemplo, 31/02 no se convierte en una fecha de marzo.
            formato.setLenient(false);
            String inicio = JOptionPane.showInputDialog("Introduce fecha inicial (dd/MM/yyyy)");
            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (inicio == null) {
                return;
            }
            String fin = JOptionPane.showInputDialog("Introduce fecha final (dd/MM/yyyy)");
            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (fin == null) {
                return;
            }
            inicio = inicio.trim();
            fin = fin.trim();
            if (!inicio.matches("\\d{2}/\\d{2}/\\d{4}") || !fin.matches("\\d{2}/\\d{2}/\\d{4}")) {
                throw new IllegalArgumentException("Introduce las fechas en formato dd/MM/yyyy");
            }
            Date desde = formato.parse(inicio);
            Date hasta = formato.parse(fin);
            if (desde.after(hasta)) {
                throw new IllegalArgumentException("Intervalo de fechas incorrecto");
            }
            AnimalDao animalDao = new AnimalDao(db);
            AdoptanteDao adoptanteDao = new AdoptanteDao(db);
            AdopcionDao adopcionDao = new AdopcionDao(db);
            Document datos = calcularEstadisticas(animalDao.listar(), adoptanteDao.listar(), adopcionDao.listar(), desde, hasta);
            mostrarResultados(datos);
            int opcion = JOptionPane.showConfirmDialog(null, "¿Quieres exportar las estadísticas a JSON?", "Exportar", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
            File fichero = new File("ficheros/estadisticas.json");
            if (fichero.exists()) {
                int sobrescribir = JOptionPane.showConfirmDialog(null,
                        "El fichero ya existe. ¿Deseas sobrescribirlo?",
                        "Exportar", JOptionPane.YES_NO_OPTION);
                if (sobrescribir != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            exportarEstadisticas(datos);
            JOptionPane.showMessageDialog(null, "Estadísticas exportadas en ficheros/estadisticas.json");
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(null, "Introduce una fecha válida (dd/MM/yyyy)", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "No se ha podido exportar el fichero", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Calcula el informe con datos ya cargados, sin depender de MongoDB ni de la interfaz.
     * El intervalo incluye el día final completo.
     */
    // Calcula el informe únicamente con las listas recibidas. Separa los estados actuales de los ingresos y solicitudes del periodo.
    public static Document calcularEstadisticas(List<Animal> animales, List<Adoptante> adoptantes, List<Adopcion> adopciones, Date desde, Date hasta) {
        if (desde == null || hasta == null || desde.after(hasta)) {
            throw new IllegalArgumentException("Intervalo de fechas incorrecto");
        }
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(hasta);
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        calendario.add(Calendar.DAY_OF_MONTH, 1);
        // El límite exclusivo del día siguiente incluye registros de cualquier hora de "hasta".
        Date limite = calendario.getTime();

        int ingresados = 0;
        int disponibles = 0;
        int reservados = 0;
        int adoptados = 0;
        int tratamiento = 0;

        // El estado actual incluye todos los animales; los totales del periodo solo cuentan nuevos ingresos.
        int disponiblesActuales = 0;
        int reservadosActuales = 0;
        int adoptadosActuales = 0;
        int tratamientoActuales = 0;

        int nuevosAdoptantes = 0;

        int solicitudes = 0;
        int aprobadas = 0;
        int rechazadas = 0;
        int pendientes = 0;

        int adopcionesRealizadas = 0;
        int adopcionesConFecha = 0;

        double totalDias = 0;

        Document especies = new Document();

        for (Animal animal : animales) {

            // Se cuenta por separado: el estado actual puede ser distinto al que tenía al ingresar.
            if ("disponible".equals(animal.getEstado())) {
                disponiblesActuales++;
            } else if ("reservado".equals(animal.getEstado())) {
                reservadosActuales++;
            } else if ("adoptado".equals(animal.getEstado())) {
                adoptadosActuales++;
            } else if ("en tratamiento".equals(animal.getEstado())) {
                tratamientoActuales++;
            }

            // Se cuentan los ingresos y su estado actual solo si la fecha de entrada cae en el periodo.
            if (entreFechas(animal.getFechaIngreso(), desde, limite)) {

                ingresados++;

                if ("disponible".equals(animal.getEstado())) {
                    disponibles++;
                } else if ("reservado".equals(animal.getEstado())) {
                    reservados++;
                } else if ("adoptado".equals(animal.getEstado())) {
                    adoptados++;
                } else if ("en tratamiento".equals(animal.getEstado())) {
                    tratamiento++;
                }

                // Normaliza el nombre para contar Perro y PERRO como una misma especie.
                String especie = animal.getEspecie().trim().toLowerCase(Locale.ROOT);

                // Si ya se ha contado esa especie, incrementa su contador; si no, empieza en uno.
                if (especies.containsKey(especie)) {

                    int cantidad = especies.getInteger(especie);
                    especies.put(especie, cantidad + 1);

                } else {

                    especies.put(especie, 1);
                }
            }
        }

        // Los nuevos adoptantes se determinan por su fecha de registro, no por su actividad de adopción.
        for (Adoptante adoptante : adoptantes) {

            if (entreFechas(adoptante.getFechaRegistro(), desde, limite)) {

                nuevosAdoptantes++;
            }
        }

        // Cada solicitud cuenta por su fecha de solicitud; una adopción realizada cuenta por su fecha de resolución.
        for (Adopcion adopcion : adopciones) {

            if (entreFechas(adopcion.getFechaSolicitud(), desde, limite)) {

                solicitudes++;

                if ("pendiente".equals(adopcion.getEstado())) {
                    pendientes++;
                } else if ("aprobada".equals(adopcion.getEstado())) {
                    aprobadas++;
                } else if ("rechazada".equals(adopcion.getEstado())) {
                    rechazadas++;
                }
            }

            // La adopción se cuenta por fecha de resolución, aunque la solicitud sea anterior al periodo.
            if ("aprobada".equals(adopcion.getEstado()) && entreFechas(adopcion.getFechaResolucion(), desde, limite)) {

                adopcionesRealizadas++;

                Animal animal = buscarAnimal(animales, adopcion.getIdAnimal());

                if (animal != null && animal.getFechaIngreso() != null && !adopcion.getFechaResolucion().before(animal.getFechaIngreso())) {

                    // Convierte las fechas a días de calendario locales y suma los días entre ingreso y resolución.
                    LocalDate ingreso = animal.getFechaIngreso().toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDate();
                    LocalDate resolucion = adopcion.getFechaResolucion().toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDate();
                    long dias = ChronoUnit.DAYS.between(ingreso, resolucion);
                    totalDias += dias;

                    adopcionesConFecha++;
                }
            }
        }

        // Si no hay solicitudes o adopciones válidas, se dejan los porcentajes y la media sin definir.
        Double porcentajeAprobadas = null;
        Double porcentajeRechazadas = null;
        Double mediaDias = null;

        if (solicitudes > 0) {

            // Multiplica por 100 y divide entre todas las solicitudes del periodo. 100.0 permite obtener decimales.
            porcentajeAprobadas = aprobadas * 100.0 / solicitudes;
            porcentajeRechazadas = rechazadas * 100.0 / solicitudes;
        }

        if (adopcionesConFecha > 0) {

            // Divide la suma de días entre el número de adopciones con fechas válidas.
            mediaDias = totalDias / adopcionesConFecha;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        Document datos = new Document();
        datos.put("desde", formato.format(desde));
        datos.put("hasta", formato.format(hasta));
        datos.put("totalAnimales", animales.size());
        datos.put("disponiblesActuales", disponiblesActuales);
        datos.put("reservadosActuales", reservadosActuales);
        datos.put("adoptadosActuales", adoptadosActuales);
        datos.put("enTratamientoActuales", tratamientoActuales);
        datos.put("animalesIngresados", ingresados);
        datos.put("disponiblesIngresadosPeriodo", disponibles);
        datos.put("reservadosIngresadosPeriodo", reservados);
        datos.put("adoptadosIngresadosPeriodo", adoptados);
        datos.put("enTratamientoIngresadosPeriodo", tratamiento);
        datos.put("totalAdoptantes", adoptantes.size());
        datos.put("nuevosAdoptantes", nuevosAdoptantes);
        datos.put("solicitudes", solicitudes);
        datos.put("pendientes", pendientes);
        datos.put("aprobadas", aprobadas);
        datos.put("rechazadas", rechazadas);
        datos.put("adopcionesRealizadas", adopcionesRealizadas);
        datos.put("porcentajeAprobadas", porcentajeAprobadas);
        datos.put("porcentajeRechazadas", porcentajeRechazadas);
        datos.put("mediaDiasAdopcion", mediaDias);
        datos.put("especiesIngresadasPeriodo", especies);
        datos.put("pendientesDeAdopcionActuales", disponiblesActuales + reservadosActuales + tratamientoActuales);
        datos.put("adopcionesConFecha", adopcionesConFecha);
        datos.put("nota", "Los estados son actuales, no historicos. Los porcentajes se calculan sobre las solicitudes del periodo.");

        return datos;
    }

    // Busca por ID en una lista que ya está en memoria para no hacer otra consulta a MongoDB.
    private static Animal buscarAnimal(List<Animal> animales, int id) {
        for (Animal animal : animales) {
            if (animal.getId() == id) {
                return animal;
            }
        }
        return null;
    }

    // Lee los valores calculados del Document y construye un texto que se muestra en un popup con desplazamiento.
    private static void mostrarResultados(Document datos) {
        String texto = "ESTADÍSTICAS DEL REFUGIO\n\n" + "Desde: " + datos.getString("desde") + "\nHasta: " + datos.getString("hasta") + "\n\n" + "ANIMALES REGISTRADOS ACTUALMENTE\n" + "Total registrados: " + datos.getInteger("totalAnimales") + "\n" + "Disponibles: " + datos.getInteger("disponiblesActuales") + "\n" + "Reservados: " + datos.getInteger("reservadosActuales") + "\n" + "Adoptados: " + datos.getInteger("adoptadosActuales") + "\n" + "En tratamiento: " + datos.getInteger("enTratamientoActuales") + "\n" + "Pendientes de adopción (disponibles, reservados y en tratamiento): " + datos.getInteger("pendientesDeAdopcionActuales") + "\n\n" + "ANIMALES INGRESADOS EN EL PERIODO\n" + "Ingresados: " + datos.getInteger("animalesIngresados") + "\nEstado actual de estos animales:\n" + "Disponibles: " + datos.getInteger("disponiblesIngresadosPeriodo") + "\n" + "Reservados: " + datos.getInteger("reservadosIngresadosPeriodo") + "\n" + "Adoptados: " + datos.getInteger("adoptadosIngresadosPeriodo") + "\n" + "En tratamiento: " + datos.getInteger("enTratamientoIngresadosPeriodo") + "\n\n" + "ADOPTANTES\nTotal registrados: " + datos.getInteger("totalAdoptantes") + "\nNuevos adoptantes: " + datos.getInteger("nuevosAdoptantes") + "\n\n" + "SOLICITUDES REGISTRADAS EN EL PERIODO\nTotal: " + datos.getInteger("solicitudes") + "\nEstado actual de las solicitudes:\nPendientes: " + datos.getInteger("pendientes") + "\nAprobadas: " + datos.getInteger("aprobadas") + "\nRechazadas: " + datos.getInteger("rechazadas") + "\n" + "Porcentaje aprobadas: " + redondear(datos.getDouble("porcentajeAprobadas"), "%") + "\n" + "Porcentaje rechazadas: " + redondear(datos.getDouble("porcentajeRechazadas"), "%") + "\n\n" + "ADOPCIONES REALIZADAS EN EL PERIODO\n" + "Aprobadas con fecha de resolución en el periodo: " + datos.getInteger("adopcionesRealizadas") + "\n" + "Media hasta la adopción: " + redondear(datos.getDouble("mediaDiasAdopcion"), " días") + "\n" + "Adopciones utilizadas para calcular la media: " + datos.getInteger("adopcionesConFecha") + "\n\n" + "ESPECIES INGRESADAS EN EL PERIODO\n";
        Document especies = datos.get("especiesIngresadasPeriodo", Document.class);
        if (especies.isEmpty()) {
            texto += "No hay animales ingresados en el periodo.\n";
        }
        for (String especie : especies.keySet()) {
            texto += especie + ": " + especies.getInteger(especie) + "\n";
        }
        texto += "\nNota: " + datos.getString("nota");
        // Crea el cuadro de texto del popup; el JScrollPane permite desplazarse cuando el texto es largo.
        JTextArea area = new JTextArea(texto, 25, 55);
        // El usuario puede consultar el texto, pero no editarlo.
        area.setEditable(false);
        // Ajusta las líneas largas al ancho del cuadro de texto.
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        // Sitúa el cursor al principio para que el popup comience mostrando las primeras líneas.
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(null, new JScrollPane(area), "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    // Guarda los resultados calculados como JSON, incluyendo los valores nulos cuando no hay datos.
    private static void exportarEstadisticas(Document datos) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
        // Crea la carpeta de salida si todavía no existe.
        new File("ficheros").mkdirs();
        // Try con recursos cierra el archivo automáticamente al terminar, incluso si hay un error.
        try (FileWriter writer = new FileWriter("ficheros/estadisticas.json", StandardCharsets.UTF_8)) {
            // Gson convierte el objeto Java a JSON y escribe el resultado en el archivo.
            gson.toJson(datos, writer);
        }
    }

    // Devuelve true si la fecha existe, es igual o posterior al inicio y es anterior al límite exclusivo.
    private static boolean entreFechas(Date fecha, Date desde, Date limite) {
        return fecha != null && !fecha.before(desde) && fecha.before(limite);
    }

    // Convierte el número a texto con dos decimales y su unidad. Si no se puede calcular, devuelve Sin datos.
    private static String redondear(Double valor, String unidad) {
        if (valor == null) {
            return "Sin datos";
        }
        return String.format("%.2f", valor) + unidad;
    }
}
