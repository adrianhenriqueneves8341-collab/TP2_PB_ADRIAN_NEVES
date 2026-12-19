import java.util.Scanner;

public class CampusLabApp {
    private static final Scanner input = new Scanner(System.in);
    private static final CampusLabService service = new CampusLabService();
    private static final String SEPARADOR = "-".repeat(10);

    public static void main(String[] args) {
        boolean repetirMenu = true;

        while (repetirMenu) {
            try {
                exibirMenuInicial();
                int opcao = lerInteiro();

                switch (opcao) {
                    case 1 -> menuSolicitante();
                    case 2 -> menuFuncionario();
                    case 3 -> repetirMenu = !confirmarSaida();
                    default -> System.out.println("Opção inválida! Escolha de 1 a 3.");
                }
            } catch (Exception e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        }

        input.close();
    }

    private static void exibirMenuInicial() {
        System.out.println("\n" + SEPARADOR + " Inicio - CampusLab " + SEPARADOR);
        System.out.print(
                "1 - Entrar como Aluno ou Professor.\n" +
                        "2 - Entrar como Funcionário Administrativo.\n" +
                        "3 - Sair.\n" +
                        SEPARADOR.repeat(4) +
                        "\nDigite o número da ação que deseja realizar: "
        );
    }

    private static int lerInteiro() {
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida! Digite apenas números.");
            return -1;
        }
    }

    private static Solicitante identificarSolicitante() {
        System.out.println("\n" + SEPARADOR + " IDENTIFICAÇÃO - SOLICITANTE " + SEPARADOR);
        System.out.print("1 - Aluno.\n2 - Professor.\nDigite sua opção: ");
        int tipo = lerInteiro();

        try {
            if (tipo == 1) {
                System.out.print("Digite sua matrícula: ");
                String matricula = input.nextLine().trim();
                Aluno existente = service.buscarAlunoPorMatricula(matricula);
                if (existente != null) {
                    System.out.println("Aluno já cadastrado! Bem-vindo novamente, " + existente.getNome() + ".");
                    return existente;
                }
                System.out.print("Digite seu nome: ");
                String nome = input.nextLine().trim();
                System.out.print("Digite seu e-mail: ");
                String email = input.nextLine().trim();

                Aluno novo = new Aluno(nome, email, matricula);
                service.cadastrarUsuario(novo);
                return novo;

            } else if (tipo == 2) {
                System.out.print("Digite seu e-mail: ");
                String email = input.nextLine().trim();
                Professor existente = service.buscarProfessorPorEmail(email);
                if (existente != null) {
                    System.out.println("Professor já cadastrado! Bem-vindo novamente, " + existente.getNome() + ".");
                    return existente;
                }
                System.out.print("Digite seu nome: ");
                String nome = input.nextLine().trim();

                Professor novo = new Professor(nome, email);
                service.cadastrarUsuario(novo);
                return novo;
            } else {
                System.out.println("Opção inválida!");
                return null;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro no cadastro: " + e.getMessage());
            return null;
        }
    }

    private static void menuSolicitante() {
        Solicitante solicitante = identificarSolicitante();
        if (solicitante == null) return;

        boolean repetir = true;
        while (repetir) {
            System.out.println("\n" + SEPARADOR + " MENU - SOLICITANTE " + SEPARADOR);
            System.out.print(
                    "1 - Consultar Equipamentos.\n" +
                            "2 - Sair.\n" +
                            SEPARADOR.repeat(4) +
                            "\nDigite o número da ação que deseja realizar: "
            );

            int opcao = lerInteiro();
            if (opcao == 1) {
                consultarEquipamentos();
                System.out.print("\nDeseja realizar uma solicitação de empréstimo? S/N: ");
                String resposta = input.nextLine().trim().toUpperCase();
                if (resposta.equals("S")) {
                    realizarSolicitacaoUI(solicitante);
                } else if (!resposta.equals("N")) {
                    System.out.println("Resposta inválida!");
                }
            } else if (opcao == 2) {
                repetir = false;
            } else {
                System.out.println("Opção inválida!");
            }
        }
    }

    private static void realizarSolicitacaoUI(Solicitante solicitante) {
        System.out.print("Digite o código do Patrimônio: ");
        String codigo = input.nextLine().trim().toUpperCase();

        try {
            SolicitacaoEmprestimo sol = service.solicitarEmprestimo(solicitante, codigo);
            System.out.println("\nSolicitação registrada com sucesso! (ID: " + sol.getId() + ")");
            System.out.println("Status: Em análise.");

            System.out.print("Deseja cancelar sua solicitação? S/N: ");
            String cancelar = input.nextLine().trim().toUpperCase();
            if (cancelar.equals("S")) {
                sol.cancelar();
                System.out.println("Solicitação cancelada com sucesso!");
            } else if (cancelar.equals("N")) {
                System.out.println("Solicitação encaminhada para análise do funcionário.");
            } else {
                System.out.println("Resposta inválida. A solicitação continuará pendente.");
            }
        } catch (CampusLabException e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }

    private static Funcionario identificarFuncionario() {
        System.out.println("\n" + SEPARADOR + " IDENTIFICAÇÃO - RESPONSÁVEL " + SEPARADOR);
        System.out.print("Digite seu e-mail: ");
        String email = input.nextLine().trim();

        Funcionario existente = service.buscarFuncionarioPorEmail(email);
        if (existente != null) {
            System.out.println("Funcionário já cadastrado! Bem-vindo novamente, " + existente.getNome() + ".");
            return existente;
        }

        try {
            System.out.print("Digite seu nome: ");
            String nome = input.nextLine().trim();
            Funcionario novo = new Funcionario(nome, email);
            service.cadastrarUsuario(novo);
            return novo;
        } catch (IllegalArgumentException e) {
            System.out.println("Erro no cadastro: " + e.getMessage());
            return null;
        }
    }

    private static void menuFuncionario() {
        Funcionario funcionario = identificarFuncionario();
        if (funcionario == null) return;

        boolean repetir = true;
        while (repetir) {
            System.out.println("\n" + SEPARADOR + " MENU - RESPONSÁVEL " + SEPARADOR);
            System.out.print(
                    "1 - Analisar Solicitações Pendentes (Aprovar/Recusar).\n" +
                            "2 - Registrar Devolução de Equipamento.\n" +
                            "3 - Consultar Inventário Completo.\n" +
                            "4 - Consultar Histórico de Empréstimos.\n" +
                            "5 - Voltar ao Menu Inicial.\n" +
                            SEPARADOR.repeat(4) +
                            "\nDigite o número da ação que deseja realizar: "
            );

            int opcao = lerInteiro();
            switch (opcao) {
                case 1 -> analisarSolicitacoesUI();
                case 2 -> registrarDevolucaoUI();
                case 3 -> {
                    consultarEquipamentos();
                    System.out.println("\nEmpréstimos e solicitações vigentes: " + service.contarTotalEmprestimosVigentes());
                }
                case 4 -> consultarHistoricoUI();
                case 5 -> repetir = false;
                default -> System.out.println("Opção inválida! Escolha de 1 a 5.");
            }
        }
    }

    private static void consultarEquipamentos() {
        System.out.println("\nConsultando inventário...\n");
        System.out.println("Patrimônio | Equipamento | Status");
        for (Equipamento e : service.getEquipamentos()) {
            System.out.println(e);
        }
    }

    private static void analisarSolicitacoesUI() {
        System.out.println("\n--- Solicitações Pendentes ---");
        boolean temPendente = false;
        for (SolicitacaoEmprestimo s : service.getSolicitacoes()) {
            if (s.getStatus() == StatusSolicitacao.PENDENTE) {
                System.out.println(s);
                temPendente = true;
            }
        }
        if (!temPendente) {
            System.out.println("Nenhuma solicitação pendente no momento.");
            return;
        }

        System.out.print("\nDigite o ID da solicitação que deseja analisar: ");
        int id = lerInteiro();
        System.out.print("Deseja A para aprovar ou R para recusar? ");
        String decisao = input.nextLine().trim().toUpperCase();

        try {
            if (decisao.equals("A")) {
                service.analisarSolicitacao(id, true);
                System.out.println("Solicitação APROVADA!");
            } else if (decisao.equals("R")) {
                service.analisarSolicitacao(id, false);
                System.out.println("Solicitação RECUSADA!");
            } else {
                System.out.println("Decisão inválida! Use A ou R.");
            }
        } catch (CampusLabException e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }

    private static void registrarDevolucaoUI() {
        System.out.print("\nDigite o código do Patrimônio devolvido: ");
        String codigo = input.nextLine().trim().toUpperCase();
        try {
            service.registrarDevolucao(codigo);
            System.out.println("Devolução registrada com sucesso!");
            System.out.println("Equipamento disponível novamente.");
        } catch (CampusLabException e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }

    private static void consultarHistoricoUI() {
        System.out.println("\n--- Histórico de Empréstimos e Solicitações ---");
        if (service.getSolicitacoes().isEmpty()) {
            System.out.println("Nenhum empréstimo ou solicitação registrada até o momento.");
            return;
        }
        for (SolicitacaoEmprestimo s : service.getSolicitacoes()) {
            System.out.println(s);
        }
    }

    private static boolean confirmarSaida() {
        System.out.print("Deseja realmente sair do CampusLab? S/N: ");
        String sair = input.nextLine().trim().toUpperCase();
        if (sair.equals("S")) {
            System.out.println("\nEncerrando CampusLab...");
            System.out.println("CampusLab encerrado com sucesso.");
            return true;
        } else if (sair.equals("N")) {
            System.out.println("Voltando ao Menu inicial...");
            return false;
        } else {
            System.out.println("Digite apenas S para SIM ou N para NÃO.");
            return false;
        }
    }
}