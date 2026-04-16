package fabrica;

import comum.Veiculo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

public class LogFabrica {
    private final Semaphore mutexLog = new Semaphore(1, true);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private String agora() {
        return LocalTime.now().format(FMT);
    }

    public void logProducao(Veiculo v) {
        imprimir(String.format("[%s][PRODUCAO] V%d | %s | %s | Est:%d | Func:%d | PosEsteira:%d",
                agora(), v.getId(), v.getCor(), v.getTipo(),
                v.getIdEstacao(), v.getIdFuncionario(), v.getPosicaoEsteira()));
    }

    public void logConsolidacao(Veiculo v, int idEstacao) {
        imprimir(String.format("[%s][CONSOLIDADOR] V%d movido da Est:%d para esteira principal",
                agora(), v.getId(), idEstacao));
    }

    public void logSolicitacao(int idLoja, int slotsLivres) {
        imprimir(String.format("[%s][ESTEIRA] Loja-%d solicitou veiculo | slots livres: %d/%d",
                agora(), idLoja, slotsLivres, 5));
    }

    public void logVendaLoja(Veiculo v, int slotsLivres) {
        imprimir(String.format("[%s][VENDA->LOJA] V%d | %s | %s | Est:%d | Func:%d | Loja:%d | slots apos: %d/5",
                agora(), v.getId(), v.getCor(), v.getTipo(),
                v.getIdEstacao(), v.getIdFuncionario(),
                v.getIdLoja(), slotsLivres));
    }

    public void logConsolidadorFinalizado() {
        imprimir(String.format("[%s][CONSOLIDADOR] Finalizado — todas as estações esvaziadas.", agora()));
    }

    public void logFabricaFinalizada() {
        imprimir(String.format("[%s][FABRICA] Producao encerrada. Encerrando servico RMI.", agora()));
    }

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
