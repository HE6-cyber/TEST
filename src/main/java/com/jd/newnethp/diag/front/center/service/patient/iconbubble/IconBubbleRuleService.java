package com.jd.newnethp.diag.front.center.service.patient.iconbubble;

import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.IconBubbleInfo;

/**
 * @author zhuping32
 * @version 1.0.0
 * @Description icon汽泡规则服务
 * @createTime 2022年05月11日 15:23:00
 */
public interface IconBubbleRuleService {

    void replaceBubbleInfo(IconBubbleInfo iconBubbleInfo, String userPin, String tenantType);
}
