package com.igg.api.service.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch._types.FieldValue;
import com.igg.es.entity.UserEsEntity;
import com.igg.es.mapper.UserEsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

/**
 * 用户 ES 访问。
 * <p>约定：凡 ES <b>全量扫表 / 深翻页</b>（如刷推送用户队列），必须用 {@link #scrollForPush}
 *（Easy-ES {@code searchAfterPage}），禁止 {@code pageQuery(from/size)}。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserEsService {

    private final UserEsMapper userEsMapper;

    public UserEsEntity findById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userEsMapper.selectById(String.valueOf(userId));
    }

    public void insert(UserEsEntity entity) {
        userEsMapper.insert(entity);
    }

    public void updateById(UserEsEntity entity) {
        userEsMapper.updateById(entity);
    }

    /**
     * 推送选人：按 search_after 游标全量扫描（packageId + 有 token + lastTime 下限）。
     * 排序用唯一 {@code id}，避免深分页漏数。
     *
     * @param pageSize 每批条数
     * @param consumer 每批回调；返回后自动取下一游标
     */
    public void scrollForPush(String packageId, Long minLastTimeMs, int pageSize,
                              Consumer<List<UserEsEntity>> consumer) {
        if (StrUtil.isBlank(packageId) || pageSize < 1 || consumer == null) {
            return;
        }
        List<FieldValue> searchAfter = null;
        int batch = 0;
        while (true) {
            LambdaEsQueryWrapper<UserEsEntity> lqw = buildPushWrapper(packageId, minLastTimeMs);
            SAPageInfo<UserEsEntity> page = userEsMapper.searchAfterPage(lqw, searchAfter, pageSize);
            if (page == null || CollUtil.isEmpty(page.getList())) {
                break;
            }
            batch++;
            consumer.accept(page.getList());
            if (page.getList().size() < pageSize) {
                break;
            }
            searchAfter = page.getNextSearchAfter();
            if (CollUtil.isEmpty(searchAfter)) {
                log.warn("[user-es] scrollForPush nextSearchAfter empty packageId={} batch={}", packageId, batch);
                break;
            }
        }
        log.info("[user-es] scrollForPush done packageId={} batches={}", packageId, batch);
    }

    private static LambdaEsQueryWrapper<UserEsEntity> buildPushWrapper(String packageId, Long minLastTimeMs) {
        LambdaEsQueryWrapper<UserEsEntity> lqw = new LambdaEsQueryWrapper<>();
        lqw.eq(UserEsEntity::getPackageId, packageId.trim());
        lqw.eq(UserEsEntity::getHaveToken, 1);
        if (minLastTimeMs != null && minLastTimeMs > 0) {
            lqw.ge(UserEsEntity::getLastTime, minLastTimeMs);
        }
        // search_after 必须唯一排序字段
        lqw.orderByAsc(UserEsEntity::getId);
        return lqw;
    }
}
