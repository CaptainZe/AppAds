package com.igg.admin.service.user;

import com.igg.admin.domain.bo.user.UserEditBo;
import com.igg.admin.domain.bo.user.UserQueryBo;
import com.igg.admin.domain.vo.user.UserEsVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;

/**
 * 用户Service接口
 *
 */
public interface UserService {

    /**
     * 查询用户
     */
    UserEsVo queryById(String id);


    /**
     * 查询用户列表
     */
    TableDataInfo<UserEsVo> queryPageList(UserQueryBo bo, PageQuery pageQuery);


    /**
     * 修改用户
     */
    Boolean updateByBo(UserEditBo bo);

}