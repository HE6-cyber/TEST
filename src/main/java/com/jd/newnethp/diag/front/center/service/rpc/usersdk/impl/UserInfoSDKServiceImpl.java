package com.jd.newnethp.diag.front.center.service.rpc.usersdk.impl;


import com.google.common.collect.Lists;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.jr.cis.user.export.rest.UserExResource;
import com.jd.jr.cis.user.export.rest.UserResource;
import com.jd.jr.cis.user.export.vo.CustomerExInfoVo;
import com.jd.jr.cis.user.export.vo.GetUserAuthInfoResponse;
import com.jd.jr.cis.user.export.vo.PinRequest;
import com.jd.jsf.open.api.utils.Md5Utils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.LoadType;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jd.user.sdk.export.UserInfoExportService;
import com.jd.user.sdk.export.domain.InfoExportResult;
import com.jd.user.sdk.export.domain.UserBasicInfoVo;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserInfoSDKServiceImpl implements UserInfoSDKService {

    private static final Logger logger = LogUtil.getLogger(UserInfoSDKServiceImpl.class);

    /**
     * 同一个接口不同方法的不同jsf配置
     */
    @Resource(name = "userInfoExportService")
    private UserInfoExportService userInfoExportService;

    /**
     * 同一个接口不同方法的不同jsf配置
     */
    @Resource(name = "userInfoExportServiceForNickName")
    private UserInfoExportService userInfoExportServiceForNickName;

    @Resource
    private UserResource userResource;
    @Resource
    private UserExResource userExResource;



    @Value("${ducc-env}")
    private String env;

    @Autowired
    private DuccUtil duccUtil;

    public static void main(String[] args) {
        System.out.println(StringUtil.substring("3900000000000000203000000000000000000000000000000100001000000000010000000000000000000000000000000000",16,19));
    }
    @Override
    @JProfiler(jKey = "FC-rpc-UserInfoExportService.getFlagInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean isPlus(String pin) {
        try{
            // 非生产环境
            if(!FrontConstant.PRODUCTION_ENV.equals(env)){
                List<String> listConfig = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PLUS_WHITE, String.class);
                // 白名单默认plus
                if(CollectionUtil.isNotEmpty(listConfig) && listConfig.contains(pin)){
                    return true;
                }
            }
            logger.info("UserInfoServiceImpl-->isPlus,param:{}",pin);
            String flagInfo = userInfoExportService.getFlagInfoByPin(pin);
            logger.info("UserInfoServiceImpl-->isPlus,result:{}",flagInfo);
            if(StringUtil.isBlank(flagInfo)){
                return false;
            }
            if(flagInfo.length()<19){
                return false;
            }
            String flag = StringUtil.substring(flagInfo,16,19);
            boolean isPlus = "101".equals(flag) || "201".equals(flag);
            logger.info("UserInfoServiceImpl-->isPlus:{}",isPlus);
            return isPlus;
        }catch (Exception e){
            logger.info("UserInfoServiceImpl-->isPlus,error",e);
            return false;
        }
    }

    /**
     * 通过pin查询用户基本信息
     * @param pin 用户pin
     * @param loadType 数据加载类型，1=常用信息，2=扩展信息，3=全部
     */
    @AngelEyeInvoker(description = "查询用户信息",paraDesc = "用户PIN#类型")
    @JProfiler(jKey = "newnethp.front.UserInfoSDKServiceImpl.getUserBasicInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public UserBasicInfoVo getUserBasicInfoByPin(String pin, LoadType loadType) {
        try {
            logger.info("AuthServiceImpl-->getUserBasicInfoByPin,pin={},loadType={}", pin, loadType);
            UserBasicInfoVo userBasicInfoByPin = userInfoExportService.getUserBasicInfoByPin(pin, loadType.getId());
            logger.debug("AuthServiceImpl-->getUserBasicInfoByPin,pin={},userBasicInfoByPin={}", pin, JsonUtil.toJSONString(userBasicInfoByPin));
            return userBasicInfoByPin;
        } catch (Throwable e) {
            logger.error("AuthServiceImpl-->getUserBasicInfoByPin,pin={}", pin, e);
        }
        return null;
    }

    @AngelEyeInvoker(description = "查询用户信息昵称和头像",paraDesc = "医生PINs")
    @JProfiler(jKey = "newnethp.front.UserInfoSDKServiceImpl.getUserInfoByPins", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Map<String, String> getUserInfoByPins(List<String> pins, DynamicInformationConfigDTO dynamicInformationConfigDTO) {
        logger.info("UserInfoSDKServiceImpl.getUserInfoByPins| pins:{}",JsonUtil.toJSONString(pins));
        if (CollectionUtil.isEmpty(pins)) {
            return null;
        }

        Map<String, String> userInfoByPins = new HashMap<>();
        for (String userPin : pins){
            if(dynamicInformationConfigDTO != null) {
                userInfoByPins.put(userPin, dynamicInformationConfigDTO.getDefaultNickName());
            }
        }

        //根据userPin查昵称降级开关
        boolean getUserInfoByPins = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_USER_INFO_BY_PINS_SWITCH, false);
        if(!getUserInfoByPins){
            return userInfoByPins;
        }

        //批量查询 每组查询数量最好不要超过50个pin，超过100个会报错
        int limit = 50;
        List<List<String>> pinsGroup = Lists.partition(pins, limit);
        for(List<String> list : pinsGroup) {
            List<InfoExportResult> userInsensitiveInfos = null;
            try {
                logger.info("userInfoExportServiceForNickName.getUserInsensitiveInfos|pins:{}",JsonUtil.toJSONString(list));
                userInsensitiveInfos = userInfoExportServiceForNickName.getUserInsensitiveInfos(list, 1);
                logger.info("UserInfoSDKServiceImpl.getUserInfoByPins|出参userInsensitiveInfos:{}",JsonUtil.toJSONString(userInsensitiveInfos));
            }catch (Exception e){
                logger.error("UserInfoSDKServiceImpl.getUserInfoByPins|根据用户pin批量查询账号昵称信息出错,直接返回原始pin数据",e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_GET_USER_INSENSITIVE_INFO,
                        System.currentTimeMillis(),
                        String.format("根据用户pin批量查询账号昵称信息出错。活动id=%s",MDC.get(SystemConstant.RX_LOGID)));
                continue;
            }

            if (CollectionUtil.isNotEmpty(userInsensitiveInfos)) {
                for (InfoExportResult info : userInsensitiveInfos) {
                    if (info != null && StringUtil.isNotBlank(info.getResultValue())) {
                        userInfoByPins.put(info.getPin(),info.getResultValue());
                    }
                }
            }
        }
        return userInfoByPins;
    }

    @AngelEyeInvoker(description = "查询用户信息昵称和头像",paraDesc = "医生PINs")
    @JProfiler(jKey = "newnethp.front.UserInfoSDKServiceImpl.getUserInfoByPins", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Map<String, String> getUserInfoByPinsV2(List<String> pins, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO) {
        logger.info("UserInfoSDKServiceImpl.getUserInfoByPins| pins:{}",JsonUtil.toJSONString(pins));
        if (CollectionUtil.isEmpty(pins)) {
            return null;
        }

        Map<String, String> userInfoByPins = new HashMap<>();
        for (String userPin : pins){
            if(dynamicInformationConfigV3DTO != null) {
                userInfoByPins.put(userPin, dynamicInformationConfigV3DTO.getDefaultNickName());
            }
        }

        //根据userPin查昵称降级开关
        boolean getUserInfoByPins = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_USER_INFO_BY_PINS_SWITCH, false);
        if(!getUserInfoByPins){
            return userInfoByPins;
        }

        //批量查询 每组查询数量最好不要超过50个pin，超过100个会报错
        int limit = 50;
        List<List<String>> pinsGroup = Lists.partition(pins, limit);
        for(List<String> list : pinsGroup) {
            List<InfoExportResult> userInsensitiveInfos = null;
            try {
                logger.info("userInfoExportServiceForNickName.getUserInsensitiveInfos|pins:{}",JsonUtil.toJSONString(list));
                userInsensitiveInfos = userInfoExportServiceForNickName.getUserInsensitiveInfos(list, 1);
                logger.info("UserInfoSDKServiceImpl.getUserInfoByPins|出参userInsensitiveInfos:{}",JsonUtil.toJSONString(userInsensitiveInfos));
            }catch (Exception e){
                logger.error("UserInfoSDKServiceImpl.getUserInfoByPins|根据用户pin批量查询账号昵称信息出错,直接返回原始pin数据",e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_GET_USER_INSENSITIVE_INFO,
                        System.currentTimeMillis(),
                        String.format("根据用户pin批量查询账号昵称信息出错。活动id=%s",MDC.get(SystemConstant.RX_LOGID)));
                continue;
            }

            if (CollectionUtil.isNotEmpty(userInsensitiveInfos)) {
                for (InfoExportResult info : userInsensitiveInfos) {
                    if (info != null && StringUtil.isNotBlank(info.getResultValue())) {
                        userInfoByPins.put(info.getPin(),info.getResultValue());
                    }
                }
            }
        }
        return userInfoByPins;
    }

    @AngelEyeInvoker(description = "查询用户实名姓名",paraDesc = "PIN")
    @JProfiler(jKey = "newnethp.front.UserInfoSDKServiceImpl.getUserAuthName", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public GetUserAuthInfoResponse getUserAuthName(String userPin) {
        if (StringUtil.isBlank(userPin)){
            return null;
        }
        PinRequest pinRequest = builPinRequest(userPin);
        GetUserAuthInfoResponse userAuthInfo = null;
        try {
            //https://joyspace.jd.com/pages/4hAzyqCPuLAMN8i0sgYN
            userAuthInfo = userResource.getUserAuthInfo(pinRequest);
            logger.info("newnethp.front.UserInfoSDKServiceImpl.getUserAuthName run end,pin={},pinRequest={},result={}",userPin,JsonUtil.toJSONString(pinRequest),JsonUtil.toJSONString(userAuthInfo));
        } catch (Exception e) {
            logger.error("newnethp.front.UserInfoSDKServiceImpl.getUserAuthName is error,pin={}",userPin,e);
        }
        if (userAuthInfo != null && "00000".equals(userAuthInfo.getResponseCode())){
            return userAuthInfo;
        }

        return null;
    }

    /**
     * 数科实名认证入参构建
     * @param userPin
     * @return
     */
    private PinRequest builPinRequest(String userPin) {
        String privateKey = "807a1a6ed33d4baaa744b007a4e932d3";
        PinRequest pinRequest = new PinRequest();
        pinRequest.setPin(userPin);
        pinRequest.setSysBizType(1);
        pinRequest.setCaller("WZLCApp1");
        pinRequest.setAppNo(1000);
        pinRequest.setSignature(Md5Utils.md5(pinRequest.getCaller()+"_"+pinRequest.getAppNo()+"_"+privateKey));

        pinRequest.setSystemNo(1);
        pinRequest.setIp(IpUtil.getInetAddressNoException(true));
        return pinRequest;
    }

    @AngelEyeInvoker(description = "查询用户实名扩展信息",paraDesc = "PIN")
    @JProfiler(jKey = "newnethp.front.UserInfoSDKServiceImpl.getCustomerExInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public CustomerExInfoVo getCustomerExInfo(String userPin) {
        if (StringUtil.isBlank(userPin)){
            return null;
        }
        PinRequest pinRequest = builPinRequest(userPin);
        CustomerExInfoVo customerExInfo = null;
        try {
            //https://joyspace.jd.com/pages/qWZz9pHCp5iQoXcOJ7uv
            customerExInfo = userExResource.getCustomerExInfo(pinRequest);
            logger.info("newnethp.front.UserInfoSDKServiceImpl.getCustomerExInfo run end,pin={},pinRequest={},result={}",userPin,JsonUtil.toJSONString(pinRequest),JsonUtil.toJSONString(customerExInfo));
        } catch (Exception e) {
            logger.error("newnethp.front.UserInfoSDKServiceImpl.getCustomerExInfo is error,pin={}",userPin,e);
        }
        if (customerExInfo != null && "00000".equals(customerExInfo.getResponseCode())){
            if (StringUtil.isNotBlank(customerExInfo.getBirthday())){
                Date yyyyMMdd = DateUtil.parseDateWithPatterns(customerExInfo.getBirthday(), "yyyyMMdd");
                customerExInfo.setBirthday(DateUtil.formatDate(yyyyMMdd, FrontConstant.PATIENTINFO_BIRTHDAY_STYLE));
            }
            //1男 2女 3保密
            if ("M".equals(customerExInfo.getSex())){
                customerExInfo.setSex("1");
            }else if ("F".equals(customerExInfo.getSex())){
                customerExInfo.setSex("2");
            }
            return customerExInfo;
        }
        return null;
    }
}
