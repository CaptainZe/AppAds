package com.igg.admin.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.igg.admin.domain.vo.base.AppConfigVo;
import com.igg.admin.service.base.AppConfigService;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.SpringUtils;
import com.igg.excel.core.ExcelListener;
import com.igg.excel.core.ExcelResult;
import com.igg.mybatis.domain.AppConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 参数导入：以应用包和参数Key为唯一键判断新增或更新
 */
@Slf4j
public class AppConfigImportListener extends AnalysisEventListener<AppConfigVo> implements ExcelListener<AppConfigVo> {
    private final AppConfigService appConfigService;
    private final Boolean isUpdateSupport;
    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();
    private final Set<String> seenKeys = new HashSet<>();

    public AppConfigImportListener(Boolean isUpdateSupport) {
        this.appConfigService = SpringUtils.getBean(AppConfigService.class);
        this.isUpdateSupport = isUpdateSupport;
    }

    @Override
    public void invoke(AppConfigVo row, AnalysisContext context) {
        AppConfig entity = new AppConfig();
        try {
            MapstructUtils.convert(row, entity);
            entity.setId(null);
            String packageId = StrUtil.trim(entity.getPackageId());
            String configKey = StrUtil.trim(entity.getConfigKey());
            entity.setPackageId(packageId);
            entity.setConfigKey(configKey);
            if (entity.getType() == null) {
                entity.setType(1);
            }
            if (entity.getConfigValue() == null) {
                entity.setConfigValue("");
            }
            if (entity.getConfigRemark() == null) {
                entity.setConfigRemark("");
            }
            if (StrUtil.isBlank(packageId) || StrUtil.isBlank(configKey)) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、应用包/参数Key ").append("为空，导入失败");
                return;
            }
            String unique = packageId + "|" + configKey;
            if (!seenKeys.add(unique)) {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、应用包/参数Key ").append(unique).append("在文件中重复");
                return;
            }
            // 步骤1：按应用包和参数Key匹配已有记录
            AppConfig exist = appConfigService.queryByPackageAndKey(packageId, configKey);
            if (exist == null) {
                appConfigService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、应用包/参数Key ").append(unique).append(" 导入成功");
            } else if (Boolean.TRUE.equals(isUpdateSupport)) {
                entity.setId(exist.getId());
                entity.setCreateTime(exist.getCreateTime());
                appConfigService.insertOrUpdate(entity);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、应用包/参数Key ").append(unique).append(" 更新成功");
            } else {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、应用包/参数Key ").append(unique).append("已存在且未勾选更新");
            }
        } catch (Exception e) {
            failureNum++;
            String msg = "<br/>" + failureNum + "、应用包/参数Key " + entity.getPackageId() + "|" + entity.getConfigKey() + " 导入失败：";
            failureMsg.append(msg).append(e.getMessage());
            log.error("[app-config] import fail packageId={}, configKey={}", entity.getPackageId(), entity.getConfigKey(), e);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("[app-config] import finish success={}, failure={}", successNum, failureNum);
    }

    @Override
    public ExcelResult<AppConfigVo> getExcelResult() {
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
            public List<AppConfigVo> getList() {
                return null;
            }

            @Override
            public List<String> getErrorList() {
                return null;
            }
        };
    }
}
