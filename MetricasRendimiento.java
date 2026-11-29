import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public final class MetricasRendimiento {
    private static final MetricasRendimiento INSTANCIA = new MetricasRendimiento();
    private static final int CAPACIDAD = 32;
    private static final String OTRAS = "OTRAS_METRICAS";
    private final ConcurrentHashMap<String, Acumulador> metricas = new ConcurrentHashMap<>();
    private final AtomicInteger metricasCreadas = new AtomicInteger();
    private final Acumulador otras = new Acumulador();

    private MetricasRendimiento() { metricas.put(OTRAS, otras); }
    public static MetricasRendimiento getInstancia() { return INSTANCIA; }

    public void registrar(String operacion, long latenciaMillis) {
        if (operacion == null || operacion.isBlank() || latenciaMillis < 0)
            throw new IllegalArgumentException("Operación y latencia válida requeridas");
        Acumulador acumulador = metricas.computeIfAbsent(operacion, clave -> {
            if (metricasCreadas.incrementAndGet() <= CAPACIDAD) return new Acumulador();
            metricasCreadas.decrementAndGet();
            return otras;
        });
        acumulador.agregar(latenciaMillis);
    }

    public Map<String, ResumenMetrica> exportarResumen() {
        Map<String, ResumenMetrica> copia = new TreeMap<>();
        metricas.forEach((nombre, valor) -> copia.put(nombre, valor.resumen()));
        return Map.copyOf(copia);
    }
    public int cantidadMaximaDeClaves() { return metricas.size(); }

    private static final class Acumulador {
        private final LongAdder operaciones = new LongAdder();
        private final LongAdder latenciaTotal = new LongAdder();
        private final AtomicLong latenciaMaxima = new AtomicLong();
        void agregar(long latencia) {
            operaciones.increment();
            latenciaTotal.add(latencia);
            latenciaMaxima.accumulateAndGet(latencia, Math::max);
        }
        ResumenMetrica resumen() {
            return new ResumenMetrica(operaciones.sum(), latenciaTotal.sum(), latenciaMaxima.get());
        }
    }
}
