package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.SignUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.patient.center.export.core.service.color.UserBaseInfoColorExport;
import com.jd.open.user.export.JauthExportService;
import com.jd.open.user.export.domain.PinResult;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

/**
 * 老人机 鉴权类rpc
 *
 * @author liudehui1
 * @date 2019-11-20 16:13
 */
@Service
public class LrjAuthRpcImpl implements LrjAuthRpc {
    /***/
    private Logger logger = LogUtil.getLogger(LrjAuthRpcImpl.class);
    /**
     * jimdb服务
     */
    @Resource
    private JimRedisService jimRedisService;

    /**
     * 子女端appId
     */
    private final static String APP_ID = FrontConstant.LRJ_APP_ID;
    /**
     * 中兴服务url
     * http://120.27.161.99:11120/n
     */
    private final static String URL = FrontConstant.URL;
    /**
     * 请求协议类型
     */
    private final static String ACT_TYPE = FrontConstant.ACT_TYPE;
    /**
     * 约定的秘钥
     * ShouhubaoCS2017
     */
    private final static String SECRET_KEY = FrontConstant.SECRET_KEY;

    /**
     * jauthExportService
     */
    @Autowired
    private JauthExportService jauthExportService;

    /**
     * userBaseInfoColorExport
     */
    @Autowired
    private UserBaseInfoColorExport userBaseInfoColorExport;

    @AngelEyeInvoker(description = "鉴权:根据openId获取pin")
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjAuthRpcImpl.getPinByOpenid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PinResult getPinByOpenid(String openId) {
        logger.info("LrjAuthServiceImpl-->getPin APP_ID={} openId={}", APP_ID, openId);
        PinResult pinByOpenid = jauthExportService.getPinByOpenid(APP_ID, openId);
        logger.info("LrjAuthServiceImpl-->getPin pinByOpenid={}", JsonUtil.toJSONStringWithDateFormat(pinByOpenid));
        return pinByOpenid;
    }

    @AngelEyeInvoker(description = "鉴权:根据token获取openId")
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjAuthRpcImpl.getOpenIdByToken", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getOpenIdByToken(String token) {
        logger.info("LrjAuthServiceImpl-->getOpenIdByToken token={}", token);

        try {
            String openId = jimdbGetValue(token);
            if (StringUtil.isNotEmpty(openId)) {
                return openId;
            }

            String reqContentEncrypt = getContentEncrypt(token);
            //md5(actType+reqContent+secretkey)
            String md5HexString = SignUtil.getMD5HexString(ACT_TYPE + reqContentEncrypt + SECRET_KEY);
            JSONObject paramsMap = new JSONObject();
            paramsMap.put("actType", ACT_TYPE);
            paramsMap.put("reqContent", reqContentEncrypt);
            paramsMap.put("encryptCode", md5HexString);
            String paramStr = paramsMap.toJSONString();

            logger.info("LrjAuthRpcImpl-->getOpenIdByToken params={}", paramStr);
            String resultValue = SimpleHttpClient.simplePost(URL, new HashMap<>(0), paramStr);
            logger.info("LrjAuthRpcImpl-->getOpenIdByToken resultValue={}", resultValue);

            JSONObject result = JsonUtil.parseObject(resultValue);
            String resContent = result.getString("resContent");
            String decryptContent = AuthTokenUtil.getInstance().decrypt(resContent);
            logger.info("LrjAuthRpcImpl-->getOpenIdByToken decryptContent={}", decryptContent);

            JSONObject resultJson = JsonUtil.parseObject(decryptContent);
            String openID = resultJson.getString("openID");
            logger.info("LrjAuthServiceImpl-->getOpenIdByToken openID={}", openID);

            jimdbSetValue(token, openID);
            return openID;
        } catch (Throwable t) {
            logger.error("LrjAuthServiceImpl-->getOpenIdByToken error", t);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.TOKEN_OPENID_ERROR);
        }
    }


    @JProfiler(jKey = "newnethp-diag-front-center.LrjAuthRpcImpl.getPinByMobile", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public String getPinByMobile(String mobile) {
        Result<String> result = userBaseInfoColorExport.getPinByMobile(mobile);
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }


    /**
     * 获取序列号
     */
    private Integer getSeqNum() {
        Long currentTimeMillis = System.currentTimeMillis();
        String string = currentTimeMillis.toString();
        String s = string.substring(string.length() - 5);
        return Integer.parseInt(s);
    }

    /***/
    private String getContentEncrypt(String token) throws Exception {

        JSONObject reqContentJson = new JSONObject();
        reqContentJson.put("seqNum", getSeqNum());
        reqContentJson.put("token", token);
        reqContentJson.put("timestamp", DateUtil.getDate("yyyyMMddHHmmss"));
        return AuthTokenUtil.getInstance().encrypt(reqContentJson.toJSONString());
    }

    /**
     * 从redis中获取 openId
     */
    private String jimdbGetValue(String token) {
        try {
            String s = jimRedisService.get(token);
            logger.info("LrjAuthRpcImpl-->jimdbGetValue token={} openId={}", token, s);
            return s;
        } catch (Throwable t) {
            logger.error("LrjAuthRpcImpl-->jimdbGetValue error", t);
        }
        return "";
    }

    /**
     * 设置openId 到redis
     * 有效期 2分钟
     */
    private void jimdbSetValue(String token, String openID) {
        try {
            boolean b = jimRedisService.setEx(token, openID, 2, TimeUnit.MINUTES);
            logger.info("LrjAuthRpcImpl-->jimdbSetValue token={} openId={} result={}", token, openID, b);
        } catch (Throwable t) {
            logger.error("LrjAuthRpcImpl-->jimdbSetValue error", t);
        }
    }
}
