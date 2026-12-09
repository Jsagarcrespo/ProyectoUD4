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
// Gestiona las adopciones, comprueba sus referencias y actualiza el estado guardado del animal.
public class AdopcionDao extends dao<Adopcion> implements IAdopcionDao {

    // Constructor: prepara el acceso a la colección de MongoDB que corresponde a este DAO.
    public AdopcionDao(MongoDatabase db) {

        // Llama al constructor del DAO padre y le indica el nombre de la colección.
        super(db, "adopciones");
    }

    @Override
    // MongoDB devuelve un Document (campos y valores). Aquí lo transformamos en un objeto Java del modelo.
    protected Adopcion convertir(Document documento) {

        // El seguimiento está guardado como una lista de documentos dentro de la adopción.
        Adopcion adopcion = new Adopcion(documento.getInteger("_id"), documento.getInteger("idAnimal"), documento.getString("dniAdoptante"), documento.getDate("fechaSolicitud"), documento.getDate("fechaResolucion"), documento.getString("estado"), documento.getString("observaciones"));

        if (documento.get("seguimiento") != null) {

            adopcion.setSeguimiento(documento.getList("seguimiento", Document.class));
        }

        return adopcion;
    }

    // Convierte los atributos del objeto en campos BSON. No incluye el identificador ni los arrays gestionados por separado, si existen.
    private Document prepararDatos(Adopcion adopcion) {

        Document documento = new Document();
        documento.put("idAnimal", adopcion.getIdAnimal());
        documento.put("dniAdoptante", adopcion.getDniAdoptante());
        documento.put("fechaSolicitud", adopcion.getFechaSolicitud());
        documento.put("fechaResolucion", adopcion.getFechaResolucion());
        documento.put("estado", adopcion.getEstado());
        documento.put("observaciones", adopcion.getObservaciones());

        return documento;
    }

    // Evita guardar solicitudes que apunten a entidades inexistentes o fechas incoherentes.
    // Comprueba que el animal y el adoptante existen y que la solicitud no es anterior a sus fechas de registro.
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
    // Filtra por DNI y por solicitud o resolución dentro del intervalo indicado.
    public List<Adopcion> buscarPorAdoptanteYFecha(String dni, Date desde, Date hasta) {

        if (desde == null || hasta == null || desde.after(hasta)) {
            throw new IllegalArgumentException("Intervalo de fechas incorrecto");
        }
        // Solicitudes o resoluciones en el periodo, sin duplicar adopciones.
        // $gte significa mayor o igual y $lte menor o igual: los dos extremos están incluidos.
        Document intervalo = new Document("$gte", desde).append("$lte", hasta);
        List<Document> fechas = new ArrayList<>();
        fechas.add(new Document("fechaSolicitud", intervalo));
        fechas.add(new Document("fechaResolucion", intervalo));
        // $or permite que coincida la fecha de solicitud o la fecha de resolución.
        Document filtro = new Document("dniAdoptante", dni).append("$or", fechas);

        return buscar(filtro);
    }

    // Si se está aprobando una adopción, busca si ya hay otra aprobada para ese animal. Excluye la propia adopción.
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
    // Busca una adopción aprobada: si existe marca el animal como adoptado; si ya no existe y estaba adoptado, lo deja disponible.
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
    // Valida referencias, fechas, estado y seguimiento; inserta la adopción y, si está aprobada, actualiza el animal en otra escritura.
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

        // Primera escritura: guarda la adopción. El estado del animal se actualiza después, sin una transacción conjunta.
        insertar(documento);

        // Actualizamos el estado del animal.
        if ("aprobada".equals(adopcion.getEstado())) {

            actualizarEstadoAnimal(adopcion.getIdAnimal());
        }

        return adopcion;
    }

    @Override
    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    public Adopcion find(int id) {

        return buscarUno(id);
    }

    @Override
    // Recupera la adopción anterior, protege su seguimiento, guarda los cambios y sincroniza los animales afectados.
    public Adopcion update(Adopcion adopcion) {

        adopcion.validar();

        comprobarReferencias(adopcion);

        comprobarAprobacion(adopcion);

        // Recuperamos la adopcion antes de modificarla.
        Adopcion anterior = find(adopcion.getId());

        if (anterior == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }
        // Si ya hay seguimiento, no se permite cambiar el estado a no aprobado ni cambiar el animal o adoptante.
        if (!anterior.getSeguimiento().isEmpty()) {

            if (!"aprobada".equals(adopcion.getEstado())) {

                throw new IllegalArgumentException("No puedes cambiar el estado de una adopcion con seguimiento");
            }

            if (anterior.getIdAnimal() != adopcion.getIdAnimal() || !anterior.getDniAdoptante().equals(adopcion.getDniAdoptante())) {

                throw new IllegalArgumentException("No puedes cambiar el animal o adoptante de una adopcion con seguimiento");
            }
        }

        // El seguimiento guardado no puede ser anterior a la resolución.
        // Revisa las fechas de los registros existentes antes de aceptar una nueva resolución.
        for (Document registro : anterior.getSeguimiento()) {
            comprobarFechaSeguimiento(adopcion, registro);
        }

        // $set cambia solo los campos indicados; los demás se conservan.
        Document cambios = new Document("$set", prepararDatos(adopcion));

        actualizar(adopcion.getId(), cambios);

        // Comprobamos si el animal anterior debe cambiar de estado.
        boolean estabaAprobada = "aprobada".equals(anterior.getEstado());
        boolean sigueAprobada = "aprobada".equals(adopcion.getEstado());
        boolean cambioAnimal = anterior.getIdAnimal() != adopcion.getIdAnimal();

        if (estabaAprobada && (!sigueAprobada || cambioAnimal)) {

            actualizarEstadoAnimal(anterior.getIdAnimal());
        }

        // Actualizamos el estado del animal de la adopcion.
        if (sigueAprobada) {

            actualizarEstadoAnimal(adopcion.getIdAnimal());
        }

        return find(adopcion.getId());
    }

    @Override
    // Borra la adopción y, si estaba aprobada, vuelve a comprobar el estado de su animal.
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
    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    public List<Adopcion> listar() {

        return buscar(new Document());
    }

    @Override
    // Comprueba que la adopción está aprobada y añade un registro a su seguimiento.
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
        // $push añade un elemento al final del array sin borrar los anteriores.
        Document cambios = new Document("$push", new Document("seguimiento", registro));

        actualizar(id, cambios);
    }

    // El seguimiento solo es válido desde la resolución y no puede estar fechado en el futuro.
    // Comprueba que el registro contiene una fecha válida, no anterior a la resolución ni posterior al momento actual.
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
    // Devuelve los registros de seguimiento de la adopción indicada.
    public List<Document> consultarSeguimiento(int id) {

        Adopcion adopcion = find(id);

        if (adopcion == null) {

            throw new IllegalArgumentException("La adopcion no existe");
        }

        return adopcion.getSeguimiento();
    }

    @Override
    // Busca adopciones que tienen guardado el ID del animal indicado.
    public List<Adopcion> buscarPorAnimal(int idAnimal) {

        return buscar(new Document("idAnimal", idAnimal));
    }

    @Override
    // Busca adopciones que tienen guardado el DNI del adoptante indicado.
    public List<Adopcion> buscarPorAdoptante(String dni) {

        return buscar(new Document("dniAdoptante", dni));
    }

    @Override
    // Devuelve solicitudes cuya fecha de solicitud está dentro del intervalo (ambos extremos incluidos).
    public List<Adopcion> buscarPorFecha(Date desde, Date hasta) {

        if (desde == null || hasta == null || desde.after(hasta)) {

            throw new IllegalArgumentException("Intervalo de fechas incorrecto");
        }

        Document filtro = new Document("fechaSolicitud", new Document("$gte", desde).append("$lte", hasta));

        return buscar(filtro);
    }

    @Override
    // Busca documentos cuyo estado coincide exactamente con el texto recibido.
    public List<Adopcion> buscarPorEstado(String estado) {

        return buscar(new Document("estado", estado));
    }
}