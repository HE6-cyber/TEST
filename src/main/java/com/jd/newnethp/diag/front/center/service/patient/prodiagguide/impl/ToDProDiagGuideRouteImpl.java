package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingInfo;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.GreetingList;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagToDConfigurable;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.Data;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 简单的预问诊指导处理--只根据入参
 * @author zhangkai317
 */
@Component("toDProDiagGuide")
public class ToDProDiagGuideRouteImpl implements ProDiagGuideRoute {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ProDiagGuideUtils proDiagGuideUtils;

    @Autowired
    private ProDiagToDConfigurable proDiagToDConfigurable;

    @Override
    public ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext) {
        ProDiagGuideRoute defaultProDiagGuide = SpringContextHolder.getBean(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
        Boolean throwError = false;
        try{
            ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();
            BusinessConfig businessConfig = proDiagGuideContext.getBusinessConfig();
            String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
            throwError = businessConfig.getBoolean(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_THROW_ERROR);
            proDiagGuideUtils.initParamBeans(proDiagGuideContext,businessConfig,specialParam);
            Map originalParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_ORIGINAL_PARAM, Map.class);
            String toDScene = String.valueOf(originalParam.get("inquiryGuideScene"));
            assemblyGreeting(proDiagGuideContext,toDScene,proDiagGuideResultDTO);
            if(CollectionUtil.isEmpty(proDiagGuideResultDTO.getGreetings())){
                if(throwError != null && throwError){
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.GUIDE_ERROR);
                }
                logger.info("ToDProDiagGuideRouteImpl-->screening toD导诊语配置为空,走默认导诊语!");
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
                return defaultProDiagGuide.screening(proDiagGuideContext);
            }
            return proDiagGuideResultDTO;
        }catch (Exception e){
            if(throwError != null && throwError){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.GUIDE_ERROR);
            }
            logger.info("ToDProDiagGuideRouteImpl-->screening toD导诊语获取失败", e);
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
            return defaultProDiagGuide.screening(proDiagGuideContext);
        }

    }

    private void assemblyGreeting(ProDiagGuideContext proDiagGuideContext, String toDScene, ProDiagGuideResultDTO proDiagGuideResultDTO){
        try{
            logger.info("ToDProDiagGuideRouteImpl-->pin:{},toDScene:{}",proDiagGuideContext.getUserPin(),toDScene);
            String contextParamData = JsonUtil.toJSONStringWithDateFormat(proDiagGuideContext.getContextParam());
            logger.info("ToDProDiagGuideRouteImpl-->assemblyGreeting-->pin:{},contextParamData={}", proDiagGuideContext.getUserPin(),contextParamData);
            GreetingConfig relConfig = proDiagToDConfigurable.getGuideDetail(toDScene,proDiagGuideContext.getContextParam());
//            GreetingConfig relConfig = proDiagConfigurable.getGuideDetail(toDScene,proDiagGuideContext.getContextParam());
            if(Objects.isNull(relConfig)){
                logger.info("ToDProDiagGuideRouteImpl-->assemblyGreeting->没有筛选出具体配置!!");
                return;
            }
            String relConfigStr = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(relConfig),contextParamData);
            relConfig = JsonUtil.parseObject(relConfigStr,GreetingConfig.class);
            List<GreetingList> greetings = new ArrayList<>();
            for(GreetingInfo greetingInfo : relConfig.getGreetingInfoList()){
                GreetingList greetingList = new GreetingList();
                greetingList.setGreeting(greetingInfo.getGreeting());
                greetingList.setAction(greetingInfo.getAction());
                greetingList.setContinueMode(greetingInfo.getContinueMode());
                greetingList.setRole(greetingInfo.getRole());
                greetingList.setPauseMode(greetingInfo.getPauseMode());
                greetingList.setType(greetingInfo.getType());
                if(MapUtils.isNotEmpty(greetingInfo.getExtendData())){
                    // 注意,这里是为了兼容color,color解析不了JsonObject
                    Map<String,Object> map = (Map<String, Object>) getFinalResult(greetingInfo.getExtendData());
                    greetingList.setExtendData(map);
                }
                greetings.add(greetingList);
            }
            proDiagGuideResultDTO.setGreetings(greetings);
            proDiagGuideResultDTO.setCardBusinessScene(relConfig.getCardBusinessScene());
            proDiagGuideResultDTO.setCardBusinessService(relConfig.getCardBusinessService());
            proDiagGuideResultDTO.setSubmitOrderBusinessScene(relConfig.getSubmitOrderBusinessScene());
            proDiagGuideResultDTO.setRightProvider(StringUtil.isNotBlank(relConfig.getRightProvider())?Integer.parseInt(relConfig.getRightProvider()):null);
            proDiagGuideResultDTO.setRightsTotalNum(StringUtil.isNotBlank(relConfig.getRightsTotalNum())?Integer.parseInt(relConfig.getRightsTotalNum()):null);
            proDiagGuideResultDTO.setRightsResidueNum(StringUtil.isNotBlank(relConfig.getRightsResidueNum())?Integer.parseInt(relConfig.getRightsResidueNum()):null);
            proDiagGuideResultDTO.setDemotionFlag(StringUtil.isNotBlank(relConfig.getDemotionFlag()) ? Integer.parseInt(relConfig.getDemotionFlag()):null);
            if(MapUtils.isNotEmpty(relConfig.getExtendData())){
                // 注意,这里是为了兼容color,color解析不了JsonObject
                Map<String,Object> map = (Map<String, Object>) getFinalResult(relConfig.getExtendData());
                proDiagGuideResultDTO.setExtendData(map);
            }
        }catch (Exception e){
            logger.info("ToDProDiagGuideRouteImpl-->assemblyGreeting is error,pin:{}",proDiagGuideContext.getUserPin(),e);
        }
    }

    public Object getFinalResult(Object result){
        if(Objects.isNull(result)){
            return null;
        }
        if(result instanceof List){
            List emptyList = Lists.newArrayList();
            List listResult = (List)result;
            if(CollectionUtil.isEmpty(listResult)){
                return result;
            }
            listResult.forEach(data->{
                Object element = getFinalResult(data);
                if(Objects.nonNull(element)){
                    emptyList.add(element);
                }
            });
            if(CollectionUtil.isNotEmpty(emptyList)){
                return emptyList;
            }else{
                return null;
            }
        }
        if(result instanceof Map){
            Map emptyMap = Maps.newHashMap();
            Map mapResult = (Map) result;
            if(MapUtils.isEmpty(mapResult)){
                return null;
            }
            mapResult.forEach((k,v)->{
                Object element = getFinalResult(v);
                if(Objects.nonNull(element)){
                    emptyMap.put(k,element);
                }
            });
            return emptyMap;
        }
        if(StringUtil.isBlank(result.toString())){
            return null;
        }
        return result;
    }
}