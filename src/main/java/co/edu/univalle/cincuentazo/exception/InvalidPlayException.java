package co.edu.univalle.cincuentazo.exception;

/** Indica que una jugada incumple las reglas de la partida. */
public class InvalidPlayException extends Exception {

    /**
     * Crea el error con el motivo de la jugada inválida.
     *
     * @param message motivo del rechazo
     */
    public InvalidPlayException(String message) {
        super(message);
    }
}
