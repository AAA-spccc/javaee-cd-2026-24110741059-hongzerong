package com.mediateam.service;

import com.mediateam.dao.MemberDao;
import com.mediateam.dao.SalaryDao;
import com.mediateam.model.SalaryRecord;
import com.mediateam.model.TeamMember;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

/**
 * 薪资核算业务逻辑层：防同月重复发薪、金额非负校验、已发放保护
 */
public class SalaryService {

    private final SalaryDao salaryDao = new SalaryDao();
    private final MemberDao memberDao = new MemberDao();

    public List<SalaryRecord> list(String payMonth, String status) throws SQLException {
        return salaryDao.findAll(payMonth, status);
    }

    public void createSalary(long memberId, String payMonth, BigDecimal baseInput,
                             BigDecimal bonus, BigDecimal allowance, BigDecimal deduction,
                             String remark) throws SQLException {
        TeamMember member = memberDao.findById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("所选团队成员不存在");
        }
        String month = StringUtils.defaultIfBlank(payMonth, YearMonth.now().toString()).trim();
        if (salaryDao.existsByMemberAndMonth(memberId, month)) {
            throw new IllegalArgumentException(member.getName() + " 在 " + month + " 已有工资单，不能重复核算");
        }

        BigDecimal base = baseInput != null ? baseInput : member.getBaseSalary();
        if (base.compareTo(BigDecimal.ZERO) < 0 || bonus.compareTo(BigDecimal.ZERO) < 0
                || allowance.compareTo(BigDecimal.ZERO) < 0 || deduction.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("基本工资、绩效奖金、补贴和扣款均不能为负数");
        }

        BigDecimal total = base.add(bonus).add(allowance).subtract(deduction).max(BigDecimal.ZERO);

        SalaryRecord record = new SalaryRecord();
        record.setMemberId(memberId);
        record.setMemberName(member.getName());
        record.setPayMonth(month);
        record.setBaseAmount(base);
        record.setBonusAmount(bonus);
        record.setAllowanceAmount(allowance);
        record.setDeductionAmount(deduction);
        record.setTotalAmount(total);
        record.setStatus("待发放");
        record.setRemark(StringUtils.trimToEmpty(remark));
        salaryDao.insert(record);
    }

    public void markPaid(long id) throws SQLException {
        SalaryRecord r = salaryDao.findById(id);
        if (r == null) {
            throw new IllegalArgumentException("工资单记录不存在");
        }
        if ("已发放".equals(r.getStatus())) {
            throw new IllegalArgumentException("该工资单已处于发放状态，请勿重复发放");
        }
        salaryDao.markPaid(id);
    }

    public void delete(long id) throws SQLException {
        SalaryRecord r = salaryDao.findById(id);
        if (r == null) {
            throw new IllegalArgumentException("工资单记录不存在");
        }
        if ("已发放".equals(r.getStatus())) {
            throw new IllegalArgumentException("已发放的工资单不允许删除，以免破坏财务台账");
        }
        salaryDao.delete(id);
    }
}
