package com.jd.newnethp.diag.front.center.service.messageframe.service;

import java.util.List;

/**
 * 选择发送微信公众号服务
 * @author songyuntong1
 * @date 2022-09-15 15:19
 */
public interface WechatNoticeSelectService {
    /**
     * 根据userPin查询需要通知的公众号
     * @param userPin
     * @return
     */
    List<String> getNoticeAppIds(String userPin, String groupId);

}
