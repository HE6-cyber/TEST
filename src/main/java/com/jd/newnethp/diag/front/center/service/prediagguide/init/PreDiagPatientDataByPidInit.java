package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientMedicalReportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author guoyi11
 * @Date 2023/11/23 20:37
 * @Description:  通过pid查询患者信息
 * @Version 1.0
 */
@Component("preDiagPatientDataByPidInit")
public class PreDiagPatientDataByPidInit extends AbstractPreDiagGuideCodeInitComponent{

    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private PatientMedicalReportServiceRpc patientMedicalReportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private DepartmentRpc departmentRpc;
    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PATIENT_INFO_BY_PID;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object pidObject = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PID, Object.class);
        logger.info("preDiagPatientDataByPidInit->getPreDiagExecuteInitData|pid={},preDiagGuideBaseParam={}", JsonUtil.toJSONString(pidObject), JsonUtil.toJSONString(preDiagGuideBaseParam));
        if (Objects.isNull(pidObject) || StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        Long pid =  getPid(pidObject);
        if(null == pid){
            return null;
        }
        ConcurrentMap<String, Object> map = Maps.newConcurrentMap();
        String userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.HOME_PAGE_QUERY_WORD,String.class);
        if(StringUtil.isBlank(userChiefComplaint)){
            userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.USER_CHIEF_COMPLAINT,String.class);
        }
        try {
            IntHosPatientInfoDTO intHosPatientInfoDTO = getPatientByPid(preDiagGuideBaseParam.getUserPin(),pid);
            if(StringUtil.isNotBlank(userChiefComplaint)){
                Boolean res = userPrivacyExportRpc.getUserPrivacy(preDiagGuideBaseParam.getUserPin());
                logger.info("PreDiagPatientInfoListInit--->res：{}",res);
                if (!res){
                    //根据患者隐私状态转换患者姓名
                    String privacyName = MaskUtil.maskPrivacyName(intHosPatientInfoDTO.getPatientName());
                    logger.info("PreDiagPatientInfoListInit--->隐私患者姓名转换：{}",privacyName);
                    intHosPatientInfoDTO.setPatientName(privacyName);
                }
            }
            if (Objects.nonNull(intHosPatientInfoDTO)){
                map.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, intHosPatientInfoDTO);
            }
        } catch (Exception e) {
            logger.warn("preDiagPatientDataByPidInit->getPreDiagExecuteInitData Exception", e);
        }
        return map;
    }

    /**
     * 获取患者档案
     * @param userPin 患者pin
     */
    private IntHosPatientInfoDTO getPatientByPid(String userPin, Long pid) {
        IntHosPatientInfoDTO intHosPatientInfoDTO = patientHealthRecordRpc.getPatientDetailByPatientId( pid, userPin);
        return intHosPatientInfoDTO;

    }

    private Long getPid (Object pidObject) {
        Long pid =  null;
        try {
            if ((pidObject instanceof String)) {
                pid = Long.parseLong((String) pidObject);
            }else {
                pid = (Long) pidObject;
            }

        } catch (NumberFormatException e) {
            logger.warn("preDiagPatientDataByPidInit->pid={} error", pidObject, e);
        }
        return pid;
    }
}
