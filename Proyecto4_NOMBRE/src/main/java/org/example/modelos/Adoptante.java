package org.example.modelos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Representa los datos personales de un adoptante y su lista de preferencias.
public class Adoptante {

    private String dni;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String direccion;
    private String email;
    private Date fechaRegistro;

    private List<String> preferencias = new ArrayList<>();

    // Constructor: crea el objeto y asigna los valores recibidos a sus atributos, si los hay.
    public Adoptante() {
    }

    // Constructor: crea el objeto y asigna los valores recibidos a sus atributos, si los hay.
    public Adoptante(String dni, String nombre, String apellidos, String telefono, String direccion, String email, Date fechaRegistro) {

        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.direccion = direccion;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
    }


    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public List<String> getPreferencias() {
        return preferencias;
    }

    public void setPreferencias(List<String> preferencias) {
        this.preferencias = preferencias;
    }

    // VALIDAR LOS DATOS DEL ADOPTANTE
    // Revisa los datos antes de guardarlos. Si una condición es incorrecta, throw detiene el método y envía el mensaje al catch.
    public void validar() {

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (dni == null || dni.isBlank()) {
            throw new IllegalArgumentException("El DNI/NIE es obligatorio");
        }

        // Comprobamos el formato del DNI o NIE.
        // matches comprueba que el texto completo cumple la expresión regular.
        if (!dni.matches("[0-9]{8}[A-Z]|[XYZ][0-9]{7}[A-Z]")) {
            throw new IllegalArgumentException("Formato de DNI/NIE incorrecto");
        }

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios");
        }

        // matches comprueba que el texto completo cumple la expresión regular.
        if (telefono == null || !telefono.matches("(\\+34)?[0-9]{9}")) {

            throw new IllegalArgumentException("El teléfono debe tener 9 cifras (puede incluir +34)");
        }

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La direccion es obligatoria");
        }

        // matches comprueba que el texto completo cumple la expresión regular.
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

            throw new IllegalArgumentException("El email no tiene un formato valido");
        }

        // null significa que falta un dato; se comprueba antes de utilizarlo.
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria");
        }

        // Compara la fecha con el momento actual para impedir fechas futuras.
        if (fechaRegistro.after(new Date())) {
            throw new IllegalArgumentException("La fecha de registro no puede ser futura");
        }

        // null significa que falta un dato; se comprueba antes de utilizarlo.
        if (preferencias == null) {
            throw new IllegalArgumentException("Las preferencias no pueden ser null");
        }
    }

    @Override
    // Devuelve una representación de los atributos como texto, útil para revisar un objeto durante las pruebas.
    public String toString() {
        return "Adoptante{" + "dni='" + dni + '\'' + ", nombre='" + nombre + '\'' + ", apellidos='" + apellidos + '\'' + ", telefono='" + telefono + '\'' + ", direccion='" + direccion + '\'' + ", email='" + email + '\'' + ", fechaRegistro=" + fechaRegistro + ", preferencias=" + preferencias + '}';
    }
}