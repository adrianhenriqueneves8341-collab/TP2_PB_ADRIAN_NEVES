public class Equipamento {
    private final String codigoPatrimonio;
    private final String nome;
    private StatusEquipamento status;

    public Equipamento(String codigoPatrimonio, String nome, StatusEquipamento status) {
        this.codigoPatrimonio = codigoPatrimonio.trim().toUpperCase();
        this.nome = nome.trim();
        this.status = status;
    }

    public boolean isDisponivel() {
        return this.status == StatusEquipamento.DISPONIVEL;
    }

    public void alterarStatus(StatusEquipamento novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("Status inválido.");
        }
        this.status = novoStatus;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "--> " + codigoPatrimonio + " | " + nome + " [" + status.getDescricao() + "]";
    }
}