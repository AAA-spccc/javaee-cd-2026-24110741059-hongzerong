package com.mediateam.service;

import com.mediateam.dao.MemberDao;
import com.mediateam.model.TeamMember;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * 人员管理业务逻辑层：校验姓名、岗位与底薪范围
 */
public class MemberService {

    private final MemberDao memberDao = new MemberDao();

    public List<TeamMember> list(String keyword, String status) throws SQLException {
        return memberDao.findAll(keyword, status);
    }

    public TeamMember findById(long id) throws SQLException {
        return memberDao.findById(id);
    }

    public void save(TeamMember member) throws SQLException {
        if (StringUtils.isBlank(member.getName()) || StringUtils.isBlank(member.getPosition())) {
            throw new IllegalArgumentException("成员姓名和岗位不能为空");
        }
        if (member.getBaseSalary() == null || member.getBaseSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("成员底薪不能为负数");
        }
        if (StringUtils.isBlank(member.getStatus())) {
            member.setStatus("在职");
        }
        if (StringUtils.isBlank(member.getJoinDate())) {
            member.setJoinDate(LocalDate.now().toString());
        }
        if (member.getId() != null) {
            memberDao.update(member);
        } else {
            memberDao.insert(member);
        }
    }

    public void delete(long id) throws SQLException {
        memberDao.delete(id);
    }
}
