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

    public String getRut() { return rut; }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe ir sin puntos y con guion (ej: 12345678-9).");
        }
        this.rut = rut.trim();
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isBlank()) {
            throw new IllegalArgumentException("El nombre del paciente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getDireccion() { return direccion; }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isBlank()) {
            throw new IllegalArgumentException("La dirección del paciente no puede estar vacía.");
        }
        this.direccion = direccion.trim();
    }

    public String getPrevisionSalud() { return previsionSalud; }

    public void setPrevisionSalud(String previsionSalud) {
        if (previsionSalud == null || previsionSalud.trim().isBlank()) {
            throw new IllegalArgumentException("La previsión de salud no puede estar vacía.");
        }
        String p = previsionSalud.trim();
        if (!p.equals("Fonasa") && !p.equals("Isapre") && !p.equals("Particular")) {
            throw new IllegalArgumentException("Previsión no válida. Use: Fonasa, Isapre o Particular.");
        }
        this.previsionSalud = p;
    }
}