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

    /**
     * Cria um veiculo com id, origem da estacao e funcionario responsavel.
     */
    public Veiculo(int id, int idEstacao, int idFuncionario) {
        this.id = id;
        this.cor = CORES[id % 3];
        this.tipo = TIPOS[id % 2];
        this.idEstacao = idEstacao;
        this.idFuncionario = idFuncionario;
        this.idLoja = -1;
    }

    /**
     * Retorna o id sequencial do veiculo.
     */
    public int getId() { return id; }

    /**
     * Retorna a cor atribuida ao veiculo.
     */
    public String getCor() { return cor; }

    /**
     * Retorna o tipo do veiculo.
     */
    public String getTipo() { return tipo; }

    /**
     * Retorna o id da estacao produtora.
     */
    public int getIdEstacao() { return idEstacao; }

    /**
     * Retorna o id do funcionario que produziu o veiculo.
     */
    public int getIdFuncionario() { return idFuncionario; }

    /**
     * Retorna a posicao da esteira principal na producao.
     */
    public int getPosicaoEsteira() { return posicaoEsteira; }

    /**
     * Retorna o id da loja que recebeu o veiculo.
     */
    public int getIdLoja() { return idLoja; }

    /**
     * Retorna a posicao da esteira da loja.
     */
    public int getPosicaoEsteiraLoja() { return posicaoEsteiraLoja; }

    /**
     * Atualiza a posicao da esteira principal para este veiculo.
     */
    public void setPosicaoEsteira(int pos) { this.posicaoEsteira = pos; }

    /**
     * Define a loja de destino do veiculo.
     */
    public void setIdLoja(int id) { this.idLoja = id; }

    /**
     * Define a posicao da esteira da loja para o veiculo.
     */
    public void setPosicaoEsteiraLoja(int pos) { this.posicaoEsteiraLoja = pos; }

    /**
     * Retorna uma representacao textual resumida do veiculo.
     */
    @Override
    public String toString() {
        return String.format("[V%d | %s | %s | Est:%d | Func:%d | PosEsteira:%d]",
                id, cor, tipo, idEstacao, idFuncionario, posicaoEsteira);
    }
}
