package com.mediateam.servlet;

import com.mediateam.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.OffsetDateTime;

/**
 * 容器与部署后探活健康检查接口
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean dbOk = DBUtil.testConnection();
        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(dbOk ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        String body = String.format(
                "{\"status\":\"%s\",\"service\":\"media-team-manager\",\"stack\":\"JavaEE8-Tomcat9\",\"database\":\"%s\",\"timestamp\":\"%s\"}",
                dbOk ? "UP" : "DOWN",
                dbOk ? "UP" : "DOWN",
                OffsetDateTime.now().toString()
        );
        PrintWriter out = resp.getWriter();
        out.write(body);
        out.flush();
    }
}
