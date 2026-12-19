public abstract class Solicitante extends Usuario {
    public Solicitante(String nome, String email) {
        super(nome, email);
    }

    //CADA TIPO DE SOLICITANTE DEFINE SEU PRÓPRIO LIMITE
    public abstract int getLimiteEmprestimos();
}