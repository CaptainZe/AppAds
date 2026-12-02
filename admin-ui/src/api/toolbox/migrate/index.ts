import request from '@/utils/request';
import { AxiosPromise } from 'axios';

/** 导入 VD 推送文案 JSON（有图则转存；失败整条跳过） */
export const importVdNoticeContent = (packageId: string, file: File): AxiosPromise<string> => {
  const form = new FormData();
  form.append('file', file);
  form.append('packageId', packageId);
  return request({
    url: '/toolbox/migrate/noticeContent',
    method: 'post',
    data: form,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  });
};

/** 导入 VD 推送视频 JSON（封面转存写 image_url、不写 org；失败整条跳过） */
export const importVdNoticeVideo = (packageId: string, file: File): AxiosPromise<string> => {
  const form = new FormData();
  form.append('file', file);
  form.append('packageId', packageId);
  return request({
    url: '/toolbox/migrate/noticeVideo',
    method: 'post',
    data: form,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  });
};

/** 异步封面压缩（非转存） */
export const compressNoticeVideoImage = (assignId?: string | number) => {
  return request({
    url: '/toolbox/migrate/compressImage',
    method: 'post',
    data: assignId != null && assignId !== '' ? { assignId } : {}
  });
};
