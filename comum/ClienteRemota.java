package comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteRemota extends Remote {
    /**
     * Retorna o identificador do cliente remoto.
     */
    int getId() throws RemoteException;

    /**
     * Recebe um veiculo vendido por uma loja remota.
     */
    void receberVeiculo(Veiculo veiculo, int idLoja) throws RemoteException;

    /**
     * Retorna a quantidade atual de veiculos na garagem do cliente.
     */
    int getQuantidadeGaragem() throws RemoteException;
}