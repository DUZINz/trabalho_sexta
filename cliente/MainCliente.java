package cliente;

import comum.LojaRemota;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Semaphore;

public class MainCliente {
    private static final int NUM_CLIENTES = 20;
    private static final int NUM_LOJAS = 3;
    private static final String HOST_LOJAS = "localhost";
    private static final int PORTA_LOJAS = 1100;
    private static final int PORTA_CLIENTES = 1200;

    /**
     * Inicializa o lado cliente: conecta nas lojas, registra clientes remotos,
     * executa as threads de compra e encerra os bindings ao final.
     */
    public static void main(String[] args) {
        try {
            Registry registryLojas = LocateRegistry.getRegistry(HOST_LOJAS, PORTA_LOJAS);
            LojaRemota[] lojas = new LojaRemota[NUM_LOJAS];

            for (int i = 0; i < NUM_LOJAS; i++) {
                lojas[i] = (LojaRemota) registryLojas.lookup("Loja-" + i);
            }

            Registry registryClientes;
            try {
                registryClientes = LocateRegistry.createRegistry(PORTA_CLIENTES);
            } catch (RemoteException e) {
                registryClientes = LocateRegistry.getRegistry(PORTA_CLIENTES);
            }

            System.out.println("[CLIENTES] Conectado as lojas. Iniciando " + NUM_CLIENTES + " clientes remotos.");

            Semaphore mutexLog = new Semaphore(1, true);
            Cliente[] clientes = new Cliente[NUM_CLIENTES];
            Thread[] threads = new Thread[NUM_CLIENTES];

            for (int i = 0; i < NUM_CLIENTES; i++) {
                clientes[i] = new Cliente(i, lojas, mutexLog);
                registryClientes.rebind("Cliente-" + i, clientes[i]);
                threads[i] = new Thread(clientes[i], "Thread-Cliente-" + i);
            }

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[CLIENTES] Shutdown hook acionado.");
                for (Thread t : threads) {
                    t.interrupt();
                }
                for (int i = 0; i < NUM_CLIENTES; i++) {
                    try {
                        registryClientes.unbind("Cliente-" + i);
                    } catch (Exception ignored) {
                    }
                }
            }));

            for (Thread t : threads) {
                t.start();
            }
            for (Thread t : threads) {
                t.join();
            }

            for (int i = 0; i < NUM_CLIENTES; i++) {
                registryClientes.unbind("Cliente-" + i);
            }

            System.out.println("[CLIENTES] Todos os clientes finalizaram. Encerrando.");
        } catch (Exception e) {
            System.err.println("[CLIENTES] Erro fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
