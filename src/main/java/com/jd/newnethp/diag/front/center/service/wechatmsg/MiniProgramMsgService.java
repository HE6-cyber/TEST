package com.jd.newnethp.diag.front.center.service.wechatmsg;

import com.alibaba.fastjson.JSONObject;

/**
 * 微信小程序消息处理
 *
 * @author chenweixu3
 * @date 2021-05-11 11:13
 */
public interface MiniProgramMsgService {

    Boolean miniProgramMsgProcessor(JSONObject jsonObject);

}