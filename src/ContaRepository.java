import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class ContaRepository {
    public Conta buscarPorNumero(int numero) {
        String sql = "SELECT * FROM accounts WHERE id = ?";
        try(
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setInt(1, numero);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()){
                    String titular = resultSet.getString("nome");
                    double saldo = resultSet.getDouble("saldo");
                    double limite = resultSet.getDouble("limite");
                    double limiteDisp = resultSet.getDouble("limiteDisp");
                    String senha = resultSet.getString("senha");
                    return new Conta(titular, saldo, numero, limite,limiteDisp, senha);
                }
            }
        }catch(SQLException e) {
            System.out.println("Erro ao buscar conta: " + e.getMessage());
        }
        return null;
    }
    public boolean depositar(int numero, double valor) {
        Conta conta = buscarPorNumero(numero);

        if (conta != null) {
            String sql = "UPDATE accounts SET saldo = saldo + ? WHERE id = ?";
            double limiteDisponivel = conta.getLimiteDisp();
            double limite = conta.getLimite();
            double valorDeposito = 0;
            if (limite != limiteDisponivel) {
                double valorArecuperarLimite = limite - limiteDisponivel;
                if (valorArecuperarLimite > valor) {
                    valorArecuperarLimite = valor;
                }
                depositoLimite(numero, valorArecuperarLimite);
                valorDeposito = valor - valorArecuperarLimite;
            }else {
                valorDeposito = valor;
            }
            try (
                    Connection connection = DatabaseConnection.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
            ) {
                statement.setDouble(1, valorDeposito);
                statement.setInt(2, numero);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    return true;
                }
            } catch (SQLException e) {
                System.out.println("Erro ao depositar: " + e.getMessage());
            }
        }
        return false;
    }

    public boolean salvar(Conta conta, String senhaPlana) {
        String sql = "INSERT INTO accounts (nome, saldo, limite, limiteDisp, senha) VALUES (?, ?, ?, ?, ?)";
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
        ) {
            // Hash the password using BCrypt before inserting it into the database
            String senhaCriptografada = BCrypt.hashpw(senhaPlana, BCrypt.gensalt());

            statement.setString(1, conta.getNome());
            statement.setDouble(2, conta.getSaldo());
            statement.setDouble(3, conta.getLimite());
            statement.setDouble(4, conta.getLimiteDisp());
            statement.setString(5, senhaCriptografada);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int idGerado = generatedKeys.getInt(1);
                        conta.setNumero(idGerado);
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erro ao salvar conta: " + e.getMessage());
            return false;
        }
    }

    public double depositoLimite(int numero, double valor) {
        Conta conta = buscarPorNumero(numero);

        if (conta != null) {
            String sql = "UPDATE accounts SET limiteDisp = limiteDisp + ? WHERE id = ?";
            try (
                    Connection connection = DatabaseConnection.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
            ) {
                statement.setDouble(1, valor);
                statement.setInt(2, numero);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    return conta.getSaldo() + valor;
                }
            } catch (SQLException e) {
                System.out.println("Erro ao depositar: " + e.getMessage());
            }
        }
        return 0;
    }

    public boolean verificarSenha(Conta conta, String senhaPlana) {
        String senhaCriptografada = conta.getSenha();
        return BCrypt.checkpw(senhaPlana, senhaCriptografada);
    }

    public boolean sacar(double valor, int numero, String senha) {
        Conta conta = buscarPorNumero(numero);
        boolean isContaValida = conta != null && verificarSenha(conta, senha);
        if (!isContaValida) {
            System.out.println("Conta ou senha invália. Verifique os dados da conta e tente novamente.");
            return false;
        }
        double saldo = conta.getSaldo();
        double limiteDisponivel = conta.getLimiteDisp();
        System.out.println("Saldo disponível: " + saldo);
        System.out.println("Limite disponível: " + limiteDisponivel);

        if ((saldo + limiteDisponivel) <= valor) {
            System.out.println("Saldo + limite insuficiente para realizar o saque.");
            System.out.println("Saldo disponível: " + saldo);
            System.out.println("Limite disponível: " + limiteDisponivel);
            System.out.println("Total disponível (saldo + limite): " + (saldo + limiteDisponivel));
            return false;
        }

        if (valor <= saldo) {
            return sacarSaldo(numero, valor);
        } else {
            System.out.println("Valor do saque excede o saldo disponível. Usando limite para completar o saque.");
            double valorExcedente = valor - saldo;
            // 1. Zera o saldo regular retirando tudo o que restava dele
            boolean saqueSaldoOk = sacarSaldo(numero, saldo);
            if (saqueSaldoOk) {
                // 2. Retira o restante do limite disponível
                boolean saqueLimiteOk = sacarLimite(valorExcedente, numero);
                if (saqueLimiteOk) {
                    return true;
                } else {
                    // Se falhar ao retirar do limite, desfaz a retirada do saldo regular (rollback manual)
                    depositar(numero, saldo);
                    System.out.println("Erro ao retirar do limite.");
                    return false;
                }
            } else {
                System.out.println("Erro ao retirar do saldo.");
                return false;
            }
        }
    }
    public boolean sacarSaldo(int numero, double valor) {
        String sql = "UPDATE accounts SET saldo = saldo - ? WHERE id = ?";
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setDouble(1, valor);
            statement.setInt(2, numero);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Retirada efetuada com sucesso!");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao sacar: " + e.getMessage());
            return false;
        }
        return false;
    }
    public boolean sacarLimite(double valor, int numero) {
        String sql = "UPDATE accounts SET limiteDisp = limiteDisp - ? WHERE id = ?";
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setDouble(1, valor);
            statement.setInt(2, numero);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Limite retirado com sucesso!");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao sacar: " + e.getMessage());
            return false;
        }
        return false;
    }

}
