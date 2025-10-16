package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportPatientAuthorizeInit")
public class PageSupportPatientAuthorizeInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportPatientAuthorizeInitServiceImpl.class);

    @Autowired
    private PatientAuthorizeInfoQueryExportServiceRpc patientAuthorizeInfoQueryExportServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        Long doctorId = diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId();
        if(diagInfo == null || doctorId == null){
            logger.info("PageSupportPatientAuthorizeInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        PatientAuthorizeInfoClientDTO patientAuthorizeInfoClientDTO = new PatientAuthorizeInfoClientDTO();
        patientAuthorizeInfoClientDTO.setPatientId(diagInfo.getPatientId());
        patientAuthorizeInfoClientDTO.setPatientPin(diagInfo.getUserPin());
        patientAuthorizeInfoClientDTO.setDoctorId(doctorId);
        patientAuthorizeInfoClientDTO.setAuthorizeType(1);
        Boolean result = patientAuthorizeInfoQueryExportServiceRpc.queryAuthorizeRelation(patientAuthorizeInfoClientDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_PATIENT_AUTHORIZE, result);
    }
}
