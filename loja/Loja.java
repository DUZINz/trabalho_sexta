package loja;

import comum.BufferCircular;
import comum.ClienteRemota;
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

    private static final int CAPACIDADE_ESTEIRA = 20;
    private static final int MAX_TENTATIVAS_RMI = 5;
    private static final long ESPERA_RETRY_MS = 2000;

    /**
     * Inicializa a loja remota com esteira local e referencia da fabrica.
     */
    public Loja(int id, FabricaRemota fabrica) throws RemoteException {
        super();
        this.id = id;
        this.fabrica = fabrica;
        this.esteiraLoja = new BufferCircular<>(CAPACIDADE_ESTEIRA);
        this.log = new LogLoja(id);
        this.ativa = new AtomicBoolean(true);
    }

    /**
     * Loop principal da loja para solicitar e receber veiculos da fabrica.
     */
    @Override
    public void run() {
        while (ativa.get() && !Thread.currentThread().isInterrupted()) {
            solicitarVeiculoDaFabrica();
        }
        log.logEncerramento();
    }

    /**
     * Solicita veiculo para a fabrica com tentativas de recuperacao em falhas remotas.
     */
    private void solicitarVeiculoDaFabrica() {
        int tentativa = 0;
        while (tentativa < MAX_TENTATIVAS_RMI && ativa.get()) {
            try {
                log.logAguardandoFabrica();
                Veiculo v = fabrica.solicitarVeiculo(id);
                int pos = esteiraLoja.inserir(v);
                v.setPosicaoEsteiraLoja(pos);

                fabrica.confirmarRecebimentoLoja(v, id, pos);

                log.logRecebimento(v, esteiraLoja.getQuantidade(), CAPACIDADE_ESTEIRA);
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RemoteException e) {
                tentativa++;
                log.logErroRMI(tentativa, MAX_TENTATIVAS_RMI, e.getMessage());

                if (tentativa < MAX_TENTATIVAS_RMI) {
                    try {
                        Thread.sleep(ESPERA_RETRY_MS);
                    } catch (InterruptedException ie) {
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

    /**
     * Vende um veiculo para cliente remoto, bloqueando quando o estoque local estiver vazio.
     */
    @Override
    public void venderParaCliente(ClienteRemota cliente) throws RemoteException, InterruptedException {
        int idCliente = cliente.getId();
        log.logClienteAguardando(idCliente, esteiraLoja.getQuantidade());

        Veiculo v = esteiraLoja.retirar();
        try {
            cliente.receberVeiculo(v, id);
            log.logVendaCliente(v, idCliente);
        } catch (RemoteException e) {
            int posRetorno = esteiraLoja.inserir(v);
            v.setPosicaoEsteiraLoja(posRetorno);
            log.logFalhaEntregaCliente(v, idCliente, e.getMessage());
            throw e;
        }
    }

    /**
     * Sinaliza encerramento da loja para finalizar o loop principal.
     */
    public void encerrar() {
        ativa.set(false);
    }

    /**
     * Retorna o id remoto da loja.
     */
    @Override
    public int getId() throws RemoteException {
        return id;
    }
}
