package org.example.dao;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.Idao.IRefugioDao;
import org.example.modelos.Refugio;

/** Guarda los datos del único refugio en un documento con ID fijo. */
// Gestiona los datos de un único refugio identificado por la clave fija "refugio".
public class RefugioDao extends dao<Refugio> implements IRefugioDao {

    // Constructor: prepara el acceso a la colección de MongoDB que corresponde a este DAO.
    public RefugioDao(MongoDatabase db) {

        // Llama al constructor del DAO padre y le indica el nombre de la colección.
        super(db, "refugio");
    }

    @Override
    // MongoDB devuelve un Document (campos y valores). Aquí lo transformamos en un objeto Java del modelo.
    protected Refugio convertir(Document documento) {

        return new Refugio(documento.getString("nombre"), documento.getString("razonSocial"), documento.getString("cif"), documento.getString("direccion"), documento.getString("telefono"), documento.getString("email"), documento.getDate("fechaApertura"));
    }

    // Convierte los atributos del objeto en campos BSON. No incluye el identificador ni los arrays gestionados por separado, si existen.
    private Document prepararDatos(Refugio refugio) {

        Document documento = new Document();
        documento.put("nombre", refugio.getNombre());
        documento.put("razonSocial", refugio.getRazonSocial());
        documento.put("cif", refugio.getCif());
        documento.put("direccion", refugio.getDireccion());
        documento.put("telefono", refugio.getTelefono());
        documento.put("email", refugio.getEmail());
        documento.put("fechaApertura", refugio.getFechaApertura());

        return documento;
    }

    @Override
    // Valida los datos antes de crear el documento en MongoDB y devuelve el objeto creado.
    public Refugio create(Refugio refugio) {

        // Validamos los datos antes de guardar.
        refugio.validar();

        Document documento = prepararDatos(refugio).append("_id", "refugio");

        insertar(documento);

        return refugio;
    }

    @Override
    // Recupera el registro utilizando su identificador; devuelve null si no lo encuentra.
    public Refugio find() {

        return buscarUno("refugio");
    }

    @Override
    // Comprueba los datos y modifica los campos existentes, sin borrar los arrays que se mantienen aparte.
    public Refugio update(Refugio refugio) {

        // Validamos los datos antes de modificar.
        refugio.validar();

        // $set cambia solo los campos indicados; los demás se conservan.
        Document cambios = new Document("$set", prepararDatos(refugio));

        actualizar("refugio", cambios);

        return find();
    }
}