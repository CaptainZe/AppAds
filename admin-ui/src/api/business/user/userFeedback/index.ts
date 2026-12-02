import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface UserFeedbackVO {
  id: string | number;
  userId: string | number;
  packageId: string;
  packageName?: string;
  platform: number;
  appVersion: number;
  osVersion: string;
  deviceModel: string;
  ip: string;
  appLang: string;
  country: string;
  email: string;
  content: string;
  files: string;
  createTime: number;
}

export interface UserFeedbackQuery extends PageQuery {
  userId?: string | number;
  packageId?: string;
  content?: string;
  platform?: number;
  params?: any;
}

export const listUserFeedback = (query?: UserFeedbackQuery): AxiosPromise<UserFeedbackVO[]> => {
  return request({
    url: '/business/userFeedback/list',
    method: 'get',
    params: query
  });
};

export const getUserFeedback = (id: string | number): AxiosPromise<UserFeedbackVO> => {
  return request({
    url: '/business/userFeedback/' + id,
    method: 'get'
  });
};

export const getUserFeedbackJson = (id: string | number): AxiosPromise<UserFeedbackVO> => {
  return request({
    url: '/business/userFeedback/json/' + id,
    method: 'get'
  });
};
