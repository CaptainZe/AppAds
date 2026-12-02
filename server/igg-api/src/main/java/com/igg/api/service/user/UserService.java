package com.igg.api.service.user;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.api.mapper.user.UserMapper;
import com.igg.common.core.constant.RedisConstant;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.User;
import com.igg.mybatis.shard.UserTableContextHolder;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;

/**
 * 用户 Service
 */
@RequiredArgsConstructor
@Service
public class UserService extends ServiceImpl<UserMapper, User> implements IService<User> {

    @Resource(name = "redisCached")
    private RedissonClient redissonClient;
    private final UserEsService userEsService;

    public User getUserInfo(Long userId) {
        RBucket<User> bucket = redissonClient.getBucket(String.format(RedisConstant.USER_KEY, userId));
        User user = bucket.get();
        if (ObjUtil.isNotNull(user)) {
            return user;
        }
        user = UserTableContextHolder.executeInUserTable(userId, () -> this.getById(userId));
        if (user != null) {
            bucket.set(user, Duration.ofMinutes(10));
        }
        return user;
    }

    public boolean saveWithShard(User user) {
        return UserTableContextHolder.executeInUserTable(user.getId(), () -> this.save(user));
    }

    public boolean updateByIdWithShard(User user) {
        return UserTableContextHolder.executeInUserTable(user.getId(), () -> this.updateById(user));
    }

    public void clearUserInfo(Long userId) {
        redissonClient.getBucket(String.format(RedisConstant.USER_KEY, userId)).delete();
    }

    /**
     * 清空用户 FCM token（库 + 缓存 + ES），用户不存在时静默跳过。
     */
    public void deleteFcmToken(Long userId) {
        if (userId == null) {
            return;
        }
        boolean updated = Boolean.TRUE.equals(UserTableContextHolder.executeInUserTable(userId, () ->
                update(Wrappers.<User>lambdaUpdate()
                        .eq(User::getId, userId)
                        .set(User::getFcmToken, null))));
        if (!updated) {
            return;
        }
        clearUserInfo(userId);
        UserEsEntity es = userEsService.findById(userId);
        if (es != null) {
            es.setFcmToken(StrUtil.EMPTY);
            es.setHaveToken(0);
            userEsService.updateById(es);
        }
    }
}
