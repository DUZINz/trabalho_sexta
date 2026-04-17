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

    private boolean solicitarPeca() throws InterruptedException {
        esteiraPecas.acquire();
        try {
            return estoque.tryAcquire();
        } finally {
            esteiraPecas.release();
        }
    }

    private void adquirirFerramentas() throws InterruptedException {
        if (idFuncionario % 2 == 0) {
            ferramentaEsquerda.acquire();
            ferramentaDireita.acquire();
        } else {
            ferramentaDireita.acquire();
            ferramentaEsquerda.acquire();
        }
    }

    private void liberarFerramentas() {
        ferramentaEsquerda.release();
        ferramentaDireita.release();
    }

    private void produzirVeiculo() throws InterruptedException {
        int idVeiculo = contadorVeiculos.incrementAndGet();
        Veiculo veiculo = new Veiculo(idVeiculo, idEstacao, idFuncionario);
        int posicao = esteiraEstacao.inserir(veiculo);
        veiculo.setPosicaoEsteira(posicao);
        log.logProducao(veiculo);
    }
}
