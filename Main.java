import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        MetricasRendimiento metricas = MetricasRendimiento.getInstancia();
        List<Thread> interceptores = new ArrayList<>();
        for (int hilo = 0; hilo < 8; hilo++) {
            final int id = hilo;
            Thread worker = new Thread(() -> {
                for (int i = 0; i < 100; i++) {
                    metricas.registrar("endpoint-" + (id % 4), 5 + (i % 7));
                    metricas.registrar("ruta-dinamica-" + id + "-" + i, 2);
                }
            });
            interceptores.add(worker);
            worker.start();
        }
        for (Thread interceptor : interceptores) interceptor.join();
        Map<String, ResumenMetrica> resumen = metricas.exportarResumen();
        long total = resumen.values().stream().mapToLong(ResumenMetrica::operaciones).sum();
        System.out.println("Claves acotadas (incluida agregación): " + metricas.cantidadMaximaDeClaves());
        System.out.println("Operaciones contabilizadas por 8 hilos: " + total);
        System.out.println("Métricas consolidadas: " + resumen);
    }
}
