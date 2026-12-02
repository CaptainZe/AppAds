import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface PushToolResult {
  action?: string;
  packageId?: string;
  userId?: number;
  count?: number;
  message?: string;
}

export interface PushToolUserQueueItem {
  packageId?: string;
  packageAlias?: string;
  length?: number;
}

export interface PushToolQueue {
  noticeEventLen?: number;
  pushMessageLen?: number;
  userQueues?: PushToolUserQueueItem[];
}

export const refreshUserCache = (packageId: string): AxiosPromise<PushToolResult> => {
  return request({
    url: '/business/pushTool/refreshUserCache',
    method: 'post',
    data: { packageId }
  });
};

export const testPush = (data: {
  userId: number | string;
  pushDataType: number | string;
  noticeType?: number | string;
}): AxiosPromise<PushToolResult> => {
  return request({
    url: '/business/pushTool/testPush',
    method: 'post',
    data
  });
};

export const queueLen = (): AxiosPromise<PushToolQueue> => {
  return request({
    url: '/business/pushTool/queueLen',
    method: 'get'
  });
};
