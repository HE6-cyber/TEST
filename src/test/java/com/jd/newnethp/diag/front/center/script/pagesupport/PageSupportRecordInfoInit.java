package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


public class PageSupportRecordInfoInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private EnvUtil envUtil;

    @Resource
    private PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;

    private static final String JUMP_DEPARTMENT_SCENE = "624,625";

    @JsfActuator(export = "nethp.specialist.center.export.service.diagrecord.PatientDiagRecordInfoQueryExportService", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy recordInfoQueryYf;

    @JsfActuator(export = "nethp.specialist.center.export.service.diagrecord.PatientDiagRecordInfoQueryExportService", alias = "yanfa03_online", token = "1qaz2wsx")
    private JsfActuatorProxy recordInfoQueryOl;

    private static final String QUERYPATIENTNONPSYDIAGRECORDINFOLIST = "queryPatientNonPsyDiagRecordInfoList";


    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        if(diagInfo == null || diagInfo.getPatientId() == null || diagInfo.getPatientId() <=0){
            return null;
        }
        JSONObject init = new JSONObject();
        List<String> sceneList = Arrays.asList(JUMP_DEPARTMENT_SCENE.split(","));
        if(sceneList.contains(diagInfo.getInnerBusinessDataInfo().getBusinessScene().toString())){
            List<PatientDiagRecordInfoDTO> nonPsychiatric = this.getNonPsychiatric(diagInfo);
            if(CollectionUtil.isNotEmpty(nonPsychiatric)){
                init.put("patientDiagRecordInfoDTOS", nonPsychiatric);
            }
        } else {
            Long secondDepartmentCode = diagInfo.getReceptionSecondDepartmentCode() != null ? diagInfo.getReceptionSecondDepartmentCode() : diagInfo.getSecondDepartmentCode();
            // 查询高风险科室
            DepartTagQueryParam departTagQueryParam = new DepartTagQueryParam();
            departTagQueryParam.setTagCode("high");
            departTagQueryParam.setTagType("riskLevel");
            departTagQueryParam.setTenantCode("JD8888");
            List<TenantLineDepartTagDTO> departTags = patientDiagRecordInfoCommandExportServiceRpc.queryTenantLineDepartTagList(departTagQueryParam);
            List<Long> departIds = new ArrayList<>();
            List<Long> secondDepartmentCodeList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(departTags)) {
                departIds = departTags.stream().map(TenantLineDepartTagDTO::getBaseDepartId).collect(Collectors.toList());
            }
            //如果当前单科室ID是高风险的，就要查所有高风险的科室，如果不是高风险科室就查当前科室
            if(CollectionUtil.isEmpty(departIds) || !departIds.contains(secondDepartmentCode)){
                secondDepartmentCodeList.add(Long.valueOf(secondDepartmentCode));
            } else {
                secondDepartmentCodeList = departIds;
            }
            PatientDiagRecordInfoParam patientDiagRecordInfoParam = new PatientDiagRecordInfoParam();
            patientDiagRecordInfoParam.setPatientPin(diagInfo.getUserPin());
            patientDiagRecordInfoParam.setPatientId(diagInfo.getPatientId());
            if(CollectionUtil.isNotEmpty(secondDepartmentCodeList)) {
                patientDiagRecordInfoParam.setSecondDepartIdList(secondDepartmentCodeList);
            }
            List<Integer> dataSourceList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_RECORD_INFO_DATA_SOURCE_LIST, Integer.class);
            if(CollectionUtil.isNotEmpty(dataSourceList)) {
                patientDiagRecordInfoParam.setDataSourceSet(new HashSet<>(dataSourceList));
            }
            List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOS = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(patientDiagRecordInfoParam);
            if(CollectionUtil.isEmpty(patientDiagRecordInfoDTOS)){
                return null;
            }
            init.put("patientDiagRecordInfoDTOS", patientDiagRecordInfoDTOS);
        }
        return init;
    }

    private List<PatientDiagRecordInfoDTO> getNonPsychiatric(DiagInfoDTO diagInfo){
        String[] parameterTypes = new String[]{"nethp.specialist.center.export.dto.diagrecord.PatientDiagRecordInfoParam", "nethp.specialist.center.export.dto.common.JSFClientInfo"};
        // 参数对象
        Map checkRequest = new HashMap();
        checkRequest.put("queryRecordType", 2);
        checkRequest.put("patientPin", diagInfo.getUserPin());
        checkRequest.put("patientId", diagInfo.getPatientId());

        Map nhpClientInfo = new HashMap();
        nhpClientInfo.put("appId", FrontConstant.APP_ID);
        nhpClientInfo.put("appName", FrontConstant.APP_NAME);
        nhpClientInfo.put("clientIp", IpUtil.getInet4AddressNoException());
        nhpClientInfo.put("sourceMethod", "PageSupportRecordInfoInit");

        Object[] args = new Object[]{checkRequest, nhpClientInfo};
        logger.info("PageSupportRecordInfoInit->run,checkRequest={}", JsonUtil.toJSONString(checkRequest));
        JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? recordInfoQueryYf : recordInfoQueryOl;
        Object jsfResultObj = jsfActuatorProxy.generalizationInvoke(QUERYPATIENTNONPSYDIAGRECORDINFOLIST, parameterTypes, args);
        logger.info("PageSupportRecordInfoInit->run,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if(jsfResultObj == null){
            return null;
        }
        JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode())){
            List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = result.getObject("data", new TypeReference<List<PatientDiagRecordInfoDTO>>() {});
            return patientDiagRecordInfoDTOList;
        }
        return null;
    }
}
