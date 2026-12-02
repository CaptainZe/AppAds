import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface ShortcutBookmarkVO {
  id?: string | number;
  packageId?: string;
  name?: string;
  iconUrl?: string;
  url?: string;
  description?: string;
  orderNum?: number;
  status?: number;
  updateTime?: number;
  createTime?: number;
}

export interface ShortcutBookmarkForm extends BaseEntity {
  id?: string | number;
  packageId?: string;
  name?: string;
  iconUrl?: string;
  url?: string;
  description?: string;
  orderNum?: number;
  status?: number;
}

export interface ShortcutBookmarkQuery extends PageQuery {
  packageId?: string;
  name?: string;
  status?: number;
  params?: any;
}

export const listShortcutBookmark = (query?: ShortcutBookmarkQuery): AxiosPromise<ShortcutBookmarkVO[]> => {
  return request({
    url: '/business/shortcutBookmark/list',
    method: 'get',
    params: query
  });
};

export const getShortcutBookmark = (id: string | number): AxiosPromise<ShortcutBookmarkVO> => {
  return request({
    url: '/business/shortcutBookmark/' + id,
    method: 'get'
  });
};

export const getShortcutBookmarkJson = (id: string | number): AxiosPromise<ShortcutBookmarkVO> => {
  return request({
    url: '/business/shortcutBookmark/json/' + id,
    method: 'get'
  });
};

export const addShortcutBookmark = (data: ShortcutBookmarkForm) => {
  return request({
    url: '/business/shortcutBookmark',
    method: 'post',
    data
  });
};

export const updateShortcutBookmark = (data: ShortcutBookmarkForm) => {
  return request({
    url: '/business/shortcutBookmark',
    method: 'put',
    data
  });
};

export const delShortcutBookmark = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/shortcutBookmark/' + id,
    method: 'delete'
  });
};
