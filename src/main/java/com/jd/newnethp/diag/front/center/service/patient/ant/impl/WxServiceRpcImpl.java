package com.jd.newnethp.diag.front.center.service.patient.ant.impl;

import com.google.common.collect.Lists;
import com.jd.hub.export.dto.WechatTemplateSubscribeDTO;
import com.jd.hub.export.dto.WechatUserInfoDTO;
import com.jd.hub.export.param.OpenidReplaceParam;
import com.jd.hub.export.param.SearchTemplateSubParam;
import com.jd.hub.export.param.ValidBindParam;
import com.jd.hub.export.service.WechatService;
import com.jd.hub.export.wechat.WechatExport;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author wangmeng247
 * @date 2019/12/11 16:41:23
 */
@Service
public class WxServiceRpcImpl implements WxServiceRpc {

    /**
     * 日志服务
     */
    private Logger log = LogUtil.getLogger(getClass());

    /**
     * 查询openId接口
     */
    @Autowired
    private WechatService wechatService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 通过pin
     * 换取openId
     *
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.WxServiceRpcImpl.getOpenIdByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getOpenIdByPin(String appId, String pin) {
        log.info("WxServiceRpcImpl-->getOpenIdByPin,appId={},pin={}", appId, pin);
        String openId = null;
        try {
            log.info("WxServiceRpcImpl-->getOpenIdByPin,before,appId={},pin={}", appId, pin);
            ValidBindParam validBindParam = new ValidBindParam();
            validBindParam.setUserPin(pin);
            validBindParam.setAppid(appId);
            JsfResult<String> result = wechatService.getOpenIdByUserPin(validBindParam);
            log.info("WxServiceRpcImpl-->getOpenIdByPin,after,result={}", JsonUtil.toJSONString(result));
            if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode()) || StringUtil.isEmpty(result.getData())) {
                log.warn("WxServiceRpcImpl-->getOpenIdByPin,no result");
                return openId;
            }
            openId = result.getData();
        } catch (Throwable t) {
            log.info("WxServiceRpcImpl-->getOpenIdByPin,t=", t);
        }
        return openId;
    }

    /**
     * 通过openId、appId换取pin
     *
     * @param appId 微信appId
     * @param openId 微信openId
     * @return pin
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.WxServiceRpcImpl.getPinByOpenId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getPinByOpenId(String appId, String openId) {
        log.info("WxServiceRpcImpl-->getPinByOpenId,appId={},openId={}", appId, openId);
        String pin = null;
        try {
            log.info("WxServiceRpcImpl-->getPinByOpenId,before,appId={},openId={}", appId, openId);
            ValidBindParam validBindParam = new ValidBindParam();
            validBindParam.setOpenId(openId);
            validBindParam.setAppid(appId);
            JsfResult<String> result = wechatService.getUserPinByOpenId(validBindParam);
            log.info("WxServiceRpcImpl-->getPinByOpenId,after,result={}", JsonUtil.toJSONString(result));
            if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode()) || StringUtil.isEmpty(result.getData())) {
                log.warn("WxServiceRpcImpl-->getPinByOpenId,no result");
                return pin;
            }
            pin = result.getData();
        } catch (Throwable t) {
            log.info("WxServiceRpcImpl-->getPinByOpenId,t=", t);
        }
        return pin;
    }

    /**
     * 更新openId
     *
     * @param openidReplaceParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.WxServiceRpcImpl.updateOpenId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateOpenId(OpenidReplaceParam openidReplaceParam) {
        Boolean res = false;
        try {
            log.info("WxServiceRpcImpl-->getPinByOpenId,before,openidReplaceParam={}", JsonUtil.toJSONString(openidReplaceParam));
            JsfResult<Boolean> result = wechatService.replaceOpenid(openidReplaceParam);
            log.info("WxServiceRpcImpl-->getPinByOpenId,after,result={}", JsonUtil.toJSONString(result));
            if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode()) ) {
                log.warn("WxServiceRpcImpl-->getPinByOpenId,no result");
                res = false;
            }else{
                res = result.getData();
            }
        } catch (Throwable t) {
            log.error("WxServiceRpcImpl-->updateOpenId,t=", t);
        }
        return res;
    }

    /**
     * 查询微信模板订阅关系
     *
     * @param searchTemplateSubParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.WxServiceRpcImpl.findWechatTemplateSub", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<WechatTemplateSubscribeDTO> findWechatTemplateSub(SearchTemplateSubParam searchTemplateSubParam) {
        log.info("WxServiceRpcImpl-->findWechatTemplateSub,searchTemplateSubParam={}", JsonUtil.toJSONString(searchTemplateSubParam));
        JsfResult<List<WechatTemplateSubscribeDTO>> result = wechatService.findWechatTemplateSub(RxClientUtil.getRxClientDTO(""),searchTemplateSubParam);
        log.info("WxServiceRpcImpl-->findWechatTemplateSub,result={}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result)) {
            if (DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            } else {
                Boolean hasIgnore = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, "findWechatTemplateSub_ignore_code", result.getCode());
                if (hasIgnore) {
                    return null;
                }
            }
        }
        log.error("WxServiceRpcImpl-->findWechatTemplateSub,no result");
        throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
    }

    /**
     * 微信订阅操作记录
     * @param wechatTemplateSubscribeDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.WxServiceRpcImpl.addWeChatTemplateSub", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addWeChatTemplateSub(WechatTemplateSubscribeDTO wechatTemplateSubscribeDTO) {
        log.info("WxServiceRpcImpl-->addWeChatTemplateSub,wechatTemplateSubscribeDTO={}", JsonUtil.toJSONString(wechatTemplateSubscribeDTO));
        JsfResult<Boolean> result = wechatService.addWeChatTemplateSub(RxClientUtil.getRxClientDTO(""),wechatTemplateSubscribeDTO);
        log.info("WxServiceRpcImpl-->addWeChatTemplateSub,result={}", JsonUtil.toJSONString(result));
        if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode()) ) {
            log.warn("WxServiceRpcImpl-->addWeChatTemplateSub,no result");
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }else{
            return result.getData();
        }
    }

}
