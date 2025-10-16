package com.jd.newnethp.diag.front.center.service.patient.hospital.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalDoctorSearchParamDTO;
import com.jd.nethp.open.platform.spi.hospital.HospitalService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.VenderServiceNameEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.CommonUtils;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.InsureType;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.InsureTypeParam;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.RegFeeLockInfo;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.RegFeeResultInfo;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PatientHospitalService;
import com.jd.newnethp.diag.front.center.service.patient.hospital.domain.DoctorVenderServicevInfoDTO;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDepartmentDTO;
import com.jd.pop.nethp.base.export.param.standard.HospitalDepartmentQueryParam;
import com.jd.pop.nethp.base.export.service.standard.HospitalDepartmentExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class PatientHospitalServiceImpl implements PatientHospitalService {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(PatientHospitalServiceImpl.class);

    @Autowired
    private HospitalService hospitalService;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private HospitalDepartmentExportService hospitalDepartmentExportService;

    @Override
    public List<InsureType> getInsureTypes(InsureTypeParam insureTypeParam) {
        List<InsureType> insureTypeList = null;

        logger.info("PatientHospitalServiceImpl-->getInsureTypes insureTypeParam={}", JsonUtil.toJSONStringWithDateFormat(insureTypeParam));
        Result<String> servicePayType = hospitalService.getPayType(insureTypeParam.getVenderId(), insureTypeParam.getVisitCode(), insureTypeParam.getDeptId(), insureTypeParam.getPatientId());
        logger.info("PatientHospitalServiceImpl-->getInsureTypes result={}", JsonUtil.toJSONStringWithDateFormat(servicePayType));
        String payTypeData = servicePayType.getData();
        if (StringUtil.isNotEmpty(payTypeData)) {

            JSONObject resultObj = JsonUtil.parseObject(payTypeData);
            JSONArray insureTypes = resultObj.getJSONArray("insureTypes");
            insureTypeList = parse(insureTypes);
        }
        return insureTypeList;
    }

    @Override
    public String regFeeLockDivision(RegFeeLockInfo regFeeLockInfo) {
        String actionNo = regFeeLockInfo.createActionNo();
        logger.info("PatientHospitalServiceImpl-->regFeeLockDivision actionNo{}  regFeeLockInfo={}", actionNo, JsonUtil.toJSONStringWithDateFormat(regFeeLockInfo));
        Result<String> stringResult = hospitalService.execute(regFeeLockInfo.getVenderId(), "regFeeLockDivision", getRegFeeLockDivisionParam(regFeeLockInfo));
        logger.info("PatientHospitalServiceImpl-->regFeeLockDivision result={}", JsonUtil.toJSONStringWithDateFormat(stringResult));

        AppBusinessErrorCode businessErrorCode = AppBusinessErrorCode.REGFEELOCKDI_VISION_ERROR;
        if (stringResult != null) {
            if ("0000".equals(stringResult.getCode())) {
                return actionNo;
            } else {
                businessErrorCode.setDescription(stringResult.getMsg());
            }
        }
        throw BusinessException.asBusinessException(businessErrorCode);
    }

    @Override
    public RegFeeResultInfo getRegFeeLockDivision(Long venderId, String actionNo) {
        logger.info("PatientHospitalServiceImpl-->regFeeLockDivision venderId={} actionNo={}", venderId, actionNo);
        Result<String> frees = hospitalService.getFrees(venderId, actionNo);
        logger.info("PatientHospitalServiceImpl-->regFeeLockDivision result={}", JsonUtil.toJSONStringWithDateFormat(frees));
        String data = frees.getData();
        if (StringUtil.isNotEmpty(data)) {
            return JsonUtil.parseObject(data, RegFeeResultInfo.class);
        }
        return null;
    }

    @AngelEyeInvoker(description = "查询医生列表", paraDesc = "keyword #pageIndex #pageSize")
    @Override
    public DoctorForPageDTO searchDoctorListForPrivate(HospitalDoctorSearchParamDTO doctorListParamDTO, int pageIndex, int pageSize) {
        logger.info("PatientIndexGwServiceImpl-->searchDoctorListForPrivate,doctorListParamDTO={},pageIndex={},pageSize={}", JsonUtil.toJSONString(doctorListParamDTO), pageIndex, pageSize);
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorListForPrivate(doctorListParamDTO, pageIndex, pageSize);
        logger.info("PatientIndexGwServiceImpl-->searchDoctorListForPrivate,doctorSearchResultDTO={}", JsonUtil.toJSONString(doctorForPageDTO));

        if(doctorForPageDTO!=null && doctorForPageDTO.getDoctorInfoDTOList()!=null){
            for (DoctorInfoDTO doctorInfoDTO : doctorForPageDTO.getDoctorInfoDTOList()) {
                List<DoctorServiceInfoDTO> dlist = doctorInfoDTO.getDoctorServiceInfoList();
                if (dlist != null && dlist.size() > 0) {
                    List<DoctorServiceInfoDTO> doctorVenderServicevInfoDTOS = new ArrayList<>(dlist.size());
                    for (DoctorServiceInfoDTO doctorServiceInfoDTO : dlist) {
                        DoctorVenderServicevInfoDTO doctorVenderServicevInfoDTO = new DoctorVenderServicevInfoDTO();
                        try {
                            CommonUtils.fatherToChild(doctorServiceInfoDTO, doctorVenderServicevInfoDTO);
                        } catch (Exception e) {

                            logger.error("PatientIndexGwServiceImpl-->searchDoctorListForPrivate,类型转换异常！{}", JsonUtil.toJSONString(doctorServiceInfoDTO), e);
                            return null;
                        }
                        VenderServiceNameEnum serviceName = VenderServiceNameEnum.fromParam(doctorListParamDTO.getVenderId(), doctorServiceInfoDTO.getServiceTypeId(), doctorServiceInfoDTO.getBusinessType());
                        doctorVenderServicevInfoDTO.setServiceName(serviceName == null ? doctorServiceInfoDTO.getServiceTypeName() : serviceName.getServiceName());
                        doctorVenderServicevInfoDTOS.add(doctorVenderServicevInfoDTO);
                    }
                    doctorInfoDTO.setDoctorServiceInfoList(doctorVenderServicevInfoDTOS);
                }
            }
        }

        return doctorForPageDTO;
    }


    /**
     * 私域科室信息 https://cf.jd.com/pages/viewpage.action?pageId=203819569
     *
     * @return List<DepartmentDTO>
     */
    @AngelEyeInvoker(description = "查询科室列表",paraDesc = "hdqp")
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-PatientHospitalService.queryPriHospitalDepartmentByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalDepartmentDTO> queryHospitalDepartmentByVenderId(HospitalDepartmentQueryParam hdqp) {
        logger.info("PatientIndexGwServiceImpl-->queryPriHospitalDepartmentByParam,hospitalDepartmentQueryParam={}", JsonUtil.toJSONString(hdqp));
        JSFClientInfo jsfClientInfo = new JSFClientInfo();
        jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        jsfClientInfo.setAppId(FrontConstant.APP_ID);
        jsfClientInfo.setAppName(FrontConstant.APP_NAME);
        jsfClientInfo.setSourceMethod("queryHospitalDepartmentByVenderId");
        JsfResult<List<HospitalDepartmentDTO>> result = hospitalDepartmentExportService.queryHospitalDepartmentByVenderId(hdqp, jsfClientInfo);
        logger.info("PatientIndexGwServiceImpl-->queryPriHospitalDepartmentByParam,result={}",JsonUtil.toJSONString(result));
        if(result!=null && result.isSuccess() && !CollectionUtil.isEmpty(result.getData())){
            return result.getData();
        }
        return null;
    }






    /**
     * 对象转换
     */
    private List<InsureType> parse(JSONArray insureTypes) {
        List<InsureType> insureTypeList = new ArrayList<>();
        for (Object insureType : insureTypes) {
            InsureType typeResult = new InsureType();
            JSONObject type = (JSONObject) insureType;
            String code = type.getString("code");
            String name = type.getString("name");
            typeResult.setCode(code);
            typeResult.setName(name);
            JSONArray options = type.getJSONArray("options");
            if (!CollectionUtils.isEmpty(options)) {
                typeResult.setOptions(parse(options));
            }
            insureTypeList.add(typeResult);
        }
        return insureTypeList;
    }

    /**
     * 组织划价锁号参数
     */
    private String getRegFeeLockDivisionParam(RegFeeLockInfo regFeeLockInfo) {
        com.jd.fastjson.JSONObject body = new com.jd.fastjson.JSONObject();
        body.put("doctorId", regFeeLockInfo.getDoctorId());
        body.put("visitCode", regFeeLockInfo.getVisitCode());
        body.put("visitPeriodId", regFeeLockInfo.getVisitPeriodId());
        body.put("AWP", regFeeLockInfo.getApw());
        body.put("visitDate", regFeeLockInfo.getVisitDate());
        body.put("patientId", regFeeLockInfo.getPatientId());
        body.put("insureTypeCode", regFeeLockInfo.getInsureTypeCode());
        body.put("insureTypeOption", regFeeLockInfo.getInsureTypeOption());
        body.put("actionNo", regFeeLockInfo.createActionNo());
        body.put("deptId", regFeeLockInfo.getDeptId());
        return body.toJSONString();

    }

}
