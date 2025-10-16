package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.service.patient.base.param.ActivitySkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorSkuInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 描述 获取医生服务的最低价格
 * author zhangshaodi
 *
 * @date 2022/6/16 10:41
 */
@Component("lowestPrice")
public class DoctorServiceLowestPriceImpl implements DoctorDetailServiceUnit {
    Logger logger = LoggerFactory.getLogger(DoctorServiceLowestPriceImpl.class);

    @Resource
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_lowestPrice", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctor_detail_frame_lowestPrice->doctorId={}, serviceList={}", doctorDetail.getDoctorId(),JsonUtil.toJSONString(doctorDetail.getDoctorServiceInfoClientDTO()));
            logger.info("doctor_detail_frame_lowestPrice->doctorDetailResponse={}",JsonUtil.toJSONString(doctorDetailResponse));
            logger.info("doctor_detail_frame_lowestPrice->doctorDetailConfigModule.getDoctorDetailConfig()={}", JsonUtil.toJSONString(doctorDetailConfigModule.getDoctorDetailConfig()));
            logger.info("doctor_detail_frame_lowestPrice->queryDoctorDetailParam.getDoctorActivity()={}", queryDoctorDetailParam.getDoctorActivity());

            List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO();
            //最低价
            BigDecimal lowestJdPrice = DoctorDetailConstant.DEFALT_LOWEST_JD_PRICE;
            try {
                //服务判空处理
                if(Objects.nonNull(serviceInfoList)){
                    lowestJdPrice = serviceInfoList.stream().filter(service -> Objects.nonNull(service)
                            && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus())
                            && SearchBuriedPointUtil.containsService(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode()))
                            .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice))
                            .map(DoctorServiceInfoClientDTO::getJdPrice).orElse(DoctorDetailConstant.DEFALT_LOWEST_JD_PRICE);
                }
            } catch (Exception e) {
                logger.error("doctor_detail_frame_lowestPrice->getLowest error", e);
            }
            Long doctorId = doctorDetail.getDoctorId();
            logger.info("doctor_detail_frame_lowestPrice->doctorId={},修正前 lowestJdPrice={}",doctorId,lowestJdPrice);

            Boolean localLifeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.LOCAL_LIFE_SWITCH, false);
            if(localLifeSwitch){
                //价格修正
                lowestJdPrice = priceRevision(doctorId, lowestJdPrice,doctorDetailConfigModule,queryDoctorDetailParam);
                logger.info("doctor_detail_frame_lowestPrice->doctorId={},修正后最低价为lowestJdPrice={}",doctorId,lowestJdPrice);
            }

            doctorDetailResponse.setLowestJdPrice(lowestJdPrice);
        } catch (Exception e) {
            logger.error("doctor_detail_frame_lowestPrice->lowestJdPrice get lowestJdPrice error", e);
        }
    }

    /**
     * 如果医生开通了义诊 并且义诊价格低于lowestJdPrice 则返回最低价
     * @param doctorId
     */
    public BigDecimal priceRevision(Long doctorId, BigDecimal lowestJdPrice, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam){

        //校验配置
        if(!checkConfig(doctorDetailConfigModule)){
            logger.info("doctor_detail_frame_lowestPrice->priceRevision lowestJdPrice");
            return lowestJdPrice;
        }

        List<ActivitySkuInfo> doctorActivity = queryDoctorDetailParam.getDoctorActivity();
        logger.info("doctor_detail_frame_lowestPrice->doctorActivity={}",JsonUtil.toJSONString(doctorActivity));
        //获取医生义诊价格
        List<BigDecimal> doctorActivityPrice = getDoctorActivityPrice(doctorId,doctorActivity);
        if(CollectionUtil.isEmpty(doctorActivityPrice)){
            logger.info("doctor_detail_frame_lowestPrice->lowestJdPrice");
            return lowestJdPrice;
        }
        //获取最低价格
        return getLowestJdPrice(lowestJdPrice,doctorActivityPrice);
    }

    /**
     * 校验配置
     * @param doctorDetailConfigModule
     * @return
     */
    public Boolean checkConfig(DoctorDetailModuleDTO doctorDetailConfigModule){
        Object doctorHeadConfig = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY);
        if (ObjectUtils.isEmpty(doctorHeadConfig)) {
            logger.info("doctor_detail_frame_lowestPrice->checkConfig priceRevision doctorHeadConfig is null");
            return false;
        }

        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(doctorHeadConfig.toString(), DoctorDetailHeadConfig.class);
        logger.info("doctor_detail_frame_lowestPrice->checkConfig priceRevision doctorDetailHeadConfig={}",JsonUtil.toJSONString(doctorDetailHeadConfig));

        if(doctorDetailHeadConfig.getDoctorServiceDataConfig() == null){
            logger.info("doctor_detail_frame_lowestPrice->checkConfig priceRevision doctorServiceDataConfig is null");
            return false;
        }

        logger.info("doctor_detail_frame_lowestPrice->checkConfig priceRevision showActivityFlag={}",doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowActivityFlag());
        if (!doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowActivityFlag()) {
            return false;
        }
        return true;
    }

    /**
     * 获取医生义诊价格
     * @param doctorId
     * @return
     */
    public List<BigDecimal> getDoctorActivityPrice(Long doctorId,List<ActivitySkuInfo> doctorActivity){

        List<BigDecimal> activityPriceList = new ArrayList<>();

        if(CollectionUtil.isEmpty(doctorActivity)){
            logger.info("doctor_detail_frame_lowestPrice->getDoctorActivityPrice doctorActivity is null doctorId={}",doctorId);
            return activityPriceList;
        }

        for (ActivitySkuInfo activitySkuInfo : doctorActivity){
            if(doctorId.equals(activitySkuInfo.getDoctorId())){
                logger.info("doctor_detail_frame_lowestPrice->getDoctorActivityPrice doctorId={}",doctorId);
                List<DoctorSkuInfo> doctorSkuLists = activitySkuInfo.getDoctorSkuLists();
                if(CollectionUtil.isEmpty(doctorSkuLists)){
                    return activityPriceList;
                }

                for (DoctorSkuInfo doctorSkuInfo : doctorSkuLists) {
                    activityPriceList.add(doctorSkuInfo.getActivityPrice());
                }
                return activityPriceList;
            }
        }
        logger.info("doctor_detail_frame_lowestPrice->match null doctorId={}",doctorId);
        return activityPriceList;
    }

    /**
     * 获取最低价格
     * @param lowestJdPrice
     * @param activityPriceList
     * @return
     */
    public BigDecimal getLowestJdPrice (BigDecimal lowestJdPrice,List<BigDecimal> activityPriceList){
        logger.info("doctor_detail_frame_lowestPrice->getLowestJdPrice");
        //取最低义诊价格
        BigDecimal minActivityPrice = Collections.min(activityPriceList);
        logger.info("doctor_detail_frame_lowestPrice->priceRevision minActivityPrice={}",minActivityPrice);
        //如果医生最低义诊价低于医生最低价  返回最低义诊价
        if (minActivityPrice.compareTo(lowestJdPrice) < 0){
            return minActivityPrice;
        }
        return lowestJdPrice;
    }
}
