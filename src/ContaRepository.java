import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ContaRepository {
    public Conta buscarPorNumero(int numero) {
        String sql = "SELECT * FROM contas WHERE numero = ?";
        try(
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setInt(1, numero);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()){
                    String titular = resultSet.getString("nome");
                    String referencia = resultSet.getString("ref");
                    double saldo = resultSet.getDouble("saldo");
                    double limite = resultSet.getDouble("limite");
                    return new Conta(titular, saldo, numero, referencia);
                }
            }
        }catch(SQLException e) {
            System.out.println("Erro ao buscar conta: " + e.getMessage());
        }
        return null;
    }
}
