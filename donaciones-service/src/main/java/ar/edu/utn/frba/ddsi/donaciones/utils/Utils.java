package ar.edu.utn.frba.ddsi.donaciones.utils;

public class Utils {
    public static Long formatearDNICuil(String dniCuil) {
        return Long.parseLong(dniCuil.replace(".", "").replace("-", ""));
    }
    public static String getCuil(Long cuil) {
        String cuilFormateado = cuil.toString();
        String primerosNumeros = cuilFormateado.substring(0, 2);
        String mitadCuil = cuilFormateado.substring(2, cuilFormateado.length() - 1);
        String ultimoNumero = cuilFormateado.substring(cuilFormateado.length()-1);
        return primerosNumeros + "-" + mitadCuil + "-" + ultimoNumero;
    }
    public static String getDNI(Long dni) {
        String dniFormateado = dni.toString();
        return String.format("%,d", dniFormateado).replace(",", ".");
    }
}
