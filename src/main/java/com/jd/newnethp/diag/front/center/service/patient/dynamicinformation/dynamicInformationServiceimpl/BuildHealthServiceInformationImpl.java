package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicInformationServiceimpl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.InformationDTO;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagIngNewExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.trade.center.identify.export.dto.DiagIngInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 构建服务信息
 * author zhangshaodi
 *
 * @date 2022/9/21 14:07
 */

@Service("healthServiceInformation")
public class BuildHealthServiceInformationImpl implements DynamicInformationBuildService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DiagIngNewExportRpc diagIngNewExportRpc;
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public void dynamicInformationBuild(String information, DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO, DynamicInformationDTO dynamicInformation) {
        Map<String, InformationDTO> informationMap = dynamicInformationConfigDTO.getInformationMap();
        InformationDTO informationDTO = informationMap.get(information);
        //服务信息条数
        Integer healthServiceInformationSize = informationDTO.getInformationSize();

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
            logger.info("diagIngInfos is null");
            List<String> userPinFade = dynamicInformationConfigDTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            //截取指定条数
            List<String> userPinFadeSubList =userPinFade.subList(0,healthServiceInformationSize);
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPinFadeSubList,dynamicInformationConfigDTO);
            // todo 构建假数据
            buildFadeHealthServiceInformation(userPinFadeSubList,userInfoByPins,dynamicInformationConfigDTO,informationDTO,dynamicInformation);

        }else if(diagIngInfos.size() >= healthServiceInformationSize){

            logger.info("diagIngInfos big then healthServiceInformationSize");
            List<DiagIngInfo> diagIngInfosSubLis = diagIngInfos.subList(0,healthServiceInformationSize);
            List<String> userPins = diagIngInfosSubLis.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPins,dynamicInformationConfigDTO);
            // todo 构建真实的服务信息
            buildRealHealthServiceInformation(diagIngInfosSubLis,userInfoByPins, dynamicInformationConfigDTO,informationDTO,dynamicInformation);
        }else{
            logger.info("have diagIngInfos but need buildFadeHealthServiceInformation");
            List<String> userPins = diagIngInfos.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());
            List<String> userPinFade = dynamicInformationConfigDTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            List<String> userPinFadeSubList = userPinFade.subList(0,healthServiceInformationSize-userPins.size());

            List<String> userPinAll = new ArrayList<>();
            userPinAll.addAll(userPins);
            userPinAll.addAll(userPinFadeSubList);
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPinAll,dynamicInformationConfigDTO);
            // todo 构建好评信息  部分是假的
            buildRealHealthServiceInformation(diagIngInfos,userInfoByPins, dynamicInformationConfigDTO,informationDTO,dynamicInformation);
            buildFadeHealthServiceInformation(userPinFadeSubList,userInfoByPins,dynamicInformationConfigDTO,informationDTO,dynamicInformation);
        }
    }

    public void buildFadeHealthServiceInformation(List<String> userPinFade,Map<String, String> userInfoByPins, DynamicInformationConfigDTO dynamicInformationConfigDTO,InformationDTO informationDTO, DynamicInformationDTO dynamicInformation){
        List<String> healthServiceInformationList = new ArrayList<>();

        Map<String, String> serviceTypes = dynamicInformationConfigDTO.getServiceTypes();
        Set<String> serviceTypeKeys = serviceTypes.keySet();
        List<String>  serviceTypeKeyList= new ArrayList<>();
        serviceTypeKeyList.addAll(serviceTypeKeys);
        Random random = new Random();
        for(String userPin :userPinFade){
            String nickName = userInfoByPins.get(userPin);
            String maskNickName = getMask(nickName,dynamicInformationConfigDTO.getUserNickNameMaskIndex());

            int serviceTypeKeyIndex = random.nextInt(serviceTypeKeyList.size());
            String serviceTypeKey = serviceTypeKeyList.get(serviceTypeKeyIndex);
            String serviceTypeName = serviceTypes.get(serviceTypeKey);
            //避免掩码后数据为null导致的空指针异常
            if (StringUtil.isBlank(maskNickName) || StringUtil.isBlank(serviceTypeName)) continue;

            //{用户昵称}下单了{服务单类型}
            String favorableInformation = informationDTO.getInformation();
            healthServiceInformationList.add(favorableInformation.replace("{nickName}",maskNickName).replace("{serviceTypeName}",serviceTypeName));
        }

        buildDynamicInformation(dynamicInformation,healthServiceInformationList);
    }

    public void buildRealHealthServiceInformation(List<DiagIngInfo> diagIngInfosSubLis,Map<String, String> userInfoByPins, DynamicInformationConfigDTO dynamicInformationConfigDTO,InformationDTO informationDTO, DynamicInformationDTO dynamicInformation){
        List<String> healthServiceInformationList = new ArrayList<>();
        Map<String, String> serviceTypes = dynamicInformationConfigDTO.getServiceTypes();
        for(DiagIngInfo diagIngInfo:diagIngInfosSubLis){
            String userPin = diagIngInfo.getUserPin();
            String nickName = userInfoByPins.get(userPin);
            if (StringUtil.isBlank(nickName)){
                continue;
            }
            String maskNickName = getMask(nickName,dynamicInformationConfigDTO.getUserNickNameMaskIndex());

            Integer serviceType = diagIngInfo.getServiceType();
            String serviceTypeName = serviceTypes.get(serviceType + "");
            //没有匹配到服务，取默认的
            if(StringUtil.isBlank(serviceTypeName)){
                serviceTypeName = serviceTypes.get("0");
            }
            //{用户昵称}下单了{服务单类型}
            String information = informationDTO.getInformation();
            healthServiceInformationList.add(information.replace("{nickName}",maskNickName).replace("{serviceTypeName}",serviceTypeName));

        }

        buildDynamicInformation(dynamicInformation,healthServiceInformationList);
    }
    public void buildDynamicInformation(DynamicInformationDTO dynamicInformation,List<String> healthServiceInformationList){
        if(CollectionUtils.isEmpty(dynamicInformation.getHealthServiceInformation())){
            dynamicInformation.setHealthServiceInformation(healthServiceInformationList);
        }else {
            dynamicInformation.getHealthServiceInformation().addAll(healthServiceInformationList);
        }

        //打乱后的数据
        if(CollectionUtils.isEmpty(dynamicInformation.getHybridInformation())){
            Set<String> informationSet = new HashSet<String>();
            informationSet.addAll(healthServiceInformationList);
            dynamicInformation.setHybridInformation(informationSet);
        }else {
            dynamicInformation.getHybridInformation().addAll(healthServiceInformationList);
        }
    }
    /**
     * 获取掩码信息
     * @param sourceData
     * @param maskDTO
     * @return
     */
    public String getMask(String sourceData, MaskDTO maskDTO){
        if(maskDTO == null){
            maskDTO = new MaskDTO();
            maskDTO.setMaskStart(1);
            maskDTO.setMaskEnd(1);
            maskDTO.setStartNum(3);
        }
        return MaskUtil.maskWithStartNum(maskDTO.getMaskStart(), maskDTO.getMaskEnd(), sourceData,maskDTO.getStartNum());
    }
}
