package comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteRemota extends Remote {
    int getId() throws RemoteException;
    void receberVeiculo(Veiculo veiculo, int idLoja) throws RemoteException;
    int getQuantidadeGaragem() throws RemoteException;
}