<template>
  <div class="text-key-copy-field">
    <el-form-item :label="keyLabel">
      <el-input
        v-model="localTextKey"
        :placeholder="keyPlaceholder"
        :disabled="disabled"
        clearable
        @blur="handleKeyBlur"
      />
    </el-form-item>
    <el-form-item :label="multiLabel">
      <TextMultiLanguage
        v-model="localCopyJson"
        :app-multi-language="appMultiLanguage"
        :show-save-button="showSaveButton && !!localTextKey?.trim()"
        :save-loading="saving"
        :save-button-text="saveButtonText"
        @save="handleSave"
      />
    </el-form-item>
  </div>
</template>

<script setup name="TextKeyCopyField" lang="ts">
import { computed, ref } from 'vue';
import TextMultiLanguage from '@/components/TextMultiLanguage/index.vue';
import { extractCopyPayload, normalizeCopyJson } from '@/utils/copyJson';

interface DictItem {
  value: string | number;
  label: string;
}

export interface CopyPayload {
  textKey: string;
  textContent: string;
}

const props = withDefaults(
  defineProps<{
    label: string;
    textKey?: string;
    modelValue?: string;
    appMultiLanguage: DictItem[];
    loadCopy: (textKey: string) => Promise<unknown>;
    saveCopy: (payload: CopyPayload) => Promise<unknown>;
    showSaveButton?: boolean;
    saveButtonText?: string;
    disabled?: boolean;
    keyPlaceholder?: string;
  }>(),
  {
    textKey: '',
    modelValue: '{}',
    showSaveButton: true,
    saveButtonText: '更新文案',
    disabled: false,
    keyPlaceholder: '请输入文案key'
  }
);

const emit = defineEmits<{
  (e: 'update:textKey', value: string): void;
  (e: 'update:modelValue', value: string): void;
  (e: 'loaded', value: string): void;
  (e: 'saved'): void;
}>();

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const saving = ref(false);

const keyLabel = computed(() => `${props.label}文案key`);
const multiLabel = computed(() => `${props.label}多语言`);

const defaultLangKey = computed(() => String(props.appMultiLanguage?.[0]?.value ?? 'default'));

const localTextKey = computed({
  get: () => props.textKey ?? '',
  set: (value: string) => emit('update:textKey', value)
});

const localCopyJson = computed({
  get: () => props.modelValue ?? '{}',
  set: (value: string) => emit('update:modelValue', value)
});

const handleKeyBlur = async () => {
  const key = localTextKey.value?.trim();
  if (!key) {
    emit('update:modelValue', '{}');
    return;
  }
  try {
    const res = await props.loadCopy(key);
    const json = normalizeCopyJson(extractCopyPayload(res), defaultLangKey.value);
    emit('update:modelValue', json);
    emit('loaded', json);
  } catch {
    emit('update:modelValue', '{}');
  }
};

const handleSave = async () => {
  const key = localTextKey.value?.trim();
  if (!key) {
    proxy?.$modal.msgWarning('文案key不能为空');
    return;
  }
  saving.value = true;
  try {
    await props.saveCopy({
      textKey: key,
      textContent: localCopyJson.value || '{}'
    });
    proxy?.$modal.msgSuccess('文案更新成功');
    emit('saved');
  } finally {
    saving.value = false;
  }
};

const reset = () => {
  emit('update:textKey', '');
  emit('update:modelValue', '{}');
};

defineExpose({ reset });
</script>

<style scoped>
.text-key-copy-field {
  width: 100%;
}
</style>
