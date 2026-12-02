package com.igg.encrypt.core.encryptor;

import com.igg.encrypt.core.EncryptContext;
import com.igg.encrypt.core.IEncryptor;

/**
 * 所有加密执行者的基类
 */
public abstract class AbstractEncryptor implements IEncryptor {

    public AbstractEncryptor(EncryptContext context) {
        // 用户配置校验与配置注入
    }

}
