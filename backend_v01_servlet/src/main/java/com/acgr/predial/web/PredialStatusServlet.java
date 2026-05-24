package com.acgr.predial.web;

import com.acgr.predial.config.AppConfig;
import com.acgr.predial.model.PredialStatusResult;
import com.acgr.predial.service.PredialServiceException;
import com.acgr.predial.service.PredialStatusService;
import com.acgr.predial.util.JsonEscaper;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class PredialStatusServlet extends HttpServlet {

    private transient AppConfig appConfig;
    private transient PredialStatusService predialStatusService;

    @Override
    public void init() throws ServletException {
        this.appConfig = new AppConfig();
        this.predialStatusService = new PredialStatusService(appConfig);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String codigoCatastral = trim(request.getParameter("codigoCatastral"));
        String documento = trim(request.getParameter("documento"));

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (codigoCatastral.isEmpty() || documento.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            try (PrintWriter writer = response.getWriter()) {
                writer.write("{");
                writer.write("\"error\":\"Parametros obligatorios faltantes\",");
                writer.write("\"useCaseId\":\"" + JsonEscaper.escape(appConfig.getUseCaseId()) + "\",");
                writer.write("\"required\":[\"codigoCatastral\",\"documento\"]");
                writer.write("}");
            }
            return;
        }

        try {
            PredialStatusResult result = predialStatusService.consultarEstadoCuenta(codigoCatastral, documento);
            response.setStatus(HttpServletResponse.SC_OK);
            try (PrintWriter writer = response.getWriter()) {
                writer.write("{");
                writer.write("\"requirementId\":\"" + JsonEscaper.escape(appConfig.getRequirementId()) + "\",");
                writer.write("\"useCaseId\":\"" + JsonEscaper.escape(appConfig.getUseCaseId()) + "\",");
                writer.write("\"codigoCatastral\":\"" + JsonEscaper.escape(result.getCodigoCatastral()) + "\",");
                writer.write("\"documento\":\"" + JsonEscaper.escape(result.getDocumentoIdentidad()) + "\",");
                writer.write("\"nombreContribuyente\":\"" + JsonEscaper.escape(result.getNombreContribuyente()) + "\",");
                writer.write("\"valorDeuda\":" + result.getValorDeuda().toPlainString() + ",");
                writer.write("\"estado\":\"" + JsonEscaper.escape(result.getEstado()) + "\"");
                writer.write("}");
            }
        } catch (PredialServiceException exception) {
            response.setStatus(resolveStatus(exception));
            try (PrintWriter writer = response.getWriter()) {
                writer.write("{");
                writer.write("\"error\":\"" + JsonEscaper.escape(exception.getMessage()) + "\",");
                writer.write("\"errorType\":\"" + exception.getType().name() + "\",");
                writer.write("\"requirementId\":\"" + JsonEscaper.escape(appConfig.getRequirementId()) + "\",");
                writer.write("\"useCaseId\":\"" + JsonEscaper.escape(appConfig.getUseCaseId()) + "\"");
                writer.write("}");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        doGet(request, response);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int resolveStatus(PredialServiceException exception) {
        switch (exception.getType()) {
            case NOT_FOUND:
                return HttpServletResponse.SC_NOT_FOUND;
            case DATABASE_NOT_CONFIGURED:
                return HttpServletResponse.SC_SERVICE_UNAVAILABLE;
            default:
                return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        }
    }
}
