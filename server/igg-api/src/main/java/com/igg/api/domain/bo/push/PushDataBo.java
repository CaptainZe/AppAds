package com.igg.api.domain.bo.push;

import lombok.Data;

import java.util.List;

/**
 * 客户端拉取推送素材请求
 */
@Data
public class PushDataBo {

    /** 场景：1解锁 2Home；空则按 0 */
    private Integer scene;

    private List<String> filterCopyIds;

    private List<String> filterVideoIds;

    public void normalize() {
        if (scene == null) {
            scene = 0;
        }
    }
}
