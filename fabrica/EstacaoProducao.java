package fabrica;

import comum.BufferCircular;
import comum.Veiculo;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class EstacaoProducao {
    private static final int NUM_FUNCIONARIOS = 5;
    private static final int CAPACIDADE_ESTEIRA_ESTACAO = 40;

    private final int id;
    private final BufferCircular<Veiculo> esteiraEstacao;
    private final Semaphore[] ferramentas;
    private final Thread[] threads;

    public EstacaoProducao(
        int id,
        Semaphore estoque,
        Semaphore esteiraPecas,
        AtomicInteger contadorVeiculos,
        LogFabrica log
    ) {
        this.id = id;
        this.esteiraEstacao = new BufferCircular<>(CAPACIDADE_ESTEIRA_ESTACAO);
        this.ferramentas = new Semaphore[NUM_FUNCIONARIOS];
        this.threads = new Thread[NUM_FUNCIONARIOS];

        for (int i = 0; i < NUM_FUNCIONARIOS; i++) {
            ferramentas[i] = new Semaphore(1, true);
        }

        for (int i = 0; i < NUM_FUNCIONARIOS; i++) {
            Semaphore esq = ferramentas[i];
            Semaphore dir = ferramentas[(i + 1) % NUM_FUNCIONARIOS];
            Funcionario funcionario = new Funcionario(
                i, id, esq, dir, esteiraEstacao, estoque, esteiraPecas, contadorVeiculos, log
            );
            threads[i] = new Thread(funcionario, "Estacao-" + id + "-Func-" + i);
        }
    }

    public void iniciar() {
        for (Thread t : threads) {
            t.start();
        }
    }

    public void aguardar() throws InterruptedException {
        for (Thread t : threads) {
            t.join();
        }
    }

    public int getId() {
        return id;
    }

    public BufferCircular<Veiculo> getEsteira() {
        return esteiraEstacao;
    }
}
