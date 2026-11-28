package co.edu.univalle.cincuentazo.controller;

import javafx.concurrent.Task;

import java.util.Random;

/** Espera dos o tres segundos en un hilo antes de la jugada de una máquina. */
public class MachineTurnTask extends Task<Void> {

    @Override
    protected Void call() throws InterruptedException {
        int seconds = new Random().nextInt(2) + 2;
        Thread.sleep(seconds * 1000L);
        return null;
    }
}
