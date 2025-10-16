package com.jd.newnethp.diag.front.center.service.vega.script

import java.util.*
import com.alibaba.fastjson.JSON
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.util.CollectionUtils

/**
 * 对医生服务时间设置
 * author zhangshaodi
 * @date 2023/5/12 16:08
 */
class SetServiceDiagTimeFass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    /**
     * 默认问诊时长
     */
    private final static String DEFAULT_DIAG_TIME = "30分钟";
    @Override
    Object run() {
        Binding binding = this.getBinding();
        log.info("SetServiceDiagTimeFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("SetServiceDiagTimeFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> paramMap = (Map<String, Object>)paramObj;

        Object doctorServiceInfoConfigObject = paramMap.get("doctorServiceInfoConfig");
        if(Objects.isNull(doctorServiceInfoConfigObject)){
            log.error("SetServiceDiagTimeFass doctorServiceInfoConfigObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorServiceInfoConfig doctorServiceInfoConfig = (DoctorServiceInfoConfig)doctorServiceInfoConfigObject;

        Object serviceSceneKeyObject = paramMap.get("serviceSceneKey");
        if(Objects.isNull(serviceSceneKeyObject)){
            log.error("SetServiceDiagTimeFass serviceSceneKeyObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String serviceSceneKey = (String)serviceSceneKeyObject;

        Object servicesObject = paramMap.get("services");
        if(Objects.isNull(servicesObject)){
            log.error("SetServiceDiagTimeFass servicesObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Services services = (Services)servicesObject;
        log.info("doctor_detail_frame_doctorDetailServiceInfo->setServiceDiagTime->doctorId={}",services.getDoctorId());
        setServiceTime(doctorServiceInfoConfig,serviceSceneKey,services)
        return services;
    }

    private void setServiceTime(DoctorServiceInfoConfig doctorServiceInfoConfig, String serviceSceneKey, Services services) {
        Map<String, Object> subListInfoMap = doctorServiceInfoConfig.getSubListInfo();
        String serviceDiagTime = DEFAULT_DIAG_TIME;
        Boolean existsSubScene = false;
        if (CollectionUtils.isEmpty(subListInfoMap)) {
            log.error("doctor_detail_frame_doctorDetailServiceInfo->setServiceTime->未设置问诊时长");
            return;
        }

        log.info("doctor_detail_frame_doctorDetailServiceInfo->setServiceTime->serviceTypeId={},doctorId={}",services.getServiceTypeId(), JsonUtil.toJSONString(services));
        /**
         * 判断配置的时间是否需要计算下
         * 1、以前是配置的分钟数，获取到后需要计算成小时
         * 2、现在发现这种方式不好使，于是直接配成了最终的时间 比如2小时、1个月等时间
         */
        Boolean countServiceTime = true;
        Boolean countServiceTimeConfig = doctorServiceInfoConfig.getCountServiceTime();

        if(countServiceTimeConfig != null){
            countServiceTime= countServiceTimeConfig;
        }

        for (Map.Entry<String, Object> item : subListInfoMap.entrySet()) {
            String subScene = item.getKey();
            Object configMinute = item.getValue();
            if (Objects.equals(subScene,serviceSceneKey)) {
                existsSubScene = true;

                if(countServiceTime){
                    Integer minute = Integer.parseInt(configMinute.toString());
                    //特殊处理，门诊加号没有问诊时间
                    if(Integer.valueOf(0).equals(minute)){
                        serviceDiagTime=null;
                    }else {
                        serviceDiagTime = minuteToHour(minute);
                    }
                } else {
                    String serviceDiagTimeConfig = configMinute.toString();
                    serviceDiagTime = serviceDiagTimeConfig;
                    //特殊处理，门诊加号没有问诊时间
                    if("0".equals(serviceDiagTimeConfig)){
                        serviceDiagTime=null;
                    }
                }
                break;
            }
        }
        if (!existsSubScene) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->setServiceDiagTime->未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceInfoConfig));
        } else {
            services.setServiceSceneTime(serviceDiagTime);
        }
    }

    /**
     * 分钟转小时
     *
     * @param minute
     * @return
     */
        private String minuteToHour(Integer minute) {
            String resultStr = "";
            String defaultTime = "0时0分";
            String hourStr = "小时";
            String minStr = "分钟";
            int hourUnit = 60;
            if (minute != null) {
                if (minute != 0) {
                    if ((minute / hourUnit) as int == 0) {
                        resultStr = minute % hourUnit + minStr;
                    } else {
                        if (minute % hourUnit == 0) {
                            resultStr = minute / hourUnit + hourStr;
                        } else {
                            resultStr = ((minute / hourUnit) as int + hourStr + minute % hourUnit + minStr);
                        }
                    }
                } else {
                    resultStr = defaultTime;
                }
            } else {
                resultStr = defaultTime;
            }
            return resultStr;
        }
}
