package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.scale.export.dto.QuestionInfoDTO;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.health.triage.api.domain.AITriageRequestBo;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneParam;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneResult;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Tuple2;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class AITriageServiceImpl implements AITriageService {
    private final Logger logger = LogUtil.getLogger(AITriageServiceImpl.class);

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Resource(name="aiTriageThreadPoolTaskExecutor")
    private ExecutorService aiTriageThreadPoolTaskExecutor;

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private FassExecuteService fassExecuteService;

    /**
     * 并行查询意图和ai分诊接口
     * 根据返回值再次读取配置看科室是否匹配，并获取量表id
     * 并行调用ai裁剪接口&量表接口
     * ai裁剪接口200ms无返回
     *  使用量表全部题目
     * ai裁剪接口200ms有返回
     *  使用ai裁剪过后的题目
     * @param triageDepartmentParam
     * @return
     */
    @Override
    public TriageDepartmentDTO getAITriageResult(TriageDepartmentParam triageDepartmentParam) {
        // 分诊前置处理脚本
        Map<String,Object> preFass = Maps.newHashMap();
        preFass.put("triageDepartmentParam",triageDepartmentParam);
        Map preProcessorResult = fassExecuteService.executeFaasScriptList(preFass, Arrays.asList("AiTriagePreProcessorVega"));
        //如果脚本处理结果不为空，则直接用脚本处理后的科室
        if(MapUtils.isNotEmpty(preProcessorResult) && Objects.nonNull(preProcessorResult.get("result"))){
            return (TriageDepartmentDTO)preProcessorResult.get("result");
        }
        List<ProDiagConfigurable.ObtainScaleConditionConfig> departmentRuleList = getDepartmentRuleList(triageDepartmentParam);
        if(CollectionUtil.isNotEmpty(departmentRuleList)){
            logger.info("AITriageServiceImpl-->getAITriageResult 已匹配对应预问诊场景:{},开始获取量表答题",triageDepartmentParam.getInquiryGuideScene());
            Tuple2<Long, TriageDepartmentDTO> scaleIdAndAiTriage = this.getScaleIdAndAiTriage(triageDepartmentParam, departmentRuleList);
            TriageDepartmentDTO triageResult = scaleIdAndAiTriage.getSecond();
            Long scaleId = scaleIdAndAiTriage.getFirst();
            if(Objects.isNull(scaleId) || Objects.isNull(triageResult)){
                return triageResult;
            }

            ScaleInfoDTO scaleInfoDTO = this.getScaleInfoDTO(scaleId, triageDepartmentParam.getDiseaseDesc());
            triageResult.setScaleInfoDTO(scaleInfoDTO);
            return triageResult;
        }
        logger.info("AITriageServiceImpl-->getAITriageResult 未能匹配对应预问诊场景:{},只获取ai分诊科室",triageDepartmentParam.getInquiryGuideScene());
        TriageDepartmentDTO triageDepartmentByPidOrDesc = this.getTriageDepartmentByPidOrDesc(triageDepartmentParam);
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("triageDepartmentParam",triageDepartmentParam);
        faasParam.put("triageDepartmentDTO",triageDepartmentByPidOrDesc);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("AITriageDepartTransitionVega"));
        return (TriageDepartmentDTO)map.get("result");
    }

    /**
     * 获取量表数据
     * @param scaleId
     * @param diseaseDesc
     * @return
     */
    private ScaleInfoDTO getScaleInfoDTO(Long scaleId,String diseaseDesc){
        // 获取剪枝数据
        AIInquiryQuestionsPruneParam aiInquiryQuestionsPruneParam = new AIInquiryQuestionsPruneParam();
        aiInquiryQuestionsPruneParam.setScaleId(scaleId);
        aiInquiryQuestionsPruneParam.setMainSuit(diseaseDesc);
        CompletableFuture<AIInquiryQuestionsPruneResult> aiInquiryQuestionsPruneResultCF = CompletableFuture.supplyAsync(() ->
                intentIdentificationExportRpc.inquiryQuestionsPrune(aiInquiryQuestionsPruneParam), aiTriageThreadPoolTaskExecutor);

        ScaleInfoParam scaleInfoParam = new ScaleInfoParam();
        scaleInfoParam.setScaleId(scaleId);
        scaleInfoParam.setWithQuesitonInfos(true);

        TenantParam tenantParam = new TenantParam();
        tenantParam.setTenantUnid(FrontConstant.SCALE_TENANT_UNID);
        tenantParam.setAppUnid(FrontConstant.SCALE_APP_UNID);
        CompletableFuture<ScaleInfoDTO> scaleInfoResultCF = CompletableFuture.supplyAsync(() ->
                scaleExportServiceRpc.queryScaleInfo(scaleInfoParam, tenantParam), aiTriageThreadPoolTaskExecutor);

        AIInquiryQuestionsPruneResult aiInquiryQuestionsPruneResult = null;
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.AI_INQUIRY_QUESTIONS_PRUNE_TIMEOUT, 200);
        try{
            // 200毫秒内ai没返回结果抛弃
            aiInquiryQuestionsPruneResult = aiInquiryQuestionsPruneResultCF.get(timeout,TimeUnit.MILLISECONDS);
        }catch (Exception e){
            if(e instanceof TimeoutException){
                logger.warn("AITriageServiceImpl-->aiInquiryQuestionsPruneResult ai量表题目剪枝 param:{} 超时异常:",JsonUtil.toJSONString(aiInquiryQuestionsPruneParam),e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_AI_INQUIRY_QUESTIONS_PRUNE_TIMEOUT_ERROR,
                        String.format("ai分诊量表题目剪枝请求超:%d ms, 入参:%s, logid:%s, 异常信息：%s",timeout,JsonUtil.toJSONString(aiInquiryQuestionsPruneParam), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }else{
                logger.warn("AITriageServiceImpl-->aiInquiryQuestionsPruneResult ai量表题目剪枝 param:{} exception",JsonUtil.toJSONString(aiInquiryQuestionsPruneParam),e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_AI_INQUIRY_QUESTIONS_PRUNE_ERROR,
                        String.format("ai分诊量表题目剪枝异步获取数据异常, 入参:%s, logid:%s, 异常信息：%s", JsonUtil.toJSONString(aiInquiryQuestionsPruneParam),MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
        }

        ScaleInfoDTO scaleInfoDTO = null;
        try{
            scaleInfoDTO = scaleInfoResultCF.get();
        }catch (Exception e){
            logger.warn("AITriageServiceImpl-->getScaleInfoDTO 获取量表接口异常 scaleInfoParam:{}, tenantParam:{}, 异常信息:",JsonUtil.toJSONString(scaleInfoParam),JsonUtil.toJSONString(tenantParam),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCALE_INFO_ERROR,
                    String.format("异步获取量表数据异常: scaleInfoParam:%s, tenantParam:%s, logid:%s, 异常信息：%s",JsonUtil.toJSONString(scaleInfoParam),JsonUtil.toJSONString(tenantParam), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        if(Objects.isNull(aiInquiryQuestionsPruneResult) ||
                CollectionUtil.isEmpty(aiInquiryQuestionsPruneResult.getQuestionIds()) ||
                Objects.isNull(scaleInfoDTO)){
            return scaleInfoDTO;
        }

        Map<Long, Long> scaleMap = aiInquiryQuestionsPruneResult.getQuestionIds().stream().collect(Collectors.toMap(s -> s, v -> v, (v1, v2) -> v1));

        List<QuestionInfoDTO> questionInfoDTOS = scaleInfoDTO.getQuestionInfoDTOS();
        List<QuestionInfoDTO> pruneQuestion = Lists.newArrayList();
        for(QuestionInfoDTO questionInfoDTO : questionInfoDTOS){
            if(scaleMap.containsKey(questionInfoDTO.getQuestionId())){
                pruneQuestion.add(questionInfoDTO);
            }
        }

        if(CollectionUtil.isEmpty(pruneQuestion)){
            return null;
        }
        // 剪枝过后的问题
        scaleInfoDTO.setQuestionTotal(pruneQuestion.size());
        scaleInfoDTO.setQuestionInfoDTOS(pruneQuestion);
        return scaleInfoDTO;
    }


    /**
     * 获取量表id和ai分诊结果
     * @param triageDepartmentParam
     * @param departmentRuleList
     * @return
     */
    private Tuple2<Long,TriageDepartmentDTO> getScaleIdAndAiTriage(TriageDepartmentParam triageDepartmentParam,List<ProDiagConfigurable.ObtainScaleConditionConfig> departmentRuleList){
        CompletableFuture<Boolean> isCovid19CF = CompletableFuture.supplyAsync(() -> {
            String result = intentIdentificationExportRpc.isCovid19(triageDepartmentParam.getDiseaseDesc());
            return !Objects.equals("0",result);
        }, aiTriageThreadPoolTaskExecutor);
        TriageDepartmentDTO triageResult = this.getTriageDepartmentByPidOrDesc(triageDepartmentParam);
        boolean isCovid19Result = false;
        try{
            // 异步获取
            isCovid19Result = isCovid19CF.get(20L,TimeUnit.MILLISECONDS);
        }catch (Exception e){
            logger.warn("AITriageServiceImpl-->getScaleIdAndAiTriage isCovid19Result exception",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_AI_IS_COVID19_RESULT_ERROR, String.format("ai新冠意图识别结果获取异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        Long scaleId = null;
        if (isCovid19Result && Objects.nonNull(triageResult)){
            for(ProDiagConfigurable.ObtainScaleConditionConfig config : departmentRuleList){
                if(Objects.isNull(config.getScaleId())){
                    continue;
                }
                if(CollectionUtil.isEmpty(config.getDepartmentCodes())){
                    // 为空就是全部
                    scaleId = config.getScaleId();
                    break;
                }
                if(config.getDepartmentCodes().contains(triageResult.getFirstDepartmentId())
                        || config.getDepartmentCodes().contains(triageResult.getSecondDepartmentId())){
                    scaleId = config.getScaleId();
                    break;
                }
            }
        }
        return new Tuple2<>(scaleId, triageResult);
    }



    /**
     *
     * @param triageDepartmentParam
     * @return
     */
    private List<ProDiagConfigurable.ObtainScaleConditionConfig> getDepartmentRuleList(TriageDepartmentParam triageDepartmentParam){
        String inquiryGuideScene = triageDepartmentParam.getInquiryGuideScene();
        ProDiagConfigurable.AITriageConfig aiTriageConfig = proDiagConfigurable.getAiTriageConfig();
        if(StringUtil.isBlank(inquiryGuideScene)){
            return null;
        }
        if(Objects.isNull(aiTriageConfig) || CollectionUtil.isEmpty(aiTriageConfig.getNeedAnswerInquiryGuideScene())){
            return null;
        }
        if(!aiTriageConfig.getNeedAnswerInquiryGuideScene().contains(inquiryGuideScene)){
            return null;
        }
        if(MapUtils.isEmpty(aiTriageConfig.getMapping())){
            return null;
        }
        if(!aiTriageConfig.getMapping().containsKey(inquiryGuideScene)){
            return null;
        }
        return aiTriageConfig.getMapping().get(inquiryGuideScene);
    }

    private TriageDepartmentDTO getTriageDepartmentByPidOrDesc(TriageDepartmentParam triageDepartmentParam){
        logger.info("AITriageServiceImpl-->getTriageDepartmentByPidOrDesc,入参triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
        TriageDepartmentDTO triageDepartmentDTO = null;
        // 构造rpc请求参数
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(triageDepartmentParam.getUserPin());
        intHosPatientInfoDTO.setPatientId(triageDepartmentParam.getPatientId());
        IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
        if (patientInfo == null){
            logger.info("AITriageServiceImpl-->getTriageDepartmentByPidOrDesc-->patientInfo is null,pin:{},patientId:{}", triageDepartmentParam.getUserPin(), triageDepartmentParam.getPatientId());
        }
        AITriageRequestBo aiTriageRequestBo = buildAiTriageRequestBo(patientInfo,triageDepartmentParam);
        AITriageResultBo triageResult = intentIdentificationExportRpc.getTriageResult(aiTriageRequestBo);
        if (triageResult != null){
            triageDepartmentDTO = new TriageDepartmentDTO();
            BeanUtil.copyProperties(triageResult,triageDepartmentDTO);
        }
        logger.info("AITriageServiceImpl-->getTriageDepartmentByPidOrDesc,入参result={}", JsonUtil.toJSONString(triageDepartmentDTO));
        return triageDepartmentDTO;
    }

    /**
     * 构建分诊入参AITriageRequestBo
     * @param patientInfo
     * @param triageDepartmentParam
     * @return
     */
    private AITriageRequestBo buildAiTriageRequestBo(IntHosPatientInfoDTO patientInfo,TriageDepartmentParam triageDepartmentParam) {
        AITriageRequestBo aiTriageRequestBo = new AITriageRequestBo();
        aiTriageRequestBo.setTriageId(triageDepartmentParam.getTriageId());
        aiTriageRequestBo.setDiseaseDesc(triageDepartmentParam.getDiseaseDesc());
        aiTriageRequestBo.setPatientPin(triageDepartmentParam.getUserPin());
        if (patientInfo != null){
            aiTriageRequestBo.setPatientName(patientInfo.getPatientName());
            aiTriageRequestBo.setPatientSex(patientInfo.getSex());
            aiTriageRequestBo.setPatientBirthday(DateUtil.parseDateWithPatterns(patientInfo.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE));
        }
        aiTriageRequestBo.setSource(triageDepartmentParam.getSource());
        aiTriageRequestBo.setSourceAppendMsg(triageDepartmentParam.getSourceAppendMsg());
        aiTriageRequestBo.setExtension(triageDepartmentParam.getExtension());
        if (CollectionUtil.isNotEmpty(triageDepartmentParam.getImgUrls())) {
            aiTriageRequestBo.setImgUrls(triageDepartmentParam.getImgUrls());
        }
        return aiTriageRequestBo;
    }
}
