package org.example.dao;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.Idao.IAnimalDao;
import org.example.modelos.Animal;

import java.util.List;
import java.util.regex.Pattern;

/** Gestiona animales y valida que su estado concuerde con las adopciones registradas. */
// Conecta el modelo Animal con la colección animales. También comprueba las relaciones con adopciones.
public class AnimalDao extends dao<Animal> implements IAnimalDao {

    // Constructor: prepara el acceso a la colección de MongoDB que corresponde a este DAO.
    public AnimalDao(MongoDatabase db) {
        // Llama al constructor del DAO padre y le indica el nombre de la colección.
        super(db, "animales");
    }

    @Override
    // MongoDB devuelve un Document (campos y valores). Aquí lo transformamos en un objeto Java del modelo.
    protected Animal convertir(Document documento) {

        Animal animal = new Animal(documento.getInteger("_id"), documento.getString("nombre"), documento.getString("especie"), documento.getString("raza"), documento.getInteger("edad"), documento.getString("sexo"), documento.getString("descripcion"), documento.getDate("fechaIngreso"), documento.getString("estado"));

        if (documento.get("historialMedico") != null) {

            animal.setHistorialMedico(documento.getList("historialMedico", Document.class));
        }

        return animal;
    }

    // Convierte los atributos del objeto en campos BSON. No incluye el identificador ni los arrays gestionados por separado, si existen.
    private Document prepararDatos(Animal animal) {

        Document documento = new Document();
        documento.put("nombre", animal.getNombre());
        documento.put("especie", animal.getEspecie());
        documento.put("raza", animal.getRaza());
        documento.put("edad", animal.getEdad());
        documento.put("sexo", animal.getSexo());
        documento.put("descripcion", animal.getDescripcion());
        documento.put("fechaIngreso", animal.getFechaIngreso());
        documento.put("estado", animal.getEstado());

        return documento;
    }

    // Una adopción aprobada implica estado "adoptado", y ese estado no puede quedar sin adopción.
    // Comprueba que el estado adoptado coincide con la existencia de una adopción aprobada.
    private void comprobarEstadoAnimal(Animal animal) {

        Document filtro = new Document("idAnimal", animal.getId()).append("estado", "aprobada");

        Document adopcion = db.getCollection("adopciones").find(filtro).first();

        if (adopcion != null && !"adoptado".equals(animal.getEstado())) {

            throw new IllegalArgumentException("El animal tiene una adopcion aprobada");
        }

        if (adopcion == null && "adoptado".equals(animal.getEstado())) {

            throw new IllegalArgumentException("El animal no tiene una adopcion aprobada");
        }
    }

    // Impide cambiar la fecha de ingreso a un día posterior a una solicitud ya registrada.
    // Busca solicitudes anteriores a la nueva fecha de ingreso. Si encuentra alguna no permite el cambio.
    private void comprobarFechaIngreso(Animal animal) {

        // Usa $lt para detectar una solicitud que quedaría antes del ingreso.
        Document filtro = new Document("idAnimal", animal.getId())
                .append("fechaSolicitud", new Document("$lt", animal.getFechaIngreso()));

        Document adopcion = db.getCollection("adopciones").find(filtro).first();

        if (adopcion != null) {

            throw new IllegalArgumentException("La fecha de ingreso no puede ser posterior a una solicitud de adopcion del animal");
        }
    }

    @Override
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    public Animal create(Animal animal) {

        animal.validar();

        comprobarEstadoAnimal(animal);

        Document documento = prepararDatos(animal).append("_id", animal.getId()).append("historialMedico", animal.getHistorialMedico());

        insertar(documento);

        return animal;
    }

    @Override
    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    public Animal find(int id) {

        return buscarUno(id);
    }

    @Override
    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    public Animal update(Animal animal) {

        animal.validar();

        comprobarEstadoAnimal(animal);

        comprobarFechaIngreso(animal);

        // $set cambia solo los campos indicados; los demás se conservan.
        Document cambios = new Document("$set", prepararDatos(animal));

        actualizar(animal.getId(), cambios);

        return find(animal.getId());
    }

    @Override
    // Elimina el registro después de las comprobaciones necesarias para no dejar referencias incorrectas.
    public void delete(int id) {

        // Comprobamos si existen adopciones relacionadas.
        Document adopcion = db.getCollection("adopciones").find(new Document("idAnimal", id)).first();

        if (adopcion != null) {

            throw new IllegalArgumentException("El animal tiene adopciones asociadas");
        }

        eliminar(id);
    }

    @Override
    // Un filtro vacío significa que no hay condiciones: se recuperan todos los documentos.
    public List<Animal> listar() {

        return buscar(new Document());
    }

    @Override
    // Añade un documento al historial médico del animal sin sustituir el resto del array.
    public void anadirRegistroMedico(int id, Document registro) {

        if (registro == null || registro.isEmpty()) {

            throw new IllegalArgumentException("El registro medico no puede estar vacio");
        }

        // $push agrega el documento al final del array de historial médico en MongoDB.
        // $push añade un elemento al final del array sin borrar los anteriores.
        Document cambios = new Document("$push", new Document("historialMedico", registro));

        actualizar(id, cambios);
    }

    @Override
    // Recupera el animal y devuelve la lista de registros médicos.
    public List<Document> consultarHistorialMedico(int id) {

        Animal animal = find(id);

        if (animal == null) {

            throw new IllegalArgumentException("El animal no existe");
        }

        return animal.getHistorialMedico();
    }

    @Override
    // Busca coincidencias del texto dentro del nombre, sin distinguir mayúsculas y minúsculas.
    public List<Animal> buscarPorNombre(String nombre) {

        // Pattern.quote trata lo escrito como texto literal; la opción i ignora mayúsculas y minúsculas.
        Document filtro = new Document("nombre", new Document("$regex", Pattern.quote(nombre)).append("$options", "i"));

        return buscar(filtro);
    }

    @Override
    // Busca la especie completa, sin distinguir mayúsculas y minúsculas.
    public List<Animal> buscarPorEspecie(String especie) {

        // Los símbolos ^ y $ delimitan el texto completo y la opción i ignora mayúsculas.
        String expresion = "^" + Pattern.quote(especie.trim()) + "$";
        Document condicion = new Document("$regex", expresion);
        condicion.put("$options", "i");
        Document filtro = new Document("especie", condicion);
        return buscar(filtro);
    }

    @Override
    // Busca la raza completa, sin distinguir mayúsculas y minúsculas.
    public List<Animal> buscarPorRaza(String raza) {

        // Los símbolos ^ y $ delimitan el texto completo y la opción i ignora mayúsculas.
        String expresion = "^" + Pattern.quote(raza.trim()) + "$";
        Document condicion = new Document("$regex", expresion);
        condicion.put("$options", "i");
        Document filtro = new Document("raza", condicion);
        return buscar(filtro);
    }

    @Override
    // Busca documentos cuyo campo edad coincide exactamente con el número recibido.
    public List<Animal> buscarPorEdad(int edad) {

        return buscar(new Document("edad", edad));
    }

    @Override
    // Busca documentos cuyo estado coincide exactamente con el texto recibido.
    public List<Animal> buscarPorEstado(String estado) {

        return buscar(new Document("estado", estado));
    }
}