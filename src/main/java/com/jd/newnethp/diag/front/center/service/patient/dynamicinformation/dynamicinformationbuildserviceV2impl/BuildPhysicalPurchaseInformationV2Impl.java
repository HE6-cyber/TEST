package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 构建实物信息
 * author zhangshaodi
 * {用户昵称} + {实物信息}
 * @date 2023/1/18 17:18
 */
@Service("physicalPurchaseInformationV2")
public class BuildPhysicalPurchaseInformationV2Impl implements DynamicInformationBuildServiceV2 {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    /**
     * 用户信息查询接口
     */
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Override
    public List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {

        //获取userPin
        List<String> shufflePins = getUserPins(pageComponentV3DTO, dynamicInformationConfigV3DTO);
        //查询userPin对应昵称
        Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(shufflePins,dynamicInformationConfigV3DTO);
        logger.info("physicalPurchaseInformationV2 userInfoByPins:{}",JsonUtil.toJSONString(userInfoByPins));
        if (Objects.isNull(userInfoByPins) || CollectionUtil.isEmpty(userInfoByPins.values())) {
            logger.info("BuildPhysicalPurchaseInformationV2Impl.buildDynamicInformationDTO|查询到的userMsmInfoByPins为空");
            return new ArrayList<>();
        }
        return buildPhysicalPurchaseInformation(dynamicInformationDTO,userInfoByPins, pageComponentV3DTO, dynamicInformationConfigV3DTO);
    }

    /**
     * 获取userPin
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @return
     */
    private List<String> getUserPins(PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO){
        //实物数据条数
        Integer physicalPurchaseInformationSize = pageComponentV3DTO.getInformationSize();

        //配置的userPin
        List<String> userPins = dynamicInformationConfigV3DTO.getUserPins();
        //把数量限制前置，避免不必要的查询
        Collections.shuffle(userPins);
        List<String> shufflePins = userPins.subList(0,Math.min(physicalPurchaseInformationSize,userPins.size()));
        return shufflePins;
    }

    /**
     * 构建实物信息
     * @param dynamicInformationDTO
     * @param userInfoByPins
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @return
     */
    public List<String> buildPhysicalPurchaseInformation(DynamicInformationDTO dynamicInformationDTO,Map<String, String> userInfoByPins, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO){
        List<String> physicalPurchaseInformationList = new ArrayList<>();
        try {
            Collection<String> values = userInfoByPins.values();
            for(String nickName : values){
                //对昵称掩码
                String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));
                String favorableInformation = pageComponentV3DTO.getInformation();
                String information = favorableInformation.replace("{nickName}",maskNickName);
                String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO,dynamicInformationConfigV3DTO,information, null);
                if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                    physicalPurchaseInformationList.add(dealResult);
                }
            }
            //给实物信息设值（兼容已用此字段的业务）
            dynamicInformationDTO.setPhysicalPurchaseInformation(physicalPurchaseInformationList);
        }catch (Exception e){
            logger.error("BuildPhysicalPurchaseInformationV2Impl#buildFadeFavorableInformation error",e);
        }
        logger.info("BuildPhysicalPurchaseInformationV2Impl physicalPurchaseInformationList={}", JsonUtil.toJSONString(physicalPurchaseInformationList));
        return physicalPurchaseInformationList;
    }
}
