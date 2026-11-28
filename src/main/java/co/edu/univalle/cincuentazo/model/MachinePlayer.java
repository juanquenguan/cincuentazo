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

    /**
     * Elige la primera carta de la mano que cumple el límite de la mesa.
     *
     * @param table mesa de la partida
     * @return carta elegida, o null si ninguna permite jugar
     */
    public Card chooseCard(Table table) {
        for (Card card : getHand()) {
            if (table.canPlay(card, card.getValue())) {
                return card;
            }
        }
        return null;
    }

    /**
     * Elige 10 para el As cuando cabe en la mesa, o el valor base de la carta.
     *
     * @param card carta elegida
     * @param table mesa de la partida
     * @return valor que utilizará la máquina
     */
    public int chooseValue(Card card, Table table) {
        if (card.isAce() && table.canPlay(card, card.getAlternativeValue())) {
            return card.getAlternativeValue();
        }
        return card.getValue();
    }
}
