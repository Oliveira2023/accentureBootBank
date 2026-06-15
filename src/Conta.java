public class Conta {
    private String nome;
    private double saldo;
    private int numero;
    private double limite;
    private double limiteDisp;
    private String senha;

    public Conta(String nome, double saldo) { // criação de nova conta
        this.nome = nome;
        this.saldo = saldo;
        if (saldo <= 500 ) {
            this.limite = 50;
        }else {
            this.limite = saldo * 0.5;
        }
        this.limiteDisp = this.limite;
    }

    public Conta(String nome, double saldo, String senha) { // criação de nova conta com senha
        this(nome, saldo);
        this.senha = senha;
    }
    public Conta(String nome, double saldo, int numero, double limite, double limiteDisp, String senha){ // busca conta existente do banco
        this.nome = nome;
        this.saldo = saldo;
        this.numero = numero;
        this.limite = limite;
        this.limiteDisp = limiteDisp;
        this.senha = senha;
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
    public void setNumero(int numero) {
        this.numero = numero;
    }
    public double getLimite() {
        return limite;
    }
    public String getSenha() {
        return senha;
    }
    public void setSenha(String senha) {
        this.senha = senha;
    }
    public double getLimiteDisp() {
        return limiteDisp;
    }

    public void setLimiteDisp(double limiteDisp) {
        this.limiteDisp = limiteDisp;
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
