import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface NoticeUserConfVO {
  id?: string | number;
  packageId?: string;
  minVersion?: number;
  activeDays?: number;
  status?: number;
  updateTime?: number;
  createTime?: number;
}

export interface NoticeUserConfForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  minVersion?: number;
  activeDays?: number;
  status?: number;
}

export interface NoticeUserConfQuery extends PageQuery {
  packageId?: string;
  status?: number;
  params?: any;
}

export const listNoticeUserConf = (query?: NoticeUserConfQuery): AxiosPromise<NoticeUserConfVO[]> => {
  return request({
    url: '/business/noticeUserConf/list',
    method: 'get',
    params: query
  });
};

export const getNoticeUserConf = (id: string | number): AxiosPromise<NoticeUserConfVO> => {
  return request({
    url: '/business/noticeUserConf/' + id,
    method: 'get'
  });
};

export const getNoticeUserConfJson = (id: string | number): AxiosPromise<NoticeUserConfVO> => {
  return request({
    url: '/business/noticeUserConf/json/' + id,
    method: 'get'
  });
};

export const addNoticeUserConf = (data: NoticeUserConfForm) => {
  return request({
    url: '/business/noticeUserConf',
    method: 'post',
    data
  });
};

export const updateNoticeUserConf = (data: NoticeUserConfForm) => {
  return request({
    url: '/business/noticeUserConf',
    method: 'put',
    data
  });
};

export const delNoticeUserConf = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/noticeUserConf/' + id,
    method: 'delete'
  });
};
