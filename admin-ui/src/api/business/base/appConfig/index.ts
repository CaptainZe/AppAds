import request from '@/utils/request';
import {AxiosPromise} from 'axios';

export interface AppConfigVO {
        /**
         * 主键ID
         */
            id: string | number;

        /**
         * 分包逻辑ID
         */
            packageId: string | number;

        /**
         * 类型
         */
            type: number;

        /**
         * 参数配置属性标识
         */
            configKey: string;

        /**
         * 参数配置属性值
         */
            configValue: string;

        /**
         * 参数配置说明
         */
            configRemark: string;

}

export interface AppConfigForm extends BaseEntity {
        /**
         * 主键ID
         */
            id?: string | number;

        /**
         * 分包逻辑ID
         */
            packageId?: string | number;

        /**
         * 类型
         */
            type?: number;

        /**
         * 参数配置属性标识
         */
            configKey?: string;

        /**
         * 参数配置属性值
         */
            configValue?: string;

        /**
         * 参数配置说明
         */
            configRemark?: string;

}

export interface AppConfigQuery extends PageQuery {

        /**
         * 分包逻辑ID
         */
            packageId?: string | number;

        /**
         * 类型
         */
            type?: number;

        /**
         * 参数配置属性标识
         */
            configKey?: string;

        /**
         * 参数配置说明
         */
            configRemark?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}




/**
 * 查询APP参数配置管理列表
 * @param query
 * @returns {*}
 */

export const listAppConfig = (query?: AppConfigQuery): AxiosPromise<AppConfigVO[]> => {
  return request({
    url: '/admin/appConfig/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询APP参数配置管理详细
 * @param id
 */
export const getAppConfig = (id: string | number): AxiosPromise<AppConfigVO> => {
  return request({
    url: '/admin/appConfig/' + id,
    method: 'get'
  });
};

/**
 * 查询APP参数配置管理详细
 * @param id
 */
export const getAppConfigJson = (id: string | number): AxiosPromise<AppConfigVO> => {
  return request({
    url: '/admin/appConfig/json/' + id,
    method: 'get'
  });
};

/**
 * 新增APP参数配置管理
 * @param data
 */
export const addAppConfig = (data: AppConfigForm) => {
  return request({
    url: '/admin/appConfig',
    method: 'post',
    data: data
  });
};

/**
 * 修改APP参数配置管理
 * @param data
 */
export const updateAppConfig = (data: AppConfigForm) => {
  return request({
    url: '/admin/appConfig',
    method: 'put',
    data: data
  });
};

/**
 * 删除APP参数配置管理
 * @param id
 */
export const delAppConfig = (id: string | number | Array<string | number>) => {
  return request({
    url: '/admin/appConfig/' + id,
    method: 'delete'
  });
};
