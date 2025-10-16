package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.b2c.trade.center.export.detect.param.DetectUserHuYiParam;
import com.jd.medicine.b2c.trade.center.export.domain.detect.DetectUserInfoDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.detectuser.DetectUserExportRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工信部-抗疫需求新增患者档案信息初始化组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("proDiagAddPatientInit")
public class ProDiagAddPatientInitImpl implements ProDiagInitParam {

    @Autowired
    private DetectUserExportRpc detectUserExportRpc;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        try {

            log.info("ProDiagAddPatientInitImpl->initParam->proDiagGuideContext={}", JsonUtil.toJSONString(proDiagGuideContext));
            Map<String, Object> paramMap = proDiagGuideContext.getParamMap();
            String userPin = proDiagGuideContext.getUserPin();
            if (StringUtil.isEmpty(userPin)) {
                log.error("ProDiagAddPatientInitImpl->initParam->参数缺失，用户pin为空");
                return;
            }
            // 通过用户pin查询受检人信息
            DetectUserHuYiParam param = new DetectUserHuYiParam();
            param.setDetectUserInfoId(Objects.isNull(paramMap.get("detectUserInfoId")) ? null : paramMap.get("detectUserInfoId").toString());
            param.setUserPin(userPin);
            DetectUserInfoDTO detectUserInfo = detectUserExportRpc.getDetectUserByHuYi(param);
            if (Objects.isNull(detectUserInfo) || Objects.isNull(detectUserInfo.getDetectUserInfoId())) {
                log.error("ProDiagAddPatientInitImpl->initParam->未查到受检人信息");
                return;
            }

            IntHosPatientInfoDTO intHosPatient = null;
            // 先判断是否已经存在受检查人患者信息
            List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(userPin);
            if (CollectionUtil.isNotEmpty(patientInfoList)) {
                patientInfoList = patientInfoList.stream()
                        .filter(patient -> (patient.getPhone().equals(detectUserInfo.getPhone())
                                && patient.getPatientName().equals(detectUserInfo.getDetectUserName()))).collect(Collectors.toList());
            }

            // 存在则直接返回
            if (CollectionUtil.isNotEmpty(patientInfoList)) {
                intHosPatient = patientInfoList.get(0);
            } else {
                // 不存在则新增患者档案
                IntHosPatientInfoDTO patientInfo = new IntHosPatientInfoDTO();
                try {
                    String idCard = detectUserInfo.getIdCard();
                    String birthday = String.format("%s-%s-%s", idCard.substring(6, 10), idCard.substring(10, 12), idCard.substring(12, 14));
                    patientInfo.setBirthday(birthday);
                }catch (Exception e) {
                    log.error("ProDiagAddPatientInitImpl->initParam->get birthday error");
                }
                patientInfo.setPatientName(detectUserInfo.getDetectUserName());
                patientInfo.setUserPin(detectUserInfo.getUserPin());
                patientInfo.setSex(detectUserInfo.getSex());
                patientInfo.setPhone(detectUserInfo.getPhone());
                // 互联网医院传3
                patientInfo.setChannel(3);
                // 填充患者来源，1:自建 4:好大夫，默认 1
                patientInfo.setSource(1);
                intHosPatient = patientHealthRecordRpc.savePatientInfo(patientInfo);
            }
            if (Objects.isNull(intHosPatient)) {
                log.error("ProDiagAddPatientInitImpl->initParam->获取患者档案信息异常");
                return;
            }
            log.info("ProDiagAddPatientInitImpl->initParam->result={}", JsonUtil.toJSONString(intHosPatient));
            // 患者信息放入上下文
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO, intHosPatient);
            // 受检人id放入上下文
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DETECT_USER_INFO_ID, detectUserInfo.getDetectUserInfoId());

        } catch (Exception e) {
            log.error("ProDiagAddPatientInitImpl->initParam->受检人新增患者组件异常,error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PRODIAG_ADD_PATIENT_ERROR, String.format("ProDiagAddPatientInitImpl->initParam error，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
