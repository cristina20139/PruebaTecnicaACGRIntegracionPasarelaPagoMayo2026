package com.acgr.predial.repository;

import com.acgr.predial.config.AppConfig;
import com.acgr.predial.model.PredialStatusResult;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PredialStatusRepository {

    private final AppConfig appConfig;
    private final PostgresConnectionFactory connectionFactory;

    public PredialStatusRepository(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.connectionFactory = new PostgresConnectionFactory(appConfig);
    }

    public PredialStatusResult consultarEstadoCuenta(String codigoCatastral, String documentoIdentidad)
            throws SQLException {
        String sql = buildProcedureCall();

        try (Connection connection = connectionFactory.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, codigoCatastral);
            preparedStatement.setString(2, documentoIdentidad);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("El procedimiento no retorno informacion del contribuyente");
                }

                String nombreContribuyente = resultSet.getString(1);
                BigDecimal valorDeuda = resultSet.getBigDecimal(2);
                String estado = resultSet.getString(3);

                return new PredialStatusResult(
                        codigoCatastral,
                        documentoIdentidad,
                        nombreContribuyente,
                        valorDeuda == null ? BigDecimal.ZERO : valorDeuda,
                        estado == null ? "AL DIA" : estado);
            }
        }
    }

    private String buildProcedureCall() {
        return "CALL "
                + appConfig.getDatabaseSchema()
                + "."
                + appConfig.getProcedureName()
                + "(?, ?, NULL, NULL, NULL)";
    }
}
