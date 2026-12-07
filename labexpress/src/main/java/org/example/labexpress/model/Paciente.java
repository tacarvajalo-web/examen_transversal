package org.example.labexpress.model;

public class Paciente {
    private String rut;
    private String nombre;
    private String telefono;
    private String direccion;
    private String previsionSalud;

    public Paciente(String rut, String nombre, String telefono, String direccion, String previsionSalud) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setDireccion(direccion);
        setPrevisionSalud(previsionSalud);
    }

    public Paciente() {
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isBlank()) {
            throw new IllegalArgumentException("El rut del paciente no puede estar vacío.");
        }
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isBlank()) {
            throw new IllegalArgumentException("El nombre del paciente no puede estar vacío.");
        }
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isBlank()) {
            throw new IllegalArgumentException("El telefono del paciente no puede estar vacío.");
        }
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isBlank()) {
            throw new IllegalArgumentException("La dirección del paciente no puede estar vacía.");
        }
        this.direccion = direccion;
    }

    public String getPrevisionSalud() {
        return previsionSalud;
    }

    public void setPrevisionSalud(String previsionSalud) {
        if (previsionSalud == null || previsionSalud.trim().isBlank()) {
            throw new IllegalArgumentException("La previsión de salud del paciente no puede estar vacía.");
        }
        this.previsionSalud = previsionSalud;
    }
}
