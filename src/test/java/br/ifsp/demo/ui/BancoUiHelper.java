package br.ifsp.demo.ui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static br.ifsp.demo.ui.ConfiguracaoUi.URL_BANCO;

public final class BancoUiHelper {

    private BancoUiHelper() {
    }

    public static void tornarAtendimentoRealizado(String agendamentoId, LocalDateTime inicio, LocalDateTime fim) {
        final String sql = "UPDATE agendamento SET inicio = ?, fim = ?, status = 'CONFIRMADO' WHERE id = ?";

        try (Connection conexao = DriverManager.getConnection(URL_BANCO)) {
            try (PreparedStatement comando = conexao.prepareStatement(sql)) {
                comando.setString(1, inicio.toString());
                comando.setString(2, fim.toString());
                comando.setString(3, agendamentoId);

                if (comando.executeUpdate() != 1) {
                    throw new IllegalStateException("Agendamento " + agendamentoId + " não encontrado!");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao preparar a massa no banco!", e);
        }
    }
}
