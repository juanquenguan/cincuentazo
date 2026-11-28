package co.edu.univalle.cincuentazo.model;

/** Representa a un jugador máquina, cuyas cartas se muestran boca abajo. */
public class MachinePlayer extends Player {

    /**
     * Crea un jugador máquina numerado a partir de 1.
     *
     * @param index número de máquina en la partida
     */
    public MachinePlayer(int index) {
        super("Máquina " + index);
    }
}
