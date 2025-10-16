package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicInformationServiceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CurrentContentFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.InformationDTO;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jdh.nethp.evaluate.client.dto.SimpleEvaluationDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 服务好评信息
 * @Author liliting1
 * @Date 2022/11/21 3:50 下午
 */
@Service("favourableCommentForService")
public class BuildFavourableCommentForServiceImpl  implements DynamicInformationBuildService {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(BuildFavourableCommentForServiceImpl.class);
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Autowired
    private UserInfoSDKService userInfoSDKService;

    @Override
    public void dynamicInformationBuild(String information, DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO, DynamicInformationDTO dynamicInformation) {
        Map<String, InformationDTO> informationMap = dynamicInformationConfigDTO.getInformationMap();
        InformationDTO informationDTO = informationMap.get(information);
        //好评条数
        Integer favorableInformationSize = informationDTO.getInformationSize();

        List<SimpleEvaluationDTO> last30GoodEvaluation = doctorEvaluationRemoteService.getLast30GoodEvaluation(dynamicInformationParam.getUserPin(),dynamicInformationParam.getTenantType());
        //真实好评信息为空时，构建假的好评信息
        if(CollectionUtil.isEmpty(last30GoodEvaluation)){
            logger.info("BuildFavourableCommentForServiceImpl->dynamicInformationBuild last30GoodEvaluation is null");
            List<String> userPinFade = dynamicInformationConfigDTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            //截取指定条数
            List<String> userPinFadeSubList =userPinFade.subList(0,favorableInformationSize);
            //获取昵称
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPinFadeSubList,dynamicInformationConfigDTO);
            buildFadeFavorableInformation(userPinFadeSubList,userInfoByPins,dynamicInformationConfigDTO,informationDTO,dynamicInformation);
        }
        //真实好评信息条数大于要返回的好评条数时，构建真实的好评信息
        else if (last30GoodEvaluation.size() >= favorableInformationSize){
            logger.info("BuildFavourableCommentForServiceImpl->dynamicInformationBuild last30GoodEvaluation is big then favorableInformationSize");
            List<SimpleEvaluationDTO> last30GoodEvaluationSubLis = last30GoodEvaluation.subList(0,favorableInformationSize);
            List<String> userPins = last30GoodEvaluationSubLis.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPins,dynamicInformationConfigDTO);
            buildRealFavorableInformation(last30GoodEvaluationSubLis,userInfoByPins, dynamicInformationConfigDTO,informationDTO,dynamicInformation);
        }
        //真实的好评信息条数小于要返回的好评条数是，先构建真实的好评信息，在构建假的好评信息
        else{
            logger.info("BuildFavourableCommentForServiceImpl->dynamicInformationBuild|have last30GoodEvaluation but need buildRealFavorableInformation");
            List<String> userPins = last30GoodEvaluation.stream().map(dto -> dto.getUserPin()).collect(Collectors.toList());
            List<String> userPinFade = dynamicInformationConfigDTO.getUserPins();
            //打乱顺序
            Collections.shuffle(userPinFade);
            List<String> userPinFadeSubList = userPinFade.subList(0,favorableInformationSize-userPins.size());

            List<String> userPinAll = new ArrayList<>();
            userPinAll.addAll(userPins);
            userPinAll.addAll(userPinFadeSubList);
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPinAll,dynamicInformationConfigDTO);
            buildRealFavorableInformation(last30GoodEvaluation,userInfoByPins, dynamicInformationConfigDTO,informationDTO,dynamicInformation);
            buildFadeFavorableInformation(userPinFadeSubList,userInfoByPins,dynamicInformationConfigDTO,informationDTO,dynamicInformation);
        }
    }

    /**
     * 构建好评真实数据
     * @param last30GoodEvaluation
     * @param userInfoByPins
     * @param dynamicInformationConfigDTO
     * @param informationDTO
     * @param dynamicInformation
     */
    public void buildRealFavorableInformation(List<SimpleEvaluationDTO> last30GoodEvaluation,Map<String, String> userInfoByPins, DynamicInformationConfigDTO dynamicInformationConfigDTO,InformationDTO informationDTO, DynamicInformationDTO dynamicInformation){
        List<String> favorableInformationList = new ArrayList<>();

        Random random = new Random();
        Map<String, String> serviceTypes = dynamicInformationConfigDTO.getServiceTypes();
        Set<String> serviceTypeKeys = serviceTypes.keySet();
        List<String>  serviceTypeKeyList= new ArrayList<>();
        serviceTypeKeyList.addAll(serviceTypeKeys);

        for(SimpleEvaluationDTO simpleEvaluationDTO:last30GoodEvaluation){
            String userPin = simpleEvaluationDTO.getUserPin();
            String nickName = userInfoByPins.get(userPin);
            if (StringUtil.isBlank(nickName)) {
                continue;
            }
            String maskNickName = getMask(nickName,dynamicInformationConfigDTO.getUserNickNameMaskIndex());
            int serviceTypeKeyIndex = random.nextInt(serviceTypeKeyList.size());
            String serviceTypeKey = serviceTypeKeyList.get(serviceTypeKeyIndex);
            String serviceTypeName = serviceTypes.get(serviceTypeKey);
            //防止掩码处理后数据为null导致空指针异常
            if (StringUtil.isBlank(maskNickName)) continue;
            //{用户昵称}给了{服务名称}好评
            String favorableInformation = informationDTO.getInformation();
            favorableInformationList.add(favorableInformation.replace("{nickName}",maskNickName).replace("{serviceTypeName}",serviceTypeName));
            if(favorableInformationList.size() >= informationDTO.getInformationSize()){
                break;
            }
        }
        buildDynamicInformation(dynamicInformation,favorableInformationList);
    }

    /**
     * 构建好评假数据
     * @param userPinFade
     * @param userInfoByPins
     * @param dynamicInformationConfigDTO
     * @param informationDTO
     * @param dynamicInformation
     */
    public void buildFadeFavorableInformation(List<String> userPinFade,Map<String, String> userInfoByPins, DynamicInformationConfigDTO dynamicInformationConfigDTO,InformationDTO informationDTO, DynamicInformationDTO dynamicInformation){
        List<String> favorableInformationList = new ArrayList<>();
        List<String> doctorNames = dynamicInformationConfigDTO.getDoctorNames();
        List<String> doctorNamesTem = new ArrayList<>();
        doctorNamesTem.addAll(doctorNames);
        logger.info("doctorNamesTem={}", JsonUtil.toJSONString(doctorNamesTem));
        Random random = new Random();
        Map<String, String> serviceTypes = dynamicInformationConfigDTO.getServiceTypes();
        Set<String> serviceTypeKeys = serviceTypes.keySet();
        List<String>  serviceTypeKeyList= new ArrayList<>();
        serviceTypeKeyList.addAll(serviceTypeKeys);
        for(String userPin :userPinFade){
            String nickName = userInfoByPins.get(userPin);
            String maskNickName = getMask(nickName,dynamicInformationConfigDTO.getUserNickNameMaskIndex());
            if(doctorNamesTem.size()==0){
                break;
            }
            int serviceTypeKeyIndex = random.nextInt(serviceTypeKeyList.size());
            String serviceTypeKey = serviceTypeKeyList.get(serviceTypeKeyIndex);
            String serviceTypeName = serviceTypes.get(serviceTypeKey);
            //防止掩码处理后数据为null导致空指针异常
            if (StringUtil.isBlank(maskNickName)) continue;
            //{用户昵称}给了{服务名称}好评
            String favorableInformation = informationDTO.getInformation();
            favorableInformationList.add(favorableInformation.replace("{nickName}",maskNickName).replace("{serviceTypeName}",serviceTypeName));
            if(favorableInformationList.size() >= informationDTO.getInformationSize()){
                break;
            }
        }

        buildDynamicInformation(dynamicInformation,favorableInformationList);
    }

    /**
     * 构建动态信息
     * @param dynamicInformation
     * @param favorableInformationList
     */
    public void buildDynamicInformation(DynamicInformationDTO dynamicInformation,List<String> favorableInformationList){
        if(CollectionUtils.isEmpty(dynamicInformation.getFavorableInformation())){
            dynamicInformation.setFavorableInformation(favorableInformationList);
        }else {
            dynamicInformation.getFavorableInformation().addAll(favorableInformationList);
        }

        //打乱后的数据
        if(CollectionUtils.isEmpty(dynamicInformation.getHybridInformation())){
            Set<String> informationSet = new HashSet<String>();
            informationSet.addAll(favorableInformationList);
            dynamicInformation.setHybridInformation(informationSet);
        }else {
            dynamicInformation.getHybridInformation().addAll(favorableInformationList);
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

    public static void main(String[] args) {

        String sourceData ="fdfd";
        MaskDTO maskDTO = new MaskDTO();
        maskDTO.setMaskStart(0);
        maskDTO.setMaskEnd(1);
        maskDTO.setStartNum(3);
        String aa =MaskUtil.maskWithStartNum(maskDTO.getMaskStart(), maskDTO.getMaskEnd(), sourceData,maskDTO.getStartNum());
        System.out.println(aa);
    }
}