package com.acgr.predial.service;

import com.acgr.predial.config.AppConfig;
import com.acgr.predial.model.PredialStatusResult;
import com.acgr.predial.repository.PredialStatusRepository;
import java.sql.SQLException;

public class PredialStatusService {

    private final AppConfig appConfig;
    private final PredialStatusRepository repository;

    public PredialStatusService(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.repository = new PredialStatusRepository(appConfig);
    }

    public PredialStatusResult consultarEstadoCuenta(String codigoCatastral, String documentoIdentidad)
            throws PredialServiceException {
        if (!appConfig.isDatabaseConfigured()) {
            throw new PredialServiceException(
                    PredialServiceException.Type.DATABASE_NOT_CONFIGURED,
                    "La conexion a PostgreSQL no esta configurada");
        }

        try {
            return repository.consultarEstadoCuenta(codigoCatastral, documentoIdentidad);
        } catch (IllegalStateException exception) {
            throw new PredialServiceException(
                    PredialServiceException.Type.DATABASE_NOT_CONFIGURED,
                    "La conexion a PostgreSQL no esta configurada",
                    exception);
        } catch (SQLException exception) {
            if (contains(exception, "Contribuyente no encontrado")) {
                throw new PredialServiceException(
                        PredialServiceException.Type.NOT_FOUND,
                        "Contribuyente no encontrado",
                        exception);
            }

            throw new PredialServiceException(
                    PredialServiceException.Type.DATABASE_ERROR,
                    "Error consultando PostgreSQL: " + normalizeMessage(exception),
                    exception);
        }
    }

    private boolean contains(SQLException exception, String expectedMessage) {
        return normalizeMessage(exception).toLowerCase().contains(expectedMessage.toLowerCase());
    }

    private String normalizeMessage(SQLException exception) {
        return exception.getMessage() == null ? "sin detalle disponible" : exception.getMessage().trim();
    }
}
