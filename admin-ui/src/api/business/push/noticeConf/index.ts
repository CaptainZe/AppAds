import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface NoticeConfVO {
  id?: string | number;
  packageId?: string;
  minVersion?: number;
  maxVersion?: number;
  triggerTime?: number;
  /** 触发时间槽位 0～5（由 triggerTime 回显） */
  triggerTimeSlot?: number;
  status?: number;
  sendInterval?: number;
  pushDataType?: number;
  noticeType?: number;
  assignHours?: string;
  beginHour?: number;
  endHour?: number;
  updateTime?: number;
  createTime?: number;
}

export interface NoticeConfForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  minVersion?: number;
  maxVersion?: number;
  /** 提交槽位 0～5；后端落库为区间内随机秒 */
  triggerTimeSlot?: number;
  status?: number;
  sendInterval?: number;
  pushDataType?: number;
  noticeType?: number;
  assignHours?: string;
  beginHour?: number;
  endHour?: number;
}

export interface NoticeConfQuery extends PageQuery {
  packageId?: string;
  status?: number;
  pushDataType?: number;
  params?: any;
}

export const listNoticeConf = (query?: NoticeConfQuery): AxiosPromise<NoticeConfVO[]> => {
  return request({
    url: '/business/noticeConf/list',
    method: 'get',
    params: query
  });
};

export const getNoticeConf = (id: string | number): AxiosPromise<NoticeConfVO> => {
  return request({
    url: '/business/noticeConf/' + id,
    method: 'get'
  });
};

export const getNoticeConfJson = (id: string | number): AxiosPromise<NoticeConfVO> => {
  return request({
    url: '/business/noticeConf/json/' + id,
    method: 'get'
  });
};

export const addNoticeConf = (data: NoticeConfForm) => {
  return request({
    url: '/business/noticeConf',
    method: 'post',
    data
  });
};

export const updateNoticeConf = (data: NoticeConfForm) => {
  return request({
    url: '/business/noticeConf',
    method: 'put',
    data
  });
};

export const delNoticeConf = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/noticeConf/' + id,
    method: 'delete'
  });
};
