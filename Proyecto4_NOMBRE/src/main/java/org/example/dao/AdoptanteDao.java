package org.example.dao;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.Idao.IAdoptanteDao;
import org.example.modelos.Adoptante;

import java.util.List;
import java.util.regex.Pattern;

/** Gestiona adoptantes y protege las referencias que mantienen sus adopciones. */
public class AdoptanteDao extends dao<Adoptante> implements IAdoptanteDao {

    public AdoptanteDao(MongoDatabase db) {

        super(db, "adoptantes");
    }

    @Override
    protected Adoptante convertir(Document documento) {

        Adoptante adoptante = new Adoptante(documento.getString("_id"), documento.getString("nombre"), documento.getString("apellidos"), documento.getString("telefono"), documento.getString("direccion"), documento.getString("email"), documento.getDate("fechaRegistro"));

        if (documento.get("preferencias") != null) {

            adoptante.setPreferencias(documento.getList("preferencias", String.class));
        }

        return adoptante;
    }

    private Document prepararDatos(Adoptante adoptante) {

        return new Document("nombre", adoptante.getNombre()).append("apellidos", adoptante.getApellidos()).append("telefono", adoptante.getTelefono()).append("direccion", adoptante.getDireccion()).append("email", adoptante.getEmail()).append("fechaRegistro", adoptante.getFechaRegistro());
    }

    @Override
    public Adoptante create(Adoptante adoptante) {

        // Validamos los datos antes de guardarlos.
        adoptante.validar();

        Document documento = prepararDatos(adoptante).append("_id", adoptante.getDni()).append("preferencias", adoptante.getPreferencias());

        insertar(documento);

        return adoptante;
    }

    @Override
    public Adoptante find(String dni) {

        return buscarUno(dni);
    }

    @Override
    public Adoptante update(Adoptante adoptante) {

        // Validamos los datos antes de modificarlos.
        adoptante.validar();

        Document filtro = new Document("dniAdoptante", adoptante.getDni())
                .append("fechaSolicitud", new Document("$lt", adoptante.getFechaRegistro()));
        if (db.getCollection("adopciones").find(filtro).first() != null) {
            throw new IllegalArgumentException("La fecha de registro no puede ser posterior a una solicitud de adopción");
        }
        Document cambios = new Document("$set", prepararDatos(adoptante));

        actualizar(adoptante.getDni(), cambios);

        return find(adoptante.getDni());
    }

    @Override
    public void delete(String dni) {

        // Comprobamos si tiene adopciones asociadas.
        Document adopcion = db.getCollection("adopciones").find(new Document("dniAdoptante", dni)).first();

        if (adopcion != null) {

            throw new IllegalArgumentException("El adoptante tiene adopciones asociadas");
        }

        eliminar(dni);
    }

    @Override
    public List<Adoptante> listar() {

        return buscar(new Document());
    }

    @Override
    public void anadirPreferencia(String dni, String preferencia) {

        if (preferencia == null || preferencia.isBlank()) {

            throw new IllegalArgumentException("La preferencia no puede estar vacia");
        }

        Adoptante adoptante = find(dni);
        if (adoptante == null) {
            throw new IllegalArgumentException("El adoptante no existe");
        }
        // La comparación no distingue mayúsculas; se evita añadir variantes del mismo texto.
        for (String existente : adoptante.getPreferencias()) {
            if (preferencia.trim().equalsIgnoreCase(existente)) {
                return; // Ya existe: no duplicamos la preferencia.
            }
        }
        //Para añadir una preferencia utilizas $addToSet:
        Document cambios = new Document("$addToSet", new Document("preferencias", preferencia.trim()));

        actualizar(dni, cambios);
    }

    @Override
    public void eliminarPreferencia(String dni, String preferencia) {

        if (preferencia == null || preferencia.isBlank()) {

            throw new IllegalArgumentException("La preferencia no puede estar vacia");
        }

        Document cambios = new Document("$pull", new Document("preferencias", preferencia.trim()));

        actualizar(dni, cambios);
    }

    @Override
    public List<Adoptante> buscarPorNombre(String nombre) {

        Document filtro = new Document("nombre", new Document("$regex", Pattern.quote(nombre)).append("$options", "i"));

        return buscar(filtro);
    }

    @Override
    public List<Adoptante> buscarPorApellidos(String apellidos) {

        Document filtro = new Document("apellidos", new Document("$regex", Pattern.quote(apellidos)).append("$options", "i"));

        return buscar(filtro);
    }

    @Override
    public List<Adoptante> buscarPorPreferencia(String preferencia) {

        return buscar(new Document("preferencias", new Document("$regex", "^" + Pattern.quote(preferencia.trim()) + "$").append("$options", "i")));
    }
}