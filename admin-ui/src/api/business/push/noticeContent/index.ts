import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface NoticeContentVO {
  id?: string | number;
  packageId?: string;
  type?: number;
  title?: string;
  body?: string;
  image?: string;
  status?: number;
  updateTime?: number;
  createTime?: number;
}

export interface NoticeContentForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  type?: number;
  title?: string;
  body?: string;
  image?: string;
  status?: number;
}

export interface NoticeContentQuery extends PageQuery {
  packageId?: string;
  type?: number;
  status?: number;
  params?: any;
}

export const listNoticeContent = (query?: NoticeContentQuery): AxiosPromise<NoticeContentVO[]> => {
  return request({
    url: '/business/noticeContent/list',
    method: 'get',
    params: query
  });
};

export const getNoticeContent = (id: string | number): AxiosPromise<NoticeContentVO> => {
  return request({
    url: '/business/noticeContent/' + id,
    method: 'get'
  });
};

export const getNoticeContentJson = (id: string | number): AxiosPromise<NoticeContentVO> => {
  return request({
    url: '/business/noticeContent/json/' + id,
    method: 'get'
  });
};

export const addNoticeContent = (data: NoticeContentForm) => {
  return request({
    url: '/business/noticeContent',
    method: 'post',
    data
  });
};

export const updateNoticeContent = (data: NoticeContentForm) => {
  return request({
    url: '/business/noticeContent',
    method: 'put',
    data
  });
};

export const delNoticeContent = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/noticeContent/' + id,
    method: 'delete'
  });
};
