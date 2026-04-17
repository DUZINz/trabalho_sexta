package comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface FabricaRemota extends Remote {
    /**
     * Atende uma loja retirando um veiculo da esteira principal da fabrica.
     */
    Veiculo solicitarVeiculo(int idLoja) throws RemoteException, InterruptedException;

    /**
     * Recebe a confirmacao da loja para completar o log de venda com posicao local.
     */
    void confirmarRecebimentoLoja(Veiculo veiculo, int idLoja, int posicaoEsteiraLoja) throws RemoteException;

    /**
     * Informa quantas pecas ainda estao disponiveis em estoque.
     */
    int getPecasDisponiveis() throws RemoteException;
}
