package com.jd.newnethp.diag.front.center.service.patient.iconbubble;

import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.DiagnoseBubble;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.PitIconBubble;

import java.util.List;

/**
 * @author zhuping32
 * @version 1.0.0
 * @Description icon 汽泡服务
 * @createTime 2022年05月11日 14:33:00
 */
public interface IconBubbleService {

    /**
     * 获取坑位icon汽泡列表
     * @param userPin
     * @return
     */
    List<PitIconBubble> getHomePagePitIconBubble(String userPin, String tenantType, String channel, String page);

    DiagnoseBubble getDiagnoseBubble(String userPin, String pageId);

}
