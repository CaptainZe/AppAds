import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface CertVO {
  id: string | number;
  certType: number;
  certKey: string;
  certContent: string;
  version: number;
  updateTime: number;
  createTime: number;
}

export interface CertTypeVO {
  type: number;
  label: string;
}

export interface CertForm extends BaseEntity {
  id?: string | number;
  certType?: number;
  certKey?: string;
  certContent?: string;
}

export interface CertQuery extends PageQuery {
  certType?: number;
  certKey?: string;
  params?: any;
}

export const listCert = (query?: CertQuery): AxiosPromise<CertVO[]> => {
  return request({
    url: '/business/cert/list',
    method: 'get',
    params: query
  });
};

/**
 * 按类型获取凭证下拉列表
 */
export const selectCertByType = (type: number | string): AxiosPromise<CertVO[]> => {
  return request({
    url: '/business/cert/select/' + type,
    method: 'get'
  });
};

/**
 * 获取凭证类型下拉列表
 */
export const selectCertType = (): AxiosPromise<CertTypeVO[]> => {
  return request({
    url: '/business/cert/certType',
    method: 'get'
  });
};

export const getCert = (id: string | number): AxiosPromise<CertVO> => {
  return request({
    url: '/business/cert/' + id,
    method: 'get'
  });
};

export const getCertJson = (id: string | number): AxiosPromise<CertVO> => {
  return request({
    url: '/business/cert/json/' + id,
    method: 'get'
  });
};

export const addCert = (data: CertForm) => {
  return request({
    url: '/business/cert',
    method: 'post',
    data
  });
};

export const updateCert = (data: CertForm) => {
  return request({
    url: '/business/cert',
    method: 'put',
    data
  });
};

export const delCert = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/cert/' + id,
    method: 'delete'
  });
};
