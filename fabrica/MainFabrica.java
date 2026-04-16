package fabrica;

import comum.FabricaRemota;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MainFabrica {
    private static final int PORTA_RMI = 1099;

    public static void main(String[] args) {
        try {
            Fabrica fabrica = new Fabrica();
            Registry registry = LocateRegistry.createRegistry(PORTA_RMI);
            registry.rebind("Fabrica", fabrica);
            System.out.println("[FABRICA] RMI iniciado na porta " + PORTA_RMI + ". Iniciando producao...");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[FABRICA] Shutdown hook acionado.");
                try { registry.unbind("Fabrica"); } catch (Exception ignored) {}
            }));

            fabrica.iniciar();
            fabrica.aguardar();

            registry.unbind("Fabrica");
            System.out.println("[FABRICA] Servico RMI encerrado.");
            System.exit(0);

        } catch (Exception e) {
            System.err.println("[FABRICA] Erro fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
