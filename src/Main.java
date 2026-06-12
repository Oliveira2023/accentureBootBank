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

        Conta conta001 = new Conta("Luciano", 450, 1, "conta001");
        Conta conta002 = new Conta("Carla", 650, 2, "conta002");
        Conta conta003 = new Conta("Lavínia", 350, 3, "conta003");
        int option = 0;
        while (option != 0){
            System.out.println("---Menu Principal---");
            System.out.println("1 - Depositar");
            System.out.println("2 - Sacar");
            System.out.println("3 - Consultar Saldo");
            System.out.println("4 - Consultar cheque especial");
            System.out.println("5 - Pagar um boleto");
            System.out.println("6 - Verificar uso do limite");
            System.out.println("7 - Criar conta");
            System.out.println("0 - Sair");

            switch (option) {
                case 1:
                    depositar();
                    break;
                case 2:
                    System.out.println("Digite o valor do saque");
                    break;
                case 3:
                    System.out.println("Digite o valor do cheque especial");
                    break;
                case 4:
            }
        }

    }
    public static void depositar() {
        System.out.println("Digite o valor do deposito");
        double valor = scanner.nextDouble();
        System.out.println("Digite o numero da conta");
        int numero = scanner.nextInt();
        String query = "SELECT * FROM Contas WHERE numero = %d";
        //conta.depositar(valor);

    }
}