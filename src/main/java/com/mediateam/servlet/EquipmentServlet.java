package com.mediateam.servlet;

import com.mediateam.dao.MemberDao;
import com.mediateam.model.Equipment;
import com.mediateam.model.TeamMember;
import com.mediateam.service.EquipmentService;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/equipment")
public class EquipmentServlet extends HttpServlet {

    private final EquipmentService equipmentService = new EquipmentService();
    private final MemberDao memberDao = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        String category = req.getParameter("category");
        String status = req.getParameter("status");

        try {
            List<Equipment> list = equipmentService.list(keyword, category, status);
            List<TeamMember> members = memberDao.findAll(null, "在职");
            req.setAttribute("equipments", list);
            req.setAttribute("members", members);
            req.setAttribute("keyword", keyword);
            req.setAttribute("category", category);
            req.setAttribute("status", status);
            req.setAttribute("nav", "equipment");
            req.getRequestDispatcher("/WEB-INF/views/equipment.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询设备台账失败", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = StringUtils.defaultString(req.getParameter("action"), "add");
        try {
            if ("add".equals(action)) {
                Equipment eq = new Equipment();
                eq.setAssetCode(StringUtils.trimToEmpty(req.getParameter("assetCode")));
                eq.setName(StringUtils.trimToEmpty(req.getParameter("name")));
                eq.setCategory(StringUtils.defaultIfBlank(req.getParameter("category"), "相机"));
                String priceStr = StringUtils.defaultIfBlank(req.getParameter("price"), "0");
                eq.setPrice(new BigDecimal(priceStr.trim()));
                eq.setRemark(StringUtils.trimToEmpty(req.getParameter("remark")));
                equipmentService.register(eq);
                req.getSession().setAttribute("flashSuccess", "设备【" + eq.getName() + "】入库登记成功");
            } else if ("borrow".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                long borrowerId = Long.parseLong(req.getParameter("borrowerId"));
                equipmentService.borrow(id, borrowerId);
                req.getSession().setAttribute("flashSuccess", "设备借出登记成功");
            } else if ("return".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                equipmentService.returnEquipment(id);
                req.getSession().setAttribute("flashSuccess", "设备已归还入库");
            } else if ("repair".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                equipmentService.markRepair(id);
                req.getSession().setAttribute("flashSuccess", "设备已标记为维修状态");
            } else if ("delete".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                equipmentService.delete(id);
                req.getSession().setAttribute("flashSuccess", "设备记录已删除");
            }
        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("设备操作失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/equipment");
    }
}
