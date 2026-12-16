package com.mediateam.service;

import com.mediateam.dao.EquipmentDao;
import com.mediateam.dao.MemberDao;
import com.mediateam.model.Equipment;
import com.mediateam.model.TeamMember;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * 设备台账业务逻辑层：封装状态机与业务规则校验
 */
public class EquipmentService {

    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final MemberDao memberDao = new MemberDao();

    public List<Equipment> list(String keyword, String category, String status) throws SQLException {
        return equipmentDao.findAll(keyword, category, status);
    }

    public void register(Equipment eq) throws SQLException {
        if (StringUtils.isBlank(eq.getAssetCode()) || StringUtils.isBlank(eq.getName())) {
            throw new IllegalArgumentException("资产编号和设备名称不能为空");
        }
        if (eq.getPrice() == null || eq.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("设备购入价格不能为负数");
        }
        if (equipmentDao.existsByAssetCode(eq.getAssetCode())) {
            throw new IllegalArgumentException("资产编号 " + eq.getAssetCode() + " 已存在，请勿重复入库");
        }
        eq.setStatus("在库");
        equipmentDao.insert(eq);
    }

    public void borrow(long equipmentId, long borrowerId) throws SQLException {
        Equipment eq = equipmentDao.findById(equipmentId);
        if (eq == null) {
            throw new IllegalArgumentException("目标设备不存在或已被删除");
        }
        if (!"在库".equals(eq.getStatus())) {
            throw new IllegalArgumentException("设备【" + eq.getName() + "】当前状态为「" + eq.getStatus() + "」，不可重复借出");
        }
        TeamMember borrower = memberDao.findById(borrowerId);
        if (borrower == null || !"在职".equals(borrower.getStatus())) {
            throw new IllegalArgumentException("借用人不存在或已离职，无法办理借出");
        }
        equipmentDao.borrow(equipmentId, borrowerId, borrower.getName(), LocalDate.now().toString());
    }

    public void returnEquipment(long equipmentId) throws SQLException {
        Equipment eq = equipmentDao.findById(equipmentId);
        if (eq == null) {
            throw new IllegalArgumentException("目标设备不存在");
        }
        equipmentDao.updateStatus(equipmentId, "在库");
    }

    public void markRepair(long equipmentId) throws SQLException {
        Equipment eq = equipmentDao.findById(equipmentId);
        if (eq == null) {
            throw new IllegalArgumentException("目标设备不存在");
        }
        if ("借出".equals(eq.getStatus())) {
            throw new IllegalArgumentException("设备【" + eq.getName() + "】尚在借出中，请先归还后再报修");
        }
        equipmentDao.updateStatus(equipmentId, "维修");
    }

    public void delete(long equipmentId) throws SQLException {
        Equipment eq = equipmentDao.findById(equipmentId);
        if (eq == null) {
            throw new IllegalArgumentException("目标设备不存在");
        }
        if ("借出".equals(eq.getStatus())) {
            throw new IllegalArgumentException("设备【" + eq.getName() + "】处于借出状态，禁止直接删除");
        }
        equipmentDao.delete(equipmentId);
    }
}
