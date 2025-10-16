package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetailafter;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 重置服务时常组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("reSetServiceTime")
public class ReSetServiceTimeUnitImpl implements DoctorDetailAfterBuildServiceUnit {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_after_reSetServiceTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_after_reSetServiceTime start");

        List<Services> serviceList = doctorDetailResponse.getServiceList();
        if(CollectionUtils.isEmpty(serviceList)){
            return;
        }
        log.info("doctor_detail_frame_after_reSetServiceTime serviceList = {}", JsonUtil.toJSONString(serviceList));

        for(Services services : serviceList){

            if(services.getServiceTypeId() == null || services.getBusinessTypeId() == null ){
                log.info("doctor_detail_frame_after_reSetServiceTime -> services={}", JsonUtil.toJSONString(services));
                continue;
            }

            if (services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 0) {
                Long doctorId = doctorDetailResponse.getDoctorId();
                String tenantId = doctorDetailResponse.getTenantId();
                Long skuId = services.getSkuId();
                DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                clientParam.setSkuId(skuId);
                clientParam.setTenantId(tenantId);
                clientParam.setDocId(doctorId);

                DoctorServiceInfoClientDTO doctorServiceInfoClient = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);

                if(Objects.isNull(doctorServiceInfoClient)){
                    log.info("doctor_detail_frame_after_reSetServiceTime -> doctorServiceInfoClient is null");
                    continue;
                }

                Integer serviceLength = 0;
                if(services.getServiceTypeId() == 1){
                    serviceLength = doctorServiceInfoClient.getServiceLength();
                }else {
                    serviceLength = doctorServiceInfoClient.getTelephoneServiceLength();
                }
                log.info("doctor_detail_frame_after_reSetServiceTime -> serviceLength={}",serviceLength);
                //小于5分钟不用主数据服务时长
                if(Objects.isNull(serviceLength) || serviceLength < 300){
                    log.info("doctor_detail_frame_after_reSetServiceTime -> serviceLength is null");
                    String desc = services.getDesc();
                    if(StringUtil.isNotBlank(desc) && desc.contains("{time}")){
                        String replace = desc.replace("{time}", services.getServiceSceneTime());
                        services.setDesc(replace);
                    }
                    String extDesc = services.getExtDesc();
                    if(StringUtil.isNotBlank(extDesc) && extDesc.contains("{time}")){
                        String replace = extDesc.replace("{time}", services.getServiceSceneTime());
                        services.setExtDesc(replace);
                    }
                    continue;
                }
                Integer minute = serviceLength / 60;
                String hour = minuteToHour(minute);
                log.info("doctor_detail_frame_after_reSetServiceTime -> hour={}",hour);
                services.setServiceSceneTime(hour);
                String desc = services.getDesc();
                if(StringUtil.isNotBlank(desc) && desc.contains("{time}")){
                    String replace = desc.replace("{time}", services.getServiceSceneTime());
                    services.setDesc(replace);
                }
                String extDesc = services.getExtDesc();
                if(StringUtil.isNotBlank(extDesc) && extDesc.contains("{time}")){
                    String replace = extDesc.replace("{time}", services.getServiceSceneTime());
                    services.setExtDesc(replace);
                }

                log.info("doctor_detail_frame_after_reSetServiceTime -> services={}",JsonUtil.toJSONString(services));
            }
        }
    }

    /**
     * 分钟转小时
     *
     * @param minute 分钟
     * @return 小时
     */
    private String minuteToHour(Integer minute) {

        String resultStr;
        String defaultTime = "0时0分";
        String hourStr = "小时";
        String minStr = "分钟";
        int hourUnit = 60;
        if (minute != null) {
            if (minute != 0) {
                if (minute / hourUnit == 0) {
                    resultStr = minute % hourUnit + minStr;
                } else {
                    if (minute % hourUnit == 0) {
                        resultStr = minute / hourUnit + hourStr;
                    } else {
                        resultStr = (minute / hourUnit + hourStr + minute % hourUnit + minStr);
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
