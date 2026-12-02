import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface PackageConfigVO {
  id: string | number;
  platform: number;
  packageName: string;
  packageId: string | number;
  packageAlias: string;
  defaultCountry: string;
  country: string;
  serverKey: string;
  dataId: string | number;
  dataKey: string;
  dataUrl: string;
  gcsDomain: string;
  pushCertKey?: string;
  apnsTeamId?: string;
  apnsBundleId?: string;
  apnsKeyId?: string;
  status: number;
  createTime?: number;
  updateTime?: number;
}

export interface PackageConfigForm extends BaseEntity {
  id?: string | number;
  platform?: number;
  packageName?: string;
  packageId?: string | number;
  packageAlias?: string;
  defaultCountry?: string;
  country?: string | string[];
  serverKey?: string;
  dataId?: string | number;
  dataKey?: string;
  dataUrl?: string;
  gcsDomain?: string;
  pushCertKey?: string;
  apnsTeamId?: string;
  apnsBundleId?: string;
  apnsKeyId?: string;
  status?: number;
}

export interface PackageConfigQuery extends PageQuery {
  platform?: number;
  packageName?: string;
  packageId?: string | number;
  params?: any;
}

export interface PackageConfigKeyVO {
  serverKey: string;
}

export const listPackageConfig = (query?: PackageConfigQuery): AxiosPromise<PackageConfigVO[]> => {
  return request({
    url: '/business/packageConfig/list',
    method: 'get',
    params: query
  });
};

export const selectPackageConfig = (): AxiosPromise<PackageConfigVO[]> => {
  return request({
    url: '/business/packageConfig/select',
    method: 'get'
  });
};

export const selectPackageConfigWithAll = (): AxiosPromise<PackageConfigVO[]> => {
  return request({
    url: '/business/packageConfig/selectWithAll',
    method: 'get'
  });
};

export const getPackageConfig = (id: string | number): AxiosPromise<PackageConfigVO> => {
  return request({
    url: '/business/packageConfig/' + id,
    method: 'get'
  });
};

export const getPackageConfigKey = (): AxiosPromise<PackageConfigKeyVO> => {
  return request({
    url: '/business/packageConfig/key',
    method: 'get'
  });
};

export const getPackageConfigJson = (id: string | number): AxiosPromise<PackageConfigVO> => {
  return request({
    url: '/business/packageConfig/json/' + id,
    method: 'get'
  });
};

export const addPackageConfig = (data: PackageConfigForm) => {
  return request({
    url: '/business/packageConfig',
    method: 'post',
    data: data
  });
};

export const updatePackageConfig = (data: PackageConfigForm) => {
  return request({
    url: '/business/packageConfig',
    method: 'put',
    data: data
  });
};

export const delPackageConfig = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/packageConfig/' + id,
    method: 'delete'
  });
};
