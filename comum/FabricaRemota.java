package comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface FabricaRemota extends Remote {
    Veiculo solicitarVeiculo(int idLoja) throws RemoteException, InterruptedException;
    void confirmarRecebimentoLoja(Veiculo veiculo, int idLoja, int posicaoEsteiraLoja) throws RemoteException;
    int getPecasDisponiveis() throws RemoteException;
}
