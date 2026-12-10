package cl.duoc.tecnofix.model;

import java.util.Arrays;
import java.util.List;

public abstract class OrdenReparacion implements Priorizable {

    public static final String ESTADO_RECIBIDO = "Recibido";
    public static final String ESTADO_DIAGNOSTICO = "En diagnóstico";
    public static final String ESTADO_REPARADO = "Reparado";
    public static final String ESTADO_ENTREGADO = "Entregado";

    public static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            ESTADO_RECIBIDO,
            ESTADO_DIAGNOSTICO,
            ESTADO_REPARADO,
            ESTADO_ENTREGADO
    );

    private int id;
    private String codigo;
    private String fallaReportada;
    private double costoBaseRevision;
    private String estado;
    private boolean urgente;
    private Cliente cliente;

    protected OrdenReparacion(String codigo, String fallaReportada, double costoBaseRevision,
                              boolean urgente, Cliente cliente) {
        this(codigo, fallaReportada, costoBaseRevision, ESTADO_RECIBIDO, urgente, cliente);
    }

    protected OrdenReparacion(String codigo, String fallaReportada, double costoBaseRevision,
                              String estado, boolean urgente, Cliente cliente) {
        this.id = 0;
        setCodigo(codigo);
        setFallaReportada(fallaReportada);
        setCostoBaseRevision(costoBaseRevision);
        setEstado(estado);
        setUrgente(urgente);
        setCliente(cliente);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("El código debe tener el formato TEC-0000 (ej: TEC-1001).");
        }
        String limpio = codigo.trim().toUpperCase();
        if (limpio.length() != 8 || !limpio.startsWith("TEC-")) {
            throw new IllegalArgumentException("El código debe tener el formato TEC-0000 (ej: TEC-1001).");
        }
        for (int i = 4; i < 8; i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                throw new IllegalArgumentException("El código debe tener el formato TEC-0000 (ej: TEC-1001).");
            }
        }
        this.codigo = limpio;
    }

    public String getFallaReportada() {
        return fallaReportada;
    }

    public void setFallaReportada(String fallaReportada) {
        if (fallaReportada == null || fallaReportada.trim().isEmpty()) {
            throw new IllegalArgumentException("La falla reportada es obligatoria.");
        }
        this.fallaReportada = fallaReportada.trim();
    }

    public double getCostoBaseRevision() {
        return costoBaseRevision;
    }

    public void setCostoBaseRevision(double costoBaseRevision) {
        if (costoBaseRevision < 10000 || costoBaseRevision > 30000) {
            throw new IllegalArgumentException("El costo base de revisión debe estar entre $10.000 y $30.000.");
        }
        this.costoBaseRevision = costoBaseRevision;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido.");
        }
        this.estado = estado;
    }

    @Override
    public boolean isUrgente() {
        return urgente;
    }

    @Override
    public void setUrgente(boolean urgente) {
        this.urgente = urgente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente válido.");
        }
        this.cliente = cliente;
    }

    @Override
    public double calcularRecargoUrgencia() {
        if (urgente) {
            return RECARGO_URGENCIA;
        }
        return 0.0;
    }

    public abstract String getTipoEquipo();

    public abstract double calcularCostoTotal();

    public double calcularCostoTotal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double total = calcularCostoTotal();
        return total - (total * (porcentajeDescuento / 100.0));
    }
}
