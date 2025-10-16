package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetailafter;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.RecommendServiceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 门诊大厅服务过滤
 *
 * 组件已废弃
 */
@Deprecated
@Component("serviceFilterList")
public class DoctorDetailServiceFilterListImpl implements DoctorDetailAfterBuildServiceUnit {

    Logger logger = LoggerFactory.getLogger(DoctorDetailServiceFilterListImpl.class);

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 组装医生服务信息
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_after_serviceFilterList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctor_detail_frame_serviceFilterList->组件开始");
            //门诊大厅服务
            RecommendServiceDTO recommendServiceDTO = doctorDetailResponse.getRecommendServiceDTO();
            if (null == recommendServiceDTO || CollectionUtil.isEmpty(recommendServiceDTO.getHallServiceList())){
                logger.info("doctor_detail_frame_serviceFilterList->recommendServiceDTO is null");
                return;
            }
            List<Services> hallServiceList = recommendServiceDTO.getHallServiceList();
            if(CollectionUtil.isEmpty(hallServiceList)){
                logger.info("doctor_detail_frame_serviceFilterList->hallServiceList is null");
                return;
            }
            List<String> hallServices = new ArrayList<>();
            hallServiceList.forEach( services -> hallServices.add(services.getBusinessTypeId().toString()+ "-"
                    + services.getServiceTypeId().toString()));
            //普通服务
            List<Services> servicesList = doctorDetailResponse.getServiceList();
            if(CollectionUtil.isEmpty(servicesList)){
                logger.info("doctor_detail_frame_serviceFilterList->servicesList is null");
                return;
            }
            Iterator<Services> iterator=servicesList.iterator();
            while(iterator.hasNext()){
                Services services=iterator.next();
                String serviceKey = services.getBusinessTypeId().toString()+ "-"
                        + services.getServiceTypeId().toString();
                if (hallServices.contains(serviceKey)){
                    iterator.remove();
                }
            }
        } catch (Exception e) {
            logger.error("doctor_detail_frame_serviceFilterList->医生服务接口解析失败", e);
        }
    }
}
