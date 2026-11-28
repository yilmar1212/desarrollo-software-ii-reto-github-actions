import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class EvaluadorMisionTest {

    private final EvaluadorMision evaluador = new EvaluadorMision();

    // Entrada: capacidad 1000, cargas 400 y 600 | Esperado: true
    // Riesgo: usar "<" en vez de "<=" y rechazar la capacidad exacta.
    @Test
    void aceptaCapacidadExacta() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 600))));
    }

    // Entrada: capacidad 1000, cargas 400 y 599 | Esperado: true
    // Riesgo: rechazar cargas que sí caben.
    @Test
    void aceptaCargaInferiorAlLimite() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 599))));
    }

    // Entrada: capacidad 1000, cargas 400 y 601 | Esperado: false
    // Riesgo: error de uno al comparar con el límite.
    @Test
    void rechazaCargaSuperiorAlLimite() {
        assertFalse(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 601))));
    }

    // Entrada: capacidad 1000, cargas 400 y -1 | Esperado: IllegalArgumentException
    // Riesgo: que un peso negativo "compense" la suma y se apruebe una misión inválida.
    @Test
    void lanzaExcepcionConPesoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, -1))));
    }

    // Entrada: capacidad 0 | Esperado: IllegalArgumentException
    // Riesgo: aceptar capacidad cero (el límite del "mayor que cero").
    @Test
    void lanzaExcepcionConCapacidadCero() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", 0, List.of(10))));
    }

    // Entrada: capacidad -5 | Esperado: IllegalArgumentException
    // Riesgo: no validar capacidades negativas.
    @Test
    void lanzaExcepcionConCapacidadNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", -5, List.of(10))));
    }

    // Entrada: capacidad 1000, lista vacía | Esperado: true
    // Riesgo: fallar o rechazar cuando no hay cargas (total cero).
    @Test
    void aceptaListaVacia() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of())));
    }

    // Entrada: capacidad Integer.MAX_VALUE, cargas [MAX_VALUE, MAX_VALUE] | Esperado: false
    // Riesgo: desbordamiento de int; la suma daría -2 y se aprobaría por error.
    @Test
    void rechazaSumaGrandeSinDesbordamiento() {
        assertFalse(evaluador.puedeDespegar(
                new Mision("Aurora", Integer.MAX_VALUE, List.of(Integer.MAX_VALUE, Integer.MAX_VALUE))));
    }
}