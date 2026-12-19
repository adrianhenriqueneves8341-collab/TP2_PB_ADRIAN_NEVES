public class Funcionario extends Usuario {
    public Funcionario(String nome, String email) {
        super(nome, email);
    }

    @Override
    public String getIdentificacao() {
        return nome + " (Funcionário)";
    }
}