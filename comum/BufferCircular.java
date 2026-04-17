package comum;

import java.util.concurrent.Semaphore;

public class BufferCircular<T> {
    private final Object[] buffer;
    private final int capacidade;
    private int inicio;
    private int fim;
    private int quantidade;

    /*
     * Três semáforos — único mecanismo de sincronização permitido:
     *   vagas  (fair=true): bloqueia produtor quando buffer cheio
     *   itens  (fair=true): bloqueia consumidor quando buffer vazio
     *   mutex  (fair=true): exclusão mútua na seção crítica (leitura/escrita dos ponteiros)
     *
     * fair=true em todos garante ordem FIFO nas filas de espera,
     * prevenindo starvation de threads que esperam há mais tempo.
     */
    private final Semaphore vagas;
    private final Semaphore itens;
    private final Semaphore mutex;

    /**
     * Inicializa o buffer circular e os semaforos de controle.
     */
    public BufferCircular(int capacidade) {
        this.capacidade = capacidade;
        this.buffer = new Object[capacidade];
        this.inicio = 0;
        this.fim = 0;
        this.quantidade = 0;
        this.vagas = new Semaphore(capacidade, true);
        this.itens = new Semaphore(0, true);
        this.mutex = new Semaphore(1, true);
    }

    /**
     * Insere um item no buffer de forma bloqueante quando estiver cheio.
     */
    public int inserir(T item) throws InterruptedException {
        vagas.acquire();
        mutex.acquire();
        try {
            buffer[fim] = item;
            int posicao = fim;
            fim = (fim + 1) % capacidade;
            quantidade++;
            return posicao;
        } finally {
            mutex.release();
            itens.release();
        }
    }

    /**
     * Retira um item do buffer de forma bloqueante quando estiver vazio.
     */
    @SuppressWarnings("unchecked")
    public T retirar() throws InterruptedException {
        itens.acquire();
        mutex.acquire();
        try {
            T item = (T) buffer[inicio];
            buffer[inicio] = null;
            inicio = (inicio + 1) % capacidade;
            quantidade--;
            return item;
        } finally {
            mutex.release();
            vagas.release();
        }
    }

    /**
     * Retorna a quantidade atual de itens com exclusao mutua.
     */
    public int getQuantidade() throws InterruptedException {
        mutex.acquire();
        try {
            return quantidade;
        } finally {
            mutex.release();
        }
    }

    /**
     * Retorna a capacidade maxima do buffer.
     */
    public int getCapacidade() {
        return capacidade;
    }
}
