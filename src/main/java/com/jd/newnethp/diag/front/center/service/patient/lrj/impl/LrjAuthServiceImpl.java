package com.jd.newnethp.diag.front.center.service.patient.lrj.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.AesUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjAuthService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjBindRpc;
import com.jd.open.user.export.domain.PinResult;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 老人机权限服务
 *
 * @author liudehui1
 * @date 2019-11-19 17:16
 */
@Service
public class LrjAuthServiceImpl implements LrjAuthService {
    /***/
    private Logger logger = LogUtil.getLogger(LrjAuthServiceImpl.class);

    /**
     * lrjAuthRpc
     */
    @Autowired
    private LrjAuthRpc lrjAuthRpc;


    /**
     * lrjBindRpc
     */
    @Autowired
    private LrjBindRpc lrjBindRpc;


    @Override
    @AngelEyeInvoker(description = "鉴权", paraDesc = "token")
    public String getPinByToken(String token) {
        try {
            //String appid, String openid
            String openId = lrjAuthRpc.getOpenIdByToken(token);
            //
            return getPinByOpenId(openId);
        } catch (Exception e) {
            logger.error("LrjAuthServiceImpl-->getPin error token={}", token, e);
        }
        return "";
    }

    @Override
    public String getPin(Map gwParam) {
        JsfGwRequest jsfGwRequest = new JsfGwRequest(gwParam);
        String cookie = jsfGwRequest.getCookie();
        if (StringUtil.isNotEmpty(cookie)) {
            String token = getCookieValueByName(cookie, "shb_token", false);
            String pinByToken = getPinByToken(token);
            logger.info("LrjAuthServiceImpl-->getPin  token={} pin={} cookie={}", token, pinByToken, cookie);
            return pinByToken;
        }
        return "";
    }

    @Override
    public String getPatientPin(Map gwParam) {
        //子女的pin
        String childrenPin = getPin(gwParam);
        if (StringUtil.isEmpty(childrenPin)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.TOKEN_OPENID_ERROR);
        }
        JsfGwRequest jsfGwRequest = new JsfGwRequest(gwParam);
        String body = jsfGwRequest.getBody();
        JSONObject bodyJson = JsonUtil.parseObject(body);
        String phone = bodyJson.getString("lrj_parent_phone");
        if (StringUtil.isEmpty(phone)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //解密后的手机号
        String parentPhoneDecrypt = AesUtil.decrypt(phone, FrontConstant.SHOUHUBAO_APP_SYNC_DATA_AES_KEY);
        parentPhoneDecrypt = parentPhoneDecrypt.substring(6);
        //获取父母的pin
        String parentPin = lrjBindRpc.getParentPin(childrenPin, parentPhoneDecrypt);
        if (StringUtil.isEmpty(parentPin)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        return parentPin;

    }

    @Override
    public String getPinByOpenId(String openId) {
        if (StringUtil.isEmpty(openId)) {
            return "";
        }
        try {
            PinResult pinByOpenid = lrjAuthRpc.getPinByOpenid(openId);
            if (pinByOpenid != null) {
                return pinByOpenid.getPin();
            }
        } catch (Throwable t) {
            logger.error("LrjAuthServiceImpl-->getPinByOpenId error openId={}", openId, t);
        }
        return "";
    }


    /**
     * getCookieValueByName
     */
    private String getCookieValueByName(String cookie, String cookieKey, boolean isMacOs) {

        String startKey = cookieKey + "=";

        String[] cookieArrays = cookie.split(";");
        for (String cookieItem : cookieArrays) {
            cookieItem = cookieItem.trim();
            if (cookieItem.startsWith(startKey)) {
                //提取value
                String substring = cookieItem.substring(startKey.length()).trim();
                //去除最后一个 = 号
                int lastIndexOf = substring.lastIndexOf("=");
                if (isMacOs && lastIndexOf != -1) {
                    substring = substring.substring(0, lastIndexOf).trim();
                }
                return substring;
            }
        }
        return "";
    }
}
