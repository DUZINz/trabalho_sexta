package loja;

import comum.BufferCircular;
import comum.FabricaRemota;
import comum.LojaRemota;
import comum.Veiculo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.atomic.AtomicBoolean;

public class Loja extends UnicastRemoteObject implements LojaRemota, Runnable {
    private final int id;
    private final FabricaRemota fabrica;
    private final BufferCircular<Veiculo> esteiraLoja;
    private final LogLoja log;
    private final AtomicBoolean ativa;

    private static final int CAPACIDADE_ESTEIRA  = 20;
    private static final int MAX_TENTATIVAS_RMI  = 5;
    private static final long ESPERA_RETRY_MS    = 2000;

    public Loja(int id, FabricaRemota fabrica) throws RemoteException {
        super();
        this.id          = id;
        this.fabrica     = fabrica;
        this.esteiraLoja = new BufferCircular<>(CAPACIDADE_ESTEIRA);
        this.log         = new LogLoja(id);
        this.ativa       = new AtomicBoolean(true);
    }

    @Override
    public void run() {
        while (ativa.get() && !Thread.currentThread().isInterrupted()) {
            solicitarVeiculoDaFabrica();
        }
        log.logEncerramento();
    }

    /*
     * Solicita um veículo à fábrica com retry em caso de falha remota.
     * Quando a esteira da fábrica está vazia, a chamada RMI bloqueia
     * internamente no semáforo "itens" do BufferCircular — a loja
     * entra em espera sem consumir CPU (sem busy-wait).
     */
    private void solicitarVeiculoDaFabrica() {
        int tentativa = 0;
        while (tentativa < MAX_TENTATIVAS_RMI && ativa.get()) {
            try {
                log.logAguardandoFabrica();
                Veiculo v = fabrica.solicitarVeiculo(id);
                int pos = esteiraLoja.inserir(v);
                v.setPosicaoEsteiraLoja(pos);
                log.logRecebimento(v, esteiraLoja.getQuantidade(), CAPACIDADE_ESTEIRA);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RemoteException e) {
                tentativa++;
                log.logErroRMI(tentativa, MAX_TENTATIVAS_RMI, e.getMessage());
                if (tentativa < MAX_TENTATIVAS_RMI) {
                    try { Thread.sleep(ESPERA_RETRY_MS); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log.logFalhaPermanente();
                    ativa.set(false);
                }
            }
        }
    }

    /*
     * comprarVeiculo() bloqueia no semáforo "itens" do BufferCircular
     * enquanto a esteira da loja estiver vazia. O cliente não faz
     * polling — fica suspenso até que um veículo chegue da fábrica.
     */
    @Override
    public Veiculo comprarVeiculo(int idCliente) throws RemoteException, InterruptedException {
        log.logClienteAguardando(idCliente, esteiraLoja.getQuantidade());
        Veiculo v = esteiraLoja.retirar();
        log.logVendaCliente(v, idCliente);
        return v;
    }

    public void encerrar() {
        ativa.set(false);
    }

    @Override
    public int getId() throws RemoteException {
        return id;
    }
}
