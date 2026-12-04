package org.example.labexpress.model;

public abstract class ExamenDomiciliario {
    public static final double DISTANCIA_MINIMA = 0.5;
    public static final double DISTANCIA_MAXIMA = 50.0;

    private int id;
    private String codigo;
    private String padecimiento;
    private String urgencia;
    private double distanciaTraslado;
    private String estado;

    protected ExamenDomiciliario(int id, String codigo, String padecimiento, String urgencia, double distanciaTraslado, String estado) {
        setCodigo(codigo);
        setPadecimiento(padecimiento);
        setUrgencia(urgencia);
        setDistanciaTraslado(distanciaTraslado);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del examen no puede estar vacío.");
        }
        this.codigo = codigo;
    }

    public String getPadecimiento() {
        return padecimiento;
    }

    public void setPadecimiento(String padecimiento) {
        if (padecimiento == null || padecimiento.isBlank()) {
            throw new IllegalArgumentException("El padecimiento no puede estar vacío.");
        }

        boolean esValido = padecimiento.equals("Ninguno")
                || padecimiento.equals("Cronico")
                || padecimiento.equals("Agudo")
                ||padecimiento.equals("Infeccioso");
        if (!esValido){
            throw new IllegalArgumentException("Padecimiento no válido. Use: Ninguno, Cronico, Agudo o Infeccioso");
        }
        this.padecimiento = padecimiento;
    }

    public String getUrgencia() {
        return urgencia;
    }

    public void setUrgencia(String urgencia) {
        if (urgencia == null || urgencia.isBlank()){
            throw new IllegalArgumentException("La urgencia no puede estar vacío.");
        }
        boolean esValido = urgencia.equals("Normal")
                || urgencia.equals("Urgencia");
        if (!esValido){
            throw new IllegalArgumentException("Urgencia no válida. Utilice Normal o Urgencia");
        }
        this.urgencia = urgencia;
    }

    public double getDistanciaTraslado() {
        return distanciaTraslado;
    }

    public void setDistanciaTraslado(double distanciaTraslado) {
        if (distanciaTraslado < DISTANCIA_MINIMA || distanciaTraslado > DISTANCIA_MAXIMA) {
            throw new IllegalArgumentException("La distancia de traslado debe estar entre 0.5 y 50.");
        }
        this.distanciaTraslado = distanciaTraslado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int calculoRecargoComun(){
        int recargo = 0;
        if ("Infeccioso".equalsIgnoreCase(this.padecimiento)){
            recargo += 8000;
        } else if ("Cronico".equalsIgnoreCase(this.padecimiento)
                || "Agudo".equalsIgnoreCase(this.padecimiento)){
            recargo +=4000;
        }
        return recargo;
    }

    public void avanzarEstado(){
        if (this.estado == null) {
            throw new IllegalStateException("El examen no tiene un estado inicial asignado.");
        }
        switch (this.estado) {
            case "Agendado" -> this.estado = "Muestra tomada";
            case "Muestra tomada" -> this.estado = "En análisis";
            case "En análisis" -> this.estado = "Resultado emitido";
            case "Resultado emitido" ->
                    throw new IllegalStateException("El examen ya tiene el resultado emitido y no puede avanzar más.");
            default -> throw new IllegalStateException("Estado actual no válido: " + this.estado);
        }
    }
    public abstract int calculoArancelTotal();

    public abstract int calculoTiempoEntrega();

    public abstract String obtenerIndicaciones();


}
