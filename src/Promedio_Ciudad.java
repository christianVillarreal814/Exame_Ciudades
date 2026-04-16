import java.util.*;
import java.util.stream.Collectors;

public class Promedio_Ciudad {

    public static Map<String, Double> promedioPorCiudad(List<Registro> datos, String inicio, String fin) {

        return datos.stream()
                .filter(r -> r.fecha.compareTo(inicio) >= 0 && r.fecha.compareTo(fin) <= 0)
                .collect(Collectors.groupingBy(
                        r -> r.ciudad,
                        Collectors.averagingDouble(r -> r.temperatura)
                ));
    }

    public static String extremosPorFecha(List<Registro> datos, String fecha) {

        List<Registro> filtrados = datos.stream()
                .filter(r -> r.fecha.equals(fecha))
                .collect(Collectors.toList());

        Optional<Registro> max = filtrados.stream()
                .max(Comparator.comparingDouble(r -> r.temperatura));

        Optional<Registro> min = filtrados.stream()
                .min(Comparator.comparingDouble(r -> r.temperatura));

        String resultado = "";

        if (max.isPresent())
            resultado += "Más calurosa: " + max.get().ciudad + "\n";

        if (min.isPresent())
            resultado += "Más fría: " + min.get().ciudad;

        return resultado;
    }
    
}