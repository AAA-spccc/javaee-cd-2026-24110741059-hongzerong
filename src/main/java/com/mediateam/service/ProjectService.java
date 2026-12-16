package com.mediateam.service;

import com.mediateam.dao.MemberDao;
import com.mediateam.dao.ProjectDao;
import com.mediateam.model.ProjectItem;
import com.mediateam.model.TeamMember;
import org.apache.commons.lang3.StringUtils;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * 项目进度业务逻辑层：校验标题非空、进度范围 0~100 及阶段联动
 */
public class ProjectService {

    private final ProjectDao projectDao = new ProjectDao();
    private final MemberDao memberDao = new MemberDao();

    public List<ProjectItem> list(String platform, String stage) throws SQLException {
        return projectDao.findAll(platform, stage);
    }

    public void createProject(String title, String platform, String ownerIdStr,
                              String stageInput, String progressParam,
                              String dueDate, String remark) throws SQLException {
        String cleanTitle = StringUtils.trimToEmpty(title);
        if (cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("项目标题不能为空");
        }
        String stage = StringUtils.defaultIfBlank(stageInput, "选题策划");
        int progress = resolveProgress(stage, progressParam);

        ProjectItem item = new ProjectItem();
        item.setTitle(cleanTitle);
        item.setPlatform(StringUtils.defaultIfBlank(platform, "抖音"));
        if (StringUtils.isNotBlank(ownerIdStr)) {
            long ownerId = Long.parseLong(ownerIdStr);
            TeamMember owner = memberDao.findById(ownerId);
            item.setOwnerId(ownerId);
            item.setOwnerName(owner != null ? owner.getName() : "未指定");
        } else {
            item.setOwnerName("未指定");
        }
        item.setStage(stage);
        item.setProgress(progress);
        item.setDueDate(StringUtils.defaultIfBlank(dueDate, LocalDate.now().plusDays(7).toString()));
        item.setRemark(StringUtils.trimToEmpty(remark));
        projectDao.insert(item);
    }

    public void updateProgress(long id, String stageInput, String progressParam) throws SQLException {
        String stage = StringUtils.defaultIfBlank(stageInput, "选题策划");
        int progress = resolveProgress(stage, progressParam);
        projectDao.updateProgress(id, stage, progress);
    }

    public void delete(long id) throws SQLException {
        projectDao.delete(id);
    }

    private int resolveProgress(String stage, String progressParam) {
        if ("已发布".equals(stage)) {
            return 100;
        }
        if (StringUtils.isNotBlank(progressParam)) {
            int p = Integer.parseInt(progressParam.trim());
            if (p < 0 || p > 100) {
                throw new IllegalArgumentException("项目进度百分比必须在 0 到 100 之间");
            }
            return p;
        }
        switch (stage) {
            case "选题策划":
                return 15;
            case "脚本撰写":
                return 30;
            case "拍摄录制":
                return 55;
            case "后期剪辑":
                return 75;
            case "审片待发":
                return 90;
            default:
                return 20;
        }
    }
}
