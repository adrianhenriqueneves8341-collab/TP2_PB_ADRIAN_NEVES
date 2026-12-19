import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SolicitacaoEmprestimo {
    private final int id;
    private final Solicitante solicitante;
    private final Equipamento equipamento;
    private StatusSolicitacao status;
    private final LocalDateTime dataSolicitacao;

    public SolicitacaoEmprestimo(int id, Solicitante solicitante, Equipamento equipamento) {
        this.id = id;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.status = StatusSolicitacao.PENDENTE;
        this.dataSolicitacao = LocalDateTime.now();
    }

    public void cancelar() {
        if (status != StatusSolicitacao.PENDENTE) {
            throw new CampusLabException("Apenas solicitações pendentes podem ser canceladas.");
        }
        this.status = StatusSolicitacao.CANCELADO;
        this.equipamento.alterarStatus(StatusEquipamento.DISPONIVEL);
    }

    public void aprovar() {
        if (status != StatusSolicitacao.PENDENTE) {
            throw new CampusLabException("Apenas solicitações pendentes podem ser aprovadas.");
        }
        this.status = StatusSolicitacao.APROVADO;
        this.equipamento.alterarStatus(StatusEquipamento.EMPRESTADO);
    }

    public void recusar() {
        if (status != StatusSolicitacao.PENDENTE) {
            throw new CampusLabException("Apenas solicitações pendentes podem ser recusadas.");
        }
        this.status = StatusSolicitacao.RECUSADO;
        this.equipamento.alterarStatus(StatusEquipamento.DISPONIVEL);
    }

    public void registrarDevolucao() {
        if (status != StatusSolicitacao.APROVADO) {
            throw new CampusLabException("Apenas solicitações aprovadas podem ser devolvidas.");
        }
        this.status = StatusSolicitacao.DEVOLVIDO;
        this.equipamento.alterarStatus(StatusEquipamento.DISPONIVEL);
    }

    public int getId() {
        return id;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    @Override
    public String toString() {
        String dataFmt = dataSolicitacao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        return "ID --> [" + id + "] Patrimônio: " + equipamento.getCodigoPatrimonio() +
                " | Equipamento: " + equipamento.getNome() +
                " | Solicitante: " + solicitante.getIdentificacao() +
                " | Data: " + dataFmt +
                " | Status: [" + status.getDescricao() + "]";
    }
}