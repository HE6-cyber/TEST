package com.jd.newnethp.diag.front.center.service.patient.ant;


import com.jd.hub.export.dto.WechatTemplateSubscribeDTO;
import com.jd.hub.export.param.OpenidReplaceParam;
import com.jd.hub.export.param.SearchTemplateSubParam;

import java.util.List;

/**
 * 微信服务rpc
 *
 * @author xuheng21
 * @date 2019-12-10 17:01
 */
public interface WxServiceRpc {

    /**
     * 通过pin、appId换取openId
     *
     * @param appId 微信appid
     * @param pin 京东pin
     * @return 微信openId
     */
    String getOpenIdByPin(String appId, String pin);

    /**
     * 通过openId、appId换取pin
     *
     * @param appId 微信appId
     * @param openId 微信openId
     * @return pin
     */
    String getPinByOpenId(String appId, String openId);

    /**
     * 更新openId
     * @param openidReplaceParam
     * @return
     */
    Boolean updateOpenId(OpenidReplaceParam openidReplaceParam);

    /**
     * 查询微信模板订阅关系
     * @param searchTemplateSubParam
     * @return
     */
    List<WechatTemplateSubscribeDTO> findWechatTemplateSub(SearchTemplateSubParam searchTemplateSubParam);

    /**
     *微信订阅操作记录
     *@param wechatTemplateSubscribeDTO
     */
    Boolean addWeChatTemplateSub(WechatTemplateSubscribeDTO wechatTemplateSubscribeDTO);
}
