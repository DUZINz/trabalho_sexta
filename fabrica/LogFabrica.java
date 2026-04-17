package fabrica;

import comum.Veiculo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

public class LogFabrica {
    private final Semaphore mutexLog = new Semaphore(1, true);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * Gera o horario atual formatado para os logs.
     */
    private String agora() {
        return LocalTime.now().format(FMT);
    }

    /**
     * Registra o log de producao de um veiculo.
     */
    public void logProducao(Veiculo v) {
        imprimir(String.format(
            "[%s][PRODUCAO] V%d | %s | %s | Est:%d | Func:%d | PosEsteiraProd:%d",
            agora(), v.getId(), v.getCor(), v.getTipo(),
            v.getIdEstacao(), v.getIdFuncionario(), v.getPosicaoEsteira()
        ));
    }

    /**
     * Registra a transferencia da esteira da estacao para a esteira principal.
     */
    public void logConsolidacao(Veiculo v, int idEstacao) {
        imprimir(String.format(
            "[%s][CONSOLIDADOR] V%d movido da Est:%d para esteira principal",
            agora(), v.getId(), idEstacao
        ));
    }

    /**
     * Registra uma solicitacao de veiculo feita por loja.
     */
    public void logSolicitacaoLoja(int idLoja, int qtdEsteiraPrincipal) {
        imprimir(String.format(
            "[%s][ESTEIRA] Loja-%d solicitou veiculo | esteira principal: %d/40",
            agora(), idLoja, qtdEsteiraPrincipal
        ));
    }

    /**
     * Registra a venda da fabrica para loja com dados completos de rastreabilidade.
     */
    public void logVendaLoja(Veiculo v, int idLoja, int posicaoEsteiraLoja, int qtdEsteiraPrincipal) {
        imprimir(String.format(
            "[%s][VENDA->LOJA] V%d | %s | %s | Est:%d | Func:%d | PosEsteiraProd:%d | Loja:%d | PosEsteiraLoja:%d | EsteiraPrincipal:%d/40",
            agora(), v.getId(), v.getCor(), v.getTipo(),
            v.getIdEstacao(), v.getIdFuncionario(), v.getPosicaoEsteira(),
            idLoja, posicaoEsteiraLoja, qtdEsteiraPrincipal
        ));
    }

    /**
     * Registra o encerramento da thread consolidadora.
     */
    public void logConsolidadorFinalizado() {
        imprimir(String.format("[%s][CONSOLIDADOR] Finalizado.", agora()));
    }

    /**
     * Registra o encerramento geral da producao da fabrica.
     */
    public void logFabricaFinalizada() {
        imprimir(String.format("[%s][FABRICA] Producao encerrada.", agora()));
    }

    /**
     * Imprime uma linha de log com exclusao mutua para evitar mistura entre threads.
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
