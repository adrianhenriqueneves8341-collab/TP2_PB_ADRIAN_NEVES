public class Professor extends Solicitante {
    public Professor(String nome, String email) {
        super(nome, email);
    }

    @Override
    public String getIdentificacao() {
        return nome + " (Professor)";
    }

    @Override
    public int getLimiteEmprestimos() {
        return 2; // LIMITE DE 2 EMPRÉSTIMOS COMO PEDIDO NA REGRA
    }
}