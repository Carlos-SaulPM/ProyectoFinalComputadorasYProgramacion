package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javafx.concurrent.Task;

public final class EjecutorTareas {
    private static final int HILOS_MAX = 4;
    private static final ExecutorService pool = Executors.newFixedThreadPool(HILOS_MAX);

    private EjecutorTareas() {
    }

    public static <T> void ejecutarAsync(Callable<T> tarea, Consumer<T> alCompletar, Consumer<Throwable> alFallar) {
        Task<T> task = new Task<T>() {
            @Override
            protected T call() throws Exception {
                return tarea.call();
            }
        };

        task.setOnSucceeded(e -> alCompletar.accept(task.getValue()));
        task.setOnFailed(e -> {
            if (alFallar != null) {
                alFallar.accept(task.getException());
            }
        });

        pool.submit(task);
    }

    public static void shutdown() {
        pool.shutdown();
    }
}
