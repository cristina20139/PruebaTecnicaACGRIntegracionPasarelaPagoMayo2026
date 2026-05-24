package com.acgr.predial.web;

import com.acgr.predial.config.AppConfig;
import com.acgr.predial.util.JsonEscaper;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class HealthServlet extends HttpServlet {

    private transient AppConfig appConfig;

    @Override
    public void init() throws ServletException {
        this.appConfig = new AppConfig();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (PrintWriter writer = response.getWriter()) {
            writer.write("{");
            writer.write("\"status\":\"UP\",");
            writer.write("\"service\":\"" + JsonEscaper.escape(appConfig.getAppName()) + "\",");
            writer.write("\"environment\":\"" + JsonEscaper.escape(appConfig.getEnvironment()) + "\",");
            writer.write("\"requirementId\":\"" + JsonEscaper.escape(appConfig.getRequirementId()) + "\",");
            writer.write("\"useCaseId\":\"" + JsonEscaper.escape(appConfig.getUseCaseId()) + "\",");
            writer.write("\"databaseConfigured\":" + appConfig.isDatabaseConfigured() + ",");
            writer.write("\"databaseSchema\":\"" + JsonEscaper.escape(appConfig.getDatabaseSchema()) + "\",");
            writer.write("\"procedureName\":\"" + JsonEscaper.escape(appConfig.getProcedureName()) + "\"");
            writer.write("}");
        }
    }
}
