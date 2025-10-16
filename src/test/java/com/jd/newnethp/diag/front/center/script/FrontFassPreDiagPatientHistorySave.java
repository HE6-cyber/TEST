package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.common.util.StringEscapeUtils;
import com.jd.health.patient.dto.MenstrualRecordDTO;
import com.jd.health.patient.dto.history.AllergyHistoryDTO;
import com.jd.health.patient.dto.history.DiseaseHistoryDTO;
import com.jd.health.patient.dto.history.OperationHistoryDTO;
import com.jd.health.patient.dto.history.PatientHistoryDTO;
import com.jd.health.patient.dto.monitor.PatientMonitorDTO;
import com.jd.health.patient.param.MenstrualRecordParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.message.AIIMPageExportRpc;
import com.jd.newnethp.diag.front.center.service.message.MessagePlatFormExportRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.platform.trigger.dto.RequestMessage;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.impage.dto.AIPreDiagCollectionNodesDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.AddDiseaseDescParam;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import groovy.lang.Binding;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 患者档案补充信息保存
 * @ClassName FrontFassPreDiagPatientHistorySave* @Description
 * @Author lvyifan* @Date 2023/5/26 18:24
 * */
public class FrontFassPreDiagPatientHistorySave extends SingletonScript {



    /**
     * jsfResourcePatientMonitor
     * https://cf.jd.com/pages/viewpage.action?pageId=784138778
     */
    //@JsfActuator(export = "com.jd.health.patient.service.PatientMonitorExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    //@JsfActuator(export = "com.jd.health.patient.service.PatientMonitorExportService", alias = "jdhyf", token = "123456")
    @JsfActuator(export = "com.jd.health.patient.service.PatientMonitorExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfResourcePatientMonitor;

    /**
     * jsfResourcePatientHistory
     * https://cf.jd.com/pages/viewpage.action?pageId=784138759
     */
    //@JsfActuator(export = "com.jd.health.patient.service.PatientHistoryExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    //@JsfActuator(export = "com.jd.health.patient.service.PatientHistoryExportService", alias = "jdhyf", token = "123456")
    @JsfActuator(export = "com.jd.health.patient.service.PatientHistoryExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfResourcePatientHistory;

    /**
     * jsfResourceDictionary
     * https://cf.jd.com/pages/viewpage.action?pageId=587576447
     */
    //@JsfActuator(export = "com.jd.health.patient.service.MenstrualRecordExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    @JsfActuator(export = "com.jd.health.patient.service.MenstrualRecordExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfMenstrualRecord;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    /**
     * 发送卡片消息接口
     *
     * */
    @Autowired
    private MessageFrameUtil messageFrameUtil;

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(FrontFassPreDiagPatientHistorySave.class);

    /**
     * 互医在健康档案的租户id
     */
    private final static String TENANT_JD_NEW_NETHP = "8888";

    /**
     * 通用脚本线程池
     */
    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    @Autowired
    private TradeDiagInfoChangeExportRpc tradeDiagInfoChangeExportRpc;
    @Autowired
    private VegaService vegaService;

    @Resource
    private ImQueryExportRpc imQueryExportRpc;

    @Resource
    private AIIMPageExportRpc aiImPageExportRpc;

    @Resource
    private MessagePlatFormExportRpc messagePlatFormExportRpc;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPreDiagPatientHistorySave patientId:{}", binding.getVariable("patientId"));
        String userPin = binding.getVariable("pin").toString();
        Long patientId = binding.getVariable("patientId") != null ? Long.valueOf(binding.getVariable("patientId").toString()) : null;
        Long diagId = binding.getVariable("diagId") != null ? Long.valueOf(binding.getVariable("diagId").toString()) : null;
        Map<String, Object> result = new HashMap<>();
        result.put("result", true);
        if (Objects.isNull(userPin)) {
            logger.error("FrontFassPreDiagPatientHistorySave pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (Objects.isNull(patientId)) {
            logger.error("FrontFassPreDiagPatientHistorySave patientId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (Objects.isNull(diagId)) {
            logger.error("FrontFassPreDiagPatientHistorySave diagId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cardInfo = JsonUtil.toJSONString(binding.getVariable("cardInfo"));
        if (StringUtil.isEmpty(cardInfo)) {
            logger.error("FrontFassPreDiagPatientHistorySave cardInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        //查询健康档案患者健康史信息
        PatientHistoryDTO patientHistoryDTO = getPatientHistoryObject(patientId);
        List<ConfigObject> configObjects = JsonUtil.parseArray(cardInfo, ConfigObject.class);
        //参数校验
        this.checkParam(configObjects);
        List<AllergyHistoryDTO> allergyHistoryDTOS = new ArrayList<AllergyHistoryDTO>();
        List<DiseaseHistoryDTO> diseaseHistoryDTOS = new ArrayList<DiseaseHistoryDTO>();
        List<OperationHistoryDTO> operationHistoryDTOS = new ArrayList<OperationHistoryDTO>();
        MenstrualRecordDTO menstrualRecordDTO = new MenstrualRecordDTO();


        //组装患者补充信息会话内容
        List<DiseaseSupplement> diseaseSupplementList = new ArrayList<>();
        List<String> allergySuppleContentList = new ArrayList<>();
        List<String> diseaseSuppleContentList = new ArrayList<>();
        List<String> operationSuppleContentList = new ArrayList<>();
        List<String> menstrualSuppleContentList = new ArrayList<>();

        for (ConfigObject configObject : configObjects) {
            //保存肝功能
            if ("liverFunction".equals(configObject.getCode())) {
                boolean liverFunctionNormalFlag = configObject.getSelectedOptions().get(0).equals("1");
                saveLiverKidneyFunction(patientId, 18, configObject);
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(1);
                diseaseSupplement.setCode("liverFunction");
                diseaseSupplement.setName("肝功能");
                diseaseSupplement.setValue(liverFunctionNormalFlag ? "正常" : "不正常");
                diseaseSupplementList.add(diseaseSupplement);
            }
            //保存肾功能
            else if ("kidneyFunction".equals(configObject.getCode())) {
                boolean kidneyFunctionNormalFlag = configObject.getSelectedOptions().get(0).equals("1");
                saveLiverKidneyFunction(patientId, 19, configObject);
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(2);
                diseaseSupplement.setCode("kidneyFunction");
                diseaseSupplement.setName("肾功能");
                diseaseSupplement.setValue(kidneyFunctionNormalFlag ? "正常" : "不正常");
                diseaseSupplementList.add(diseaseSupplement);
            }
            //保存过敏史
            else if ("allergyHistory".equals(configObject.getCode())) {
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(3);
                diseaseSupplement.setCode("allergyHistory");
                diseaseSupplement.setName("过敏史");
                if (CollectionUtil.isNotEmpty(configObject.getSelectedOptions()) && configObject.getSelectedOptions().contains("1")) {
                    configObject.getSelectedSubOptions().forEach(object -> {
                        if (StringUtil.isNotBlank(object.getName())) {
                            allergySuppleContentList.add(object.getName());
                        }
                        AllergyHistoryDTO allergyHistory = new AllergyHistoryDTO();
                        allergyHistory.setAllergyCode(object.getCode());
                        allergyHistory.setAllergyName(object.getName());
                        allergyHistory.setPatientId(patientId);
                        allergyHistory.setTenantId(TENANT_JD_NEW_NETHP);
                        allergyHistory.setOtherAllergy(object.getOtherName());
                        allergyHistory.setAllergyType(object.getAllergyType());
                        if (StringUtil.isNotBlank(object.getOtherName())) {
                            allergySuppleContentList.add("其他/" + object.getOtherName());
                            allergyHistory.setAllergyCode("99");
                            allergyHistory.setAllergyType(4);
                            allergyHistory.setAllergyName(object.getOtherName());
                        }
                        if (StringUtil.isNotBlank(allergyHistory.getAllergyName())) {
                            allergyHistoryDTOS.add(allergyHistory);
                        }
                    });
                    String allergySupplyContentStr = String.join("、", allergySuppleContentList);
                    if (CollectionUtil.isNotEmpty(allergySuppleContentList)) {
                        diseaseSupplement.setValue("有、" + allergySupplyContentStr);
                    } else {
                        diseaseSupplement.setValue("有" + allergySupplyContentStr);
                    }
                } else {
                    AllergyHistoryDTO allergyHistory = new AllergyHistoryDTO();
                    allergyHistory.setAllergyCode("0");
                    allergyHistory.setAllergyName("无");
                    allergyHistory.setPatientId(patientId);
                    allergyHistory.setTenantId(TENANT_JD_NEW_NETHP);
                    allergyHistory.setAllergyType(1);
                    allergyHistoryDTOS.add(allergyHistory);
                    diseaseSupplement.setValue("无");
                }
                diseaseSupplementList.add(diseaseSupplement);
            }
            //保存疾病史
            else if ("diseaseHistory".equals(configObject.getCode())) {
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(4);
                diseaseSupplement.setCode("diseaseHistory");
                diseaseSupplement.setName("既往史");
                if (CollectionUtil.isNotEmpty(configObject.getSelectedOptions()) && configObject.getSelectedOptions().contains("1")) {
                    configObject.getSelectedSubOptions().forEach(object -> {
                        if(StringUtil.isBlank(object.getOtherName()) && object.getCode() == null){
                            return;
                        }
                        if (StringUtil.isNotBlank(object.getName())) {
                            diseaseSuppleContentList.add(object.getName());
                        }
                        DiseaseHistoryDTO diseaseHistory = new DiseaseHistoryDTO();
                        diseaseHistory.setDiseaseCode(object.getCode());
                        diseaseHistory.setDiseaseName(object.getName());
                        diseaseHistory.setPatientId(patientId);
                        diseaseHistory.setTenantId(TENANT_JD_NEW_NETHP);
                        diseaseHistory.setOtherDisease(object.getOtherName());
                        if (StringUtil.isNotBlank(object.getOtherName())) {
                            diseaseSuppleContentList.add("其他/" + object.getOtherName());
                            diseaseHistory.setDiseaseName(object.getOtherName());
                            diseaseHistory.setDiseaseCode("99");
                        }
                        if (StringUtil.isNotBlank(diseaseHistory.getDiseaseCode()) && StringUtil.isNotBlank(diseaseHistory.getDiseaseName())) {
                            diseaseHistoryDTOS.add(diseaseHistory);
                        }
                    });
                    String diseaseSupplyContentStr = String.join("、", diseaseSuppleContentList);
                    if (CollectionUtil.isNotEmpty(diseaseSuppleContentList)) {
                        diseaseSupplement.setValue("有、" + diseaseSupplyContentStr);
                    } else {
                        diseaseSupplement.setValue("有" + diseaseSupplyContentStr);
                    }
                } else {
                    DiseaseHistoryDTO diseaseHistory = new DiseaseHistoryDTO();
                    diseaseHistory.setDiseaseCode("0");
                    diseaseHistory.setDiseaseName("无");
                    diseaseHistory.setPatientId(patientId);
                    diseaseHistory.setTenantId(TENANT_JD_NEW_NETHP);
                    diseaseHistoryDTOS.add(diseaseHistory);
                    diseaseSupplement.setValue("无");
                }
                diseaseSupplementList.add(diseaseSupplement);
            }//保存手术史
            else if ("operationHistory".equals(configObject.getCode())) {
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(5);
                diseaseSupplement.setCode("operationHistory");
                diseaseSupplement.setName("手术史");
                if (CollectionUtil.isNotEmpty(configObject.getSelectedOptions()) && configObject.getSelectedOptions().contains("1")) {
                    configObject.getSelectedSubOptions().forEach(object -> {
                        if (StringUtil.isNotBlank(object.getName())) {
                            operationSuppleContentList.add(object.getName());
                        }
                        OperationHistoryDTO operationHistoryDTO = new OperationHistoryDTO();
                        operationHistoryDTO.setOperationCode(object.getCode());
                        operationHistoryDTO.setOperationName(object.getName());
                        operationHistoryDTO.setPatientId(patientId);
                        operationHistoryDTO.setTenantId(TENANT_JD_NEW_NETHP);
                        if (StringUtil.isNotBlank(object.getOtherName())) {
                            operationSuppleContentList.add("其他/" + object.getOtherName());
                            operationHistoryDTO.setOperationName(object.getOtherName());
                            operationHistoryDTO.setOperationCode("99");
                        }
                        if (StringUtil.isNotBlank(operationHistoryDTO.getOperationCode()) && StringUtil.isNotBlank(operationHistoryDTO.getOperationName())) {
                            operationHistoryDTOS.add(operationHistoryDTO);
                        }
                    });
                    String diseaseSupplyContentStr = String.join("、", operationSuppleContentList);
                    if (CollectionUtil.isNotEmpty(operationSuppleContentList)) {
                        diseaseSupplement.setValue("有、" + diseaseSupplyContentStr);
                    } else {
                        diseaseSupplement.setValue("有" + diseaseSupplyContentStr);
                    }
                } else {
                    OperationHistoryDTO operationHistoryDTO = new OperationHistoryDTO();
                    operationHistoryDTO.setOperationCode("0");
                    operationHistoryDTO.setOperationName("无");
                    operationHistoryDTO.setPatientId(patientId);
                    operationHistoryDTO.setTenantId(TENANT_JD_NEW_NETHP);
                    operationHistoryDTOS.add(operationHistoryDTO);
                    diseaseSupplement.setValue("无");
                }
                diseaseSupplementList.add(diseaseSupplement);
            }
            else if ("menstrualHistory".equals(configObject.getCode())) {
                DiseaseSupplement diseaseSupplement = new DiseaseSupplement();
                diseaseSupplement.setSort(5);
                diseaseSupplement.setCode("menstrualHistory");
                diseaseSupplement.setName("是否备孕/孕期/哺乳期");
                if (CollectionUtil.isNotEmpty(configObject.getSelectedOptions()) && configObject.getSelectedOptions().contains("1") && CollectionUtil.isNotEmpty(configObject.getSelectedSubOptions())) {
                    List<DictionaryObject> dictionaryObjectList = configObject.getSelectedSubOptions();
                    DictionaryObject dictionaryObject = dictionaryObjectList.get(0);
                    menstrualRecordDTO.setSpecialPeriod(Integer.valueOf(dictionaryObject.getCode()));
                    diseaseSupplement.setValue("有、" + dictionaryObject.getName());
                } else {
                    menstrualRecordDTO.setSpecialPeriod(0);
                    diseaseSupplement.setValue("无");
                }
                diseaseSupplementList.add(diseaseSupplement);
            }
        }

        //患者健康史数据先删后增
        List<Long> deleteAllergyHistoryIds = Optional.ofNullable(patientHistoryDTO.getAllergyHistoryDTOS()).orElse(new ArrayList<AllergyHistoryDTO>()).stream().map(AllergyHistoryDTO::getAllergyHistoryId).collect(Collectors.toList());
        List<Long> deleteDiseaseHistoryIds = Optional.ofNullable(patientHistoryDTO.getDiseaseHistoryDTOS()).orElse(new ArrayList<DiseaseHistoryDTO>()).stream().map(DiseaseHistoryDTO::getDiseaseHistoryId).collect(Collectors.toList());
        List<Long> deleteOperationHistoryIds = Optional.ofNullable(patientHistoryDTO.getOperationHistoryDTOS()).orElse(new ArrayList<OperationHistoryDTO>()).stream().map(OperationHistoryDTO::getOperationHistoryId).collect(Collectors.toList());

        //设置特殊时期数据
        menstrualHistoryUpdate(patientId, menstrualRecordDTO);
        //删除患者健康史数据
        if (CollectionUtil.isNotEmpty(deleteAllergyHistoryIds) || CollectionUtil.isNotEmpty(deleteDiseaseHistoryIds) || CollectionUtil.isNotEmpty(deleteOperationHistoryIds)) {
            deletePatientHistory(patientId, deleteAllergyHistoryIds, deleteDiseaseHistoryIds, deleteOperationHistoryIds);
        }

        //保存患者健康史数据
        if (CollectionUtil.isNotEmpty(allergyHistoryDTOS) || CollectionUtil.isNotEmpty(diseaseHistoryDTOS) || CollectionUtil.isNotEmpty(operationHistoryDTOS)) {
            addPatientHistory(patientId, allergyHistoryDTOS, diseaseHistoryDTOS, operationHistoryDTOS);
        }

        //保存至问诊标签
        diagSignAddDiseaseDesc(diagId, userPin, diseaseSupplementList);

        Map variables = binding.getVariables();
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(variables));

        //判断诊前AI问题收集流程，如果是智能算法流程
        if ("aiPreDiag".equals(param.getString("source"))){
            RequestMessage requestMessage = new RequestMessage();
            requestMessage.setModuleId("2403");
            requestMessage.setTriggerName("AI诊前信息收集事件");
            requestMessage.setTriggerPoint("固定问答第一题答案");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("diagId", diagId);
            Map AIQuestionMsgInfo = new HashMap();
            if (param.getString("changeJson") != null){
                AIQuestionMsgInfo.putAll(JsonUtil.parseObject(param.getString("changeJson"),Map.class));
            }
            AIQuestionMsgInfo.put("sid",param.getString("sid"));
            AIQuestionMsgInfo.put("mid",param.getString("mid"));
            AIQuestionMsgInfo.put("app",param.getString("midApp"));
            AIQuestionMsgInfo.put("clientType","gw");
            AIQuestionMsgInfo.put("pin",param.getString("midPin"));
//            AIQuestionMsgInfo.put("content","已确认健康史信息");

            paramMap.put("AIQuestionMsgInfo", AIQuestionMsgInfo);
            requestMessage.setParam(paramMap);
            commonThreadPoolTaskExecutor.execute(FrontRunable.get(() -> messagePlatFormExportRpc.sendMessage(requestMessage)));


            //更新咚咚消息标记
            SessionMidParam updateMsgParam = new SessionMidParam();
            updateMsgParam.setSid(param.getString("sid"));
            updateMsgParam.setMid(param.getString("mid"));
            updateMsgParam.setApp(param.getString("midApp"));
            updateMsgParam.setClientType("gw");
            updateMsgParam.setPin(param.getString("midPin"));
            updateMsgParam.setChangeJson("{\"AIQuestionMsgInfo\":{\"status\":1}}");
            updateMsgParam.setTimeStamp(System.currentTimeMillis());
            Boolean updateDdResult = imQueryExportRpc.updateMergeChangeSessionByMid(updateMsgParam);


            //更新消息答题状态
            AIPreDiagCollectionNodesDTO aiParam = new AIPreDiagCollectionNodesDTO();
            aiParam.setDiagId(param.getLong("diagId"));
            aiParam.setUserPin(param.getString("pin"));
            aiParam.setExtendData(param.getString("changeJson") == null ? null : JsonUtil.parseObject(StringEscapeUtils.unescapeJava(param.getString("changeJson")), Map.class));
            commonThreadPoolTaskExecutor.execute(FrontRunable.get(() -> aiImPageExportRpc.aiPreDiagCollectionProcess(aiParam)));
            logger.error("FrontFassPreDiagPatientHistorySave aiPreDiag result,updateMessageResult={}",updateDdResult);

        } else{
            //非AI收集问题流程，异步发送补充信息会话消息
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                logger.info("FrontFassPreDiagPatientHistorySave -> run start 异步发送补充信息消息");
                //发送患者补充信息会话消息
                SendMessageData sendSuppleMessageData = new SendMessageData();
                sendSuppleMessageData.setBusinessId("front_msg_dd_add_disease_result");
                sendSuppleMessageData.setEvent("diag");
                sendSuppleMessageData.setEventType("FRONT_MSG_DD_ADD_DISEASE_RESULT");
                Map<String, Object> suppleParam = new HashMap<>();
                suppleParam.put("userPin", userPin);
                suppleParam.put("diagId", diagId);
                sendSuppleMessageData.setParam(suppleParam);
                logger.info("FrontFassPreDiagPatientHistorySave -> run start, sendSuppleMessageData={}", JsonUtil.toJSONString(sendSuppleMessageData));
                Map<String, MessageSendResultData> suppleMsgResult = messageFrameUtil.senMsg(sendSuppleMessageData);
                logger.info("FrontFassPreDiagPatientHistorySave -> run suppleMsgResult={}", JsonUtil.toJSONString(suppleMsgResult));
                return null;
            }, commonThreadPoolTaskExecutor);
        }

        Map vegaResult = new HashMap<>();
        vegaResult.put("result", true);
        //已接诊
        return vegaResult;
    }
    /**
     * 参数校验
     * @param configObjects
     * @return
     */
    private void checkParam(List<ConfigObject> configObjects){
        for (ConfigObject configObject : configObjects) {
            if(CollectionUtil.isEmpty(configObject.getSelectedOptions())){
                String description = "";
                //保存肝功能
                if ("liverFunction".equals(configObject.getCode())) {
                    description = "肝功能";
                }
                //保存肾功能
                else if ("kidneyFunction".equals(configObject.getCode())) {
                    description = "肾功能";
                }
                //保存过敏史
                else if ("allergyHistory".equals(configObject.getCode())) {
                    description = "过敏史";
                }
                //保存疾病史
                else if ("diseaseHistory".equals(configObject.getCode())) {
                    description = "既往史";
                }//保存手术史
                else if ("operationHistory".equals(configObject.getCode())) {
                    description = "手术史";
                }
                else if ("menstrualHistory".equals(configObject.getCode())) {
                    description = "是否备孕/孕期/哺乳期";
                }
                throw new BusinessException(new RpcResultErrorCode("201904", "请选择"+ description+"情况哦~"));
            }
        }
    }
    /**
     * 添加特殊时间
     * @param patientId
     * @param newMenstrualRecordDTO
     */
    private void menstrualHistoryUpdate(Long patientId, MenstrualRecordDTO newMenstrualRecordDTO){
        try {
            MenstrualRecordParam param = new MenstrualRecordParam();
            param.setTenantId(TENANT_JD_NEW_NETHP);
            param.setPatientId(patientId);
            List<MenstrualRecordDTO> menstrualRecordDTOList = patientInfoQueryExportServiceRpc.pageMenstrualRecord(param);
            if(CollectionUtil.isNotEmpty(menstrualRecordDTOList)){
                for (MenstrualRecordDTO menstrualRecordDTO: menstrualRecordDTOList) {
                    MenstrualRecordParam delMenstrualRecordDTO  = new MenstrualRecordParam();
                    delMenstrualRecordDTO.setMenstrualRecordId(menstrualRecordDTO.getMenstrualRecordId());
                    delMenstrualRecordDTO.setTenantId(TENANT_JD_NEW_NETHP);
                    delMenstrualRecordDTO.setPatientId(patientId);
                    patientInfoQueryExportServiceRpc.deleteMenstrualRecord(delMenstrualRecordDTO);
                }
            }
            if(newMenstrualRecordDTO == null || newMenstrualRecordDTO.getSpecialPeriod() == null){
                return;
            }
            MenstrualRecordDTO menstrualRecordDTO = new MenstrualRecordDTO();
            menstrualRecordDTO.setSpecialPeriod(newMenstrualRecordDTO.getSpecialPeriod());
            menstrualRecordDTO.setPatientId(patientId);
            menstrualRecordDTO.setTenantId(TENANT_JD_NEW_NETHP);
            patientInfoQueryExportServiceRpc.addMenstrualRecord(menstrualRecordDTO);
        } catch (Throwable e) {
            logger.error("FrontFassPreDiagPatientHistorySave->menstrualHistoryUpdate,error", e);
        }
    }

    private void diagSignAddDiseaseDesc(Long diagId, String userPin, List<DiseaseSupplement> diseaseSupplementList) {
        AddDiseaseDescParam addDiseaseDescParam = new AddDiseaseDescParam();
        addDiseaseDescParam.setUserPin(userPin);
        addDiseaseDescParam.setDiagId(diagId);
        Map<String, String> tagMap = new HashMap<>();
        //保存健康史字段信息
        tagMap.put("diseaseSupplement", JsonUtil.toJSONString(diseaseSupplementList));
        addDiseaseDescParam.setTagMap(tagMap);
        addDiseaseDescParam.setSupplementType(DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT_HEALTH_HISTORY.getType());
        tradeDiagInfoChangeExportRpc.addDiseaseDesc(addDiseaseDescParam);
    }

/**
 * 保存健康档案患者健康史信息
 * @param patientId
 * @return
 */
    private PatientHistoryDTO addPatientHistory(Long patientId, List<AllergyHistoryDTO> allergyHistoryDTOS, List<DiseaseHistoryDTO> diseaseHistoryDTOS, List<OperationHistoryDTO> operationHistoryDTOList) {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.dto.history.PatientHistoryDTO"};
        //参数对象
        Map historyRequest = new HashMap();
        historyRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        historyRequest.put("patientId", patientId);
        if (CollectionUtil.isNotEmpty(allergyHistoryDTOS)) {
            historyRequest.put("allergyHistoryDTOS", allergyHistoryDTOS);
        }
        if (CollectionUtil.isNotEmpty(diseaseHistoryDTOS)) {
            historyRequest.put("diseaseHistoryDTOS", diseaseHistoryDTOS);
        }
        if (CollectionUtil.isNotEmpty(operationHistoryDTOList)) {
            historyRequest.put("operationHistoryDTOS", operationHistoryDTOList);
        }
        Object[] args = new Object[]{historyRequest};
        //泛化调用
        logger.info("FrontFassPreDiagPatientHistorySave -> addPatientHistory start, args={}", JsonUtil.toJSONString(args));
        Object jsfResultObj = jsfResourcePatientHistory.generalizationInvoke("addPatientHistory", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySave addPatientHistory jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));

        JsfResult<PatientHistoryDTO> historyObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<PatientHistoryDTO>>() {
        });
        if (historyObject != null && BusinessErrorCode.SUCCESS.getCode().equals(historyObject.getCode()) && Objects.nonNull(historyObject.getData())) {
            return historyObject.getData();
        }
        return new PatientHistoryDTO();
    }

/**
 * 查询健康档案患者健康史信息
 * @param patientId
 * @return
 */
    private PatientHistoryDTO getPatientHistoryObject(Long patientId) {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.param.PatientHistoryParam"};
        //参数对象
        Map historyRequest = new HashMap();
        historyRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        historyRequest.put("tenantUnid  ", "8888_3_hy-patient_6_MeYa62");
        historyRequest.put("patientId", patientId);
        Object[] args = new Object[]{historyRequest};
        //泛化调用
        logger.info("FrontFassPreDiagPatientHistorySave -> queryPatientHistory start, args={}", JsonUtil.toJSONString(args));
        Object jsfResultObj = jsfResourcePatientHistory.generalizationInvoke("queryPatientHistory", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySave queryPatientHistory result:{}", JsonUtil.toJSONString(jsfResultObj));

        JsfResult<PatientHistoryDTO> historyObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<PatientHistoryDTO>>() {
        });
        if (historyObject != null && BusinessErrorCode.SUCCESS.getCode().equals(historyObject.getCode()) && Objects.nonNull(historyObject.getData())) {
            return historyObject.getData();
        }
        return new PatientHistoryDTO();
    }

/**
 * 删除健康档案患者健康史信息
 * @param patientId
 * @return
 */
    private Boolean deletePatientHistory(Long patientId, List<Long> allergyHistoryIds, List<Long> diseaseHistoryIds, List<Long> operationHistoryIds) {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.param.PatientHistoryParam"};
        //参数对象
        Map historyRequest = new HashMap();
        historyRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        historyRequest.put("patientId", patientId);
        if (CollectionUtil.isNotEmpty(allergyHistoryIds)) {
            historyRequest.put("allergyHistoryIds", allergyHistoryIds);
        }
        if (CollectionUtil.isNotEmpty(diseaseHistoryIds)) {
            historyRequest.put("diseaseHistoryIds", diseaseHistoryIds);
        }
        if (CollectionUtil.isNotEmpty(operationHistoryIds)) {
            historyRequest.put("operationHistoryIds", operationHistoryIds);
        }
        Object[] args = new Object[]{historyRequest};
        logger.info("FrontFassPreDiagPatientHistorySave->deletePatientHistory,args={}", JsonUtil.toJSONString(args));
        //泛化调用
        Object jsfResultObj = jsfResourcePatientHistory.generalizationInvoke("deletePatientHistory", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySave deletePatientHistory result:{}", JsonUtil.toJSONString(jsfResultObj));

        JsfResult<Boolean> historyObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<Boolean>>() {
        });
        if (historyObject != null && BusinessErrorCode.SUCCESS.getCode().equals(historyObject.getCode()) && Objects.nonNull(historyObject.getData())) {
            return historyObject.getData();
        }
        return false;
    }

/**
 * 保存肝功能、肾功能数据
 * @param patientId
 * @param configObject
 */
    private void saveLiverKidneyFunction(Long patientId, Integer monitorType, ConfigObject configObject) {
        logger.info("FrontFassPreDiagPatientHistorySave saveLiverKidneyFunction patientId:{}, monitorType:{}, configObject:{}", patientId, monitorType, JsonUtil.toJSONString(configObject));
        //保存肝功能、肾功能数据（18、肝功能  19、肾功能）
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.dto.monitor.PatientMonitorDTO"};
        //参数对象
        Map monitorRequest = new HashMap();
        monitorRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        monitorRequest.put("patientId", patientId);
        Map liverFunction = new HashMap();
        liverFunction.put("isNormal", CollectionUtil.isEmpty(configObject.getSelectedOptions()) || configObject.getSelectedOptions().contains("1") ? 1 : 0);
        //todo jar包里参数为MonitorType，待确认用文档中的monitorType还是jar包中的MonitorType
        monitorRequest.put("MonitorType", monitorType);
        if (Objects.equals(monitorType, 18)) {
            liverFunction.put("class", "com.jd.health.patient.dto.monitor.LiverFunctionDataDTO");
            monitorRequest.put("liverFunctionDataDTO", liverFunction);
        } else if (Objects.equals(monitorType, 19)) {
            liverFunction.put("class", "com.jd.health.patient.dto.monitor.KidneyFunctionDataDTO");
            monitorRequest.put("kidneyFunctionDataDTO", liverFunction);
        }
        Object[] args = new Object[]{monitorRequest};
        //泛化调用
        logger.info("FrontFassPreDiagPatientHistorySave addPatientMonitor param:{}", JsonUtil.toJSONString(monitorRequest));
        Object jsfResultObj = jsfResourcePatientMonitor.generalizationInvoke("addPatientMonitor", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySave addPatientMonitor result:{}", JsonUtil.toJSONString(jsfResultObj));
        JsfResult<PatientMonitorDTO> saveResult = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<PatientMonitorDTO>>() {
        });
        if (saveResult != null && BusinessErrorCode.SUCCESS.getCode().equals(saveResult.getCode()) && Objects.nonNull(saveResult.getData())) {
            return;
        }
        throw new BusinessException(new RpcResultErrorCode("201903", "保存失败，请重试"));
    }



/**
 * 内部类，便于解析配置数据
 */
    @Data
    static class ConfigObject {

        /**
         * 编码
         * */
        String code;

        /**
         * 名称
         * */
        String name;

        /**
         * 选项集合
         * */
        List<DictionaryObject> options;

        /**
         * 选中选项集合
         * */
        List<String> selectedOptions;

        /**
         * 选中子选项集合
         * */
        List<DictionaryObject> selectedSubOptions;

        ConfigObject() {
        }

        ConfigObject(String code, String name, List<DictionaryObject> options, List<String> selectedOptions, List<DictionaryObject> selectedSubOptions) {
            this.code = code;
            this.name = name;
            this.options = options;
            this.selectedOptions = selectedOptions;
            this.selectedSubOptions = selectedSubOptions;
        }
    }

/**
 * 字典元素
 */
    @Data
    static class DictionaryObject {

        /**
         * 字典编码
         * */
        String code;

        /**
         * 字典名称
         * */
        String name;

        /**
         * 其他
         * */
        String otherName;

        /**
         * 字典类别
         * */
        String source;

        /**
         * 过敏类型：1食物 2药物 3接触
         * */
        Integer allergyType;

        /**
         * 子字典
         * */
        List<DictionaryObject> subOptions;

        DictionaryObject() {
        }

        DictionaryObject(String code, String name, String source, List<DictionaryObject> subOptions) {
            this.code = code;
            this.name = name;
            this.source = source;
            this.subOptions = subOptions;
        }
    }

    @Data
    static class DiseaseSupplement {
        Integer sort;
        String code;
        String name;
        String value;

        DiseaseSupplement() {
        }

        DiseaseSupplement(Integer sort, String code, String name, String value) {
            this.sort = sort;
            this.code = code;
            this.name = name;
            this.value = value;
        }
    }
}