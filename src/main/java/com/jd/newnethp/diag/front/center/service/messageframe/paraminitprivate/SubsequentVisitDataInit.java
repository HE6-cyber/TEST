package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 复诊资料数据初始化
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class SubsequentVisitDataInit implements MessageDataInit {

    @Autowired
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> sendMessageDataParam = sendMessageData.getParam();
            log.info("SubsequentVisitDataInit->initData->sendMessageDataParam={}", JsonUtil.toJSONString(sendMessageDataParam));
            PatientDiagRecordInfoParam param = new PatientDiagRecordInfoParam();
            param.setPatientId(Long.parseLong(sendMessageDataParam.get("patientId").toString()));
            param.setPatientPin(sendMessageDataParam.get("userPin").toString());
            List<Integer> dataSourceList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_RECORD_INFO_DATA_SOURCE_LIST, Integer.class);
            if(CollectionUtil.isNotEmpty(dataSourceList)) {
                param.setDataSourceSet(new HashSet<>(dataSourceList));
            }
            // 诊中创建消息需要合并疾病记录发一张卡片
            if (Objects.nonNull(sendMessageDataParam.get("dataSource")) && Integer.parseInt(sendMessageDataParam.get("dataSource").toString()) == 2
                    && Objects.nonNull(sendMessageDataParam.get("eventType")) && (Integer.parseInt(sendMessageDataParam.get("eventType").toString()) == 1
                    || Integer.parseInt(sendMessageDataParam.get("eventType").toString()) == 6) && Objects.nonNull(sendMessageDataParam.get("diagRecordBatch"))) {
                List<PatientDiagRecordInfoDTO> patientDiagRecordInfos = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(param);
                if (CollectionUtil.isEmpty(patientDiagRecordInfos)) {
                    log.error("SubsequentVisitDataInit->initData queryPatientDiagRecordInfoList is null");
                    Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_INIT_ERROR, String.format("复诊资料卡片初始化组件-查询复诊资料异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                    return null;
                }
                // 过滤批次数据
                List<PatientDiagRecordInfoDTO> filterResult = patientDiagRecordInfos.stream().filter(record -> (Objects.nonNull(record.getDiagRecordBatch()) && record.getDiagRecordBatch().equals(Long.parseLong(sendMessageDataParam.get("diagRecordBatch").toString())))).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(filterResult)) {
                    log.error("SubsequentVisitDataInit->initData filterResult is null");
                    Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_INIT_ERROR, String.format("复诊资料卡片初始化组件-过滤批次异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                    return null;
                }
                // 拼接疾病信息
                StringBuilder diseaseNameStr = new StringBuilder();
                List<String> distinctResult = filterResult.stream().map(PatientDiagRecordInfoDTO::getDiseaseName).distinct().collect(Collectors.toList());
                List<Long> diagRecordIdList = filterResult.stream().map(PatientDiagRecordInfoDTO::getDiagRecordId).distinct().collect(Collectors.toList());
                log.info("SubsequentVisitDataInit->initData->distinctResult={}", JsonUtil.toJSONString(distinctResult));
                distinctResult.forEach(diseaseName -> diseaseNameStr.append(diseaseName).append(","));
                PatientDiagRecordInfoDTO patientDiagRecordInfo = filterResult.get(0);
                patientDiagRecordInfo.setDiseaseName(StringUtil.isNotBlank(diseaseNameStr) ? diseaseNameStr.substring(0, diseaseNameStr.length()-1) : "");
                return buildDiseaseDesc(patientDiagRecordInfo, diagRecordIdList,null);
            } else {
                param.setDiseaseIdList(Lists.newArrayList(Long.parseLong(sendMessageDataParam.get("diseaseId").toString())));
                List<PatientDiagRecordInfoDTO> patientDiagRecordInfos = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(param);
                if (CollectionUtil.isNotEmpty(patientDiagRecordInfos)) {
                    PatientDiagRecordInfoDTO patientDiagRecordInfo = patientDiagRecordInfos.get(0);
                    patientDiagRecordInfo.setDiagRecordBatch(System.currentTimeMillis());

                    Integer addAndUpdate = 0;
                    // 查询病历资料
                    Long diagId = Long.parseLong(sendMessageDataParam.get("diagId").toString());
                    if (diagId!=null) {
                        PatientDiagRecordInfoParam param1 = new PatientDiagRecordInfoParam();
                        param1.setPatientId(Long.parseLong(sendMessageDataParam.get("patientId").toString()));
                        param1.setPatientPin(sendMessageDataParam.get("userPin").toString());
                        Set<Integer> auditSet = new HashSet<>();
                        auditSet.add(15);
                        param.setAuditStatusSet(auditSet);
                        List<Integer> dataSourceList1 = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_RECORD_INFO_DATA_SOURCE_LIST, Integer.class);
                        if (CollectionUtil.isNotEmpty(dataSourceList1)) {
                            param.setDataSourceSet(new HashSet<>(dataSourceList1));
                        }
                        List<PatientDiagRecordInfoDTO> patientDiagRecordInfos1 = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(param);
                        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(patientDiagRecordInfos1)) {
                            List<PatientDiagRecordInfoDTO> filteredList = patientDiagRecordInfos.stream()
                                    .filter(record -> diagId.equals(record.getRelationId()))
                                    .collect(Collectors.toList());
                            Integer updateNum = 0;
                            Integer addNum = 0;
                            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(filteredList)) {
                                for (PatientDiagRecordInfoDTO patientDiagRecordInfoDTO : filteredList) {
                                    if (patientDiagRecordInfoDTO.getUpdateUser() != null) {
                                        updateNum = updateNum +1;
                                    } else {
                                        addNum = addNum +1;
                                    }

                                }
                            }
                            if (updateNum > 0 && addNum > 0) {
                                addAndUpdate = 1;
                            }
                        }
                    }


                    return buildDiseaseDesc(patientDiagRecordInfo, null, addAndUpdate);
                }
                Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_INIT_ERROR, String.format("复诊资料卡片初始化未查到复诊资料信息，patientId=%s, diseaseId=%s，logId=%s", sendMessageDataParam.get("patientId"), sendMessageDataParam.get("diseaseId"), MDC.get(SystemConstant.RX_LOGID)));
            }
        } catch (DataInitException e) {
            log.error("SubsequentVisitDataInit->initData, DataInitException", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_INIT_ERROR, String.format("复诊资料卡片初始化组件异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("SubsequentVisitDataInit->initData, error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_INIT_ERROR, String.format("复诊资料卡片初始化组件运行时异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    /**
     * 构建复诊疾病卡片信息
     *
     * @param patientDiagRecordInfo 复诊资料信息
     * @return 消息配置所需的数据
     */
    private Object buildDiseaseDesc(PatientDiagRecordInfoDTO patientDiagRecordInfo, List<Long> diagRecordIdList,  Integer addAndUpdate) {
        JSONObject patientDiagRecordJson = JsonUtil.parseObject(JsonUtil.toJSONString(patientDiagRecordInfo));
        try {
            StringBuilder desc = new StringBuilder();
            if (Objects.nonNull(patientDiagRecordInfo.getDiagTime())){
                desc.append(DateUtil.formatDate(patientDiagRecordInfo.getDiagTime(), "yyyy年MM月dd日"));
            }
            if (StringUtil.isNotBlank(patientDiagRecordInfo.getHospitalName())){
                desc.append("于").append(patientDiagRecordInfo.getHospitalName());
            }
            if (StringUtil.isNotBlank(patientDiagRecordInfo.getDiseaseName())){
                desc.append("线下确诊为").append(patientDiagRecordInfo.getDiseaseName());
            }
            patientDiagRecordJson.put("patientDiagRecordDesc", desc.toString());
            if (StringUtil.isNotBlank(patientDiagRecordInfo.getImg())){
                StringBuilder medicalPicFullLink = new StringBuilder();
                String[] picLinkArray = patientDiagRecordInfo.getImg().split(",");
                for (String picLink : picLinkArray) {
                    medicalPicFullLink.append("https://img30.360buyimg.com/yiyaoapp/").append(picLink).append(",");
                }
                medicalPicFullLink.deleteCharAt(medicalPicFullLink.length()-1);
                patientDiagRecordJson.put("medicalPicFullLink", medicalPicFullLink.toString());
            }
            patientDiagRecordJson.put("diagRecordBatch", patientDiagRecordInfo.getDiagRecordBatch());
            if(CollectionUtil.isEmpty(diagRecordIdList)){
                diagRecordIdList = new ArrayList<>();
                diagRecordIdList.add(patientDiagRecordInfo.getDiagRecordId());
            }
            patientDiagRecordJson.put("diagRecordIdList", diagRecordIdList);
            patientDiagRecordJson.put("addAndUpdate",addAndUpdate);
        } catch (Exception e) {
            log.error("SubsequentVisitDataInit->buildDiseaseDesc->error=", e);
        }
        log.info("SubsequentVisitDataInit->buildDiseaseDesc->patientDiagRecordJson={}", JsonUtil.toJSONString(patientDiagRecordJson));
        return patientDiagRecordJson;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.SUBSEQUENT_VISIT_DATA.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.SUBSEQUENT_VISIT_DATA.getKey();
    }
}
