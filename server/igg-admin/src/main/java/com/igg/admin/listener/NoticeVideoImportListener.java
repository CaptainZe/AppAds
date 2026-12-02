package com.igg.admin.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.igg.admin.domain.vo.push.NoticeVideoExcelVo;
import com.igg.admin.service.push.NoticeVideoService;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.utils.SpringUtils;
import com.igg.excel.core.ExcelListener;
import com.igg.excel.core.ExcelResult;
import com.igg.mybatis.domain.push.NoticeVideo;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 推送视频导入：有 id 且库中存在 → 更新；否则新增（仅 URL，不转存）
 */
@Slf4j
public class NoticeVideoImportListener extends AnalysisEventListener<NoticeVideoExcelVo>
        implements ExcelListener<NoticeVideoExcelVo> {

    private final NoticeVideoService noticeVideoService;
    private final Boolean isUpdateSupport;
    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();

    public NoticeVideoImportListener(Boolean isUpdateSupport) {
        this.noticeVideoService = SpringUtils.getBean(NoticeVideoService.class);
        this.isUpdateSupport = isUpdateSupport;
    }

    @Override
    public void invoke(NoticeVideoExcelVo row, AnalysisContext context) {
        try {
            if (StrUtil.isBlank(row.getPackageId())) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、归属包为空");
                return;
            }
            if (StrUtil.isBlank(row.getUrl())) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、视频URL为空 packageId=")
                    .append(row.getPackageId());
                return;
            }

            NoticeVideo entity = new NoticeVideo();
            entity.setPackageId(row.getPackageId().trim());
            entity.setType(row.getType() == null ? PushDataTypeEnum.HOT.getCode() : row.getType());
            entity.setStatus(row.getStatus() == null ? NoticeEnableStatusEnum.ENABLE.getCode() : row.getStatus());
            entity.setImageUrl(row.getImageUrl() == null ? "" : row.getImageUrl());
            entity.setOrgImageUrl(row.getOrgImageUrl() == null ? "" : row.getOrgImageUrl());
            entity.setUrl(row.getUrl().trim());
            entity.setOrderNum(row.getOrderNum() == null ? 0 : row.getOrderNum());

            NoticeVideo exist = null;
            if (row.getId() != null) {
                exist = noticeVideoService.queryJson(row.getId());
            }

            if (exist != null) {
                if (!Boolean.TRUE.equals(isUpdateSupport)) {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、id=").append(row.getId())
                        .append(" 已存在且未勾选更新");
                    return;
                }
                entity.setId(exist.getId());
                noticeVideoService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、id=").append(exist.getId()).append(" 更新成功");
            } else {
                entity.setId(null);
                noticeVideoService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、packageId=")
                    .append(entity.getPackageId()).append(" 导入成功");
            }
        } catch (Exception e) {
            failureNum++;
            failureMsg.append("<br/>").append(failureNum).append("、导入失败：").append(e.getMessage());
            log.error("notice video import failed", e);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }

    @Override
    public ExcelResult<NoticeVideoExcelVo> getExcelResult() {
        return new ExcelResult<>() {
            @Override
            public String getAnalysis() {
                if (failureNum > 0) {
                    failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum
                        + " 条数据格式不正确，错误如下：");
                    throw new ServiceException(failureMsg.toString());
                }
                successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
                return successMsg.toString();
            }

            @Override
            public List<NoticeVideoExcelVo> getList() {
                return null;
            }

            @Override
            public List<String> getErrorList() {
                return null;
            }
        };
    }
}
