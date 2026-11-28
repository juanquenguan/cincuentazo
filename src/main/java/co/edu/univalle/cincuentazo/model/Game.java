package co.edu.univalle.cincuentazo.model;

/** Representa una partida iniciada con un humano y entre uno y tres jugadores máquina. */
public class Game {

    private final int machinePlayerCount;

    /**
     * Crea una partida con la cantidad de oponentes seleccionada.
     *
     * @param machinePlayerCount cantidad de jugadores máquina, entre 1 y 3
     * @throws IllegalArgumentException si la cantidad está fuera del rango permitido
     */
    public Game(int machinePlayerCount) {
        if (machinePlayerCount < 1 || machinePlayerCount > 3) {
            throw new IllegalArgumentException("La cantidad de jugadores máquina debe estar entre 1 y 3.");
        }
        this.machinePlayerCount = machinePlayerCount;
    }

    /**
     * Devuelve la cantidad de oponentes de la partida.
     *
     * @return cantidad de jugadores máquina
     */
    public int getMachinePlayerCount() {
        return machinePlayerCount;
    }
}
