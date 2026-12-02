import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface AppCopyVO {
  /**
   * 主键ID
   */
  id: string | number;

  /**
   * 类型，1-后端，2-前端
   */
  type: number;

  /**
   * 文案key，唯一
   */
  textKey: string;

/**
   * 文案多语言配置
   */
  textContent: string;

  /**
   * 文案说明
   */
  description: string;

}

export interface AppCopyForm extends BaseEntity {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 类型，1-后端，2-前端
   */
  type?: number;


  /**
   * 文案key，唯一
   */
  textKey?: string;
/**
   * 文案多语言配置
   */
  textContent?: string;

  /**
   * 文案说明
   */
  description?: string;

}

export interface AppCopyQuery extends PageQuery {

  /**
   * 类型，1-后端，2-前端
   */
  type?: number;

  /**
   * 文案key，唯一
   */
  textKey?: string;

  /**
   * 日期范围参数
   */
  params?: any;
}




/**
 * 查询APP文案管理列表
 * @param query
 * @returns {*}
 */

export const listAppCopy = (query?: AppCopyQuery): AxiosPromise<AppCopyVO[]> => {
  return request({
    url: '/business/appCopy/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询APP文案管理详细
 * @param id
 */
export const getAppCopy = (id: string | number): AxiosPromise<AppCopyVO> => {
  return request({
    url: '/business/appCopy/' + id,
    method: 'get'
  });
};

/**
 * 查询APP文案管理详细
 * @param id
 */
export const getAppCopyJson = (id: string | number): AxiosPromise<AppCopyVO> => {
  return request({
    url: '/business/appCopy/json/' + id,
    method: 'get'
  });
};

/**
 * 新增APP文案管理
 * @param data
 */
export const addAppCopy = (data: AppCopyForm) => {
  return request({
    url: '/business/appCopy',
    method: 'post',
    data: data
  });
};

/**
 * 修改APP文案管理
 * @param data
 */
export const updateAppCopy = (data: AppCopyForm) => {
  return request({
    url: '/business/appCopy',
    method: 'put',
    data: data
  });
};

/**
 * 删除APP文案管理
 * @param id
 */
export const delAppCopy = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/appCopy/' + id,
    method: 'delete'
  });
};
