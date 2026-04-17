package loja;

import comum.Veiculo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

public class LogLoja {
    private final int idLoja;
    private final Semaphore mutexLog = new Semaphore(1, true);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * Inicializa o logger com o id da loja.
     */
    public LogLoja(int idLoja) { this.idLoja = idLoja; }

    /**
     * Retorna o horario atual formatado para o log.
     */
    private String agora() { return LocalTime.now().format(FMT); }

    /**
     * Registra que a loja esta aguardando veiculo da fabrica.
     */
    public void logAguardandoFabrica() {
        imprimir(String.format("[%s][LOJA-%d] AGUARDANDO veiculo da fabrica (esteira pode estar vazia)...",
                agora(), idLoja));
    }

    /**
     * Registra a chegada de um veiculo na esteira da loja.
     */
    public void logRecebimento(Veiculo v, int qtdAtual, int capacidade) {
        imprimir(String.format("[%s][LOJA-%d RECEBIMENTO] V%d | %s | %s | Est:%d | Func:%d | PosEsteiraFab:%d | PosEsteiraLoja:%d | Esteira:%d/%d",
                agora(), idLoja, v.getId(), v.getCor(), v.getTipo(),
                v.getIdEstacao(), v.getIdFuncionario(),
                v.getPosicaoEsteira(), v.getPosicaoEsteiraLoja(),
                qtdAtual, capacidade));
    }

    /**
     * Registra solicitacao de compra de um cliente e o estoque local no momento.
     */
    public void logClienteAguardando(int idCliente, int qtdAtual) {
        imprimir(String.format("[%s][LOJA-%d] Cliente-%d solicitou compra | veiculos em estoque: %d",
                agora(), idLoja, idCliente, qtdAtual));
    }

    /**
     * Registra a venda de um veiculo para cliente.
     */
    public void logVendaCliente(Veiculo v, int idCliente) {
        imprimir(String.format("[%s][LOJA-%d VENDA] V%d | %s | %s | Est:%d | Func:%d | -> Cliente-%d",
                agora(), idLoja, v.getId(), v.getCor(), v.getTipo(),
                v.getIdEstacao(), v.getIdFuncionario(), idCliente));
    }

    /**
     * Registra erro RMI com contador de tentativas.
     */
    public void logErroRMI(int tentativa, int maxTentativas, String motivo) {
        imprimir(String.format("[%s][LOJA-%d ERRO-RMI] Tentativa %d/%d falhou: %s",
                agora(), idLoja, tentativa, maxTentativas, motivo));
    }

    /**
     * Registra falha definitiva de comunicacao com a fabrica.
     */
    public void logFalhaPermanente() {
        imprimir(String.format("[%s][LOJA-%d FALHA] Max tentativas atingido. Encerrando conexao com fabrica.",
                agora(), idLoja));
    }

    /**
     * Registra o encerramento do processo da loja.
     */
    public void logEncerramento() {
        imprimir(String.format("[%s][LOJA-%d] Encerrada.", agora(), idLoja));
    }

    /**
     * Imprime mensagens com exclusao mutua para evitar mistura entre threads.
     */
    private void imprimir(String msg) {
        try {
            mutexLog.acquire();
            System.out.println(msg);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            mutexLog.release();
        }
    }
}
