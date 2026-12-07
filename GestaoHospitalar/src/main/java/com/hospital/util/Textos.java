package com.hospital.util;

import java.text.Normalizer;

public final class Textos {
    private Textos () {
    }

    public static String normalizar (String texto) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.replaceAll("\\s+", " ").toLowerCase();
    }

    public static boolean igual (String a, String b) {
        return normalizar(a).equals(normalizar(b));
    }

    public static boolean vazio (String texto) {
        return texto == null || texto.isBlank();
    }
}
