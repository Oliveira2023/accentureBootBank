import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        String bank = "AccentureBotBank";
        System.out.printf("Hello and welcome %s!", bank);

        ContaRepository contaRepository = new ContaRepository();

        int option = -1;
        while (option != 0){
            System.out.println("---Menu Principal---");
            System.out.println("1 - Depositar");
            System.out.println("2 - Sacar");
            System.out.println("3 - Consultar Saldo e Limite");
            System.out.println("4 - Consultar cheque especial");
            System.out.println("5 - Pagar um boleto");
            System.out.println("6 - Verificar uso do limite");
            System.out.println("7 - Criar conta");
            System.out.println("0 - Sair");

            option = scanner.nextInt();

            switch (option) {
                case 1:
                    depositar(contaRepository);
                    break;
                case 2:
                    sacar(contaRepository);
                    break;
                case 3:
                    consultarSaldo(contaRepository);
                    break;
                case 4:
                    System.out.println("Consultando valor do limite disponível..");
                    break;
                case 5:
                    System.out.println("Digite o valor do boleto");
                    break;
                case 6:
                    System.out.println("Verificando uso do limite..");
                    break;
                case 7:
                    criarConta(contaRepository);
                    break;
                case 0:
                    System.out.println("Saindo..");
                    break;
                default:
                    System.out.println("Opção inválida");
                    break;

            }
            if (option != 0) {
                aguardarEnter();
            }
        }

    }
    public static void aguardarEnter() {
        System.out.println("\nPressione ENTER para voltar ao menu principal...");
        try {
            // Consume characters from System.in until a newline is reached
            int ch;
            while ((ch = System.in.read()) != -1) {
                if (ch == '\n') {
                    break;
                }
            }
        } catch (Exception e) {
            // Fallback: if System.in fails, use scanner
            scanner.nextLine();
        }
    }

    public static void criarConta(ContaRepository contaRepository) {
        System.out.println("--- Criando Nova Conta ---");
        scanner.nextLine(); // Consume remaining newline from option selection
        
        System.out.println("Digite o nome do titular:");
        String nome = scanner.nextLine();

        System.out.println("Digite a senha da conta:");
        String senha = scanner.nextLine();

        System.out.println("Digite o saldo inicial:");
        double saldoInicial = scanner.nextDouble();

        // Create the new Account object (without a number, as DB will generate it)
        Conta novaConta = new Conta(nome, saldoInicial, senha);
        boolean sucesso = contaRepository.salvar(novaConta, senha);
        if (sucesso) {
            System.out.println("Conta criada e salva com sucesso no banco de dados!");
            System.out.println("O número da sua conta gerado é: " + novaConta.getNumero());
        } else {
            System.out.println("Erro ao criar a conta no banco de dados.");
        }
    }

    public static void depositar(ContaRepository contaRepository) {
        System.out.println("Digite o valor do deposito");
        double valor = scanner.nextDouble();
        System.out.println("Digite o numero da conta");
        int numero = scanner.nextInt();
        boolean depositoOK = contaRepository.depositar(numero, valor);
        if (depositoOK) {
            System.out.println("Deposito realizado com sucesso! Verifique seu saldo atualizado no menu de consulta de saldo.");
        } else {
            System.out.println("Erro ao realizar deposito.");
        }

    }
    public static void sacar(ContaRepository contaRepository) {
        System.out.println("Digite o valor do saque:");
        double valor = scanner.nextDouble();

        System.out.println("Digite o numero da conta:");
        int numero = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        System.out.println("Digite a senha da conta:");
        String senha = scanner.nextLine();

        boolean saqueRealizado = contaRepository.sacar(valor, numero, senha);
        if (!saqueRealizado) {
            System.out.println("Erro ao realizar saque.");
            return;
        }
        System.out.println("Saque realizado com sucesso! Verifique seu saldo atualizado no menu de consulta de saldo.");
    }


    public static void consultarSaldo(ContaRepository contaRepository) {
        System.out.println("Digite o numero da conta");
        int numero = scanner.nextInt();

        scanner.nextLine();

        System.out.println("Digite a senha da conta");
        String senha = scanner.nextLine();

        Conta conta = contaRepository.buscarPorNumero(numero);

        if (conta == null) {
            System.out.println("Conta não encontrada. Verifique o número da conta e tente novamente.");
            return;
        }
        boolean isValidated = contaRepository.verificarSenha(conta, senha);

        if (!isValidated) {
        System.out.println("Dados incorretos. Tente novamente.");
        return;
        }

        double saldo = conta.getSaldo();
        double limite = conta.getLimiteDisp();
        System.out.println("Saldo disponível: " + saldo);
        System.out.println("Limite disponível: " + limite);
        System.out.println("Total disponível (saldo + limite): " + (saldo + limite));
    }
}