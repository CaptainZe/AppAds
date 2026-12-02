package com.igg.admin.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.igg.admin.domain.vo.base.AppCopyExcelVo;
import com.igg.admin.service.base.AppCopyService;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.SpringUtils;
import com.igg.excel.core.ExcelListener;
import com.igg.excel.core.ExcelResult;
import com.igg.mybatis.domain.AppCopy;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 文案导入：以 text_key 为唯一键判断新增/更新
 */
@Slf4j
public class AppCopyImportListener extends AnalysisEventListener<AppCopyExcelVo> implements ExcelListener<AppCopyExcelVo> {
    private final AppCopyService appCopyService;
    private final Boolean isUpdateSupport;
    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();
    private final Set<String> seenTextKeys = new HashSet<>();

    public AppCopyImportListener(Boolean isUpdateSupport) {
        this.appCopyService = SpringUtils.getBean(AppCopyService.class);
        this.isUpdateSupport = isUpdateSupport;
    }

    public static final String DEF_NAME = "、内容key ";

    @Override
    public void invoke(AppCopyExcelVo appCopyVo, AnalysisContext context) {
        AppCopy appCopy = new AppCopy();
        try {
            MapstructUtils.convert(appCopyVo, appCopy);
            appCopy.setId(null);
            appCopy.setTextContent(appCopyVo.getMultiField());
            if (StrUtil.isBlank(appCopy.getTextKey())) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append(DEF_NAME)
                    .append("为空，导入失败");
                return;
            }
            if (!seenTextKeys.add(appCopy.getTextKey())) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append(DEF_NAME).append(appCopy.getTextKey())
                    .append("在文件中重复");
                return;
            }
            AppCopy exist = appCopyService.queryByTextKey(appCopy.getTextKey());
            if (exist == null) {
                appCopyService.insertOrUpdate(appCopy);
                successNum++;
                successMsg.append("<br/>").append(successNum).append(DEF_NAME).append(appCopy.getTextKey())
                    .append(" 导入成功");
            } else if (Boolean.TRUE.equals(isUpdateSupport)) {
                appCopy.setId(exist.getId());
                appCopyService.insertOrUpdate(appCopy);
                successNum++;
                successMsg.append("<br/>").append(successNum).append(DEF_NAME).append(appCopy.getTextKey())
                    .append(" 更新成功");
            } else {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append(DEF_NAME).append(appCopy.getTextKey())
                    .append("已存在且未勾选更新");
            }
        } catch (Exception e) {
            failureNum++;
            String msg = "<br/>" + failureNum + DEF_NAME + appCopy.getTextKey() + " 导入失败：";
            failureMsg.append(msg).append(e.getMessage());
            log.error(msg, e);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }

    @Override
    public ExcelResult<AppCopyExcelVo> getExcelResult() {
        return new ExcelResult<>() {
            @Override
            public String getAnalysis() {
                if (failureNum > 0) {
                    failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum
                        + " 条数据格式不正确，错误如下：");
                    throw new ServiceException(failureMsg.toString());
                } else {
                    successMsg.insert(0, "恭喜您，数据已全部导入成功！共 "
                        + successNum + " 条，数据如下：");
                }
                return successMsg.toString();
            }

            @Override
            public List<AppCopyExcelVo> getList() {
                return null;
            }

            @Override
            public List<String> getErrorList() {
                return null;
            }
        };
    }
}
