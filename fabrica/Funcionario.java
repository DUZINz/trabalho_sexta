package fabrica;

import comum.BufferCircular;
import comum.Veiculo;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Funcionario implements Runnable {
    private final int idFuncionario;
    private final int idEstacao;
    private final Semaphore ferramentaEsquerda;
    private final Semaphore ferramentaDireita;
    private final BufferCircular<Veiculo> esteiraEstacao;
    private final Semaphore estoque;
    private final Semaphore esteiraPecas;
    private final AtomicInteger contadorVeiculos;
    private final LogFabrica log;

    /**
     * Inicializa um funcionario com ferramentas adjacentes e dependencias de producao.
     */
    public Funcionario(
        int idFuncionario,
        int idEstacao,
        Semaphore ferramentaEsquerda,
        Semaphore ferramentaDireita,
        BufferCircular<Veiculo> esteiraEstacao,
        Semaphore estoque,
        Semaphore esteiraPecas,
        AtomicInteger contadorVeiculos,
        LogFabrica log
    ) {
        this.idFuncionario = idFuncionario;
        this.idEstacao = idEstacao;
        this.ferramentaEsquerda = ferramentaEsquerda;
        this.ferramentaDireita = ferramentaDireita;
        this.esteiraEstacao = esteiraEstacao;
        this.estoque = estoque;
        this.esteiraPecas = esteiraPecas;
        this.contadorVeiculos = contadorVeiculos;
        this.log = log;
    }

    /**
     * Loop principal do funcionario: solicita peca, pega ferramentas e produz.
     */
    @Override
    public void run() {
        try {
            while (true) {
                if (!solicitarPeca()) {
                    break;
                }

                adquirirFerramentas();
                try {
                    produzirVeiculo();
                } finally {
                    liberarFerramentas();
                }

                Thread.sleep(100 + (long) (Math.random() * 200));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Solicita acesso a esteira de pecas e consome uma unidade do estoque.
     */
    private boolean solicitarPeca() throws InterruptedException {
        esteiraPecas.acquire();
        try {
            return estoque.tryAcquire();
        } finally {
            esteiraPecas.release();
        }
    }

    /**
     * Adquire as duas ferramentas necessarias usando ordem alternada para reduzir deadlock.
     */
    private void adquirirFerramentas() throws InterruptedException {
        if (idFuncionario % 2 == 0) {
            ferramentaEsquerda.acquire();
            ferramentaDireita.acquire();
        } else {
            ferramentaDireita.acquire();
            ferramentaEsquerda.acquire();
        }
    }

    /**
     * Libera as ferramentas apos a producao do veiculo.
     */
    private void liberarFerramentas() {
        ferramentaEsquerda.release();
        ferramentaDireita.release();
    }

    /**
     * Cria o veiculo, insere na esteira da estacao e registra o log de producao.
     */
    private void produzirVeiculo() throws InterruptedException {
        int idVeiculo = contadorVeiculos.incrementAndGet();
        Veiculo veiculo = new Veiculo(idVeiculo, idEstacao, idFuncionario);
        int posicao = esteiraEstacao.inserir(veiculo);
        veiculo.setPosicaoEsteira(posicao);
        log.logProducao(veiculo);
    }
}
