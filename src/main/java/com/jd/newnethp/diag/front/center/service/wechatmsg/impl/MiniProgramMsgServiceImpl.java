package com.jd.newnethp.diag.front.center.service.wechatmsg.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OpLogStatusEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MedicineOpLogUtil;
import com.jd.newnethp.diag.front.center.service.wechatmsg.MiniProgramMsgService;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信小程序消息处理
 *
 * @author chenweixu3
 * @date 2021-05-11 11:13
 */
@Service
public class MiniProgramMsgServiceImpl implements MiniProgramMsgService {

    private final Logger logger = LogUtil.getLogger(getClass());
    private final static String APP_ID = "AppId";
    private final static String WECHAT_MSG_ID = "MsgId";
    private final static String MSG_TYPE = "MsgType";
    private final static String OPEN_ID = "FromUserName";
    private final static String CONTENT = "Content";
    private final static String TITLE = "Title";
    private final static String BUSINESS_ID_PRE_FIX = "front_msg_wechat_miniprogram_";

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private MedicineOpLogUtil medicineOpLogUtil;


    @Override
    public Boolean miniProgramMsgProcessor(JSONObject jsonObject) {
        logger.info("MiniProgramMsgServiceImpl#miniProgramMsgProcessor -> jsonObject={}", jsonObject.toJSONString());
        // paramCheck
        Map<String, String> paramCheckResult = null;
        try {
            paramCheckResult = paramCheck(jsonObject);
        } catch (BusinessException be) {
            if (be.getErrorCode().getCode().equals(AppBusinessErrorCode.PARAM_ILLEGALITY.getCode())) {
                logger.error("MiniProgramMsgServiceImpl#miniProgramMsgProcessor -> 参数错误, 返回true防止MQ重试, 请上游检查入参!", be);
                return true;
            }
        }
        if (CollectionUtils.isEmpty(paramCheckResult)) {
            logger.info("MiniProgramMsgServiceImpl#miniProgramMsgProcessor -> 该消息类型不支持");
            return true;
        }
        // getMatchedConfig
        Map<String, Object> matchedConfigResult = getMatchedConfig(paramCheckResult.get("keyword"));
        if (CollectionUtils.isEmpty(matchedConfigResult)) {
            logger.info("MiniProgramMsgServiceImpl#miniProgramMsgProcessor -> 该条消息未设置自动回复");
            return true;
        }
        // sendMsgByConfig
        boolean result = sendMsgByConfig(paramCheckResult, matchedConfigResult);
        logger.info("MiniProgramMsgServiceImpl#miniProgramMsgProcessor -> result={}", result);
        return result;
    }

    /**
     * 微信用户消息监听MQ入参校验
     * 校验成功后返回keyword、appId、wechatMsgId、openId
     * 校验失败后抛出AppBusinessErrorCode.PARAM_ILLEGALITY
     * 方法执行中产生运行时AppBusinessErrorCode.SERVER_ERROR
     *
     * @param jsonObject 微信用户消息监听MQ入参
     * @return
     */
    private Map<String, String> paramCheck(JSONObject jsonObject) {
        logger.info("MiniProgramMsgServiceImpl#paramCheck -> jsonObject={}", jsonObject.toJSONString());
        Map<String, String> result = new HashMap<>();
        try {
            String appId = jsonObject.getString(APP_ID);
            String wechatMsgId = jsonObject.getString(WECHAT_MSG_ID);
            String msgType = jsonObject.getString(MSG_TYPE);
            String openId = jsonObject.getString(OPEN_ID);
            if (StringUtil.hasBlank(appId, msgType, openId)) {
                logger.error("MiniProgramMsgServiceImpl#paramCheck -> appId or wechatMsgId or msgType or openId has null");
                throw new BusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
            }
            switch (msgType) {
                case "text":
                    if (StringUtil.hasBlank(wechatMsgId, jsonObject.getString(CONTENT))) {
                        logger.error("MiniProgramMsgServiceImpl#paramCheck -> msgType is text but Content is null");
                        throw new BusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
                    }
                    result.put("keyword", "text_" + appId + "_" + jsonObject.getString(CONTENT));
                    result.put("appId", appId);
                    result.put("wechatMsgId", wechatMsgId);
                    result.put("openId", openId);
                    break;
                case "miniprogrampage" :
                    if (StringUtil.hasBlank(wechatMsgId, jsonObject.getString(TITLE))) {
                        logger.error("MiniProgramMsgServiceImpl#paramCheck -> msgType is miniprogrampage but Title or AppId or PagePath or ThumbUrl or ThumbMediaId has null");
                        throw new BusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
                    }
                    result.put("keyword", "miniprogrampage_" + appId + "_" + jsonObject.getString(TITLE));
                    result.put("appId", appId);
                    result.put("wechatMsgId", wechatMsgId);
                    result.put("openId", openId);
                    break;
                case "event" :
                    result.put("keyword", "event_" + appId + "_userEnter");
                    result.put("appId", appId);
                    result.put("openId", openId);
                    break;
                default:
                    logger.info("MiniProgramMsgServiceImpl#paramCheck -> msgType is not allow");
                    break;
            }
        } catch (Exception e) {
            logger.error("MiniProgramMsgServiceImpl#paramCheck -> has error", e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        logger.info("MiniProgramMsgServiceImpl#paramCheck -> result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 匹配自动回复消息
     * 匹配成功返回对应消息模板的businessId、自动回复消息内容配置
     * 匹配失败返回null
     * 微信小程序消息自动回复配置不存在时抛出AppBusinessErrorCode.WECHAT_MINIPROGRAM_AUTO_RESPONSE_HAS_NO_CONFIG_ERROR
     * 方法执行中产生运行时AppBusinessErrorCode.SERVER_ERROR
     *
     * @param keyword 自动回复关键字
     * @return
     */
    private Map<String, Object> getMatchedConfig(String keyword) {
        logger.info("MiniProgramMsgServiceImpl#getMatchedConfig -> keyword={}", keyword);
        Map<String, Object> result = null;
        try {
            String allConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.WECHAT_MINIPROGRAM_AUTO_RESPONSE, "");
            if (StringUtil.isBlank(allConfig)) {
                logger.error("MiniProgramMsgServiceImpl#getMatchedConfig -> 微信小程序消息自动回复配置不存在");
                throw new BusinessException(AppBusinessErrorCode.WECHAT_MINIPROGRAM_AUTO_RESPONSE_HAS_NO_CONFIG_ERROR);
            }
            JSONObject configObj = JsonUtil.parseObject(allConfig);
            JSONObject matchedConfigObj = configObj.getJSONObject(keyword);
            if (null != matchedConfigObj) {
                result = new HashMap<>();
                result.put("businessId", BUSINESS_ID_PRE_FIX + matchedConfigObj.getString("msgType"));
                result.put("matchedConfigObj", matchedConfigObj);
            }
        } catch (Exception e) {
            logger.error("MiniProgramMsgServiceImpl#getMatchedConfig -> has error", e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        logger.info("MiniProgramMsgServiceImpl#getMatchedConfig -> result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 组装参数发送对应自动回复消息
     * 发送成功返回true
     * 发送失败返回false
     * 对微信小程序消息自动回复配置进行校验，校验失败抛出AppBusinessErrorCode.WECHAT_MINIPROGRAM_AUTO_RESPONSE_CONFIG_ERROR
     * 方法执行中产生运行时AppBusinessErrorCode.SERVER_ERROR
     *
     * @param paramCheckResult paramCheck返回
     * @param matchedConfigResult getMatchedConfig返回
     * @return
     */
    private boolean sendMsgByConfig(Map<String, String> paramCheckResult, Map<String, Object> matchedConfigResult) {
        logger.info("MiniProgramMsgServiceImpl#sendMsgByConfig -> paramCheckResult={}, matchedConfigResult={}", JsonUtil.toJSONString(paramCheckResult), JsonUtil.toJSONString(matchedConfigResult));
        try {
            String businessId = matchedConfigResult.get("businessId").toString();
            JSONObject matchedConfigObj = JsonUtil.parseObject(matchedConfigResult.get("matchedConfigObj").toString());
            if (!checkConfig(matchedConfigObj)) {
                logger.error("MiniProgramMsgServiceImpl#getMatchedConfig -> 自动回复配置数据错误 matchedConfigResult={}", matchedConfigResult.toString());
                throw new BusinessException(AppBusinessErrorCode.WECHAT_MINIPROGRAM_AUTO_RESPONSE_CONFIG_ERROR);
            }
            SendMessageData sendMessageData = new SendMessageData();
            Map<String, Object> param = new HashMap<>();
            param.put("appId", paramCheckResult.get("appId"));
            param.put("wechatMsgId", paramCheckResult.get("wechatMsgId"));
            param.put("openId", paramCheckResult.get("openId"));
            String sendMsgType = matchedConfigObj.getString("msgType");
            JSONObject data = JsonUtil.parseObject(matchedConfigObj.getString("data"));
            switch (sendMsgType) {
                case "text" :
                    param.put("content", data.getString("content"));
                    break;
                case "image" :
                    param.put("mediaId", data.getString("media_id"));
                    break;
                case "link" :
                    param.put("title", data.getString("title"));
                    param.put("description", data.getString("description"));
                    param.put("url", data.getString("url"));
                    param.put("thumbUrl", data.getString("thumb_url"));
                    break;
                case "miniprogrampage" :
                    param.put("miniprogramTitle", data.getString("title"));
                    param.put("pagepath", data.getString("pagepath"));
                    param.put("thumbMediaId", data.getString("thumb_media_id"));
                    break;
                default :
                    logger.error("MiniProgramMsgServiceImpl#sendMsgByConfig -> sendMsgType is not allow, please check the config -> wechat_miniprogram_auto_response -> keyword={}", paramCheckResult.get("keyword"));
                    throw new BusinessException(AppBusinessErrorCode.WECHAT_MINIPROGRAM_AUTO_RESPONSE_CONFIG_ERROR);
            }
            sendMessageData.setParam(param);
            sendMessageData.setBusinessId(businessId);
            sendMessageData.setEvent("wechat");
            sendMessageData.setEventType("miniprogram");
            boolean result = true;
            try {
                // 记录消息归档初始化日志
                medicineOpLogUtil.addLog(paramCheckResult.get("openId"), "wechat", "miniprogram", OpLogStatusEnum.INIT, sendMessageData);
                logger.info("MiniProgramMsgServiceImpl#sendMsgByConfig -> sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                Map<String, MessageSendResultData> sendResult = messageFrameUtil.senMsg(sendMessageData);
                logger.info("MiniProgramMsgServiceImpl#sendMsgByConfig -> sendResult={}", JsonUtil.toJSONString(sendResult));
            } catch (Exception e) {
                logger.error("MiniProgramMsgServiceImpl#sendMsgByConfig -> senMsg has error", e);
                result = false;
            }
            return result;
        } catch (Exception e) {
            logger.error("MiniProgramMsgServiceImpl#sendMsgByConfig -> has error", e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    /**
     * 自动回复消息配置校验
     * 校验成功返回true
     * 校验失败返回false
     *
     * @param config 自动回复消息配置
     * @return
     */
    private boolean checkConfig(JSONObject config) {
        if (null == config) {
            logger.info("MiniProgramMsgServiceImpl#checkConfig -> config is null");
            return false;
        }
        String masType = config.getString("msgType");
        JSONObject data = JsonUtil.parseObject(config.getString("data"));
        if (StringUtil.isBlank(masType) || null == data) {
            logger.info("MiniProgramMsgServiceImpl#checkConfig -> msgType or data is null");
            return false;
        }
        switch (masType) {
            case "text" :
                if (StringUtil.isBlank(data.getString("content"))) {
                    logger.info("MiniProgramMsgServiceImpl#checkConfig -> config sendMsgType is text but content is null");
                    return false;
                } else {
                    return true;
                }
            case "image" :
                if (StringUtil.isBlank(data.getString("media_id"))) {
                    logger.info("MiniProgramMsgServiceImpl#checkConfig -> config sendMsgType is image but media_id is null");
                    return false;
                } else {
                    return true;
                }
            case "link" :
                if (StringUtil.hasBlank(data.getString("title"), data.getString("description"), data.getString("url"), data.getString("thumb_url"))) {
                    logger.info("MiniProgramMsgServiceImpl#checkConfig -> config sendMsgType is link but title or description or url or thumb_url has null");
                    return false;
                } else {
                    return true;
                }
            case "miniprogrampage" :
                if (StringUtil.hasBlank(data.getString("title"), data.getString("pagepath"), data.getString("thumb_media_id"))) {
                    logger.info("MiniProgramMsgServiceImpl#checkConfig -> config sendMsgType is miniprogrampage but title or pagepath or thumb_media_id has null");
                    return false;
                } else {
                    return true;
                }
            default :
                logger.info("MiniProgramMsgServiceImpl#checkConfig -> config sendMsgType is not allow");
                return false;
        }
    }

}