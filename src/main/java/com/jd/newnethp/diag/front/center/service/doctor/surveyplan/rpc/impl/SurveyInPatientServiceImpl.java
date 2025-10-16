package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.app.SurveyInPatientExportService;
import com.jd.nethp.survey.plan.center.export.dto.PatientTaskGroupDTO;
import com.jd.nethp.survey.plan.center.export.dto.PatientTaskItemDTO;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.SurveyInPatientService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author kai.zheng
 * @Description: 患者的随访
 * @date 2019-11-21 11:38
 */
@Service
public class SurveyInPatientServiceImpl implements SurveyInPatientService {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 随访计划
     */
    @Autowired
    private SurveyInPatientExportService surveyInPatientExportService;
    /**
     * 查询患者的随访, 问诊表和量表
     *
     * @param docPin
     * @param patientId
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyInPatientServiceImpl.queryPatientItemTask", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<PatientTaskGroupDTO> queryPatientItemTask(String docPin, Long patientId) {
        logger.info("SurveyInPatientServiceImpl-->queryPatientItemTaskbefore rcp call| docPin={}, patientId={}",docPin,patientId);
        JsfResult<List<PatientTaskGroupDTO>> rpcResult=surveyInPatientExportService.queryPatientItemTask(docPin,patientId);
        logger.info("SurveyInPatientServiceImpl-->queryPatientItemTask after rcp call| rpcResult={}", JsonUtil.toJSONStringWithDateFormat(rpcResult));
        if(null!= rpcResult && rpcResult.isSuccess() && null!=rpcResult.getData()){
            return rpcResult.getData();
        }
        return new ArrayList<>();
    }

    /**
     * @param docPin
     * @param patientId
     * @param type
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyInPatientServiceImpl.queryItemList", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<PatientTaskItemDTO> queryItemList(String docPin, Long patientId, Integer type) {
        logger.info("SurveyInPatientServiceImpl-->queryItemList before rcp call| docPin={}, patientId={},type={}",docPin, patientId,type);
        JsfResult<List<com.jd.nethp.survey.plan.center.export.dto.PatientTaskItemDTO>> rpcResult=surveyInPatientExportService.queryItemList(docPin,patientId,type);
        logger.info("SurveyInPatientServiceImpl-->queryItemList after rcp call| rpcResult={}", JsonUtil.toJSONStringWithDateFormat(rpcResult));
        if(null!= rpcResult && rpcResult.isSuccess() && null!=rpcResult.getData()){
            return rpcResult.getData();
        }
        return new ArrayList<>();
    }
}
