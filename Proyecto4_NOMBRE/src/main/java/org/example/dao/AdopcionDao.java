package org.example.dao;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.Idao.IAdopcionDao;
import org.example.modelos.Adopcion;
import org.example.modelos.Animal;
import org.example.modelos.Adoptante;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona las solicitudes y mantiene sincronizado el estado del animal cuando
 * una adopción se aprueba, cambia o se elimina.
 */
public class AdopcionDao extends dao<Adopcion> implements IAdopcionDao {

    public AdopcionDao(MongoDatabase db) {

        super(db, "adopciones");
    }

    @Override
    protected Adopcion convertir(Document documento) {

        // El seguimiento está guardado como una lista de documentos dentro de la adopción.
        Adopcion adopcion = new Adopcion(documento.getInteger("_id"), documento.getInteger("idAnimal"), documento.getString("dniAdoptante"), documento.getDate("fechaSolicitud"), documento.getDate("fechaResolucion"), documento.getString("estado"), documento.getString("observaciones"));

        if (documento.get("seguimiento") != null) {

            adopcion.setSeguimiento(documento.getList("seguimiento", Document.class));
        }

        return adopcion;
    }

    private Document prepararDatos(Adopcion adopcion) {

        return new Document("idAnimal", adopcion.getIdAnimal()).append("dniAdoptante", adopcion.getDniAdoptante()).append("fechaSolicitud", adopcion.getFechaSolicitud()).append("fechaResolucion", adopcion.getFechaResolucion()).append("estado", adopcion.getEstado()).append("observaciones", adopcion.getObservaciones());
    }

    // Evita guardar solicitudes que apunten a entidades inexistentes o fechas incoherentes.
    private void comprobarReferencias(Adopcion adopcion) {

        AnimalDao animalDao = new AnimalDao(db);
        AdoptanteDao adoptanteDao = new AdoptanteDao(db);

        Animal animal = animalDao.find(adopcion.getIdAnimal());

        if (animal == null) {

            throw new IllegalArgumentException("El animal no existe");
        }

        Adoptante adoptante = adoptanteDao.find(adopcion.getDniAdoptante());
        if (adoptante == null) {

            throw new IllegalArgumentException("El adoptante no existe");
        }

        if (animal.getFechaIngreso() == null || adoptante.getFechaRegistro() == null) {
            throw new IllegalArgumentException("El animal o adoptante no tiene una fecha registrada válida");
        }
        if (adopcion.getFechaSolicitud().before(animal.getFechaIngreso())) {

            throw new IllegalArgumentException("La solicitud no puede ser anterior al ingreso del animal");
        }
        if (adopcion.getFechaSolicitud().before(adoptante.getFechaRegistro())) {
            throw new IllegalArgumentException("La solicitud no puede ser anterior al registro del adoptante");
        }
    }

    @Override
    public List<Adopcion> buscarPorAdoptanteYFecha(String dni, Date desde, Date hasta) {

        if (desde == null || hasta == null || desde.after(hasta)) {
            throw new IllegalArgumentException("Intervalo de fechas incorrecto");
        }
        // Solicitudes o resoluciones en el periodo, sin duplicar adopciones.
        Document intervalo = new Document("$gte", desde).append("$lte", hasta);
        List<Document> fechas = new ArrayList<>();
        fechas.add(new Document("fechaSolicitud", intervalo));
        fechas.add(new Document("fechaResolucion", intervalo));
        Document filtro = new Document("dniAdoptante", dni).append("$or", fechas);

        return buscar(filtro);
    }

    private void comprobarAprobacion(Adopcion adopcion) {

        if ("aprobada".equals(adopcion.getEstado())) {

            Document filtro = new Document("idAnimal", adopcion.getIdAnimal()).append("estado", "aprobada").append("_id", new Document("$ne", adopcion.getId()));

            // Un animal no puede tener dos adopciones aprobadas.
            if (coleccion.find(filtro).first() != null) {

                throw new IllegalArgumentException("El animal ya tiene una adopcion aprobada");
            }
        }
    }

    // Reconcilia el estado del animal con las adopciones aprobadas que aún existen.
    private void actualizarEstadoAnimal(int idAnimal) {

        Document filtro = new Document("idAnimal", idAnimal).append("estado", "aprobada");

        Document adopcion = coleccion.find(filtro).first();

        if (adopcion != null) {

            // Existe una adopcion aprobada.
            db.getCollection("animales").updateOne(new Document("_id", idAnimal), new Document("$set", new Document("estado", "adoptado")));

        } else {

            // Si ya no tiene una adopcion aprobada,
            // vuelve a estar disponible si estaba adoptado.
            db.getCollection("animales").updateOne(new Document("_id", idAnimal).append("estado", "adoptado"), new Document("$set", new Document("estado", "disponible")));
        }
    }

    @Override
    public Adopcion create(Adopcion adopcion) {

        adopcion.validar();

        comprobarReferencias(adopcion);

        comprobarAprobacion(adopcion);

        // Solo se puede registrar seguimiento en adopciones aprobadas.
        if (!"aprobada".equals(adopcion.getEstado()) && !adopcion.getSeguimiento().isEmpty()) {

            throw new IllegalArgumentException("La adopcion no esta aprobada");
        }

        for (Document registro : adopcion.getSeguimiento()) {
            comprobarFechaSeguimiento(adopcion, registro);
        }
        Document documento = prepararDatos(adopcion).append("_id", adopcion.getId()).append("seguimiento", adopcion.getSeguimiento());

        insertar(documento);

        // Actualizamos el estado del animal.
        if ("aprobada".equals(adopcion.getEstado())) {

            actualizarEstadoAnimal(adopcion.getIdAnimal());
        }

        return adopcion;
    }

    @Override
    public Adopcion find(int id) {

        return buscarUno(id);
    }

    @Override
    public Adopcion update(Adopcion adopcion) {

        adopcion.validar();

        comprobarReferencias(adopcion);

        comprobarAprobacion(adopcion);

        // Recuperamos la adopcion antes de modificarla.
        Adopcion anterior = find(adopcion.getId());

        if (anterior == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }
        if (!anterior.getSeguimiento().isEmpty()) {

            if (!"aprobada".equals(adopcion.getEstado())) {

                throw new IllegalArgumentException("No puedes cambiar el estado de una adopcion con seguimiento");
            }

            if (anterior.getIdAnimal() != adopcion.getIdAnimal() || !anterior.getDniAdoptante().equals(adopcion.getDniAdoptante())) {

                throw new IllegalArgumentException("No puedes cambiar el animal o adoptante de una adopcion con seguimiento");
            }
        }

        // El seguimiento guardado no puede ser anterior a la resolución.
        for (Document registro : anterior.getSeguimiento()) {
            comprobarFechaSeguimiento(adopcion, registro);
        }

        Document cambios = new Document("$set", prepararDatos(adopcion));

        actualizar(adopcion.getId(), cambios);

        // Comprobamos si el animal anterior debe cambiar de estado.
        if ("aprobada".equals(anterior.getEstado()) &&
                (!"aprobada".equals(adopcion.getEstado()) || anterior.getIdAnimal() != adopcion.getIdAnimal())) {

            actualizarEstadoAnimal(anterior.getIdAnimal());
        }

        // Actualizamos el estado del animal de la adopcion.
        if ("aprobada".equals(adopcion.getEstado())) {

            actualizarEstadoAnimal(adopcion.getIdAnimal());
        }

        return find(adopcion.getId());
    }

    @Override
    public void delete(int id) {

        Adopcion adopcion = find(id);

        if (adopcion == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }

        eliminar(id);

        // Si estaba aprobada, revisamos el estado del animal.
        if ("aprobada".equals(adopcion.getEstado())) {

            actualizarEstadoAnimal(adopcion.getIdAnimal());
        }
    }

    @Override
    public List<Adopcion> listar() {

        return buscar(new Document());
    }

    @Override
    public void anadirSeguimiento(int id, Document registro) {

        if (registro == null || registro.isEmpty()) {

            throw new IllegalArgumentException("El seguimiento no puede estar vacio");
        }

        Adopcion adopcion = find(id);

        if (adopcion == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }

        // Solo las adopciones aprobadas tienen seguimiento.
        if (!"aprobada".equals(adopcion.getEstado())) {

            throw new IllegalArgumentException("La adopcion no esta aprobada");
        }

        comprobarFechaSeguimiento(adopcion, registro);
        Document cambios = new Document("$push", new Document("seguimiento", registro));

        actualizar(id, cambios);
    }

    // El seguimiento solo es válido desde la resolución y no puede estar fechado en el futuro.
    private void comprobarFechaSeguimiento(Adopcion adopcion, Document registro) {
        if (registro == null || !(registro.get("fecha") instanceof Date)) {
            throw new IllegalArgumentException("El seguimiento debe tener una fecha válida");
        }
        Date fecha = registro.getDate("fecha");
        if (adopcion.getFechaResolucion() == null || fecha.before(adopcion.getFechaResolucion())) {
            throw new IllegalArgumentException("El seguimiento no puede ser anterior a la resolución");
        }
        if (fecha.after(new Date())) {
            throw new IllegalArgumentException("La fecha del seguimiento no puede ser futura");
        }
    }

    @Override
    public List<Document> consultarSeguimiento(int id) {

        Adopcion adopcion = find(id);

        if (adopcion == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }

        return adopcion.getSeguimiento();
    }

    @Override
    public List<Adopcion> buscarPorAnimal(int idAnimal) {

        return buscar(new Document("idAnimal", idAnimal));
    }

    @Override
    public List<Adopcion> buscarPorAdoptante(String dni) {

        return buscar(new Document("dniAdoptante", dni));
    }

    @Override
    public List<Adopcion> buscarPorFecha(Date desde, Date hasta) {

        if (desde == null || hasta == null || desde.after(hasta)) {

            throw new IllegalArgumentException("Intervalo de fechas incorrecto");
        }

        Document filtro = new Document("fechaSolicitud", new Document("$gte", desde).append("$lte", hasta));

        return buscar(filtro);
    }

    @Override
    public List<Adopcion> buscarPorEstado(String estado) {

        return buscar(new Document("estado", estado));
    }
}