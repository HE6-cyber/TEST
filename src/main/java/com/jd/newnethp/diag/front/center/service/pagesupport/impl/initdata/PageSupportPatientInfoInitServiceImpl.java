package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportPatientInfoInit")
public class PageSupportPatientInfoInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportPatientInfoInitServiceImpl.class);

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {

        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, false);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_ID, false);

        //查患者健康档案
        List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(pageSupportContext.getUserPin());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, CollectionUtil.isNotEmpty(patientInfoList) ? true : false);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO != null && CollectionUtil.isNotEmpty(patientInfoList)){
            List<Long> patientIdList = patientInfoList.stream().map(IntHosPatientInfoDTO::getPatientId).collect(Collectors.toList());
            if(patientIdList.contains(diagInfoDTO.getPatientId())){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_ID, true);
            }
        }
    }
}
