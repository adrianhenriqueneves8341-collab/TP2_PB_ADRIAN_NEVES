public enum StatusEquipamento {
    DISPONIVEL("disponivel"),
    EM_ANALISE("Em análise"),
    EMPRESTADO("emprestado"),
    EM_MANUTENCAO("em manutencao");

    private final String descricao;

    StatusEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}