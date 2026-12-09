package org.example.dao;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.Idao.IAdoptanteDao;
import org.example.modelos.Adoptante;

import java.util.List;
import java.util.regex.Pattern;

/** Gestiona adoptantes y protege las referencias que mantienen sus adopciones. */
// Conecta el modelo Adoptante con la colección adoptantes y gestiona su array de preferencias.
public class AdoptanteDao extends dao<Adoptante> implements IAdoptanteDao {

    // Constructor: prepara el acceso a la colección de MongoDB que corresponde a este DAO.
    public AdoptanteDao(MongoDatabase db) {

        // Llama al constructor del DAO padre y le indica el nombre de la colección.
        super(db, "adoptantes");
    }

    @Override
    // MongoDB devuelve un Document (campos y valores). Aquí lo transformamos en un objeto Java del modelo.
    protected Adoptante convertir(Document documento) {

        Adoptante adoptante = new Adoptante(documento.getString("_id"), documento.getString("nombre"), documento.getString("apellidos"), documento.getString("telefono"), documento.getString("direccion"), documento.getString("email"), documento.getDate("fechaRegistro"));

        if (documento.get("preferencias") != null) {

            adoptante.setPreferencias(documento.getList("preferencias", String.class));
        }

        return adoptante;
    }

    // Convierte los atributos del objeto en campos BSON. No incluye el identificador ni los arrays gestionados por separado, si existen.
    private Document prepararDatos(Adoptante adoptante) {

        Document documento = new Document();
        documento.put("nombre", adoptante.getNombre());
        documento.put("apellidos", adoptante.getApellidos());
        documento.put("telefono", adoptante.getTelefono());
        documento.put("direccion", adoptante.getDireccion());
        documento.put("email", adoptante.getEmail());
        documento.put("fechaRegistro", adoptante.getFechaRegistro());

        return documento;
    }

    @Override
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    public Adoptante create(Adoptante adoptante) {

        // Validamos los datos antes de guardarlos.
        adoptante.validar();

        Document documento = prepararDatos(adoptante).append("_id", adoptante.getDni()).append("preferencias", adoptante.getPreferencias());

        insertar(documento);

        return adoptante;
    }

    @Override
    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    public Adoptante find(String dni) {

        return buscarUno(dni);
    }

    @Override
    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    public Adoptante update(Adoptante adoptante) {

        // Validamos los datos antes de modificarlos.
        adoptante.validar();

        // Busca solicitudes anteriores a la nueva fecha de registro usando $lt (menor que).
        Document filtro = new Document("dniAdoptante", adoptante.getDni())
                .append("fechaSolicitud", new Document("$lt", adoptante.getFechaRegistro()));
        if (db.getCollection("adopciones").find(filtro).first() != null) {
            throw new IllegalArgumentException("La fecha de registro no puede ser posterior a una solicitud de adopción");
        }
        // $set cambia solo los campos indicados; los demás se conservan.
        Document cambios = new Document("$set", prepararDatos(adoptante));

        actualizar(adoptante.getDni(), cambios);

        return find(adoptante.getDni());
    }

    @Override
    // Elimina el registro después de las comprobaciones necesarias para no dejar referencias incorrectas.
    public void delete(String dni) {

        // Comprobamos si tiene adopciones asociadas.
        Document adopcion = db.getCollection("adopciones").find(new Document("dniAdoptante", dni)).first();

        if (adopcion != null) {

            throw new IllegalArgumentException("El adoptante tiene adopciones asociadas");
        }

        eliminar(dni);
    }

    @Override
    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    public List<Adoptante> listar() {

        return buscar(new Document());
    }

    @Override
    // Añade una preferencia no vacía, evitando duplicados sin distinguir mayúsculas.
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
        // $addToSet añade el valor al array si no existe exactamente ese valor.
        Document cambios = new Document("$addToSet", new Document("preferencias", preferencia.trim()));

        actualizar(dni, cambios);
    }

    @Override
    // Elimina del array la preferencia que coincide con el texto indicado.
    public void eliminarPreferencia(String dni, String preferencia) {

        if (preferencia == null || preferencia.isBlank()) {

            throw new IllegalArgumentException("La preferencia no puede estar vacia");
        }

        // $pull elimina del array los elementos que coinciden con el valor indicado.
        Document cambios = new Document("$pull", new Document("preferencias", preferencia.trim()));

        actualizar(dni, cambios);
    }

    @Override
    // Busca coincidencias del texto dentro del nombre, sin distinguir mayúsculas y minúsculas.
    public List<Adoptante> buscarPorNombre(String nombre) {

        // Pattern.quote trata lo escrito como texto literal; la opción i ignora mayúsculas y minúsculas.
        Document filtro = new Document("nombre", new Document("$regex", Pattern.quote(nombre)).append("$options", "i"));

        return buscar(filtro);
    }

    @Override
    // Busca coincidencias del texto dentro de los apellidos, sin distinguir mayúsculas y minúsculas.
    public List<Adoptante> buscarPorApellidos(String apellidos) {

        // Pattern.quote trata lo escrito como texto literal; la opción i ignora mayúsculas y minúsculas.
        Document filtro = new Document("apellidos", new Document("$regex", Pattern.quote(apellidos)).append("$options", "i"));

        return buscar(filtro);
    }

    @Override
    // Busca una preferencia completa del array, sin distinguir mayúsculas y minúsculas.
    public List<Adoptante> buscarPorPreferencia(String preferencia) {

        // Los símbolos ^ y $ delimitan el texto completo y la opción i ignora mayúsculas.
        String expresion = "^" + Pattern.quote(preferencia.trim()) + "$";
        Document condicion = new Document("$regex", expresion);
        condicion.put("$options", "i");
        Document filtro = new Document("preferencias", condicion);
        return buscar(filtro);
    }
}