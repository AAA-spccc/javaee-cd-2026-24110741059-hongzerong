package com.mediateam.servlet;

import com.mediateam.dao.MemberDao;
import com.mediateam.model.ProjectItem;
import com.mediateam.model.TeamMember;
import com.mediateam.service.ProjectService;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/projects")
public class ProjectServlet extends HttpServlet {

    private final ProjectService projectService = new ProjectService();
    private final MemberDao memberDao = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String platform = req.getParameter("platform");
        String stage = req.getParameter("stage");

        try {
            List<ProjectItem> projects = projectService.list(platform, stage);
            List<TeamMember> members = memberDao.findAll(null, "在职");

            req.setAttribute("projects", projects);
            req.setAttribute("members", members);
            req.setAttribute("platform", platform);
            req.setAttribute("stage", stage);
            req.setAttribute("nav", "projects");
            req.getRequestDispatcher("/WEB-INF/views/projects.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询项目进度失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = StringUtils.defaultString(req.getParameter("action"), "add");
        try {
            if ("add".equals(action)) {
                projectService.createProject(
                        req.getParameter("title"),
                        req.getParameter("platform"),
                        req.getParameter("ownerId"),
                        req.getParameter("stage"),
                        req.getParameter("progress"),
                        req.getParameter("dueDate"),
                        req.getParameter("remark")
                );
                req.getSession().setAttribute("flashSuccess", "新内容项目立项成功");
            } else if ("progress".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                projectService.updateProgress(id, req.getParameter("stage"), req.getParameter("progress"));
                req.getSession().setAttribute("flashSuccess", "项目阶段与进度已更新");
            } else if ("delete".equals(action)) {
                projectService.delete(Long.parseLong(req.getParameter("id")));
                req.getSession().setAttribute("flashSuccess", "项目记录已删除");
            }
        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("项目操作失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/projects");
    }
}
