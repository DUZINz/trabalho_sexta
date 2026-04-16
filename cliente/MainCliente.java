package cliente;

import comum.LojaRemota;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Semaphore;

public class MainCliente {
    private static final int NUM_CLIENTES  = 20;
    private static final int NUM_LOJAS     = 3;
    private static final String HOST_LOJAS = "localhost";
    private static final int PORTA_LOJAS   = 1100;

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry(HOST_LOJAS, PORTA_LOJAS);
            LojaRemota[] lojas = new LojaRemota[NUM_LOJAS];
            for (int i = 0; i < NUM_LOJAS; i++) {
                lojas[i] = (LojaRemota) registry.lookup("Loja-" + i);
            }
            System.out.println("[CLIENTES] Conectado as " + NUM_LOJAS + " lojas. Iniciando " + NUM_CLIENTES + " clientes...");

            Semaphore mutexLog = new Semaphore(1, true);
            Thread[] threads = new Thread[NUM_CLIENTES];

            for (int i = 0; i < NUM_CLIENTES; i++) {
                Cliente c = new Cliente(i, lojas, mutexLog);
                threads[i] = new Thread(c, "Thread-Cliente-" + i);
            }
            for (Thread t : threads) t.start();
            for (Thread t : threads) t.join();

            System.out.println("[CLIENTES] Todos os clientes finalizaram. Encerrando.");

        } catch (Exception e) {
            System.err.println("[CLIENTES] Erro fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
