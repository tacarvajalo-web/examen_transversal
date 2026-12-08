package org.example.labexpress.model;

public abstract class ExamenDomiciliario implements ProtocoloClinico {
    public static final double DISTANCIA_MINIMA = 0.5;
    public static final double DISTANCIA_MAXIMA = 50.0;

    private String codigo;
    private String rutPaciente;
    private String padecimiento;
    private String urgencia;
    private double distanciaTraslado;
    private String fechaSolicitud;
    private int arancelTotal;
    private String estado;

    protected ExamenDomiciliario(String codigo, String rutPaciente, String padecimiento, String urgencia,
                                 double distanciaTraslado, String fechaSolicitud, int arancelTotal, String estado) {
        setCodigo(codigo);
        setRutPaciente(rutPaciente);
        setPadecimiento(padecimiento);
        setUrgencia(urgencia);
        setDistanciaTraslado(distanciaTraslado);
        setFechaSolicitud(fechaSolicitud);
        setArancelTotal(arancelTotal);
        setEstado(estado);
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^LAB-\\d{5}$")) {
            throw new IllegalArgumentException("El código debe tener formato LAB- seguido de 5 dígitos (ej: LAB-10025).");
        }
        this.codigo = codigo.trim();
    }

    public String getRutPaciente() { return rutPaciente; }

    public void setRutPaciente(String rutPaciente) {
        if (rutPaciente == null || !rutPaciente.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT del paciente debe ir sin puntos y con guion (ej: 12345678-9).");
        }
        this.rutPaciente = rutPaciente.trim();
    }

    public String getPadecimiento() { return padecimiento; }

    public void setPadecimiento(String padecimiento) {
        if (padecimiento == null || padecimiento.trim().isBlank()) {
            throw new IllegalArgumentException("El padecimiento no puede estar vacío.");
        }
        String p = padecimiento.trim();
        boolean esValido = p.equals("Ninguno") || p.equals("Crónico") || p.equals("Cronico")
                || p.equals("Agudo") || p.equals("Infeccioso");
        if (!esValido) {
            throw new IllegalArgumentException("Padecimiento no válido. Use: Ninguno, Crónico, Agudo o Infeccioso.");
        }
        this.padecimiento = p.equals("Cronico") ? "Crónico" : p;
    }

    public String getUrgencia() { return urgencia; }

    public void setUrgencia(String urgencia) {
        if (urgencia == null || urgencia.trim().isBlank()) {
            throw new IllegalArgumentException("La urgencia no puede estar vacía.");
        }
        String u = urgencia.trim();
        if (!u.equals("Normal") && !u.equals("Urgente")) {
            throw new IllegalArgumentException("Urgencia no válida. Utilice: Normal o Urgente.");
        }
        this.urgencia = u;
    }

    public double getDistanciaTraslado() { return distanciaTraslado; }

    public void setDistanciaTraslado(double distanciaTraslado) {
        if (distanciaTraslado < DISTANCIA_MINIMA || distanciaTraslado > DISTANCIA_MAXIMA) {
            throw new IllegalArgumentException("La distancia de traslado debe estar entre 0.5 y 50 km.");
        }
        this.distanciaTraslado = distanciaTraslado;
    }

    public String getFechaSolicitud() { return fechaSolicitud; }

    public void setFechaSolicitud(String fechaSolicitud) {
        if (fechaSolicitud == null || fechaSolicitud.isBlank()) {
            throw new IllegalArgumentException("La fecha de solicitud no puede estar vacía.");
        }
        this.fechaSolicitud = fechaSolicitud;
    }

    public int getArancelTotal() { return arancelTotal; }

    public void setArancelTotal(int arancelTotal) {
        if (arancelTotal < 0) {
            throw new IllegalArgumentException("El arancel total no puede ser negativo.");
        }
        this.arancelTotal = arancelTotal;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        String e = estado.trim();
        boolean esValido = e.equals("Agendado") || e.equals("Muestra tomada")
                || e.equals("En análisis") || e.equals("Resultado emitido");
        if (!esValido) {
            throw new IllegalArgumentException("Estado no válido.");
        }
        this.estado = e;
    }

    public int calculoRecargoComun() {
        int recargo = 0;
        if ("Infeccioso".equalsIgnoreCase(this.padecimiento)) {
            recargo += 8000;
        } else if ("Crónico".equalsIgnoreCase(this.padecimiento) || "Agudo".equalsIgnoreCase(this.padecimiento)) {
            recargo += 4000;
        }
        if ("Urgente".equalsIgnoreCase(this.urgencia)) {
            recargo += 6000;
        }
        return recargo;
    }

    // Sobrecarga de método (IL 1.2)
    public int calculoRecargoComun(int recargoAdicional) {
        return calculoRecargoComun() + Math.max(0, recargoAdicional);
    }

    public void avanzarEstado() {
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
}