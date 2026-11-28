/** Evalúa las reglas de carga de una misión. */
public class EvaluadorMision {

    public boolean puedeDespegar(Mision mision) {
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero");
        }

        long total = 0; // long evita el desbordamiento de int al sumar
        for (int peso : mision.cargasKg()) {
            if (peso < 0) {
                throw new IllegalArgumentException("Los pesos no pueden ser negativos: " + peso);
            }
            total += peso;
        }

        return total <= mision.capacidadKg();
    }
}
    // Recibe una misión y deberá devolver true si cabe o false si supera la capacidad.
    // Los datos inválidos deberán generar IllegalArgumentException: revisen el enunciado.
        // RETO: validar capacidad y pesos, sumar cargas y comprobar el límite.
        // Esta excepción anuncia que la regla todavía no está implementada.
        // Reemplácenla al desarrollar la solución; no es un error de instalación.
