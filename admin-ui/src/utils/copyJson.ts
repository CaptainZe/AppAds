export const extractCopyPayload = (res: unknown): unknown => {
  if (res == null) {
    return null;
  }
  if (typeof res === 'string') {
    return res;
  }
  if (typeof res === 'object') {
    const payload = res as { data?: unknown; msg?: string };
    if (payload.data != null && payload.data !== '') {
      return payload.data;
    }
    if (typeof payload.msg === 'string' && payload.msg.trim().startsWith('{')) {
      return payload.msg;
    }
  }
  return res;
};

/** 去掉空语言 key，避免 {"en":"","kr":""} 进库 */
export const compactMultiLangMap = (map: Record<string, unknown>): Record<string, string> => {
  const out: Record<string, string> = {};
  for (const [key, value] of Object.entries(map || {})) {
    if (value == null) {
      continue;
    }
    const text = String(value).trim();
    if (!text) {
      continue;
    }
    out[key] = String(value);
  }
  return out;
};

export const normalizeCopyJson = (value: unknown, defaultLangKey = 'default'): string => {
  if (value == null || value === '') {
    return '{}';
  }
  if (typeof value === 'string') {
    const trimmed = value.trim();
    if (!trimmed) {
      return '{}';
    }
    try {
      const parsed = JSON.parse(trimmed);
      if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) {
        return JSON.stringify(compactMultiLangMap(parsed as Record<string, unknown>));
      }
      return trimmed;
    } catch {
      return JSON.stringify({ [defaultLangKey]: trimmed });
    }
  }
  if (typeof value === 'object' && !Array.isArray(value)) {
    return JSON.stringify(compactMultiLangMap(value as Record<string, unknown>));
  }
  return '{}';
};

/**
 * 列表展示：优先 prefer（默认 zh_CN），没有再用 fallback（default），再任意非空
 */
export const displayMultiLangText = (
  json?: string | null,
  prefer = 'zh_CN',
  fallback = 'default'
): string => {
  if (json == null || json === '') {
    return '';
  }
  let map: Record<string, unknown>;
  try {
    const parsed = typeof json === 'string' ? JSON.parse(json) : json;
    if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
      return String(json);
    }
    map = parsed as Record<string, unknown>;
  } catch {
    return String(json);
  }
  const pick = (key: string) => {
    const v = map[key];
    if (v == null) {
      return '';
    }
    const s = String(v).trim();
    return s;
  };
  const preferred = pick(prefer);
  if (preferred) {
    return preferred;
  }
  const def = pick(fallback);
  if (def) {
    return def;
  }
  for (const value of Object.values(map)) {
    if (value == null) {
      continue;
    }
    const s = String(value).trim();
    if (s) {
      return s;
    }
  }
  return '';
};
