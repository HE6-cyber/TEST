package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 患者的10001单pid是否被删除
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportAfterDiagHavePatient")
public class PageSupportAfterDiagHavePatientInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportAfterDiagHavePatientInitServiceImpl.class);

    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_HAVE_PATIENT, false);
        Map<String,Object> diagAfterInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, Map.class);
        if(MapUtils.isEmpty(diagAfterInfo)){
            return;
        }
        Object patientIdObj = diagAfterInfo.get("patientId");
        if(Objects.isNull(patientIdObj)){
            return;
        }
        Long patientId = Long.valueOf(String.valueOf(patientIdObj));
        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(patientId);
        patientInfoParam.setUserPin(pageSupportContext.getUserPin());
        patientInfoParam.setTenantId("8888");
        PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
        if (Objects.isNull(patientInfo)) {
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_HAVE_PATIENT, true);
        }
    }
}
