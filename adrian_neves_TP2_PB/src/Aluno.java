public class Aluno extends Solicitante {
    private final String matricula;

    public Aluno(String nome, String email, String matricula) {
        super(nome, email);
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula não pode ser vazia.");
        }
        this.matricula = matricula.trim();
    }

    public String getMatricula() {
        return matricula;
    }

    @Override
    public String getIdentificacao() {
        return nome + " (Aluno - Mat: " + matricula + ")";
    }

    @Override
    public int getLimiteEmprestimos() {
        return 2;
    }
}