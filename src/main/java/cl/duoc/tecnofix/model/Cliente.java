package cl.duoc.tecnofix.model;

public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this(0, rut, nombreCompleto, telefono);
    }

    public Cliente(int id, String rut, String nombreCompleto, String telefono) {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        String limpio = rut.trim().toUpperCase().replace(".", "");
        if (!esRutValido(limpio)) {
            throw new IllegalArgumentException("El RUT ingresado no es válido (ej: 12345678-5).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos (ej: 912345678).");
        }
        String limpio = telefono.trim();
        if (limpio.length() != 9 || !sonSoloDigitos(limpio)) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos (ej: 912345678).");
        }
        this.telefono = limpio;
    }

    public static boolean esRutValido(String rut) {
        if (rut == null) {
            return false;
        }
        int guion = rut.indexOf('-');
        if (guion < 7 || guion > 8 || guion != rut.lastIndexOf('-') || rut.length() != guion + 2) {
            return false;
        }
        String cuerpo = rut.substring(0, guion);
        char dvIngresado = rut.charAt(guion + 1);

        if (!sonSoloDigitos(cuerpo) || (!Character.isDigit(dvIngresado) && dvIngresado != 'K')) {
            return false;
        }

        int numero = Integer.parseInt(cuerpo);
        int suma = 0;
        int multiplicador = 2;
        while (numero > 0) {
            suma += (numero % 10) * multiplicador;
            numero = numero / 10;
            if (multiplicador == 7) {
                multiplicador = 2;
            } else {
                multiplicador++;
            }
        }
        int resto = 11 - (suma % 11);
        char dvEsperado;
        if (resto == 11) {
            dvEsperado = '0';
        } else if (resto == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = (char) ('0' + resto);
        }
        return dvIngresado == dvEsperado;
    }

    private static boolean sonSoloDigitos(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return !texto.isEmpty();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
