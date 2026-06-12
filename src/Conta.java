public class Conta {
    private String nome;
    private double saldo;
    private int numero;
    private double limite;
    private String ref;

    public Conta(String nome, double saldo, int numero, String ref) { // criação da conta
        this.nome = nome;
        this.saldo = saldo;
        this.numero = numero;
        this.ref = ref;
        if (saldo <= 500 ) {
            this.limite = 50;
        }else {
            this.limite = saldo * 0.5;
        }
    }
    public Conta(String nome, double saldo, int numero, Double limite, String ref){ //busca conta existente
        this.nome = nome;
        this.saldo = saldo;
        this.numero = numero;
        this.limite = limite;
        this.ref = ref;
    }
    public String getNome() {
        return nome;
    }
    public double getSaldo() {
        return saldo;
    }
    public int getNumero() {
        return numero;
    }
    public double getLimite() {
        return limite;
    }
    public String getRef() {
        return ref;
    }
    public void sacar(double valor) {
        this.saldo -= valor;
    }
    public void depositar(double valor) {
        this.saldo += valor;
    }
    public void pagarBoleto(double valor) {
        this.saldo -= valor;
    }
    public double usoLimite() {
        return this.saldo - this.limite;
    }
}
