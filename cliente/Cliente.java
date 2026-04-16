package cliente;

import comum.BufferCircular;
import comum.LojaRemota;
import comum.Veiculo;

import java.rmi.RemoteException;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Cliente implements Runnable {
    private final int id;
    private final LojaRemota[] lojas;
    private final BufferCircular<Veiculo> garagem;
    private final Semaphore mutexLog;
    private final Random random = new Random();

    private static final int MAX_COMPRAS        = 5;
    private static final int CAPACIDADE_GARAGEM = 10;
    private static final int MAX_TENTATIVAS_RMI = 3;
    private static final long ESPERA_RETRY_MS   = 1500;

    public Cliente(int id, LojaRemota[] lojas, Semaphore mutexLog) {
        this.id        = id;
        this.lojas     = lojas;
        this.mutexLog  = mutexLog;
        this.garagem   = new BufferCircular<>(CAPACIDADE_GARAGEM);
    }

    @Override
    public void run() {
        int totalCompras = 1 + random.nextInt(MAX_COMPRAS);
        log("Iniciou. Tentara comprar " + totalCompras + " veiculo(s).");

        for (int i = 0; i < totalCompras; i++) {
            if (Thread.currentThread().isInterrupted()) break;
            tentarComprar();
            try {
                Thread.sleep(200 + (long)(random.nextDouble() * 300));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        log("Finalizou. Garagem com " + getGaragemSize() + " veiculo(s).");
    }

    /*
     * Escolhe loja aleatoriamente a cada compra e tenta com retry em
     * caso de RemoteException. Se a loja estiver sem estoque, comprarVeiculo()
     * bloqueia no semáforo "itens" do BufferCircular da loja — o cliente
     * espera sem polling até que um veículo chegue.
     */
    private void tentarComprar() {
        int tentativa = 0;
        while (tentativa < MAX_TENTATIVAS_RMI) {
            int idxLoja = random.nextInt(lojas.length);
            LojaRemota loja = lojas[idxLoja];
            try {
                int idLoja = loja.getId();
                log("Tentando comprar na Loja-" + idLoja + " (tentativa " + (tentativa + 1) + ")");
                Veiculo v = loja.comprarVeiculo(id);
                garagem.inserir(v);
                log("Comprou V" + v.getId() + " (" + v.getCor() + " " + v.getTipo() +
                    ") na Loja-" + idLoja + " | Garagem: " + getGaragemSize() + "/" + CAPACIDADE_GARAGEM);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RemoteException e) {
                tentativa++;
                log("ERRO RMI tentativa " + tentativa + "/" + MAX_TENTATIVAS_RMI + ": " + e.getMessage());
                if (tentativa < MAX_TENTATIVAS_RMI) {
                    try { Thread.sleep(ESPERA_RETRY_MS); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log("Desistiu desta compra apos " + MAX_TENTATIVAS_RMI + " falhas remotas.");
                }
            }
        }
    }

    private void log(String msg) {
        try {
            mutexLog.acquire();
            System.out.printf("[CLIENTE-%d] %s%n", id, msg);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            mutexLog.release();
        }
    }

    private int getGaragemSize() {
        try { return garagem.getQuantidade(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return -1; }
    }
}
