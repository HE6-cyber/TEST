package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.param.ClientInfo;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.service.patient.base.param.ActivitySkuInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.LocalLifeAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.LocalLifeService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorSkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 批量获取本地生活医生信息
 * author zhangshaodi
 *
 * @date 2022/7/5 14:39
 */
@Service
public class LocalLifeServiceImpl implements LocalLifeService {
    /**
     * 日志组件
     */
    Logger logger= LoggerFactory.getLogger(getClass());
    @Autowired
    private LocalLifeAsyncService localLifeAsyncService;

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public List<DoctorDetailConfigDTO> getDoctorDetailDataForLocalLifeBatch(String userPin, List<Long> doctorIds) {

        //构建返回集合体
        List<DoctorDetailConfigDTO> doctorDetailResponses = new ArrayList<>();
        if(CollectionUtils.isEmpty(doctorIds)){
            return doctorDetailResponses;
        }

        //入参doctorIds去重 并截取十条
        List<Long> duplicateDoctorIds = duplicateRemovalDoctorIds(doctorIds);
        //查寻医生义诊服务
        List<ActivitySkuInfo> doctorActivity = getDoctorActivity(duplicateDoctorIds);

        //批量异步查询医生信息
        asyncBathGetDoctorDetail(userPin,doctorDetailResponses,duplicateDoctorIds,doctorActivity);
        logger.info("LocalLifeServiceImpl-->getDoctorDetailDataForLocalLifeBatch-->userPin={} doctorDetailResponses={}", userPin,JSON.toJSONString(doctorDetailResponses));

        return reorderingDoctorDetailResponses(doctorIds,doctorDetailResponses);
    }

    /**
     * 入参doctorIds去重  并截取十条
     * @param doctorIds
     * @return
     */
    public List<Long> duplicateRemovalDoctorIds(List<Long> doctorIds){
        //医生id去重
        List<Long> returnList = doctorIds.stream().distinct().collect(Collectors.toList());
        //一次最多查十条
        if(returnList.size() > 10){
            returnList = returnList.subList(0, 10);
        }
        return returnList;
    }

    /**
     * 批量异步查询医生信息
     * @param userPin
     * @param doctorDetailResponses
     * @param duplicateDoctorIds
     * @return
     */
    public void asyncBathGetDoctorDetail(String userPin,List<DoctorDetailConfigDTO> doctorDetailResponses,List<Long> duplicateDoctorIds,List<ActivitySkuInfo> doctorActivity){

        Collection<Future<Boolean>> futures = new ArrayList<>();
        //批量异步查询医生信息
        for (Long doctorId : duplicateDoctorIds) {
            QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
            queryDoctorDetailParam.setDoctorId(doctorId);
            queryDoctorDetailParam.setPin(userPin);
            queryDoctorDetailParam.setStatus(-1);
            if(CollectionUtil.isNotEmpty(doctorActivity)){
                queryDoctorDetailParam.setDoctorActivity(doctorActivity);
            }
            Future<Boolean> booleanFuture = localLifeAsyncService.queryDoctorDataForLocalLife(doctorDetailResponses, queryDoctorDetailParam);
            futures.add(booleanFuture);
        }
        //阻塞主线程，等到其他线程返回结果才取消阻塞  超时时间设置为1秒
        for (Future<Boolean> future : futures) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("LocalLifeServiceImpl-->getDoctorDetailDataForLocalLifeBatch --> future.get", e);
            }
        }
    }


    /**
     * 返回结果重排序，要求和医生顺序和入参医生id顺序一致
     * @param doctorIds
     * @param doctorDetails
     * @return
     */
    public List<DoctorDetailConfigDTO> reorderingDoctorDetailResponses(List<Long> doctorIds,List<DoctorDetailConfigDTO> doctorDetails){
        Boolean localLifeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.LOCAL_LIFE_SWITCH, false);
        if(localLifeSwitch){
            if (CollectionUtils.isNotEmpty(doctorIds) && CollectionUtils.isNotEmpty(doctorDetails)){
                //构建返回集合体
                List<DoctorDetailConfigDTO> doctorDetailResponses = new ArrayList<>();
                //根据入参医生id顺序重排序
                doctorIds.stream().forEach(doctorId -> {
                    doctorDetails.stream().forEach(doctorDetail -> {
                        if (doctorId.equals(doctorDetail.getDoctorId())) {
                            doctorDetailResponses.add(doctorDetail);
                        }
                    });
                });
                logger.info("LocalLifeServiceImpl-->reorderingDoctorDetailResponses-->doctorDetailResponses={}", JSON.toJSONString(doctorDetailResponses));
                return doctorDetailResponses;
            }
        }
        logger.info("LocalLifeServiceImpl-->reorderingDoctorDetailResponses-->doctorDetails={}", JSON.toJSONString(doctorDetails));
        return doctorDetails;
    }

    public List<ActivitySkuInfo> getDoctorActivity(List<Long> doctorIds){
        List<ActivitySkuInfoDTO> doctorActivityInfoList = null;
        Boolean localLifeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.LOCAL_LIFE_SWITCH, false);
        if(localLifeSwitch){
            DoctorActivityInfoParam doctorActivityInfoParam = buildDoctorActivityInfoParam(doctorIds);
            //查询医生义诊信息
            doctorActivityInfoList = deductionInfoRpc.getDoctorActivityInfoList(doctorActivityInfoParam);
        }

        List<ActivitySkuInfo> doctorActivityInfo = new ArrayList<>();
        if(CollectionUtil.isEmpty(doctorActivityInfoList)){
            logger.info("DoctorServiceLowestPriceImpl priceRevision doctorActivityInfoList is null");
            return doctorActivityInfo;
        }

        for(ActivitySkuInfoDTO activitySkuInfoDTO : doctorActivityInfoList){
            List<DoctorSkuInfoDTO> doctorSkuLists = activitySkuInfoDTO.getDoctorSkuLists();
            if(CollectionUtil.isEmpty(doctorSkuLists)){
                continue;
            }

            ActivitySkuInfo activitySkuInfo=  new ActivitySkuInfo();
            activitySkuInfo.setDoctorId(activitySkuInfoDTO.getDoctorId());
            List<DoctorSkuInfo> doctorSkuInfos = buildDoctorSkuInfo(doctorSkuLists);
            activitySkuInfo.setDoctorSkuLists(doctorSkuInfos);

            doctorActivityInfo.add(activitySkuInfo);
        }
        logger.info("DoctorServiceLowestPriceImpl priceRevision doctorActivityInfo={}", JsonUtil.toJSONString(doctorActivityInfo));
        return doctorActivityInfo;
    }

    public List<DoctorSkuInfo> buildDoctorSkuInfo(List<DoctorSkuInfoDTO> doctorSkuInfoDTOLists){
        List<DoctorSkuInfo> doctorSkuList = new ArrayList<>();
        for(DoctorSkuInfoDTO doctorSkuInfoDTO : doctorSkuInfoDTOLists){
            DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
            BeanUtil.copyProperties(doctorSkuInfoDTO, doctorSkuInfo);
            doctorSkuList.add(doctorSkuInfo);
        }
        return doctorSkuList;
    }


    private DoctorActivityInfoParam buildDoctorActivityInfoParam(List<Long> doctorIds) {
        //活动id
        List<Integer> activityTypes = new ArrayList<>();
        activityTypes.add(ActivityTypeEnum.VOLUNTEER_DIAG.getId());
        DoctorActivityInfoParam doctorActivityInfoParam = new DoctorActivityInfoParam();
        doctorActivityInfoParam.setDoctorIds(doctorIds);
        doctorActivityInfoParam.setActivityType(activityTypes);

        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        doctorActivityInfoParam.setClientInfo(clientInfo);
        return doctorActivityInfoParam;
    }
}
