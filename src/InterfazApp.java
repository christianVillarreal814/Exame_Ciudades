import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

// 📊 JFreeChart
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.category.DefaultCategoryDataset;

// 📅 Calendario
import com.toedter.calendar.JDateChooser;

// 🧾 Modelo
class Registro {
    String ciudad;
    String fecha;
    double temperatura;

    public Registro(String ciudad, String fecha, double temperatura) {
        this.ciudad = ciudad;
        this.fecha = fecha;
        this.temperatura = temperatura;
    }
}

public class InterfazApp extends JFrame {

    private List<Registro> datos = new ArrayList<>();
    private JDateChooser fechaInicio, fechaFin;
    private JTextArea areaResultado;
    private JPanel panelGrafica;

    public InterfazApp() {

        setTitle("Sistema de Temperaturas");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        generarDatos();

        // 🔝 Panel superior
        JPanel top = new JPanel();

        top.add(new JLabel("Fecha Inicio:"));
        fechaInicio = new JDateChooser();
        fechaInicio.setDateFormatString("dd/MM/yyyy");
        top.add(fechaInicio);

        top.add(new JLabel("Fecha Fin:"));
        fechaFin = new JDateChooser();
        fechaFin.setDateFormatString("dd/MM/yyyy");
        top.add(fechaFin);

        JButton btnGrafica = new JButton("Mostrar gráfica");
        JButton btnLimpiar = new JButton("Limpiar gráfica"); // 🔥 NUEVO

        top.add(btnGrafica);
        top.add(btnLimpiar);

        add(top, BorderLayout.NORTH);

        panelGrafica = new JPanel(new BorderLayout());
        add(panelGrafica, BorderLayout.CENTER);

        areaResultado = new JTextArea(5, 40);
        add(new JScrollPane(areaResultado), BorderLayout.SOUTH);

        // 🎯 Eventos
        btnGrafica.addActionListener(e -> procesarDatos());
        btnLimpiar.addActionListener(e -> limpiarGrafica()); // 🔥 NUEVO

        // 📅 Fechas por defecto
        fechaInicio.setDate(new Date(122, 0, 1)); // 2022
        fechaFin.setDate(new Date()); // hoy
    }

    // 🔥 GENERAR DATOS
    private void generarDatos() {

        String[] ciudades = {"Bogotá", "Medellín", "Cali"};
        Random rand = new Random();

        for (int año = 2022; año <= 2025; año++) {
            for (int mes = 1; mes <= 12; mes++) {
                for (String ciudad : ciudades) {

                    int dia = rand.nextInt(28) + 1;

                    double base = switch (ciudad) {
                        case "Bogotá" -> 18;
                        case "Medellín" -> 24;
                        case "Cali" -> 29;
                        default -> 20;
                    };

                    double temp = base + (rand.nextDouble() * 2 - 1);

                    String fecha = String.format("%02d/%02d/%d", dia, mes, año);

                    datos.add(new Registro(ciudad, fecha, temp));
                }
            }
        }
    }

    private List<Registro> obtenerFiltrados() {

        List<Registro> resultado = new ArrayList<>();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            Date inicio = fechaInicio.getDate();
            Date fin = fechaFin.getDate();

            for (Registro r : datos) {
                Date fechaRegistro = sdf.parse(r.fecha);

                if (!fechaRegistro.before(inicio) && !fechaRegistro.after(fin)) {
                    resultado.add(r);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultado;
    }

    private void procesarDatos() {

        List<Registro> filtrados = obtenerFiltrados();

        panelGrafica.removeAll();

        if (filtrados.isEmpty()) {
            areaResultado.setText("⚠️ No hay datos en ese rango");
            panelGrafica.repaint();
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        filtrados.forEach(r -> {
            dataset.addValue(r.temperatura, r.ciudad, r.fecha);
        });

        JFreeChart chart = ChartFactory.createBarChart(
                "Temperaturas por Ciudad",
                "Fecha",
                "Temperatura (°C)",
                dataset
        );

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);

        panelGrafica.add(new ChartPanel(chart), BorderLayout.CENTER);

        panelGrafica.revalidate();
        panelGrafica.repaint();

        // 🔥❄️ extremos
        Optional<Registro> max = filtrados.stream()
                .max(Comparator.comparingDouble(r -> r.temperatura));

        Optional<Registro> min = filtrados.stream()
                .min(Comparator.comparingDouble(r -> r.temperatura));

        areaResultado.setText("");

        max.ifPresent(r -> areaResultado.append(
                "🔥 Más calurosa: " + r.ciudad + " (" + String.format("%.2f", r.temperatura) + "°C)\n"));

        min.ifPresent(r -> areaResultado.append(
                "❄️ Más fría: " + r.ciudad + " (" + String.format("%.2f", r.temperatura) + "°C)"));
    }

    // 🧹 MÉTODO LIMPIAR
    private void limpiarGrafica() {
        panelGrafica.removeAll();
        panelGrafica.revalidate();
        panelGrafica.repaint();

        areaResultado.setText("");
    }

    public static void main(String[] args) {
        new InterfazApp().setVisible(true);
    }
}