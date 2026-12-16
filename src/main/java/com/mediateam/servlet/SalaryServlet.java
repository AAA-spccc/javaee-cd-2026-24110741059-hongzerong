package com.mediateam.servlet;

import com.mediateam.dao.MemberDao;
import com.mediateam.model.SalaryRecord;
import com.mediateam.model.TeamMember;
import com.mediateam.service.SalaryService;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

@WebServlet("/salaries")
public class SalaryServlet extends HttpServlet {

    private final SalaryService salaryService = new SalaryService();
    private final MemberDao memberDao = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String payMonth = req.getParameter("payMonth");
        String status = req.getParameter("status");

        try {
            List<SalaryRecord> records = salaryService.list(payMonth, status);
            List<TeamMember> members = memberDao.findAll(null, null);

            BigDecimal filteredTotal = BigDecimal.ZERO;
            for (SalaryRecord r : records) {
                filteredTotal = filteredTotal.add(r.getTotalAmount());
            }

            req.setAttribute("salaries", records);
            req.setAttribute("members", members);
            req.setAttribute("payMonth", payMonth);
            req.setAttribute("status", status);
            req.setAttribute("filteredTotal", filteredTotal);
            req.setAttribute("defaultMonth", YearMonth.now().toString());
            req.setAttribute("nav", "salaries");
            req.getRequestDispatcher("/WEB-INF/views/salaries.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询薪资记录失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = StringUtils.defaultString(req.getParameter("action"), "add");
        try {
            if ("add".equals(action)) {
                long memberId = Long.parseLong(req.getParameter("memberId"));
                BigDecimal baseInput = parseOptionalAmount(req.getParameter("baseAmount"));
                BigDecimal bonus = parseAmount(req.getParameter("bonusAmount"), BigDecimal.ZERO);
                BigDecimal allowance = parseAmount(req.getParameter("allowanceAmount"), BigDecimal.ZERO);
                BigDecimal deduction = parseAmount(req.getParameter("deductionAmount"), BigDecimal.ZERO);
                salaryService.createSalary(memberId, req.getParameter("payMonth"), baseInput,
                        bonus, allowance, deduction, req.getParameter("remark"));
                req.getSession().setAttribute("flashSuccess", "月度工资单生成成功");
            } else if ("pay".equals(action)) {
                salaryService.markPaid(Long.parseLong(req.getParameter("id")));
                req.getSession().setAttribute("flashSuccess", "已标记为已发放");
            } else if ("delete".equals(action)) {
                salaryService.delete(Long.parseLong(req.getParameter("id")));
                req.getSession().setAttribute("flashSuccess", "工资单记录已删除");
            }
        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("薪资操作失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/salaries");
    }

    private BigDecimal parseOptionalAmount(String val) {
        if (StringUtils.isBlank(val)) {
            return null;
        }
        return new BigDecimal(val.trim());
    }

    private BigDecimal parseAmount(String val, BigDecimal fallback) {
        if (StringUtils.isBlank(val)) {
            return fallback;
        }
        return new BigDecimal(val.trim());
    }
}
