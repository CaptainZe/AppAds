import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface AdsUserControlVO {
  id?: string | number;
  packageId?: string;
  threshold?: number;
  testUserIds?: string;
  forceUserIds?: string;
  forceUserType?: number;
  dpForceDeviceIds?: string;
  status?: number;
  updateTime?: number;
  createTime?: number;
}

export interface AdsUserControlForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  threshold?: number;
  testUserIds?: string;
  forceUserIds?: string;
  forceUserType?: number;
  dpForceDeviceIds?: string;
  status?: number;
}

export interface AdsUserControlQuery extends PageQuery {
  packageId?: string;
  status?: number;
  params?: any;
}

export const listAdsUserControl = (query?: AdsUserControlQuery): AxiosPromise<AdsUserControlVO[]> => {
  return request({
    url: '/business/adsUserControl/list',
    method: 'get',
    params: query
  });
};

export const getAdsUserControl = (id: string | number): AxiosPromise<AdsUserControlVO> => {
  return request({
    url: '/business/adsUserControl/' + id,
    method: 'get'
  });
};

export const getAdsUserControlJson = (id: string | number): AxiosPromise<AdsUserControlVO> => {
  return request({
    url: '/business/adsUserControl/json/' + id,
    method: 'get'
  });
};

export const addAdsUserControl = (data: AdsUserControlForm) => {
  return request({
    url: '/business/adsUserControl',
    method: 'post',
    data
  });
};

export const updateAdsUserControl = (data: AdsUserControlForm) => {
  return request({
    url: '/business/adsUserControl',
    method: 'put',
    data
  });
};

export const delAdsUserControl = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/adsUserControl/' + id,
    method: 'delete'
  });
};

export interface AdsRedisMarkVersionVO {
  appVersion?: string;
  size?: number;
}

export interface AdsRedisMarkVO {
  id?: string | number;
  packageId?: string;
  packageName?: string;
  packageSize?: number;
  versions?: AdsRedisMarkVersionVO[];
}

export const getAdsRedisMark = (id: string | number): AxiosPromise<AdsRedisMarkVO> => {
  return request({
    url: '/business/adsUserControl/redisMark/' + id,
    method: 'get'
  });
};

export const clearAdsRedisPackageMark = (id: string | number) => {
  return request({
    url: '/business/adsUserControl/redisMark/package/' + id,
    method: 'delete'
  });
};

export const clearAdsRedisPackageVersionMark = (id: string | number, appVersion: string) => {
  return request({
    url: '/business/adsUserControl/redisMark/version/' + id,
    method: 'delete',
    params: { appVersion }
  });
};
