# DS.2E1--Ejercicio-9-Sistema-de-Monitoreo-de-Metricas-de-Rendimiento

### **Explicación y Razonamiento de la Solución (para documentar)**

&gt; **Razonamiento:** Para construir un colector de métricas transversal que soporte alta concurrencia sin cuellos de botella ni desbordamiento de memoria, se aplicó el patrón **Singleton** optimizado en la clase `MetricasRendimiento`.

* **Instancia Única Global (** **getInstancia()** **):** Ofrece un único punto de recolección centralizado accesible desde cualquier interceptor o componente distribuido.
* **Concurrencia sin Bloqueos Globales:** Se utilizan clases concurrentes del paquete `java.util.concurrent` (`ConcurrentHashMap`, `LongAdder`, `AtomicLong`) que permiten a múltiples hilos registrar métricas en paralelo sin usar bloques `synchronized` restrictivos.
* **Control de Capacidad y Protección de Memoria (** **CAPACIDAD = 32** **):** Implementa un mecanismo que limita la cantidad de claves únicas en el mapa. Si se excede el límite configurado, las métricas adicionales se agrupan en un acumulador común (`"OTRAS_METRICAS"`), previniendo el desbordamiento de memoria ante un número indeterminado de nombres de operaciones.

  <img width="1280" height="17936" alt="captura" src="https://github.com/user-attachments/assets/5b8787cf-f674-4f14-a06e-a502ec63b58f" />

