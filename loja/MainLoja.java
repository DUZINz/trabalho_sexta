package loja;

import comum.FabricaRemota;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MainLoja {
    private static final int NUM_LOJAS = 3;
    private static final String HOST_FAB = "localhost";
    private static final int PORTA_FAB = 1099;
    private static final int PORTA_LOJAS = 1100;

    /**
     * Inicializa o processo de lojas: conecta na fabrica, publica lojas no RMI,
     * inicia as threads de solicitacao e controla encerramento.
     */
    public static void main(String[] args) {
        try {
            Registry registryFab = LocateRegistry.getRegistry(HOST_FAB, PORTA_FAB);
            FabricaRemota fabrica = (FabricaRemota) registryFab.lookup("Fabrica");

            Registry registryLojas = LocateRegistry.createRegistry(PORTA_LOJAS);
            Loja[] lojas = new Loja[NUM_LOJAS];
            Thread[] threads = new Thread[NUM_LOJAS];

            for (int i = 0; i < NUM_LOJAS; i++) {
                lojas[i] = new Loja(i, fabrica);
                registryLojas.rebind("Loja-" + i, lojas[i]);

                threads[i] = new Thread(lojas[i], "Thread-Loja-" + i);
                threads[i].setDaemon(false);
                threads[i].start();

                System.out.println("[LOJAS] Loja-" + i + " registrada e ativa.");
            }

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[LOJAS] Shutdown hook acionado.");
                for (Loja loja : lojas) {
                    loja.encerrar();
                }
                for (Thread t : threads) {
                    t.interrupt();
                    try {
                        t.join(3000);
                    } catch (InterruptedException ignored) {
                    }
                }
                for (int i = 0; i < NUM_LOJAS; i++) {
                    try {
                        registryLojas.unbind("Loja-" + i);
                    } catch (Exception ignored) {
                    }
                }
                System.out.println("[LOJAS] Encerradas.");
            }));

            System.out.println("[LOJAS] Todas as lojas ativas na porta " + PORTA_LOJAS + ".");
            for (Thread t : threads) {
                t.join();
            }
        } catch (Exception e) {
            System.err.println("[LOJAS] Erro fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
