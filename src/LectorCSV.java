import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class LectorCSV {

    public static List<Registro> cargarDatos(String ruta) throws Exception {

        return Files.lines(Paths.get(ruta))
                .skip(1)
                .map(linea -> linea.split(","))
                .map(datos -> new Registro(
                        datos[0],
                        datos[1],
                        Double.parseDouble(datos[2])
                ))
                .collect(Collectors.toList());
    }
}