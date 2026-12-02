import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface UserVO {
  id: string | number;
  userType: number;
  accountType: number;
  deviceId?: string;
  packageName: string;
  packageId?: string;
  platform: number;
  joinIp: string;
  lastIp: string;
  joinCountry: string;
  lastCountry: string;
  city: string;
  joinTime: number;
  lastTime?: number;
  appLang?: string;
  sysLang: string;
  appVersion: string;
  sysVersion: string;
  versionName: string;
  deviceModel?: string;
  channel?: string;
  guid?: string;
  lat?: string;
  lon?: string;
  timeZone: string;
  fcmToken?: string;
  accountId?: string;
  haveToken?: number;
}

export interface UserForm extends BaseEntity {
  id?: string | number;
  userType?: number;
}

export interface UserQuery extends PageQuery {
  id?: string | number;
  userType?: number;
  accountType?: number;
  packageName?: string;
  platform?: number;
  joinCountry?: string;
  lastCountry?: string;
  joinTime?: number;
  lastTime?: number;
  appVersion?: string;
  deviceId?: string;
  haveToken?: number | string;
  fcmToken?: string;
  accountId?: string;
  params?: any;
}

export const listUser = (query?: UserQuery): AxiosPromise<UserVO[]> => {
  return request({
    url: '/bizUser/user/list',
    method: 'get',
    params: query
  });
};

export const getUser = (id: string | number): AxiosPromise<UserVO> => {
  return request({
    url: '/bizUser/user/' + id,
    method: 'get'
  });
};

export const getUserJson = (id: string | number): AxiosPromise<UserVO> => {
  return request({
    url: '/bizUser/user/json/' + id,
    method: 'get'
  });
};

export const updateUser = (data: UserForm) => {
  return request({
    url: '/bizUser/user',
    method: 'put',
    data: data
  });
};
