package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.jd.medicine.b2c.commoncenter.log.domain.Head;
import com.jd.medicine.b2c.commoncenter.log.enums.AccountTypeEnum;
import com.jd.medicine.b2c.commoncenter.log.enums.OpEnum;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.SafeLoggerUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PrivateDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PrivateDoctorSKUDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorAffiliationDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @className: FrontFassQueryPrivateDoctorInfo
 * @description: 老接口：前台私人医生服务业老版本
 * NHPP_DoctorInfo_queryPrivateDoctorInfo
 * @author: guoyi11
 * @date: 2023/9/5
 **/
public class FrontFassQueryPrivateDoctorInfo extends SingletonScript {

    @Autowired
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    public Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTORBASEINFOEXPORT_QUERYFICTITIOUSDOCTORSKU);
        try {
            logger.info("FrontFassQueryPrivateDoctorInfo-->queryPrivateDoctorInfo,入参map={}", JsonUtil.toJSONString(binding));
            String userPin = (String) binding.getVariable("pin");
            Long doctorId = Long.valueOf((String) binding.getVariable("doctorId"));
            logger.info("FrontFassQueryPrivateDoctorInfo-->queryPrivateDoctorInfo,入参pin={}", userPin);
            PrivateDoctorInfoDTO result = queryPrivateDoctorInfoByDocIdAndType(
                    doctorId, ServiceTypeEnum.IMAGE_TEXT.getId(), BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
            logger.info("pin={},DoctorBaseInfoExportImpl.queryPrivateDoctorInfo,end result={}", userPin, JsonUtil.toJSONString(result));
            Map resultMap = new HashMap();
            resultMap.put("privateDoctorInfoDTO",result);
            //记录安全日志
//            try {
//                Head head = SafeLoggerUtil.buildSafeLogHeadSoa(OpEnum.QUERY, FrontFassQueryPrivateDoctorInfo.class + "#queryPrivateDoctorInfoByDocIdAndType",
//                        userPin, AccountTypeEnum.PASSPORT);
//                Map<String, Object> reqMap = new HashMap<>();
//                reqMap.put("pin", userPin);
//                List<Map<String, Object>> resMapList = new ArrayList<>();
//                if (result != null) {
//                    Map mapLog = new HashMap();
//                    mapLog.put("doctorId", result.getDoctorId());
//                    resMapList.add(mapLog);
//                }
//                SafeLoggerUtil.printSafeLog(head, reqMap, true, resMapList);
//            } catch (Exception e) {
//                logger.error("记录安全日志出错:{}->{}", "DoctorBaseInfoExportImpl", "queryPrivateDoctorInfo", e);
//            }

            return resultMap;
        } catch (Throwable e) {
            logger.error("FrontFassQueryPrivateDoctorInfo-->queryPrivateDoctorInfo,系统异常.", e);
            UmpUtil.getInstance().error(callerInfo);
            throw e;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    public PrivateDoctorInfoDTO queryPrivateDoctorInfoByDocIdAndType(Long doctorId, Integer serviceTypeId, Integer businessType) {
        PrivateDoctorInfoDTO dto = new PrivateDoctorInfoDTO();
        JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(doctorId, serviceTypeId, businessType);
        logger.info("doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType返回结果result={}",JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            DoctorDiagDTO resultData = result.getData();
            dto.setDoctorId(resultData.getDoctorId());
            dto.setImageUrl(resultData.getDoctorHeadPic());
            dto.setDoctorName(resultData.getDoctorName());
            dto.setDoctorTitle(resultData.getDoctorTitleName());
            dto.setHospitalName(resultData.getHospitalName());
            dto.setSecondDepartName(resultData.getSecondDepartName());
            dto.setFamous(resultData.getFamous());
            dto.setHospitalGradeId(resultData.getHospitalGradeId());
            if(null!=resultData.getFastRx()){
                dto.setFastRx(resultData.getFastRx());
            }else {
                dto.setFastRx(false);
            }
            //新添加医生sku信息
            List<PrivateDoctorSKUDTO> skuList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(resultData.getSkus())){
                for (DoctorSKUDTO doctorSKUDTO : resultData.getSkus()) {
                    if (doctorSKUDTO.getBusinessType().intValue() == businessType.intValue()) {
                        PrivateDoctorSKUDTO privateDoctorSKUDTO = new PrivateDoctorSKUDTO();
                        BeanUtil.copyProperties(doctorSKUDTO, privateDoctorSKUDTO);
                        skuList.add(privateDoctorSKUDTO);
                    }
                }
            }
            //添加医生所属组织
            List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorAffiliationDetailDTO> affiliationList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(resultData.getDoctorAffiliationList())){
                for (DoctorAffiliationDTO doctorAffiliationDTO : resultData.getDoctorAffiliationList()) {
                    com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorAffiliationDetailDTO affiliationDTO = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorAffiliationDetailDTO();
                    BeanUtil.copyProperties(doctorAffiliationDTO, affiliationDTO);
                    affiliationList.add(affiliationDTO);
                }
            }
            dto.setPrivateDoctorSKUDTOList(skuList);
            dto.setDoctorAffiliationList(affiliationList);

            //医院名称隐藏
            hospitalBaseInfoService.replaceHospital(Arrays.asList(dto),Arrays.asList("hospitalName"),
                    String.valueOf(resultData.getHospitalId()),dto.getClass());

        }else {
            dto.setFastRx(false);
        }
        return dto;
    }
}
