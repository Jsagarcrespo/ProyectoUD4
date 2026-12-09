package org.example.modelos;

import java.util.Date;

// Representa los datos generales del refugio, no los animales que contiene.
public class Refugio {

    // ATRIBUTOS
    private String nombre;
    private String razonSocial;
    private String cif;
    private String direccion;
    private String telefono;
    private String email;
    private Date fechaApertura;

    // Constructor: crea el objeto y asigna los valores recibidos a sus atributos, si los hay.
    public Refugio() {
    }

    // Constructor: crea el objeto y asigna los valores recibidos a sus atributos, si los hay.
    public Refugio(String nombre, String razonSocial, String cif, String direccion, String telefono, String email, Date fechaApertura) {

        this.nombre = nombre;
        this.razonSocial = razonSocial;
        this.cif = cif;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.fechaApertura = fechaApertura;
    }


    // Getters devuelven atributos y setters permiten cambiar sus valores. No guardan nada por sí solos en MongoDB.
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(Date fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    // VALIDAR LOS DATOS DEL REFUGIO
    // Revisa los datos antes de guardarlos. Si una condición es incorrecta, throw detiene el método y envía el mensaje al catch.
    public void validar() {

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razon social es obligatoria");
        }

        // matches comprueba que el texto completo cumple la expresión regular.
        if (cif == null || !cif.matches("[A-Z][0-9]{7}[0-9A-J]")) {
            throw new IllegalArgumentException("El CIF debe se este formato: A21731765");
        }

        // isBlank comprueba si el texto está vacío o solo contiene espacios.
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La direccion es obligatoria");
        }

        // matches comprueba que el texto completo cumple la expresión regular.
        if (telefono == null || !telefono.matches("(\\+34)?[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 cifras");
        }

        // matches comprueba que el texto completo cumple la expresión regular.
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("El email no tiene un formato válido");
        }

        // null significa que falta un dato; se comprueba antes de utilizarlo.
        if (fechaApertura == null) {
            throw new IllegalArgumentException("La fecha de apertura es obligatoria");
        }

        // Compara la fecha con el momento actual para impedir fechas futuras.
        if (fechaApertura.after(new Date())) {
            throw new IllegalArgumentException("La fecha de apertura no puede ser futura");
        }
    }

    @Override
    // Devuelve una representación de los atributos como texto, útil para revisar un objeto durante las pruebas.
    public String toString() {
        return "Refugio{" + "nombre='" + nombre + '\'' + ", razonSocial='" + razonSocial + '\'' + ", cif='" + cif + '\'' + ", direccion='" + direccion + '\'' + ", telefono='" + telefono + '\'' + ", email='" + email + '\'' + ", fechaApertura=" + fechaApertura + '}';
    }
}