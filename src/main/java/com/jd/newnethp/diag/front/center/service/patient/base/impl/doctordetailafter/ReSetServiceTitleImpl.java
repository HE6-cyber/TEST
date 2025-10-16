package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetailafter;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 重置某服务的文案
 * author zhangshaodi
 *
 * @date 2023/5/29 20:47
 */
@Component("reSetServiceTitle")
public class ReSetServiceTitleImpl implements DoctorDetailAfterBuildServiceUnit {
    Logger logger = LoggerFactory.getLogger(DoctorDetailServiceFilterListImpl.class);
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    @JProfiler(jKey = "doctor_detail_frame_after_reSetServiceTitle", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo");
        /**
         * 开关和白名单，随访限首诊用户下单 为了便于线上控制和回归加的
         */
        Boolean reSetDoctorServiceTitleSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.RE_SET_DOCTOR_SERVICE_TITLE_SWITCH,false);
        if (reSetDoctorServiceTitleSwitch) {
            return;
        }

        if(doctorDetailResponse == null){
            logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo doctorDetailResponse is null");
            return;
        }
        List<Services> serviceList = doctorDetailResponse.getServiceList();
        if(CollectionUtils.isEmpty(serviceList)){
            logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo serviceList is null");
            return;
        }
        reSetServiceTitleFass(doctorDetail, doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);
    }

    /**
     * 重新设置医生服务标题
     * @param doctorDetail
     * @param doctorDetailResponse
     * @param doctorDetailConfigModule
     * @param queryDoctorDetailParam
     * @return
     */
    private void reSetServiceTitleFass(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        Map param = new HashMap<String,Object>();
        param.put("doctorDetail",doctorDetail);
        param.put("doctorDetailResponse",doctorDetailResponse);
        param.put("doctorDetailConfigModule",doctorDetailConfigModule);
        param.put("queryDoctorDetailParam",queryDoctorDetailParam);
        vegaService.getData("reSetServiceTitle", param);
    }
}
