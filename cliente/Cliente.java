package cliente;

import comum.BufferCircular;
import comum.ClienteRemota;
import comum.LojaRemota;
import comum.Veiculo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Cliente extends UnicastRemoteObject implements ClienteRemota, Runnable {
    private final int id;
    private final LojaRemota[] lojas;
    private final BufferCircular<Veiculo> garagem;
    private final Semaphore mutexLog;
    private final Random random = new Random();

    private static final int MAX_COMPRAS = 5;
    private static final int CAPACIDADE_GARAGEM = 10;
    private static final int MAX_TENTATIVAS_RMI = 3;
    private static final long ESPERA_RETRY_MS = 1500;

    /**
     * Inicializa o cliente com acesso remoto as lojas e sua garagem local.
     */
    public Cliente(int id, LojaRemota[] lojas, Semaphore mutexLog) throws RemoteException {
        super();
        this.id = id;
        this.lojas = lojas;
        this.mutexLog = mutexLog;
        this.garagem = new BufferCircular<>(CAPACIDADE_GARAGEM);
    }

    /**
     * Executa o ciclo de compras do cliente em thread propria.
     */
    @Override
    public void run() {
        int totalCompras = 1 + random.nextInt(MAX_COMPRAS);
        log("Iniciou. Tentara comprar " + totalCompras + " veiculo(s).");

        for (int i = 0; i < totalCompras; i++) {
            if (Thread.currentThread().isInterrupted()) {
                break;
            }
            tentarComprar();
            try {
                Thread.sleep(200 + (long) (random.nextDouble() * 300));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        log("Finalizou. Garagem com " + getGaragemSizeInterno() + " veiculo(s).");
    }

    /**
     * Tenta comprar em uma loja aleatoria com politica de tentativas em caso de falha RMI.
     */
    private void tentarComprar() {
        int tentativa = 0;

        while (tentativa < MAX_TENTATIVAS_RMI) {
            int idxLoja = random.nextInt(lojas.length);
            LojaRemota loja = lojas[idxLoja];

            try {
                int idLoja = loja.getId();
                log("Solicitando compra na Loja-" + idLoja + " (tentativa " + (tentativa + 1) + ").");
                loja.venderParaCliente(this);
                log("Compra concluida na Loja-" + idLoja + " | Garagem: " + getGaragemSizeInterno() + "/" + CAPACIDADE_GARAGEM);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RemoteException e) {
                tentativa++;
                log("Erro RMI tentativa " + tentativa + "/" + MAX_TENTATIVAS_RMI + ": " + e.getMessage());

                if (tentativa < MAX_TENTATIVAS_RMI) {
                    try {
                        Thread.sleep(ESPERA_RETRY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log("Desistiu desta compra apos " + MAX_TENTATIVAS_RMI + " falhas remotas.");
                }
            }
        }
    }

    /**
     * Retorna o id remoto do cliente.
     */
    @Override
    public int getId() throws RemoteException {
        return id;
    }

    /**
     * Recebe um veiculo da loja e armazena na garagem local.
     */
    @Override
    public void receberVeiculo(Veiculo veiculo, int idLoja) throws RemoteException {
        try {
            garagem.inserir(veiculo);
            log("Recebeu V" + veiculo.getId() + " (" + veiculo.getCor() + " " + veiculo.getTipo() + ") da Loja-" + idLoja
                + " | Garagem: " + getGaragemSizeInterno() + "/" + CAPACIDADE_GARAGEM);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RemoteException("Cliente interrompido ao receber veiculo.", e);
        }
    }

    /**
     * Retorna a quantidade atual de veiculos na garagem.
     */
    @Override
    public int getQuantidadeGaragem() throws RemoteException {
        return getGaragemSizeInterno();
    }

    /**
     * Consulta internamente o tamanho da garagem com tratamento de interrupcao.
     */
    private int getGaragemSizeInterno() {
        try {
            return garagem.getQuantidade();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    /**
     * Escreve mensagens de log do cliente com exclusao mutua para evitar mistura de saida.
     */
    private void log(String msg) {
        boolean acquired = false;
        try {
            mutexLog.acquire();
            acquired = true;
            System.out.printf("[CLIENTE-%d] %s%n", id, msg);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired) {
                mutexLog.release();
            }
        }
    }
}
