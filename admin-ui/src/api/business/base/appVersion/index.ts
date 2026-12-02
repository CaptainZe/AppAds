import request from '@/utils/request';
import {AxiosPromise} from 'axios';

export interface AppVersionVO {
   id: string | number;
}

export interface AppVersionQuery extends PageQuery {
/**
    * 日期范围参数
    */
   params?: any;
}




/**
 * 查询App版本管理列表
 * @param query
 * @returns {*}
 */

export const listAppVersion = (query?: AppVersionQuery): AxiosPromise<AppVersionVO[]> => {
   return request({
      url: '/business/appVersion/list',
      method: 'get',
      params: query
   });
};

/**
 * 查询App版本管理详细
 * @param id
 */
export const getAppVersion = (id: string | number): AxiosPromise<AppVersionVO> => {
   return request({
      url: '/business/appVersion/' + id,
      method: 'get'
   });
};

/**
 * 查询App版本管理详细
 * @param id
 */
export const getAppVersionJson = (id: string | number): AxiosPromise<AppVersionVO> => {
   return request({
      url: '/business/appVersion/json/' + id,
      method: 'get'
   });
};

/**
 * 新增App版本管理
 * @param data
 */
export const addAppVersion = (data: AppVersionForm) => {
   return request({
      url: '/business/appVersion',
      method: 'post',
      data: data
   });
};

/**
 * 修改App版本管理
 * @param data
 */
export const updateAppVersion = (data: AppVersionForm) => {
   return request({
      url: '/business/appVersion',
      method: 'put',
      data: data
   });
};
export const updateAppVersionStatus = (ids: number[]|string[],status: number|string) => {
   const data = {ids,status};
   return request({
     url: '/business/appVersion/status',
     method: 'put',
     data: data
   });
 };
/**
 * 删除App版本管理
 * @param id
 */
export const delAppVersion = (id: string | number | Array<string | number>) => {
   return request({
      url: '/business/appVersion/' + id,
      method: 'delete'
   });
};
