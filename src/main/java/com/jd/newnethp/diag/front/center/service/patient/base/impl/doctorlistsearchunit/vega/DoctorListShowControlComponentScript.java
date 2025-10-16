package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.vega;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 医生列表展示控制组件脚本，用来控制医生列表上的元素是否展示
 * @author pengdeman
 * @date 2024-02-23 10：01
 */
public class DoctorListShowControlComponentScript extends SingletonScript {

    /**
     * 医生列表京医服务专区广告位是否展示
     */
    private final String JD_DOCTOR_SERVICE_AREA_SHOW = "jdDoctorServiceAreaShow";

    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String FAST_ASK_DOCTOR_AREA_SHOW = "fastAskDoctorAreaShow";

    /**
     * 搜索无结果数据展示区域是否展示，默认展示，true展示，false不展示
     */
    private final String SEARCH_NOT_DATA_AREA_SHOW = "searchNotDataAreaShow";

    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String HOSPITAL_TAB_SHOW = "hospitalTabShow";

    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String FOLLOW_DOCTOR_SHOW = "followDoctorShow";

    @Autowired
    private BusinessSourceService businessSourceService;

    @Override
    public Object run(Binding binding) {

        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListShowControlComponentScript script doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }
        if (Objects.isNull(doctorListSearchSuppor) || Objects.isNull(doctorListSearchSuppor.getQueryDoctorListParam())
                || Objects.isNull(doctorListSearchSuppor.getQueryDoctorListParam().getBusinessSource())) {
            logger.info("DoctorListShowControlComponentScript->没有业务来源不做展示控制处理！");
            return null;
        }
        Map<String, Object> extendInfo = doctorListSearchSuppor.getExtendInfo();
        String businessSource = doctorListSearchSuppor.getQueryDoctorListParam().getBusinessSource();
        QueryBusinessSourceMappingInfoParam queryBusinessSourceMappingInfoParam = new QueryBusinessSourceMappingInfoParam();
        queryBusinessSourceMappingInfoParam.setBusinessSource(businessSource);
        Map<String, Object> mappingInfo = businessSourceService.queryBusinessSourceMappingInfo(queryBusinessSourceMappingInfoParam);
        if (MapUtils.isNotEmpty(mappingInfo)) {
            extendInfo.put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
            extendInfo.put(FAST_ASK_DOCTOR_AREA_SHOW, false);
            extendInfo.put(SEARCH_NOT_DATA_AREA_SHOW, false);
            extendInfo.put(HOSPITAL_TAB_SHOW, false);
            extendInfo.put(FOLLOW_DOCTOR_SHOW, false);
        } else {
            extendInfo.put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
            extendInfo.put(FAST_ASK_DOCTOR_AREA_SHOW, false);
            extendInfo.put(SEARCH_NOT_DATA_AREA_SHOW, false);
            extendInfo.put(HOSPITAL_TAB_SHOW, false);
            extendInfo.put(FOLLOW_DOCTOR_SHOW, false);
        }
        return null;
    }
}
