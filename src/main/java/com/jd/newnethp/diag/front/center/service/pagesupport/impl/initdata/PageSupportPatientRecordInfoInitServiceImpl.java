package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportPatientRecordInfoInit")
public class PageSupportPatientRecordInfoInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportPatientRecordInfoInitServiceImpl.class);

    @Autowired
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        //Long doctorId = diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId();
        if(diagInfo == null || diagInfo.getPatientId() == null || diagInfo.getPatientId() <=0){
            logger.info("PageSupportPatientRecordInfoInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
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
        patientDiagRecordInfoParam.setSecondDepartIdList(secondDepartmentCodeList);
        List<Integer> dataSourceList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_RECORD_INFO_DATA_SOURCE_LIST, Integer.class);
        if(CollectionUtil.isNotEmpty(dataSourceList)) {
            patientDiagRecordInfoParam.setDataSourceSet(new HashSet<>(dataSourceList));
        }
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOS = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(patientDiagRecordInfoParam);
        if(CollectionUtil.isNotEmpty(patientDiagRecordInfoDTOS)) {
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_PATIENT_DIAG_RECORD_INFO_DTOS, patientDiagRecordInfoDTOS);
        }
    }
}
