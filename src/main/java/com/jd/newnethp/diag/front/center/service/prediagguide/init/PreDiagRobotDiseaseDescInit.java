package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientMedicalReportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.report.ReportExportApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 机器人接互医极速问诊，初始化来自机器人的主诉
 */
@Component("preDiagRobotDiseaseDescInit")
public class PreDiagRobotDiseaseDescInit extends AbstractPreDiagGuideCodeInitComponent{

    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private PatientMedicalReportServiceRpc patientMedicalReportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private DepartmentRpc departmentRpc;

    @Resource
    private ReportExportApiServiceRpc reportExportApiServiceRpc;
    @Autowired
    private ScreenToolService screenToolService;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_ROBOT_DISEASE_DESC;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object robotUuid = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.ROBOT_UUID,Object.class);
        logger.info("PreDiagRobotDiseaseDescInit->getPreDiagExecuteInitData|inquiryReportId={},preDiagGuideBaseParam={}", JsonUtil.toJSONString(robotUuid), JsonUtil.toJSONString(preDiagGuideBaseParam));
        if (Objects.isNull(robotUuid)){
            return null;
        }
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        ConcurrentMap<String, Object> map = Maps.newConcurrentMap();
        // rpc获取机器人收集的主诉
        String diseaseDesc = screenToolService.getRobotDoctorCardComplaint(robotUuid.toString(), preDiagGuideBaseParam.getUserPin());
        if(StringUtil.isNotBlank(diseaseDesc)){
            // 主诉放入上下文中
            map.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, diseaseDesc);
        }
        return map;
    }

}
