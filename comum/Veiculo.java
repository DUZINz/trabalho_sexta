package comum;

import java.io.Serializable;

public class Veiculo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String cor;
    private final String tipo;
    private final int idEstacao;
    private final int idFuncionario;
    private int posicaoEsteira;
    private int idLoja;
    private int posicaoEsteiraLoja;

    private static final String[] CORES = {"RED", "GREEN", "BLUE"};
    private static final String[] TIPOS = {"SUV", "SEDAN"};

    public Veiculo(int id, int idEstacao, int idFuncionario) {
        this.id = id;
        this.cor = CORES[id % 3];
        this.tipo = TIPOS[id % 2];
        this.idEstacao = idEstacao;
        this.idFuncionario = idFuncionario;
        this.idLoja = -1;
    }

    public int getId() { return id; }
    public String getCor() { return cor; }
    public String getTipo() { return tipo; }
    public int getIdEstacao() { return idEstacao; }
    public int getIdFuncionario() { return idFuncionario; }
    public int getPosicaoEsteira() { return posicaoEsteira; }
    public int getIdLoja() { return idLoja; }
    public int getPosicaoEsteiraLoja() { return posicaoEsteiraLoja; }

    public void setPosicaoEsteira(int pos) { this.posicaoEsteira = pos; }
    public void setIdLoja(int id) { this.idLoja = id; }
    public void setPosicaoEsteiraLoja(int pos) { this.posicaoEsteiraLoja = pos; }

    @Override
    public String toString() {
        return String.format("[V%d | %s | %s | Est:%d | Func:%d | PosEsteira:%d]",
                id, cor, tipo, idEstacao, idFuncionario, posicaoEsteira);
    }
}
