package com.jd.newnethp.diag.front.center.service.rpc.wechat;

import com.jd.hub.export.dto.WechatUserInfoDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;

import java.util.List;

/**
 * @author yangqijie
 * @date 2022/9/15 3:49 下午
 **/
public interface WechatExportRpc {


    /**
     * 通过openid 换取 pin
     * @param appId
     * @param openId
     * @return
     */
    String getUserPinByAppIdOpenId(String appId, String openId);


    /**
     * 根据appid和openid获取微信用户信息
     *
     * @param appId
     * @param openId
     * @return
     */
    List<WechatUserInfoDTO> getWXUserInfoList(String appId, String openId);


    /**
     * 查询用户关注公众号
     * 取消订阅后会不显示
     * @param userPin
     * @return
     */
    List<String> getWXUserInfoListByPin(String userPin);

}
