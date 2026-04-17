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
     * Inicializa o logger da loja com o identificador local.
     */
    public LogLoja(int idLoja) {
        this.idLoja = idLoja;
    }

    /**
     * Retorna o horario atual no formato usado pelos logs.
     */
    private String agora() {
        return LocalTime.now().format(FMT);
    }

    /**
     * Registra que a loja esta aguardando novo veiculo da fabrica.
     */
    public void logAguardandoFabrica() {
        imprimir(String.format(
            "[%s][LOJA-%d] Aguardando veiculo da fabrica.",
            agora(), idLoja
        ));
    }

    /**
     * Registra a entrada de veiculo na esteira da loja.
     */
    public void logRecebimento(Veiculo v, int qtdAtual, int capacidade) {
        imprimir(String.format(
            "[%s][LOJA-%d RECEBIMENTO] V%d | %s | %s | Est:%d | Func:%d | PosEsteiraProd:%d | PosEsteiraLoja:%d | Esteira:%d/%d",
            agora(), idLoja, v.getId(), v.getCor(), v.getTipo(),
            v.getIdEstacao(), v.getIdFuncionario(),
            v.getPosicaoEsteira(), v.getPosicaoEsteiraLoja(),
            qtdAtual, capacidade
        ));
    }

    /**
     * Registra solicitacao de compra de um cliente para a loja.
     */
    public void logClienteAguardando(int idCliente, int qtdAtual) {
        imprimir(String.format(
            "[%s][LOJA-%d] Cliente-%d solicitou compra | estoque local: %d",
            agora(), idLoja, idCliente, qtdAtual
        ));
    }

    /**
     * Registra a venda efetiva de um veiculo para cliente.
     */
    public void logVendaCliente(Veiculo v, int idCliente) {
        imprimir(String.format(
            "[%s][LOJA-%d VENDA] V%d | %s | %s | Est:%d | Func:%d | -> Cliente-%d",
            agora(), idLoja, v.getId(), v.getCor(), v.getTipo(),
            v.getIdEstacao(), v.getIdFuncionario(), idCliente
        ));
    }

    /**
     * Registra falha de entrega para um cliente remoto.
     */
    public void logFalhaEntregaCliente(Veiculo v, int idCliente, String motivo) {
        imprimir(String.format(
            "[%s][LOJA-%d FALHA-ENTREGA] V%d para Cliente-%d falhou: %s",
            agora(), idLoja, v.getId(), idCliente, motivo
        ));
    }

    /**
     * Registra erro de comunicacao RMI durante tentativa de operacao.
     */
    public void logErroRMI(int tentativa, int maxTentativas, String motivo) {
        imprimir(String.format(
            "[%s][LOJA-%d ERRO-RMI] Tentativa %d/%d falhou: %s",
            agora(), idLoja, tentativa, maxTentativas, motivo
        ));
    }

    /**
     * Registra estado de falha permanente apos esgotar tentativas.
     */
    public void logFalhaPermanente() {
        imprimir(String.format(
            "[%s][LOJA-%d FALHA] Maximo de tentativas atingido. Encerrando.",
            agora(), idLoja
        ));
    }

    /**
     * Registra o encerramento da loja.
     */
    public void logEncerramento() {
        imprimir(String.format("[%s][LOJA-%d] Encerrada.", agora(), idLoja));
    }

    /**
     * Imprime uma mensagem protegida por semaforo para evitar linhas intercaladas.
     */
    private void imprimir(String msg) {
        boolean acquired = false;
        try {
            mutexLog.acquire();
            acquired = true;
            System.out.println(msg);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired) {
                mutexLog.release();
            }
        }
    }
}
