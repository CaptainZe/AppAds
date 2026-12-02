import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface NoticeVideoVO {
  id?: string | number;
  type?: number;
  packageId?: string;
  imageUrl?: string;
  orgImageUrl?: string;
  url?: string;
  orderNum?: number;
  status?: number;
  updateTime?: number;
  createTime?: number;
}

export interface NoticeVideoForm extends BaseEntity {
  id?: string | number;
  type?: number;
  packageId?: string;
  imageUrl?: string;
  orgImageUrl?: string;
  url?: string;
  orderNum?: number;
  status?: number;
}

export interface NoticeVideoQuery extends PageQuery {
  packageId?: string;
  type?: number;
  status?: number;
  params?: any;
}

export const listNoticeVideo = (query?: NoticeVideoQuery): AxiosPromise<NoticeVideoVO[]> => {
  return request({
    url: '/business/noticeVideo/list',
    method: 'get',
    params: query
  });
};

export const getNoticeVideo = (id: string | number): AxiosPromise<NoticeVideoVO> => {
  return request({
    url: '/business/noticeVideo/' + id,
    method: 'get'
  });
};

export const getNoticeVideoJson = (id: string | number): AxiosPromise<NoticeVideoVO> => {
  return request({
    url: '/business/noticeVideo/json/' + id,
    method: 'get'
  });
};

export const addNoticeVideo = (data: NoticeVideoForm) => {
  return request({
    url: '/business/noticeVideo',
    method: 'post',
    data
  });
};

export const updateNoticeVideo = (data: NoticeVideoForm) => {
  return request({
    url: '/business/noticeVideo',
    method: 'put',
    data
  });
};

export const delNoticeVideo = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/noticeVideo/' + id,
    method: 'delete'
  });
};
