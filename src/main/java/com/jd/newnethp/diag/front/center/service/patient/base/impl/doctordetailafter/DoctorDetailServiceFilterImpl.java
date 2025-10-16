package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetailafter;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorServiceFilterRule;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 医生服务过滤，如 两个服务 不能同时存在 可通过该组件过滤
 * author zhangshaodi
 *
 * @date 2023/5/18 22:07
 */
@Component("serviceFilter")
public class DoctorDetailServiceFilterImpl implements DoctorDetailAfterBuildServiceUnit {
    Logger logger = LoggerFactory.getLogger(DoctorDetailServiceFilterListImpl.class);
    @Override
    @JProfiler(jKey = "doctor_detail_frame_after_serviceFilter", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        logger.info("DoctorDetailServiceFilterImpl doctorId={}",doctorDetail.getDoctorId());
        List<Services> serviceList = doctorDetailResponse.getServiceList();
        if(CollectionUtils.isEmpty(serviceList)){
            logger.info("DoctorDetailServiceFilterImpl serviceList is null");
            return;
        }

        Map<String, Object> doctorDetailConfig = doctorDetailConfigModule.getDoctorDetailConfig();
        if(MapUtils.isEmpty(doctorDetailConfig) || doctorDetailConfig.get("serviceFilterRule") == null){
            logger.info("DoctorDetailServiceFilterImpl doctorDetailConfig is null");
            return;
        }

        List<DoctorServiceFilterRule> doctorServiceFilterRules = JsonUtil.parseObject(doctorDetailConfig.get("serviceFilterRule").toString(), new TypeReference<List<DoctorServiceFilterRule>>() {});
        logger.info("DoctorDetailServiceFilterImpl doctorServiceFilterRules={}",JsonUtil.toJSONString(doctorServiceFilterRules));
        if(CollectionUtils.isEmpty(doctorServiceFilterRules)){
            return;
        }

        for(DoctorServiceFilterRule doctorServiceFilterRule : doctorServiceFilterRules){
            List<String> coexistA = doctorServiceFilterRule.getCoexistA();
            List<String> coexistB = doctorServiceFilterRule.getCoexistB();
            if (CollectionUtil.isEmpty(coexistA) || CollectionUtils.isEmpty(coexistB)) {
                //配置为空时
                continue;
            }
            if (!matchA(coexistA, serviceList)) {
                //没有命中
                continue;
            }
            // 被命中 移除b的配置
            removeSkuByB(serviceList, doctorServiceFilterRule.getCoexistB());
            logger.info("DoctorDetailServiceFilterImpl serviceList Size3={}",serviceList.size());
        }
    }

    private Boolean matchA(List<String> coexistA,List<Services> serviceList){
        for(Services service : serviceList){
            Integer serviceTypeId = service.getServiceTypeId();
            Integer businessTypeId = service.getBusinessTypeId();
            String key = serviceTypeId+"-"+businessTypeId;
            if(coexistA.contains(key)){
                return true;
            }
        }
        return false;
    }

    private void removeSkuByB(List<Services> serviceList,List<String> coexistB){
        logger.info("DoctorDetailServiceFilterImpl serviceList Size={}",serviceList.size());
        List<Services> temServices = new ArrayList<Services>();
        temServices.addAll(serviceList);
        for (Services service : temServices){
            Integer serviceTypeId = service.getServiceTypeId();
            Integer businessTypeId = service.getBusinessTypeId();
            String key = serviceTypeId+"-"+businessTypeId;
            if(coexistB.contains(key)){
                logger.info("DoctorDetailServiceFilterImpl removeSkuByB key={}",key);
                serviceList.remove(service);
            }
        }
        logger.info("DoctorDetailServiceFilterImpl serviceList Size2={}",serviceList.size());
    }
}
