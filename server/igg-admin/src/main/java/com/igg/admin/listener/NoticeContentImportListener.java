package com.igg.admin.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.igg.admin.domain.vo.push.NoticeContentExcelVo;
import com.igg.admin.service.push.NoticeContentService;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.utils.SpringUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.excel.core.ExcelListener;
import com.igg.excel.core.ExcelResult;
import com.igg.mybatis.domain.push.NoticeContent;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * 推送文案导入：有 id 且库中存在 → 更新；否则新增
 */
@Slf4j
public class NoticeContentImportListener extends AnalysisEventListener<NoticeContentExcelVo>
        implements ExcelListener<NoticeContentExcelVo> {

    private final NoticeContentService noticeContentService;
    private final Boolean isUpdateSupport;
    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();

    public NoticeContentImportListener(Boolean isUpdateSupport) {
        this.noticeContentService = SpringUtils.getBean(NoticeContentService.class);
        this.isUpdateSupport = isUpdateSupport;
    }

    @Override
    public void invoke(NoticeContentExcelVo row, AnalysisContext context) {
        try {
            if (StrUtil.isBlank(row.getPackageId())) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、归属包为空");
                return;
            }
            String titleJson = row.getTitleMultiField();
            String bodyJson = row.getBodyMultiField();
            if (isBlankMultiJson(titleJson) || isBlankMultiJson(bodyJson)) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、标题或内容为空 packageId=")
                    .append(row.getPackageId());
                return;
            }

            NoticeContent entity = new NoticeContent();
            entity.setPackageId(row.getPackageId().trim());
            entity.setType(row.getType() == null ? PushDataTypeEnum.HOT.getCode() : row.getType());
            entity.setStatus(row.getStatus() == null ? NoticeEnableStatusEnum.ENABLE.getCode() : row.getStatus());
            entity.setImage(row.getImage() == null ? "" : row.getImage());
            entity.setTitle(titleJson);
            entity.setBody(bodyJson);

            NoticeContent exist = null;
            if (row.getId() != null) {
                exist = noticeContentService.queryJson(row.getId());
            }

            if (exist != null) {
                if (!Boolean.TRUE.equals(isUpdateSupport)) {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、id=").append(row.getId())
                        .append(" 已存在且未勾选更新");
                    return;
                }
                entity.setId(exist.getId());
                noticeContentService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、id=").append(exist.getId()).append(" 更新成功");
            } else {
                entity.setId(null);
                noticeContentService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、packageId=")
                    .append(entity.getPackageId()).append(" 导入成功");
            }
        } catch (Exception e) {
            failureNum++;
            failureMsg.append("<br/>").append(failureNum).append("、导入失败：").append(e.getMessage());
            log.error("notice content import failed", e);
        }
    }

    private static boolean isBlankMultiJson(String json) {
        Map<String, String> map = ToolUtils.mutiLangText(json);
        if (map.isEmpty()) {
            return true;
        }
        return map.values().stream().allMatch(StrUtil::isBlank);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }

    @Override
    public ExcelResult<NoticeContentExcelVo> getExcelResult() {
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
            public List<NoticeContentExcelVo> getList() {
                return null;
            }

            @Override
            public List<String> getErrorList() {
                return null;
            }
        };
    }
}
