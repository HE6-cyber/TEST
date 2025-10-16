package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生主页查询医生信息参数构建脚本
 * @author pengdeman
 */
public class DoctorDetailParamBuildScript extends SingletonScript {

    @Resource
    private BusinessSourceService businessSourceService;

    @Override
    public Object run(Binding binding) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        if (Objects.isNull(binding.getVariable("queryDoctorDetailParam"))) {
            logger.error("DoctorDetailConfigBuildScript->入参queryDoctorDetailParam为空！");
            return doctorDetailClientParam;
        }
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");
        queryDoctorDetailParam.setStatus(-1);
        if (Objects.nonNull(queryDoctorDetailParam.getBusinessSource())) {
            // 外部来源非空，从配置中获取信息
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(queryDoctorDetailParam.getBusinessSource());
            Map<String, Object> sourceMappingInfo = businessSourceService.queryBusinessSourceMappingInfo(param);
            if (Objects.nonNull(sourceMappingInfo) && Objects.nonNull(sourceMappingInfo.get("doctorDetailScence"))) {
                queryDoctorDetailParam.setDoctorDetailScence((String) sourceMappingInfo.get("doctorDetailScence"));
            }
            if (Objects.nonNull(sourceMappingInfo) && Objects.nonNull(sourceMappingInfo.get("sourceId"))) {
                queryDoctorDetailParam.setSourceId((Integer) sourceMappingInfo.get("sourceId"));
            }
        }
        BeanUtil.copyProperties(queryDoctorDetailParam, doctorDetailClientParam);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        businessTypeList.add(BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
        businessTypeList.add(BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType());
        businessTypeList.add(BusinessTypeEnum.VIDEO_CLINIC.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        if (StringUtil.isEmpty(queryDoctorDetailParam.getTenantId())) {
            doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        }
        return doctorDetailClientParam;
    }
}
