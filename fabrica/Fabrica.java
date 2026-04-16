package fabrica;

import comum.BufferCircular;
import comum.FabricaRemota;
import comum.Veiculo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Fabrica extends UnicastRemoteObject implements FabricaRemota {
    private static final int NUM_ESTACOES           = 4;
    private static final int ESTOQUE_INICIAL        = 500;
    private static final int CAPACIDADE_ESTEIRA     = 40;
    /*
     * slotsSolicitacao(5): semáforo que limita exatamente 5 acessos
     * simultâneos à esteira principal. Cada chamada remota de loja
     * faz acquire() antes de retirar um veículo e release() logo após.
     * Lojas além do limite ficam bloqueadas no acquire() até que
     * uma das 5 slots seja devolvida — sem polling, sem busy-wait.
     */
    private static final int SLOTS_SIMULTANEOS      = 5;

    private final Semaphore estoque;
    private final Semaphore slotsSolicitacao;
    private final BufferCircular<Veiculo> esteiraPrincipal;
    private final EstacaoProducao[] estacoes;
    private final AtomicInteger contadorVeiculos;
    private final AtomicBoolean ativa;
    private final LogFabrica log;
    private Thread threadConsolidador;

    public Fabrica() throws RemoteException {
        super();
        this.estoque           = new Semaphore(ESTOQUE_INICIAL, true);
        this.slotsSolicitacao  = new Semaphore(SLOTS_SIMULTANEOS, true);
        this.esteiraPrincipal  = new BufferCircular<>(CAPACIDADE_ESTEIRA);
        this.contadorVeiculos  = new AtomicInteger(0);
        this.ativa             = new AtomicBoolean(true);
        this.log               = new LogFabrica();
        this.estacoes          = new EstacaoProducao[NUM_ESTACOES];

        for (int i = 0; i < NUM_ESTACOES; i++) {
            estacoes[i] = new EstacaoProducao(i, estoque, contadorVeiculos, log);
        }
        iniciarConsolidador();
    }

    /*
     * Consolidador: retira veículos de cada estação e insere na esteira
     * principal. Usa apenas retirar() — operação atômica e bloqueante —
     * eliminando a janela de corrida que existia com estaVazio()+retirar().
     * Percorre as estações em round-robin para evitar starvation de estações.
     */
    private void iniciarConsolidador() {
        threadConsolidador = new Thread(() -> {
            int estacaoAtual = 0;
            while (ativa.get() || pendentesNasEstacoes()) {
                try {
                    BufferCircular<Veiculo> esteira = estacoes[estacaoAtual].getEsteira();
                    if (esteira.getQuantidade() > 0) {
                        Veiculo v = esteira.retirar();
                        esteiraPrincipal.inserir(v);
                        log.logConsolidacao(v, estacaoAtual);
                    }
                    estacaoAtual = (estacaoAtual + 1) % NUM_ESTACOES;
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            log.logConsolidadorFinalizado();
        }, "Consolidador-Esteiras");
        threadConsolidador.setDaemon(false);
        threadConsolidador.start();
    }

    private boolean pendentesNasEstacoes() {
        for (EstacaoProducao e : estacoes) {
            try {
                if (e.getEsteira().getQuantidade() > 0) return true;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        return false;
    }

    public void iniciar() {
        for (EstacaoProducao e : estacoes) e.iniciar();
    }

    public void aguardar() throws InterruptedException {
        for (EstacaoProducao e : estacoes) e.aguardar();
        ativa.set(false);
        threadConsolidador.join();
        log.logFabricaFinalizada();
    }

    @Override
    public Veiculo solicitarVeiculo(int idLoja) throws RemoteException, InterruptedException {
        log.logSolicitacao(idLoja, slotsSolicitacao.availablePermits());
        slotsSolicitacao.acquire();
        try {
            Veiculo v = esteiraPrincipal.retirar();
            v.setIdLoja(idLoja);
            log.logVendaLoja(v, slotsSolicitacao.availablePermits());
            return v;
        } finally {
            slotsSolicitacao.release();
        }
    }

    @Override
    public int getPecasDisponiveis() throws RemoteException {
        return estoque.availablePermits();
    }
}
