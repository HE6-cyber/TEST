package com.jd.newnethp.diag.front.center.service.newuser.impl;

import IceInternal.Ex;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.NewUserConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckRequirementDTO;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckVegaResultDTO;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 新用户服务实现
 *
 * @author liuxiaoye9
 */
@Slf4j
@Service
public class NewUserServiceImpl implements NewUserService {

    /**
     * ducc配置
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 提供执行个性化服务脚本的功能，用于根据sceneCode调用对应的服务以获取要校验的内容。
     */
    @Autowired
    private VegaService vegaService;

    /**
     * 判断用户是否为新用户。并按要求执行是否灌券逻辑
     * @param userPin 用户PIN码
     * @param sceneCode 场景代码
     * @return true表示是新用户，false表示不是新用户
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NewUserServiceImpl.judgeIsNewUserAndSendCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean judgeIsNewUserAndSendCoupon(String userPin, String sceneCode) {
        log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin:{},sceneCode={}", userPin,sceneCode);
        // 获取新人判断配置
        String duccKey = NewUserConstants.NEW_USER_JUDGE_BY_USE_SCENE;
        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "{}");
        Map<String, JSONObject> config = JSONObject.parseObject(duccConfig, Map.class);
        if (MapUtils.isEmpty(config) || Objects.isNull(config.get(sceneCode))) {
            Profiler.businessAlarm("UmpCustom_newUserService_judgeIsNewUserAndSendCoupon_error", String.format("获取判断新人配置ducc异常，logid:%s， duccConfig:%s", MDC.get(SystemConstant.RX_LOGID), duccConfig));
            return false;
        }
        log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin:{},config={}", userPin,JSONObject.toJSONString(config));
        JSONObject jsonObject = config.get(sceneCode);
        // 获取此sceneCode下对应的新人条件
        NewUserCheckRequirementDTO newUserCheckRequirementDTO = jsonObject.toJavaObject(NewUserCheckRequirementDTO.class);
        // 根据sceneCode调用个性化的服务脚本,然后返回是否是新人或者对应的要校验的纬度 文档里有各场景传的参数
        Map<String,Object> param = Maps.newHashMap();
        param.put("sceneCode",sceneCode);
        param.put("userPin", userPin);
        param.put("newUserCheckRequirementDTO", JSONObject.toJSONString(newUserCheckRequirementDTO));
        String scriptName = DuccConstant.FRONT_FASS_PREFIX +"NewUserFor"+ newUserCheckRequirementDTO.getSceneCode()+"Script";
        log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}执行判断是否是新人脚本scriptName={}", userPin,scriptName);
        Object vegaResult = vegaService.executeScript(scriptName, param);
        log.info("NewUserServiceImpl-judgeIsNewUserAndSendCoupon->vegaResult={}", JsonUtil.toJSONString(vegaResult));
        if (Objects.isNull(vegaResult)) {
            log.error("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}执行脚本结果为空，返回false", userPin);
            return false;
        }
        // 获取判断新人个性定制vega脚本的结果对象
        NewUserCheckVegaResultDTO newUserCheckVegaResultDTO = (NewUserCheckVegaResultDTO)vegaResult;
        // 判断是否是新人 看脚本是否直接返回新人标，如果有值证明不用走通用逻辑了 否则用查到的问诊参数走通用判断新人的逻辑
        if(null != newUserCheckVegaResultDTO.getIsNewUserFlag()){
            // 新人
            if(newUserCheckVegaResultDTO.getIsNewUserFlag()==1){

            }else{
                // 非新人
                return false;
            }
        }else{
            // 场景的限制
            if(CollectionUtil.isNotEmpty(newUserCheckRequirementDTO.getBusinessSceneLimit())){
                if(!newUserCheckRequirementDTO.getBusinessSceneLimit().contains(newUserCheckVegaResultDTO.getBusinessScene())){
                    log.warn("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}场景值不符合新人条件", userPin);
                    return false;
                }
            }
            // 问诊类型的限制
            if(CollectionUtil.isNotEmpty(newUserCheckRequirementDTO.getDiagTypeLimit())){
                if(!newUserCheckRequirementDTO.getDiagTypeLimit().contains(newUserCheckVegaResultDTO.getDiagType())){
                    log.warn("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}问诊类型不符合新人条件", userPin);
                    return false;
                }
            }
            // 问诊状态的限制
            if(CollectionUtil.isNotEmpty(newUserCheckRequirementDTO.getDiagNoseStatusLimit())){
                if(!newUserCheckRequirementDTO.getDiagNoseStatusLimit().contains(newUserCheckVegaResultDTO.getDiagNoseStatus())){
                    log.warn("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}问诊状态不符合新人条件", userPin);
                    return false;
                }
            }
        }
        log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}符合新人条件", userPin);
        // 判断是否执行灌券逻辑
        if(null != newUserCheckRequirementDTO.getAutoSendCoupon() && newUserCheckRequirementDTO.getAutoSendCoupon().get("sendFlag").equals(1)){
            log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={},满足新人这边得需要先发券", userPin);
            // 根据sceneCode调用不同的灌券脚本服务
            String scriptNameSendCoupon = DuccConstant.FRONT_FASS_PREFIX +"SendCouponFor"+ newUserCheckRequirementDTO.getSceneCode()+"Script";
            log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}执行灌券脚本scriptName={}", userPin,scriptName);
            Object vegaResultSendCoupon = vegaService.executeScript(scriptNameSendCoupon, param);
            if (Objects.isNull(vegaResultSendCoupon)) {
                log.warn("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}执行灌券脚本结果为空，返回false", userPin);
                return false;
            }
        }
        log.info("NewUserServiceImpl->judgeIsNewUserAndSendCoupon->userPin={}执行灌券脚本结果成功，返回true", userPin);
        return true;
    }

    /**
     * 执行灌券逻辑
     * @param userPin 用户PIN码
     * @param sceneCode 场景代码
     * @return true表示是新用户，false表示不是新用户
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NewUserServiceImpl.sendCouponAndPop", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object sendCouponAndPop(String userPin, String sceneCode, Integer sendType) {
        log.info("NewUserServiceImpl->sendCouponAndPop->userPin:{},sceneCode={},sendType={}", userPin,sceneCode,sendType);
        Object vegaResultSendCoupon = new Object();
        // 获取新人判断配置
        String duccKey = NewUserConstants.NEW_USER_JUDGE_BY_USE_SCENE;
        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "{}");
        Map<String, JSONObject> config = JSONObject.parseObject(duccConfig, Map.class);
        if (MapUtils.isEmpty(config) || Objects.isNull(config.get(sceneCode))) {
            Profiler.businessAlarm("UmpCustom_newUserService_sendCouponAndPop_error", String.format("获取判断新人配置ducc异常，logid:%s， duccConfig:%s", MDC.get(SystemConstant.RX_LOGID), duccConfig));
            return false;
        }
        log.info("NewUserServiceImpl->sendCouponAndPop->userPin:{},config={}", userPin,JSONObject.toJSONString(config));
        JSONObject jsonObject = config.get(sceneCode);
        // 获取此sceneCode下对应的新人条件
        NewUserCheckRequirementDTO newUserCheckRequirementDTO = jsonObject.toJavaObject(NewUserCheckRequirementDTO.class);
        // 根据sceneCode调用个性化的服务脚本,然后返回是否是新人或者对应的要校验的纬度 文档里有各场景传的参数
        Map<String,Object> param = Maps.newHashMap();
        param.put("sceneCode",sceneCode);
        param.put("userPin", userPin);
        if(null!=sendType){
            param.put("sendType", sendType);
        }
        param.put("newUserCheckRequirementDTO", JSONObject.toJSONString(newUserCheckRequirementDTO));
        String scriptName = DuccConstant.FRONT_FASS_PREFIX +"NewUserFor"+ newUserCheckRequirementDTO.getSceneCode()+"Script";
        // 判断是否执行灌券逻辑
        if(null != newUserCheckRequirementDTO.getAutoSendCoupon() && newUserCheckRequirementDTO.getAutoSendCoupon().get("sendFlag").equals(1)){
            log.info("NewUserServiceImpl->sendCouponAndPop->userPin={},满足新人这边得需要先发券", userPin);
            // 根据sceneCode调用不同的灌券脚本服务
            String scriptNameSendCoupon = DuccConstant.FRONT_FASS_PREFIX +"SendCouponFor"+ newUserCheckRequirementDTO.getSceneCode()+"Script";
            log.info("NewUserServiceImpl->sendCouponAndPop->userPin={}执行灌券脚本scriptName={}", userPin,scriptName);
            vegaResultSendCoupon = vegaService.executeScript(scriptNameSendCoupon, param);
            if (Objects.isNull(vegaResultSendCoupon)) {
                log.warn("NewUserServiceImpl->sendCouponAndPop->userPin={}执行灌券脚本结果为空，返回false", userPin);
                return false;
            }
        }
        return vegaResultSendCoupon;
    }

    @Override
    public Object getNewUserLabel(JSONObject bodyJson) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.service.NewUserServiceImpl.getNewUserLabel");
        CallerInfo sceneCodeCallerInfo = null;
        try {
            log.info("NewUserServiceImpl->getNewUserLabel->bodyJson={}", JsonUtil.toJSONString(bodyJson));
            if (Objects.isNull(bodyJson) || StringUtil.isEmpty(bodyJson.getString("userPin")) || StringUtil.isEmpty(bodyJson.getString("sceneCode"))) {
                log.error("NewUserServiceImpl->getNewUserLabel->userPin={},sceneCode={}参数为空", bodyJson.getString("userPin"), bodyJson.getString("sceneCode"));
                return new HashMap<>();
            }
            sceneCodeCallerInfo = UmpUtil.getInstance().start("UMP_NewUserService_getNewUserLabel_"+bodyJson.getString("sceneCode"));
            String scriptName = "GetNewUserLabelFor" + bodyJson.getString("sceneCode") + "Script";
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("bodyJson", bodyJson);
            Object excuteResult = vegaService.executeScript(scriptName, scriptParam);
            log.info("NewUserServiceImpl->getNewUserLabel->excuteResult={}", JsonUtil.toJSONString(excuteResult));
            return excuteResult;
        } catch (Exception e) {
            log.error("NewUserServiceImpl->getNewUserLabel->error=", e);
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(sceneCodeCallerInfo);
            Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "获取新人标签异常，入参= "+JsonUtil.toJSONString(bodyJson)+", error= "+JsonUtil.toJSONString(e));
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            UmpUtil.getInstance().end(sceneCodeCallerInfo);
        }
        return null;
    }

}
