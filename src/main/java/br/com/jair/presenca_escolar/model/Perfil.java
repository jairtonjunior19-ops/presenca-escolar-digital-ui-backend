package br.com.jair.presenca_escolar.model;

public enum Perfil {
    GESTOR,
    PROFESSOR;

    /** Valor usado no JSON/front: "gestor" ou "professor". */
    public String valor() {
        return name().toLowerCase();
    }

    public static Perfil deValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (Perfil perfil : values()) {
            if (perfil.name().equalsIgnoreCase(valor.trim())) {
                return perfil;
            }
        }
        return null;
    }
}
