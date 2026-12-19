public enum StatusSolicitacao {
    PENDENTE("pendente"),
    APROVADO("aprovado"),
    RECUSADO("recusado"),
    CANCELADO("cancelado"),
    DEVOLVIDO("devolvido");

    private final String descricao;

    StatusSolicitacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}