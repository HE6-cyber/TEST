package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Objects;

/**
 * 重置服务标题
 * ⚠️ 该脚本已废弃，相关服务标题处理逻辑迁移至FrontFassDoctorDetailServiceExtendScript脚本中
 * author zhangshaodi
 *
 * @date 2023/5/29 20:38
 */
public class ReSetServiceTitleFass extends SingletonScript {
    @Override
    public Object run(Binding binding) {

        logger.info("ReSetServiceTitleFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if (Objects.isNull(paramObj)) {
            logger.error("ServiceFilterFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> param = (Map<String, Object>) paramObj;

        Object doctorDetailObject = param.get("doctorDetail");
        if (Objects.isNull(doctorDetailObject)) {
            logger.error("ServiceFilterFass doctorDetailObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) doctorDetailObject;

        Object doctorDetailResponseObject = param.get("doctorDetailResponse");
        if (Objects.isNull(doctorDetailResponseObject)) {
            logger.error("ServiceFilterFass doctorDetailResponseObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) doctorDetailResponseObject;
        ResetServiceTitle(doctorDetail, doctorDetailResponse);
        return null;
    }


    /**
     * 重置服务标题
     *
     * @param doctorDetail
     * @param doctorDetailResponse
     */
    private void ResetServiceTitle(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse) {

        logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo serviceList={}", JsonUtil.toJSONString(doctorDetailResponse.getServiceList()));
        if (CollectionUtils.isEmpty(doctorDetailResponse.getServiceList())) {
            logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo serviceList is null");
            return;
        }

        Boolean psyCounsel = false;
        if (ObjectUtils.isEmpty(doctorDetail.getProfessionInfoList())) {
            return;
        }
        ProfessionInfoClientDTO professionInfoClientDTO = doctorDetail.getProfessionInfoList().get(0);
        Integer professionType = professionInfoClientDTO.getProfessionType();

        //心理咨询师-6    心理治疗师=17
        if (professionType != null && (professionType == 6 || professionType == 17)) {
            psyCounsel = true;
        }
        logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo psyCounsel={}", psyCounsel);

        for (Services service : doctorDetailResponse.getServiceList()) {
            //心理专科预咨询
            String serviceTypeName = service.getServiceTypeName();
            logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo serviceTypeName={}", serviceTypeName);
            if (psyCounsel && "健康管理".equals(service.getServiceTypeName())) {
                service.setServiceTypeName("咨询套餐");
                service.setDesc("定制化咨询方案");
                logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo service={}", JsonUtil.toJSONString(service));
            }
        }
        logger.info("ReSetServiceTitleImpl buildDoctorDetailInfo serviceListResult={}", JsonUtil.toJSONString(doctorDetailResponse.getServiceList()));
    }
}
