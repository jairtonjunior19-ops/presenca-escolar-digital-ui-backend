package br.com.jair.presenca_escolar.model;

public enum StatusPresenca {
    PRESENTE,
    FALTA;

    /** Valor usado no JSON/front: "presente" ou "falta". */
    public String valor() {
        return name().toLowerCase();
    }

    public static StatusPresenca deValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (StatusPresenca status : values()) {
            if (status.name().equalsIgnoreCase(valor.trim())) {
                return status;
            }
        }
        return null;
    }
}
