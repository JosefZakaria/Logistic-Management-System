package model;

import controller.Controller;
import java.util.concurrent.Semaphore;

public class Storage {
    private final int bufferSize = 30;
    private final Product[] buffer = new Product[bufferSize];
    private int in = 0;
    private int out = 0;
    private final Controller controller;
    private int count = 0;

    private final Semaphore mutex = new Semaphore(1);              // Endast en tråd åt gången
    private final Semaphore empty = new Semaphore(bufferSize);     // Lediga platser
    private final Semaphore full = new Semaphore(0);               // Produkter att hämta

    public Storage(Controller controller) {
        this.controller = controller;
    }

    public void produce(Product item) throws InterruptedException {

        empty.acquire();    // Vänta om lagret är fullt
        mutex.acquire();    // Lås bufferten


        buffer[in] = item;
        in = (in + 1) % bufferSize;
        count++;  // viktigt!


        int size = (in >= out) ? (in - out) : (bufferSize - out + in); // beräkna själv
        controller.updateProgressBar(size);


        mutex.release();
        full.release();


    }


    public Product consume() throws InterruptedException {
        full.acquire();     // Vänta om lagret är tomt
        mutex.acquire();


        Product item = buffer[out];
        out = (out + 1) % bufferSize;
        count--;


        mutex.release();
        empty.release();
        controller.updateProgressBar();

        return item;
    }

    public int currentBufferSize() {
        int size;
        try {
            mutex.acquire();
            size = count;
        } catch (InterruptedException e) {
            return -1;
        } finally {
            mutex.release();
        }
        return size;
    }

}
