import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface AppParamItem {
  key?: string;
  value?: string;
  remark?: string;
}

export interface AppParamsVO {
  id: string | number;
  packageId: string;
  config: string;
  operator: string;
  createTime?: number;
  updateTime?: number;
  paramList?: AppParamItem[];
  keyCount?: number;
}

export interface AppParamsForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  paramList?: AppParamItem[];
}

export interface AppParamsQuery extends PageQuery {
  packageId?: string;
  params?: any;
}

export const listAppParams = (query?: AppParamsQuery): AxiosPromise<AppParamsVO[]> => {
  return request({
    url: '/business/appParams/list',
    method: 'get',
    params: query
  });
};

export const getAppParams = (id: string | number): AxiosPromise<AppParamsVO> => {
  return request({
    url: '/business/appParams/' + id,
    method: 'get'
  });
};

export const getAppParamsJson = (id: string | number): AxiosPromise<AppParamsVO> => {
  return request({
    url: '/business/appParams/json/' + id,
    method: 'get'
  });
};

export const addAppParams = (data: AppParamsForm) => {
  return request({
    url: '/business/appParams',
    method: 'post',
    data
  });
};

export const updateAppParams = (data: AppParamsForm) => {
  return request({
    url: '/business/appParams',
    method: 'put',
    data
  });
};

export const delAppParams = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/appParams/' + id,
    method: 'delete'
  });
};
