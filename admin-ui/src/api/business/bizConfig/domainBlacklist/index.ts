import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface DomainBlacklistVO {
  id?: string | number;
  domain?: string;
  name?: string;
  updateTime?: number;
  createTime?: number;
}

export interface DomainBlacklistForm extends BaseEntity {
  id?: string | number;
  domain?: string;
  name?: string;
}

export interface DomainBlacklistQuery extends PageQuery {
  domain?: string;
  name?: string;
  params?: any;
}

export const listDomainBlacklist = (query?: DomainBlacklistQuery): AxiosPromise<DomainBlacklistVO[]> => {
  return request({
    url: '/business/domainBlacklist/list',
    method: 'get',
    params: query
  });
};

export const getDomainBlacklist = (id: string | number): AxiosPromise<DomainBlacklistVO> => {
  return request({
    url: '/business/domainBlacklist/' + id,
    method: 'get'
  });
};

export const getDomainBlacklistJson = (id: string | number): AxiosPromise<DomainBlacklistVO> => {
  return request({
    url: '/business/domainBlacklist/json/' + id,
    method: 'get'
  });
};

export const addDomainBlacklist = (data: DomainBlacklistForm) => {
  return request({
    url: '/business/domainBlacklist',
    method: 'post',
    data
  });
};

export const updateDomainBlacklist = (data: DomainBlacklistForm) => {
  return request({
    url: '/business/domainBlacklist',
    method: 'put',
    data
  });
};

export const delDomainBlacklist = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/domainBlacklist/' + id,
    method: 'delete'
  });
};
