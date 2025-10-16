package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jdh.nethp.evaluate.client.dto.SimpleEvaluationDTO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 构建好评信息
 * 该组件是医生好评信息
 * author zhangshaodi
 *
 * @date 2023/1/18 16:19
 */
@Service("favorableInformationV2")
public class BuildFavorableInformationV2Impl implements DynamicInformationBuildServiceV2 {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {

        //好评条数
        Integer favorableInformationSize = pageComponentV3DTO.getInformationSize();
        //获取最新的30条好评
        List<SimpleEvaluationDTO> last30GoodEvaluation = doctorEvaluationRemoteService.getLast30GoodEvaluation(dynamicInformationParam.getUserPin(),dynamicInformationParam.getTenantType());
        logger.info("favorableInformationV2 last30GoodEvaluation:{}", JsonUtil.toJSONString(last30GoodEvaluation));

        //无好评时，直接构建假的好pin信息
        if(CollectionUtil.isEmpty(last30GoodEvaluation)){
            logger.info("BuildFavorableInformationV2Impl last30GoodEvaluation is null");
            List<String> userPinFade = dynamicInformationConfigV3DTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            //截取指定条数
            List<String> userPinFadeSubList =userPinFade.subList(0,favorableInformationSize);
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(userPinFadeSubList,dynamicInformationConfigV3DTO);
            //构建好评假数据
            return buildFadeFavorableInformation(dynamicInformationDTO,userPinFade,userInfoByPins, dynamicInformationConfigV3DTO, pageComponentV3DTO);
        }
        //截取好评信息 并获取对应的userPin
        int subIndex = last30GoodEvaluation.size() > favorableInformationSize ? favorableInformationSize : last30GoodEvaluation.size();
        List<SimpleEvaluationDTO> last30GoodEvaluationSubLis = last30GoodEvaluation.subList(0,subIndex);
        logger.info("favorableInformationV2 last30GoodEvaluationSubLis:{}",JsonUtil.toJSONString(last30GoodEvaluationSubLis));
        List<String> userPins = last30GoodEvaluationSubLis.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());
        //获取假的userPin 用于真实好评不够时填充数据
        List<String> userPinFade = dynamicInformationConfigV3DTO.getUserPins();
        //打乱顺序
        Collections.shuffle(userPinFade);
        List<String> userPinFadeSubList = userPinFade.subList(0,favorableInformationSize-userPins.size());
        //获取pin对应的昵称
        List<String> userPinAll = new ArrayList<>();
        userPinAll.addAll(userPins);
        userPinAll.addAll(userPinFadeSubList);
        Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(userPinAll,dynamicInformationConfigV3DTO);
        logger.info("favorableInformationV2 userInfoByPins:{}",JsonUtil.toJSONString(userInfoByPins));
        List<String> favorableInformationList = new ArrayList<>();
        //构建好评真实数据
        List<String> realFavorableInformation = buildRealFavorableInformation(dynamicInformationDTO,last30GoodEvaluationSubLis, userInfoByPins, dynamicInformationConfigV3DTO, pageComponentV3DTO);
        favorableInformationList.addAll(realFavorableInformation);
        //构建好评假数据
        List<String> fadeFavorableInformation = buildFadeFavorableInformation(dynamicInformationDTO,userPinFadeSubList,userInfoByPins, dynamicInformationConfigV3DTO, pageComponentV3DTO);
        favorableInformationList.addAll(fadeFavorableInformation);
        return favorableInformationList;
    }

    /**
     * 构建好评真实数据
     * @param dynamicInformationDTO
     * @param last30GoodEvaluation
     * @param userInfoByPins
     * @param dynamicInformationConfigV3DTO
     * @param pageComponentV3DTO
     * @return
     */
    public List<String> buildRealFavorableInformation(DynamicInformationDTO dynamicInformationDTO,List<SimpleEvaluationDTO> last30GoodEvaluation, Map<String, String> userInfoByPins, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, PageComponentV3DTO pageComponentV3DTO){
        List<String> favorableInformationList = new ArrayList<>();
        try {
            for(SimpleEvaluationDTO simpleEvaluationDTO:last30GoodEvaluation){
                String userPin = simpleEvaluationDTO.getUserPin();
                String nickName = userInfoByPins.get(userPin);
                if (StringUtil.isBlank(nickName)) {
                    continue;
                }

                String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));
                //{用户昵称}刚给了{医生姓名}医生好评
                String favorableInformation = pageComponentV3DTO.getInformation();
                String info = favorableInformation.replace("{nickName}",maskNickName);

                String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO, dynamicInformationConfigV3DTO,info,simpleEvaluationDTO);
                if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                    favorableInformationList.add(dealResult);
                }
            }
            setFavorableInformation(dynamicInformationDTO,favorableInformationList);
        }catch (Exception e){
            logger.error("BuildFavorableInformationV2Impl#buildRealFavorableInformation error",e);
        }
        logger.info("favorableInformationList ={}",JsonUtil.toJSONString(favorableInformationList));
        return favorableInformationList;
    }

    /**
     * 构建好评假数据
     * @param dynamicInformationDTO
     * @param userInfoByPins
     * @param dynamicInformationConfigV3DTO
     * @param pageComponentV3DTO
     * @return
     */
    public List<String> buildFadeFavorableInformation(DynamicInformationDTO dynamicInformationDTO,List<String> userPinFadeSubList,Map<String, String> userInfoByPins, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO,PageComponentV3DTO pageComponentV3DTO){
        List<String> favorableInformationList = new ArrayList<>();
        try{
            for(String userPin : userPinFadeSubList){
                String nickName = userInfoByPins.get(userPin);
                //对昵称掩码
                String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));
                String favorableInformation = pageComponentV3DTO.getInformation();
                String info = favorableInformation.replace("{nickName}",maskNickName);

                String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO, dynamicInformationConfigV3DTO,info,null);
                if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                    favorableInformationList.add(dealResult);
                }
            }
            setFavorableInformation(dynamicInformationDTO,favorableInformationList);
        }catch (Exception e){
            logger.error("BuildFavorableInformationV2Impl#buildFadeFavorableInformation error",e);
        }
        logger.info("BuildFavorableInformationV2Impl favorableInformationList={}",JsonUtil.toJSONString(favorableInformationList));
        return favorableInformationList;
    }

    /**
     * 给好评字段设值（兼容已用此字段的业务）
     * @param dynamicInformationDTO
     * @param favorableInformationList
     */
    public void setFavorableInformation(DynamicInformationDTO dynamicInformationDTO,List<String> favorableInformationList){
        if(CollectionUtil.isEmpty(dynamicInformationDTO.getFavorableInformation())){
            dynamicInformationDTO.setFavorableInformation(favorableInformationList);
        }else {
            dynamicInformationDTO.getFavorableInformation().addAll(favorableInformationList);
        }
    }
}
