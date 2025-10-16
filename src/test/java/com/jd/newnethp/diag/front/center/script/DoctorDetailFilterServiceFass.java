package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import java.util.*;

/**
 * 医生主页是否构建某个服务
 * author zhangshaodi
 *
 * @date 2023/5/30 01:51
 */
public class DoctorDetailFilterServiceFass extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("ServiceFilterFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("ServiceFilterFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> param = (Map<String, Object>)paramObj;

        Object serviceInfoDTOObject = param.get("serviceInfoDTO");
        if(Objects.isNull(serviceInfoDTOObject)){
            logger.error("ServiceFilterFass serviceInfoDTOObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorServiceInfoClientDTO serviceInfoDTO = (DoctorServiceInfoClientDTO)serviceInfoDTOObject;

        Object doctorInfoDetailObject = param.get("doctorInfoDetail");
        if(Objects.isNull(doctorInfoDetailObject)){
            logger.error("ServiceFilterFass queryParamObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorInfoDetailClientDTO doctorInfoDetail = (DoctorInfoDetailClientDTO)doctorInfoDetailObject;

        Object queryDoctorDetailParamObject = param.get("queryDoctorDetailParam");
        if(Objects.isNull(queryDoctorDetailParamObject)){
            logger.error("ServiceFilterFass queryParamObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam)queryDoctorDetailParamObject;

        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorInfoDetail.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return true;
        }

        // 预问诊服务漏出 serviceType=1, businessType=0, sceneCode=prePsyCounsel
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId()) &&
                "prePsyCounsel".equals(serviceInfoDTO.getSceneCode())) {
            return serviceFilter(doctorInfoDetail,queryDoctorDetailParam);
        }
        return false;

    }

    /**
     * 是否过滤服务
     * @param doctorInfoDetail
     * @param queryDoctorDetailParam
     * @return
     */
    private Boolean serviceFilter(DoctorInfoDetailClientDTO doctorInfoDetail,QueryDoctorDetailParam queryDoctorDetailParam){
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetail.getProfessionInfoList();
        logger.info("ServiceFilterFass professionInfoList={}",JsonUtil.toJSONString(professionInfoList));
        if(CollectionUtils.isEmpty(professionInfoList)){
            return true;
        }
        ProfessionInfoClientDTO professionInfoClientDTO = professionInfoList.get(0);
        if(professionInfoClientDTO == null){
            return true;
        }
        Integer professionType = professionInfoClientDTO.getProfessionType();
        ////心理咨询师-6    心理治疗师=17
        if(professionType == null || (professionType != 6 && professionType !=17)){
            return true;
        }

        try {
            PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelation(queryDoctorDetailParam.getPin(), doctorInfoDetail.getDoctorPin());
            logger.info("ServiceFilterFass patientDoctorRelationPinDTO={}",JsonUtil.toJSONString(patientDoctorRelationPinDTO));
            if(patientDoctorRelationPinDTO != null){
                return true;
            }
        }catch (Exception e){
            logger.error("prePsyCounsel error",e);
            return true;
        }
        return false;
    }
}
