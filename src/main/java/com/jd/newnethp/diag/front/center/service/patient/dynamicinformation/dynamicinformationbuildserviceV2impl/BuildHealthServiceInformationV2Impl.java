package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagIngNewExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.trade.center.identify.export.dto.DiagIngInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 构建服务信息
 * author zhangshaodi
 * {用户昵称}下单了{服务单类型}
 * @date 2023/1/18 17:05
 */
@Service("healthServiceInformationV2")
public class BuildHealthServiceInformationV2Impl implements DynamicInformationBuildServiceV2 {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DiagIngNewExportRpc diagIngNewExportRpc;
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {

        //服务信息条数
        Integer healthServiceInformationSize = pageComponentV3DTO.getInformationSize();

        List<DiagIngInfo> diagIngInfos = diagIngNewExportRpc.queryDiagIngNew(dynamicInformationParam.getUserPin());

        //过滤一下需要展示的服务类型
        if(CollectionUtil.isNotEmpty(diagIngInfos)){
            String pageFrom = dynamicInformationParam.getPageFrom();
            String jsonS = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMICINFORMATION_RULE + pageFrom, "{}");
            JSONObject skinDepartmentRule = JsonUtil.parseObject(jsonS);
            JSONObject healthServiceInformationRule = skinDepartmentRule.getJSONObject("healthServiceInformation");
            if(healthServiceInformationRule != null){
                JSONArray serviceTypeList = healthServiceInformationRule.getJSONArray("serviceTypeList");
                if(CollectionUtil.isNotEmpty(serviceTypeList)){
                    diagIngInfos = diagIngInfos.stream().filter(item -> serviceTypeList.contains(item.getServiceType())).collect(Collectors.toList());
                }
            }
        }

        if(CollectionUtil.isEmpty(diagIngInfos)){
            logger.info("BuildHealthServiceInformationV2Impl diagIngInfos is null");
            List<String> userPinFade = dynamicInformationConfigV3DTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            //截取指定条数
            List<String> userPinFadeSubList =userPinFade.subList(0,healthServiceInformationSize);
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(userPinFadeSubList,dynamicInformationConfigV3DTO);
            //构建假数据
            return buildFadeHealthServiceInformation(dynamicInformationDTO,userPinFadeSubList,userInfoByPins,pageComponentV3DTO,dynamicInformationConfigV3DTO);

        }

        //截取服务信息 并获取对应的userPin
        int subIndex = diagIngInfos.size() > healthServiceInformationSize ? healthServiceInformationSize : diagIngInfos.size();
        List<DiagIngInfo> diagIngInfosSubLis = diagIngInfos.subList(0,subIndex);
        logger.info("healthServiceInformationV2 diagIngInfosSubLis:{}",JsonUtil.toJSONString(diagIngInfosSubLis));
        List<String> userPins = diagIngInfosSubLis.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());

        //获取假的userPin 用于真实服务不够时填充数据
        List<String> userPinFade = dynamicInformationConfigV3DTO.getUserPins();
        //打乱顺序
        Collections.shuffle(userPinFade);
        List<String> userPinFadeSubList = userPinFade.subList(0,healthServiceInformationSize-userPins.size());

        //获取pin对应的昵称
        List<String> userPinAll = new ArrayList<>();
        userPinAll.addAll(userPins);
        userPinAll.addAll(userPinFadeSubList);
        Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(userPinAll,dynamicInformationConfigV3DTO);
        logger.info("healthServiceInformationV2 userInfoByPins:{}",JsonUtil.toJSONString(userInfoByPins));
        List<String> healthServiceInformationList = new ArrayList<>();
        //构建真实服务信息
        List<String> realHealthServiceInformation = buildRealHealthServiceInformation(dynamicInformationDTO,diagIngInfos, userInfoByPins,pageComponentV3DTO,dynamicInformationConfigV3DTO);
        healthServiceInformationList.addAll(realHealthServiceInformation);
        //填充假的服务信息
        List<String> fadeHealthServiceInformation = buildFadeHealthServiceInformation(dynamicInformationDTO,userPinFadeSubList,userInfoByPins,pageComponentV3DTO,dynamicInformationConfigV3DTO);
        healthServiceInformationList.addAll(fadeHealthServiceInformation);
        return healthServiceInformationList;
    }

    /**
     * 构建服务信息假数据
     * @param dynamicInformationDTO
     * @param userInfoByPins
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @return
     */
    public List<String> buildFadeHealthServiceInformation(DynamicInformationDTO dynamicInformationDTO,List<String> userPins,Map<String, String> userInfoByPins, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO){
        List<String> healthServiceInformationList = new ArrayList<>();
        try {

            for(String userPin :userPins){
                String nickName = userInfoByPins.get(userPin);
                //对昵称掩码
                String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));

                String favorableInformation = pageComponentV3DTO.getInformation();
                String information = favorableInformation.replace("{nickName}",maskNickName);

                String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO,dynamicInformationConfigV3DTO,information, null);
                if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                    healthServiceInformationList.add(dealResult);
                }
            }
            setHealthServiceInformation(dynamicInformationDTO,healthServiceInformationList);
        }catch (Exception e){
            logger.error("BuildHealthServiceInformationV2Impl#buildFadeFavorableInformation error",e);
        }
        logger.info("BuildHealthServiceInformationV2Impl healthServiceInformationList={}",JsonUtil.toJSONString(healthServiceInformationList));
        return healthServiceInformationList;
    }

    /**
     * 构建服务信息
     * @param dynamicInformationDTO
     * @param diagIngInfosSubLis
     * @param userInfoByPins
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @return
     */
    public List<String> buildRealHealthServiceInformation(DynamicInformationDTO dynamicInformationDTO,List<DiagIngInfo> diagIngInfosSubLis,Map<String, String> userInfoByPins, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO){
        List<String> healthServiceInformationList = new ArrayList<>();
        Map<String, String> serviceTypes = dynamicInformationConfigV3DTO.getServiceType();
        for(DiagIngInfo diagIngInfo:diagIngInfosSubLis){
            String userPin = diagIngInfo.getUserPin();
            String nickName = userInfoByPins.get(userPin);
            if (StringUtil.isBlank(nickName)){
                continue;
            }
            String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));

            Integer serviceType = diagIngInfo.getServiceType();
            String serviceName = serviceTypes.get(serviceType + "");
            //没有匹配到服务，取默认的
            if(StringUtil.isBlank(serviceName)){
                serviceName = serviceTypes.get("0");
            }
            //{用户昵称}下单了{服务单类型}
            String information = pageComponentV3DTO.getInformation().replace("{nickName}",maskNickName).replace("{serviceName}",serviceName);
            String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO,dynamicInformationConfigV3DTO,information,diagIngInfo);
            if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                healthServiceInformationList.add(dealResult);
            }
        }

        setHealthServiceInformation(dynamicInformationDTO,healthServiceInformationList);
        return healthServiceInformationList;
    }

    /**
     * 给服务信息设值（兼容已用此字段的业务）
     * @param dynamicInformationDTO
     * @param healthServiceInformationList
     */
    public void setHealthServiceInformation(DynamicInformationDTO dynamicInformationDTO,List<String> healthServiceInformationList){
        if(CollectionUtil.isEmpty(dynamicInformationDTO.getHealthServiceInformation())){
            dynamicInformationDTO.setHealthServiceInformation(healthServiceInformationList);
        }else {
            dynamicInformationDTO.getHealthServiceInformation().addAll(healthServiceInformationList);
        }
    }
}
