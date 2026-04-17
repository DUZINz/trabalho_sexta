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
     * Cria um veiculo com dados de origem da producao.
     */
    public Veiculo(int id, int idEstacao, int idFuncionario) {
        this.id = id;
        this.cor = CORES[(id - 1) % CORES.length];
        this.tipo = TIPOS[(id - 1) % TIPOS.length];
        this.idEstacao = idEstacao;
        this.idFuncionario = idFuncionario;
        this.posicaoEsteira = -1;
        this.idLoja = -1;
        this.posicaoEsteiraLoja = -1;
    }

    /**
     * Retorna o id sequencial do veiculo.
     */
    public int getId() {
        return id;
    }

    /**
     * Retorna a cor atribuida ao veiculo.
     */
    public String getCor() {
        return cor;
    }

    /**
     * Retorna o tipo do veiculo (SUV ou SEDAN).
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Retorna a estacao que produziu o veiculo.
     */
    public int getIdEstacao() {
        return idEstacao;
    }

    /**
     * Retorna o funcionario que montou o veiculo.
     */
    public int getIdFuncionario() {
        return idFuncionario;
    }

    /**
     * Retorna a posicao na esteira da producao.
     */
    public int getPosicaoEsteira() {
        return posicaoEsteira;
    }

    /**
     * Retorna a loja que recebeu o veiculo.
     */
    public int getIdLoja() {
        return idLoja;
    }

    /**
     * Retorna a posicao em que o veiculo entrou na esteira da loja.
     */
    public int getPosicaoEsteiraLoja() {
        return posicaoEsteiraLoja;
    }

    /**
     * Atualiza a posicao da esteira da producao.
     */
    public void setPosicaoEsteira(int posicaoEsteira) {
        this.posicaoEsteira = posicaoEsteira;
    }

    /**
     * Define a loja de destino do veiculo.
     */
    public void setIdLoja(int idLoja) {
        this.idLoja = idLoja;
    }

    /**
     * Define a posicao da esteira da loja para rastreabilidade.
     */
    public void setPosicaoEsteiraLoja(int posicaoEsteiraLoja) {
        this.posicaoEsteiraLoja = posicaoEsteiraLoja;
    }

    /**
     * Gera uma representacao textual com os dados principais do veiculo.
     */
    @Override
    public String toString() {
        return String.format(
            "[V%d | %s | %s | Est:%d | Func:%d | PosProd:%d | Loja:%d | PosLoja:%d]",
            id, cor, tipo, idEstacao, idFuncionario, posicaoEsteira, idLoja, posicaoEsteiraLoja
        );
    }
}
