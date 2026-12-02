package com.igg.api.domain.vo.push;

import com.igg.mybatis.domain.push.NoticeConf;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 业务推送事件（入事件队列后由消费线程 doPush）
 */
@Data
public class NoticeEventVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private NoticeConf noticeConf;
    private Integer createTime;
    private Long popTime;
}
