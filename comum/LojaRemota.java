package comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface LojaRemota extends Remote {
    Veiculo comprarVeiculo(int idCliente) throws RemoteException, InterruptedException;
    int getId() throws RemoteException;
}
