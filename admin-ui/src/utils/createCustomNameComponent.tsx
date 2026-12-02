/**
 * 后台返回的路由动态生成 name，解决页面缓存问题。
 * 感谢 @fourteendp
 * 详见 https://github.com/vbenjs/vue-vben-admin/issues/3927
 */
import { Component, defineAsyncComponent, defineComponent, h } from 'vue';

interface Options {
  name?: string;
}

const namedComponentCache = new Map<string, Component>();

export function createCustomNameComponent(loader: () => Promise<any>, options: Options = {}): Component {
  const { name } = options;
  const cacheKey = name || loader.toString();
  const cachedComponent = namedComponentCache.get(cacheKey);
  if (cachedComponent) {
    return cachedComponent;
  }

  const asyncComponent = defineAsyncComponent(async () => {
    try {
      const loadedComponent = await loader();
      return loadedComponent.default || loadedComponent;
    } catch (error) {
      console.error(`Cannot resolve component ${name}, error:`, error);
      throw error;
    }
  });

  const namedComponent = defineComponent({
    name,
    setup() {
      return () => h(asyncComponent);
    }
  });

  namedComponentCache.set(cacheKey, namedComponent);
  return namedComponent;
}