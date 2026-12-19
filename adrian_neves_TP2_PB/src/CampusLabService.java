import java.util.ArrayList;
import java.util.List;

public class CampusLabService {
    private final List<Equipamento> equipamentos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<SolicitacaoEmprestimo> solicitacoes = new ArrayList<>();
    private int proximoIdSolicitacao = 0;

    public CampusLabService() {
        // Dados iniciais equivalentes ao código original
        equipamentos.add(new Equipamento("PAT-101", "Notebook", StatusEquipamento.DISPONIVEL));
        equipamentos.add(new Equipamento("PAT-102", "Celular", StatusEquipamento.DISPONIVEL));
        equipamentos.add(new Equipamento("PAT-103", "Câmera", StatusEquipamento.EMPRESTADO));
        equipamentos.add(new Equipamento("PAT-104", "Monitor", StatusEquipamento.DISPONIVEL));
        equipamentos.add(new Equipamento("PAT-105", "Projetor", StatusEquipamento.EM_MANUTENCAO));
    }

    public Aluno buscarAlunoPorMatricula(String matricula) {
        for (Usuario u : usuarios) {
            if (u instanceof Aluno a && a.getMatricula().equalsIgnoreCase(matricula.trim())) {
                return a;
            }
        }
        return null;
    }

    public Professor buscarProfessorPorEmail(String email) {
        for (Usuario u : usuarios) {
            if (u instanceof Professor p && p.getEmail().equalsIgnoreCase(email.trim())) {
                return p;
            }
        }
        return null;
    }

    public Funcionario buscarFuncionarioPorEmail(String email) {
        for (Usuario u : usuarios) {
            if (u instanceof Funcionario f && f.getEmail().equalsIgnoreCase(email.trim())) {
                return f;
            }
        }
        return null;
    }

    public void cadastrarUsuario(Usuario usuario) {
        usuarios.add(usuario);
    }

    public List<Equipamento> getEquipamentos() {
        return equipamentos;
    }

    public List<SolicitacaoEmprestimo> getSolicitacoes() {
        return solicitacoes;
    }

    public Equipamento localizarEquipamento(String codigoPatrimonio) {
        for (Equipamento e : equipamentos) {
            if (e.getCodigoPatrimonio().equalsIgnoreCase(codigoPatrimonio.trim())) {
                return e;
            }
        }
        throw new CampusLabException("O código informado não corresponde a nenhum equipamento.");
    }

    public int contarEmprestimosVigentes(Solicitante solicitante) {
        int count = 0;
        for (SolicitacaoEmprestimo s : solicitacoes) {
            boolean mesmoSolicitante = s.getSolicitante().getEmail().equalsIgnoreCase(solicitante.getEmail());
            boolean vigente = s.getStatus() == StatusSolicitacao.PENDENTE || s.getStatus() == StatusSolicitacao.APROVADO;
            if (mesmoSolicitante && vigente) {
                count++;
            }
        }
        return count;
    }

    public int contarTotalEmprestimosVigentes() {
        int count = 0;
        for (SolicitacaoEmprestimo s : solicitacoes) {
            if (s.getStatus() == StatusSolicitacao.PENDENTE || s.getStatus() == StatusSolicitacao.APROVADO) {
                count++;
            }
        }
        return count;
    }

    public SolicitacaoEmprestimo solicitarEmprestimo(Solicitante solicitante, String codigoPatrimonio) {
        Equipamento equip = localizarEquipamento(codigoPatrimonio);

        if (!equip.isDisponivel()) {
            throw new EquipamentoIndisponivelException("Equipamento indisponível para empréstimo.");
        }

        if (contarEmprestimosVigentes(solicitante) >= solicitante.getLimiteEmprestimos()) {
            throw new LimiteEmprestimosException(
                    "Limite de " + solicitante.getLimiteEmprestimos() + " empréstimos/solicitações vigentes atingido."
            );
        }

        SolicitacaoEmprestimo sol = new SolicitacaoEmprestimo(proximoIdSolicitacao++, solicitante, equip);
        solicitacoes.add(sol);
        equip.alterarStatus(StatusEquipamento.EM_ANALISE);
        return sol;
    }

    public SolicitacaoEmprestimo localizarSolicitacao(int id) {
        for (SolicitacaoEmprestimo s : solicitacoes) {
            if (s.getId() == id) {
                return s;
            }
        }
        throw new CampusLabException("ID de solicitação inválido.");
    }

    public void analisarSolicitacao(int id, boolean aprovar) {
        SolicitacaoEmprestimo sol = localizarSolicitacao(id);
        if (aprovar) {
            sol.aprovar();
        } else {
            sol.recusar();
        }
    }

    public void registrarDevolucao(String codigoPatrimonio) {
        Equipamento equip = localizarEquipamento(codigoPatrimonio);
        if (equip.getStatus() != StatusEquipamento.EMPRESTADO) {
            throw new CampusLabException("Equipamento não consta como emprestado.");
        }

        for (int i = solicitacoes.size() - 1; i >= 0; i--) {
            SolicitacaoEmprestimo s = solicitacoes.get(i);
            if (s.getEquipamento().getCodigoPatrimonio().equalsIgnoreCase(codigoPatrimonio.trim())
                    && s.getStatus() == StatusSolicitacao.APROVADO) {
                s.registrarDevolucao();
                return;
            }
        }

        // Caso o equipamento já tenha iniciado como EMPRESTADO (ex: PAT-103) sem solicitação prévia
        equip.alterarStatus(StatusEquipamento.DISPONIVEL);
    }
}