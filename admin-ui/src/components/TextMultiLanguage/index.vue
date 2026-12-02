<template>
    <!-- 🔥 移除 el-form-item，只保留核心交互部分 -->
    <div class="text-multi-language">
      <el-radio-group v-model="textTag" size="large" fill="#6cf">
        <el-radio-button 
          v-for="dict in appMultiLanguage" 
          :key="dict.value" 
          :label="dict.value"
        >
          {{ dict.label }}
        </el-radio-button>
      </el-radio-group>
      <el-input 
        type="textarea" 
        :rows="5" 
        v-model="currentText" 
        placeholder="请输入多语言内容" 
        class="mt-2"
      />
      <div v-if="showSaveButton" class="copy-save-bar">
        <el-button type="primary" size="small" :loading="saveLoading" @click="emit('save')">
          {{ resolvedSaveButtonText }}
        </el-button>
      </div>
    </div>
  </template>
  
  <script setup name="TextMultiLanguage" lang="ts">
  import { computed, watch, ref, type Ref } from 'vue';
  import { compactMultiLangMap } from '@/utils/copyJson';
  interface DictItem {
    value: string | number;
    label: string;
  }
  
  // Props 设计（和 ImageUpload 组件对齐，更通用）
  const props = defineProps<{
    modelValue: string | Record<string, unknown>;
    appMultiLanguage: DictItem[];
    placeholder?: string;
    showSaveButton?: boolean;
    saveLoading?: boolean;
    saveButtonText?: string;
  }>();
  
  const emit = defineEmits<{
    (e: 'update:modelValue', value: string): void;
    (e: 'save'): void;
  }>();
  
  const resolvedSaveButtonText = computed(() => props.saveButtonText || '更新文案');
  
  // 默认占位符
  const defaultPlaceholder = "请输入内容";
  
  // 内部维护的 Map 数据（自动从 JSON 转换）
  const textList: Ref<Map<string | number, string>> = ref(new Map());
  
  // 选中的语言标签
  const textTag: Ref<string | number> = ref('');

  const pickActiveTag = () => {
    if (!props.appMultiLanguage?.length) {
      return;
    }
    for (const dict of props.appMultiLanguage) {
      const text = textList.value.get(String(dict.value));
      if (text && text.trim()) {
        textTag.value = dict.value;
        return;
      }
    }
    textTag.value = props.appMultiLanguage[0].value;
  };

  const syncTextListFromJson = () => {
    const previousTag = textTag.value;
    try {
      let jsonObj: Record<string, unknown>;
      if (!props.modelValue) {
        textList.value = new Map();
        if (!previousTag) {
          pickActiveTag();
        }
        return;
      }
      if (typeof props.modelValue === 'object') {
        jsonObj = props.modelValue as Record<string, unknown>;
      } else {
        jsonObj = JSON.parse(String(props.modelValue));
      }
      textList.value = new Map(
        Object.entries(jsonObj).map(([k, v]) => [String(k), v == null ? '' : String(v)])
      );
    } catch (e) {
      textList.value = new Map();
    }

    const tagStillValid =
      previousTag !== '' &&
      previousTag != null &&
      props.appMultiLanguage?.some((dict) => String(dict.value) === String(previousTag));

    if (tagStillValid) {
      textTag.value = previousTag;
    } else {
      pickActiveTag();
    }
  };

  watch(
    () => props.appMultiLanguage,
    () => {
      const tagStillValid =
        textTag.value !== '' &&
        textTag.value != null &&
        props.appMultiLanguage?.some((dict) => String(dict.value) === String(textTag.value));
      if (!tagStillValid) {
        pickActiveTag();
      }
    },
    { immediate: true, deep: true }
  );
  
  // 初始化 + 监听 modelValue 变化
  watch(() => props.modelValue, syncTextListFromJson, { immediate: true });
  
  // 当前选中语言的文本（双向绑定）
  const currentText = computed({
    get(): string {
      return textList.value.get(String(textTag.value)) || '';
    },
    set(value: string) {
      const newTextList = new Map(textList.value);
      const next = value ?? '';
      if (!String(next).trim()) {
        newTextList.delete(String(textTag.value));
      } else {
        newTextList.set(String(textTag.value), next);
      }
      textList.value = newTextList;

      // 空语言 key 不写入 JSON
      const jsonStr = JSON.stringify(compactMultiLangMap(Object.fromEntries(textList.value)));
      emit('update:modelValue', jsonStr);
    }
  });
  
  // 重置方法（供父组件调用）
  const reset = () => {
    textList.value = new Map();
    emit('update:modelValue', '{}');
    pickActiveTag();
  };
  
  // 向外暴露方法
  defineExpose({
    reset
  });
  </script>
  
  <style scoped>
  .text-multi-language {
    width: 100%;
  }
  .mt-2 {
    margin-top: 12px;
  }
  .copy-save-bar {
    display: flex;
    justify-content: flex-end;
    margin-top: 8px;
  }
  </style>