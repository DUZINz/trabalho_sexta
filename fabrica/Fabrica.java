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
    private static final int NUM_ESTACOES = 4;
    private static final int ESTOQUE_INICIAL = 500;
    private static final int CAPACIDADE_ESTEIRA_PRINCIPAL = 40;
    private static final int SLOTS_ESTEIRA_PECAS = 5;

    private final Semaphore estoque;
    private final Semaphore esteiraPecas;
    private final BufferCircular<Veiculo> esteiraPrincipal;
    private final EstacaoProducao[] estacoes;
    private final AtomicInteger contadorVeiculos;
    private final AtomicBoolean ativa;
    private final LogFabrica log;
    private Thread threadConsolidador;

    /**
     * Inicializa a fabrica, estacoes de producao e thread consolidadora.
     */
    public Fabrica() throws RemoteException {
        super();
        this.estoque = new Semaphore(ESTOQUE_INICIAL, true);
        this.esteiraPecas = new Semaphore(SLOTS_ESTEIRA_PECAS, true);
        this.esteiraPrincipal = new BufferCircular<>(CAPACIDADE_ESTEIRA_PRINCIPAL);
        this.contadorVeiculos = new AtomicInteger(0);
        this.ativa = new AtomicBoolean(true);
        this.log = new LogFabrica();
        this.estacoes = new EstacaoProducao[NUM_ESTACOES];

        for (int i = 0; i < NUM_ESTACOES; i++) {
            estacoes[i] = new EstacaoProducao(i, estoque, esteiraPecas, contadorVeiculos, log);
        }

        iniciarConsolidador();
    }

    /**
     * Inicia a thread que consolida veiculos das estacoes para esteira principal.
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

    /**
     * Verifica se ainda existem veiculos pendentes nas esteiras das estacoes.
     */
    private boolean pendentesNasEstacoes() {
        for (EstacaoProducao estacao : estacoes) {
            try {
                if (estacao.getEsteira().getQuantidade() > 0) {
                    return true;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return true;
            }
        }
        return false;
    }

    /**
     * Dispara o inicio da producao em todas as estacoes.
     */
    public void iniciar() {
        for (EstacaoProducao estacao : estacoes) {
            estacao.iniciar();
        }
    }

    /**
     * Aguarda o termino da producao e o encerramento da consolidacao.
     */
    public void aguardar() throws InterruptedException {
        for (EstacaoProducao estacao : estacoes) {
            estacao.aguardar();
        }
        ativa.set(false);
        threadConsolidador.join();
        log.logFabricaFinalizada();
    }

    /**
     * Metodo remoto para loja solicitar um veiculo da esteira principal.
     */
    @Override
    public Veiculo solicitarVeiculo(int idLoja) throws RemoteException, InterruptedException {
        log.logSolicitacaoLoja(idLoja, esteiraPrincipal.getQuantidade());
        return esteiraPrincipal.retirar();
    }

    /**
     * Metodo remoto que confirma o recebimento do veiculo na loja para completar o log.
     */
    @Override
    public void confirmarRecebimentoLoja(Veiculo veiculo, int idLoja, int posicaoEsteiraLoja) throws RemoteException {
        veiculo.setIdLoja(idLoja);
        veiculo.setPosicaoEsteiraLoja(posicaoEsteiraLoja);

        int qtdEsteiraPrincipal;
        try {
            qtdEsteiraPrincipal = esteiraPrincipal.getQuantidade();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            qtdEsteiraPrincipal = -1;
        }

        log.logVendaLoja(veiculo, idLoja, posicaoEsteiraLoja, qtdEsteiraPrincipal);
    }

    /**
     * Retorna a quantidade atual de pecas disponiveis na fabrica.
     */
    @Override
    public int getPecasDisponiveis() throws RemoteException {
        return estoque.availablePermits();
    }
}
