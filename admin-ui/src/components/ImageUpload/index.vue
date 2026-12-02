<template>
  <div class="component-upload-image">
    <el-upload
      ref="imageUploadRef"
      :multiple="limit > 1"
      :action="uploadImgUrl"
      list-type="picture-card"
      :on-success="handleUploadSuccess"
      :before-upload="handleBeforeUpload"
      :limit="limit"
      :accept="fileAccept"
      :on-error="handleUploadError"
      :on-exceed="handleExceed"
      :before-remove="handleDelete"
      :show-file-list="true"
      :headers="headers"
      :file-list="fileList"
      :on-preview="handlePictureCardPreview"
      :class="{ hide: fileList.length >= limit }"
    >
      <el-icon class="avatar-uploader-icon">
        <plus />
      </el-icon>
    </el-upload>
    <!-- 上传提示 -->
    <div v-if="showTip" class="el-upload__tip">
      请上传
      <template v-if="fileSize">
        大小不超过 <b style="color: #f56c6c">{{ fileSize }}MB</b>
      </template>
      <template v-if="fileType">
        格式为 <b style="color: #f56c6c">{{ fileType.join('/') }}</b>
      </template>
      的文件
    </div>

    <el-dialog v-model="dialogVisible" title="预览" width="800px" append-to-body>
      <img :src="dialogImageUrl" style="display: block; max-width: 100%; margin: 0 auto" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {propTypes} from '@/utils/propTypes';
import {globalHeaders} from '@/utils/request';
import {compressAccurately} from 'image-conversion';
import {HttpStatus} from '@/enums/RespEnum';

interface UploadProps {
  modelValue: string | string[];
  limit?: number;
  fileSize?: number;
  fileType?: string[];
  isShowTip?: boolean;
  compressSupport?: boolean;
  compressTargetSize?: number;
}

const props = withDefaults(defineProps<UploadProps>(), {
  modelValue: () => [],
  limit: 5,
  fileSize: 5,
  fileType: () => ['png', 'jpg', 'jpeg', 'webp'],
  isShowTip: true,
  compressSupport: false,
  compressTargetSize: 300
});

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const emit = defineEmits(['update:modelValue']);
const number = ref(0);
const uploadList = ref<string[]>([]);
const dialogImageUrl = ref('');
const dialogVisible = ref(false);

const baseUrl = import.meta.env.VITE_APP_BASE_API;
const uploadImgUrl = ref(baseUrl + '/resource/oss/upload'); // 上传的图片服务器地址
const headers = ref(globalHeaders());

const fileList = ref<any[]>([]);
const showTip = computed(() => props.isShowTip && (props.fileType || props.fileSize));

const imageUploadRef = ref<ElUploadInstance>();

// 监听 fileType 变化，更新 fileAccept
const fileAccept = computed(() => props.fileType.map((type) => `.${type}`).join(','));

// 生成唯一的文件名（使用时间戳避免重复）
const generateUniqueName = (url: string) => {
  return `${url}_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;
};

// 存储原始值的类型，用于决定输出格式
const originalValueType = ref<'string' | 'array'>('array');

watch(
  () => props.modelValue,
  (val: string | string[]) => {
    if (val) {
      // 首先将值转为数组
      let urls: string[] = [];
      
      if (Array.isArray(val)) {
        urls = val;
        originalValueType.value = 'array';
      } else if (typeof val === 'string') {
        // 如果是逗号分隔的字符串，拆分成数组
        urls = val.split(',').filter(url => url.trim());
        originalValueType.value = 'string';
      }
      
      // 将 URL 数组转为 ElUpload 需要的格式
      fileList.value = urls.map((url, index) => ({
        name: generateUniqueName(url),
        url: url
      }));
    } else {
      fileList.value = [];
      // 根据原始值设置默认类型
      originalValueType.value = Array.isArray(props.modelValue) ? 'array' : 'string';
    }
  },
  { deep: true, immediate: true }
);

/** 上传前loading加载 */
const handleBeforeUpload = (file: any) => {
  let isImg = false;
  if (props.fileType.length) {
    let fileExtension = '';
    if (file.name.lastIndexOf('.') > -1) {
      fileExtension = file.name.slice(file.name.lastIndexOf('.') + 1);
    }
    isImg = props.fileType.some((type: any) => {
      if (file.type.indexOf(type) > -1) return true;
      if (fileExtension && fileExtension.indexOf(type) > -1) return true;
      return false;
    });
  } else {
    isImg = file.type.indexOf('image') > -1;
  }
  if (!isImg) {
    proxy?.$modal.msgError(`文件格式不正确, 请上传${props.fileType.join('/')}图片格式文件!`);
    return false;
  }
  if (file.name.includes(',')) {
    proxy?.$modal.msgError('文件名不正确，不能包含英文逗号!');
    return false;
  }
  if (props.fileSize) {
    const isLt = file.size / 1024 / 1024 < props.fileSize;
    if (!isLt) {
      proxy?.$modal.msgError(`上传头像图片大小不能超过 ${props.fileSize} MB!`);
      return false;
    }
  }
  
  // 检查是否超过限制
  if (fileList.value.length + number.value >= props.limit) {
    proxy?.$modal.msgError(`上传文件数量不能超过 ${props.limit} 个!`);
    return false;
  }

  //压缩图片，开启压缩并且大于指定的压缩大小时才压缩
  if (props.compressSupport && file.size / 1024 > props.compressTargetSize) {
    proxy?.$modal.loading('正在上传图片，请稍候...');
    number.value++;
    return compressAccurately(file, props.compressTargetSize);
  } else {
    proxy?.$modal.loading('正在上传图片，请稍候...');
    number.value++;
  }
};

// 文件个数超出
const handleExceed = () => {
  proxy?.$modal.msgError(`上传文件数量不能超过 ${props.limit} 个!`);
};

// 上传成功回调
const handleUploadSuccess = (res: any, file: UploadFile) => {
  if (res.code === HttpStatus.SUCCESS) {
    // 只存储 URL
    uploadList.value.push(res.data.url);
    uploadedSuccessfully();
  } else {
    number.value--;
    proxy?.$modal.closeLoading();
    proxy?.$modal.msgError(res.msg);
    imageUploadRef.value?.handleRemove(file);
    uploadedSuccessfully();
  }
};

// 删除图片
const handleDelete = (file: UploadFile) => {
  // 从 fileList 中移除
  const index = fileList.value.findIndex(f => f.name === file.name);
  if (index > -1) {
    fileList.value.splice(index, 1);
    // 更新 modelValue
    updateModelValue();
  }
  return true;
};

// 上传结束处理
const uploadedSuccessfully = () => {
  if (number.value > 0 && uploadList.value.length === number.value) {
    // 将新上传的 URL 转为 ElUpload 格式并添加到 fileList
    const newFiles = uploadList.value.map(url => ({
      name: generateUniqueName(url),
      url: url
    }));
    
    // 合并已有图片和新上传的图片
    fileList.value = [...fileList.value, ...newFiles];
    
    // 更新 modelValue
    updateModelValue();
    
    // 重置状态
    uploadList.value = [];
    number.value = 0;
    proxy?.$modal.closeLoading();
  }
};

// 更新 modelValue
const updateModelValue = () => {
  // 从 fileList 中提取所有 URL，过滤掉空值
  const urls = fileList.value
    .map(item => item.url)
    .filter(url => url && url.trim());
  
  // 根据 limit 的值决定输出格式
  let outputValue: string | string[];
  
  if (props.limit === 1) {
    // 当 limit=1 时，始终返回单个字符串（第一个URL或空字符串）
    outputValue = urls.length > 0 ? urls[0] : '';
  } else if (originalValueType.value === 'string') {
    // 如果是字符串类型，返回逗号分隔的字符串
    outputValue = urls.join(',');
  } else {
    // 如果是数组类型，返回数组
    outputValue = urls;
  }
  
  // 发出更新事件
  emit('update:modelValue', outputValue);
};

// 上传失败
const handleUploadError = () => {
  proxy?.$modal.msgError('上传图片失败');
  proxy?.$modal.closeLoading();
  number.value = 0;
  uploadList.value = [];
};

// 预览
const handlePictureCardPreview = (file: any) => {
  dialogImageUrl.value = file.url;
  dialogVisible.value = true;
};

// 清空已上传的文件列表
const clearFiles = () => {
  fileList.value = [];
  uploadList.value = [];
  number.value = 0;
  
  // 根据 limit 决定返回格式
  if (props.limit === 1) {
    emit('update:modelValue', '');
  } else if (originalValueType.value === 'string') {
    emit('update:modelValue', '');
  } else {
    emit('update:modelValue', []);
  }
};

// 设置文件列表
const setFileList = (urls: string | string[]) => {
  // 处理输入参数，统一转为数组
  let urlArray: string[] = [];
  
  if (Array.isArray(urls)) {
    urlArray = urls;
    originalValueType.value = 'array';
  } else if (typeof urls === 'string') {
    urlArray = urls.split(',').filter(url => url.trim());
    originalValueType.value = 'string';
  }
  
  fileList.value = urlArray.map(url => ({
    name: generateUniqueName(url),
    url: url
  }));
  updateModelValue();
};

// 暴露方法给父组件
defineExpose({
  clearFiles,
  setFileList
});
</script>

<style lang="scss" scoped>
// .el-upload--picture-card 控制加号部分
:deep(.hide .el-upload--picture-card) {
  display: none;
}
</style>