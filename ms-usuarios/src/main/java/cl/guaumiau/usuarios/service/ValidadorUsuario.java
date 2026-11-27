package cl.guaumiau.usuarios.service;

public final class ValidadorUsuario {

    private ValidadorUsuario() {
    }

    public static String normalizar(String run) {
        return run == null ? "" : run.trim().toUpperCase().replace(".", "").replace("-", "");
    }

    public static boolean esValido(String run) {
        String limpio = normalizar(run);
        if (limpio.length() < 7 || limpio.length() > 9) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);
        if (!cuerpo.matches("[0-9]+")) {
            return false;
        }
        return calcularDv(cuerpo).equals(dv);
    }

    public static String calcularDv(String cuerpo) {
        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }
}
