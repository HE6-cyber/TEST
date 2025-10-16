package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.crypto.digest.DigestUtil;
import com.jd.health.scale.export.dto.QuestionInfoDTO;
import com.jd.health.scale.export.dto.QuestionOptionDTO;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 量表结果组合
 */
public class RobotPharmacistScaleResultCombinationVega extends SingletonScript {

    private static final String SCALE_TENANT_ID="770715bcf74a46f6a77b34470a659ba3";

    private static final String SCALE_APP_ID = "jd-health-scale";

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    @Autowired
    private AlgorithmExportRpc algorithmExportRpc;





    private static final String PROMPT = "#角色\n" +
            "请扮演一名资深的医学专家，专注于在线上给患者提供诊疗服务，可以根据收集的病情信息和临床诊疗路径知识，总结诊疗结论。\n" +
            "\n" +
            "#策略\n" +
            "1.收集用户信息采集结果；\n" +
            "2.基于信息采集结果，结合初步诊断和诊断逻辑，给出可能的诊断结果和用药建议，若需就医检查请明确检查什么指标，用药请输出药品名；\n" +
            "3.基于诊断结果和用药建议，将里面的诊断结果中的疾病词和用药建议中的药品名称抽取出来展示；\n" +
            "\n" +
            "#输出格式\n" +
            "请按照json格式输出\n" +
            "{“诊断结果和用药建议”:“XXXX”,“诊断结果”:“XXX”,“药品”:[“XXX”,“XXX”,“XXX”]}\n" +
            "请严格按照以上要求输出结果，不要输出无关的内容\n" +
            "\n" +
            "#限制\n" +
            "1.仅输出诊断评估结果和用药建议，其他推理过程不要输出；\n" +
            "2.输出内容不要带特殊符号，如#*@&￥^等；\n" +
            "3.请以Markdown格式输出；\n" +
            "4.治疗方案或改善建议限制70字内；\n" +
            "\n" +
            "[初步诊断]：{{scaleName}}\n" +
            "\n" +
            "[信息采集结果] {{infoCollectionResult}}\n" +
            "\n" +
            "[诊断逻辑]\n" +
            "{{diagnose}}";





    @Override
    public Object run(Binding binding) {
        Long scaleId = (Long) binding.getVariable("scaleId");
        logger.info("RobotPharmacistScaleResultCombinationVega -> run | scaleId:{}", scaleId);
        Map<String,Object>  resultMap =new HashMap<>();
        resultMap.put("success",true);
        String traceId = TraceUtils.getTraceId();
        try {
            ScaleInfoParam scaleInfoParam =new ScaleInfoParam();
            scaleInfoParam.setScaleId(scaleId);
            scaleInfoParam.setWithQuesitonInfos(true);

            TenantParam tenantParam =new TenantParam();
            tenantParam.setAppUnid(SCALE_APP_ID);
            tenantParam.setTenantUnid(SCALE_TENANT_ID);
            ScaleInfoDTO scaleInfoDTO = scaleExportServiceRpc.queryScaleInfo(scaleInfoParam, tenantParam);
            if (Objects.isNull(scaleInfoDTO)){
                logger.error("RobotPharmacistScaleResultCombinationVega -> run  量表不存在 scaleId={}",scaleId);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"量表不存在");
            }
            // 诊断逻辑
            String  diagnose = scaleInfoDTO.getDiagnose();
            if (StringUtil.isBlank(diagnose)){
                diagnose = "";
            }
            String  scaleName =scaleInfoDTO.getScaleName();

            // 拿到量表的题目信息
            List<QuestionInfoDTO> questionInfoDTOS = scaleInfoDTO.getQuestionInfoDTOS();
            if (CollectionUtil.isEmpty(questionInfoDTOS)){
                 logger.error("RobotPharmacistScaleResultCombinationVega -> run  量表题目为空 scaleId={}",scaleId);
                 throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"量表题目为空");
            }
            List<ScaleQuestion> questions = new ArrayList<>(questionInfoDTOS.size());
            ScaleQuestion   scaleQuestion =null;
            for (QuestionInfoDTO questionInfoDTO : questionInfoDTOS) {
                scaleQuestion =new ScaleQuestion();
                scaleQuestion.setScaleId(scaleId);
                scaleQuestion.setQuestionId(questionInfoDTO.getQuestionId());
                // 目前只先跑单选
                scaleQuestion.setQuestionType(questionInfoDTO.getQuestionType());
                scaleQuestion.setQuestionName(questionInfoDTO.getStem());

                List<QuestionOptionDTO> questionOptionDTOs = questionInfoDTO.getQuestionOptionDTOs();
                List<ScaleQuestionOption> questionOptions = questionOptionDTOs.stream().map(a->{
                    ScaleQuestionOption scaleQuestionOption =new ScaleQuestionOption();
                    scaleQuestionOption.setOptionId(a.getOptionId());
                    scaleQuestionOption.setOptionName(a.getContent());
                    return scaleQuestionOption;
                }).collect(Collectors.toList());
                scaleQuestion.setQuestionOptions(questionOptions);
                questions.add(scaleQuestion);
            }
            logger.info("RobotPharmacistScaleResultCombinationVega -> run  questions={}", JsonUtil.toJSONString(questions));


            List<ScaleQuestionResult> results = generateCombinations(questions);
            logger.info("RobotPharmacistScaleResultCombinationVega -> run result={}",JsonUtil.toJSONString(results));

            String finalDiagnose = diagnose;

            List<ScaleQuestionResult>  unSuccessList =new ArrayList<>();
            List<Map<String,Object>>  finalResultList = new ArrayList<>();

            results.parallelStream().forEach(scaleQuestionResult->{
                Map<String, String> completionResult = getShanheLLmCompletions(buildLlmQuery(finalDiagnose, scaleQuestionResult.getCombinations(), scaleName),
                        scaleQuestionResult.getCombinationResult(), traceId);
                if (CollectionUtils.isEmpty(completionResult)) {
                    synchronized (unSuccessList) {
                        scaleQuestionResult.setUnSuccessMsg("大模型没有返回");
                        unSuccessList.add(scaleQuestionResult);
                    }
                } else {
                    String content = completionResult.get("content");
                    if (StringUtil.isBlank(content)) {
                        scaleQuestionResult.setUnSuccessMsg("大模型返回content为空");
                        synchronized (unSuccessList) {
                            unSuccessList.add(scaleQuestionResult);
                        }
                    } else {
                        String result = content.replace("```json", "").replace("```", "");
                        Set<String> drugNames = getDrugNames(result, traceId);
                        if (CollectionUtil.isEmpty(drugNames)) {
                            scaleQuestionResult.setLlmContent(result);
                            scaleQuestionResult.setUnSuccessMsg("调用算法没有返回结果");
                            synchronized (unSuccessList) {
                                unSuccessList.add(scaleQuestionResult);
                            }
                        } else {
                            Map<String, Object> map = new HashMap<>(32);
                            map.put("combinationResult", scaleQuestionResult.getCombinationResult());
                            map.put("llmResult", result);
                            map.put("drugNames", drugNames);
                            map.put("success",true);
                            logger.info("RobotPharmacistScaleResultCombinationVega -> run  traceId={},resultMap={}",traceId, JsonUtil.toJSONString(map));
                            synchronized (finalResultList) {
                                finalResultList.add(map);
                            }
                        }
                    }
                }
            });

            logger.info("RobotPharmacistScaleResultCombinationVega -> run finalResultList={}",JsonUtil.toJSONString(finalResultList));
            if (CollectionUtil.isNotEmpty(unSuccessList)){
                logger.error("RobotPharmacistScaleResultCombinationVega -> run 组合结果失败 unSuccessList={}",JsonUtil.toJSONString(unSuccessList));
            }
            if (CollectionUtils.isEmpty(finalResultList)){
                logger.error("RobotPharmacistScaleResultCombinationVega -> run finalResultList为空，没有任何成功的数据");
                resultMap.put("success",false);
                return resultMap;
            }
            // 先删除缓存
            for (Map<String, Object> strMap : finalResultList) {
                String combinationKey = DigestUtil.md5Hex((String) strMap.get("combinationResult"));
                String redisKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SCALE_RESULT_COMBINATION_KEY,scaleId,combinationKey);
                jimRedisService.set(redisKey, JsonUtil.toJSONString(strMap));
            }
            // 失败的也写到缓存中
            for (ScaleQuestionResult scaleQuestionResult : unSuccessList) {
                Map<String, Object> resultMaps = new HashMap<>(32);
                resultMaps.put("llmResult", scaleQuestionResult.getLlmContent());
                resultMaps.put("success",false);
                resultMaps.put("unSuccessMsg",scaleQuestionResult.getUnSuccessMsg());
                resultMaps.put("combinationResult",scaleQuestionResult.getCombinationResult());

                String combinationKey = DigestUtil.md5Hex(scaleQuestionResult.getCombinationResult());
                String redisKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SCALE_RESULT_COMBINATION_KEY,scaleId,combinationKey);
                jimRedisService.set(redisKey, JsonUtil.toJSONString(resultMaps));
            }
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotPharmacistScaleResultCombinationVega -> run result error",ex);
            resultMap.put("success",false);
            return resultMap;
        }
    }


    /**
     * 获取药品通用名
     * @param content
     * @return
     */
    private Set<String> getDrugNames(String content,String traceId) {
        try {
            Map<String,Object>  resultMap = JsonUtil.parseObject(content,Map.class);
            List<String> dugNamesList = (List<String>) resultMap.getOrDefault("药品",new ArrayList<>());
            if (CollectionUtil.isEmpty(dugNamesList)){
                return new HashSet<>();
            }
            List<CompletableFuture<String>> futures = dugNamesList.stream()
                    .map(drugName -> CompletableFuture.supplyAsync(() ->getSearchDrugName(drugName,traceId) ))
                    .collect(Collectors.toList());
            // 等待所有任务完成并打印结果
            Set<String> drugNames = futures.stream()
                    .map(CompletableFuture::join)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            logger.info("RobotPharmacistScaleResultCombinationVega -> run.getDrugNames drugNames={},traceId={}",JsonUtil.toJSONString(drugNames),traceId);
            return drugNames;
        }catch (Throwable ex){
            logger.error("RobotPharmacistScaleResultCombinationVega -> run.getDrugNames traceId={}, ex",traceId,ex);
            return new HashSet<>();
        }
    }



    /**
     * 搜索药品名
     * @param llmDrugName
     * @return
     */
    private String  getSearchDrugName(String llmDrugName,String traceId){
        Map<String,Object> searchParam =new HashMap<>();
        searchParam.put("querySentence",llmDrugName);
        searchParam.put("pageSize",1);
        Map<String, Object> drugInstruction = algorithmExportRpc.authSearch("JDDrugInstruction", searchParam);
        if (CollectionUtils.isEmpty(drugInstruction)){
            logger.info("RobotPharmacistScaleResultCombinationVega -> run.getSearchDrugName  drugInstruction为空");
            return null;
        }
        List<Map<String,Object>> searchList = (List<Map<String, Object>>) drugInstruction.getOrDefault("searchList", new ArrayList<>());
        if (CollectionUtils.isEmpty(searchList)){
            logger.info("RobotPharmacistScaleResultCombinationVega -> run.getSearchDrugName  searchList为空");
            return null;
        }
        Map<String, Object> map = searchList.get(0);

        String comName = (String) map.get("com_name");
        logger.info("RobotPharmacistScaleResultCombinationVega -> run.getSearchDrugName comName={},traceId={}",comName,traceId);
        return comName;
    }



    /**
     * 构建大模型 query
     * @param diagnose
     * @param combinations
     * @param scaleName
     * @return
     */
    private static String   buildLlmQuery(String diagnose,String combinations,String scaleName){
        return  PROMPT.replace("{{diagnose}}",diagnose).replace("{{scaleName}}",scaleName).replace("{{infoCollectionResult}}",combinations);
    }
    /**
     * 调用山河模型
     * @param query
     * @return
     */
    public  Map<String,String>   getShanheLLmCompletions(String query,String key,String traceId){
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(433L);
        completionsRequest.setAppToken("E58E124C487003C7E7547A8307DA5D38");
        completionsRequest.setQuery(query);
        completionsRequest.setTimeout(60000);
        String content  =null;
        try {
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                }
            }
            logger.info("RobotPharmacistScaleResultCombinationVega.getShanheLLmCompletions content={},traceId={}",content,traceId);
        }catch (Throwable ex){
            logger.error("RobotPharmacistScaleResultCombinationVega.getShanheLLmCompletions==>traceId={},ex",traceId,ex);
        }
        Map<String,String>  result =new HashMap<>();
        result.put("content",content);
        result.put("key",key);
        return result;
    }


    public static List<ScaleQuestionResult> generateCombinations(List<ScaleQuestion> questions) {
        List<ScaleQuestionResult> results = new ArrayList<>();
        generateCombinationsRecursive(questions, 0, new ArrayList<>(), new HashMap<>(), results, new ArrayList<>());
        return results;
    }

    private static void generateCombinationsRecursive(List<ScaleQuestion> questions, int index,
                                                      List<String> currentResult, Map<String, List<String>> currentCombinationMap,
                                                      List<ScaleQuestionResult> results, List<Long> questionOrder) {
        if (index == questions.size()) {
            ScaleQuestionResult result = new ScaleQuestionResult();
            result.setCombinationResult(String.join("_", currentResult));

            List<String> currentCombination = new ArrayList<>();
            for (Long questionId : questionOrder) {
                String questionKey = "Q" + questionId + "name";
                if (currentCombinationMap.containsKey(questionKey)) {
                    currentCombination.add(currentCombinationMap.get(questionKey).get(0) + ":" + String.join(",", currentCombinationMap.get(questionKey).subList(1, currentCombinationMap.get(questionKey).size())));
                }
            }
            result.setCombinations(String.join("_", currentCombination));
            results.add(result);
            return;
        }

        ScaleQuestion question = questions.get(index);
        List<ScaleQuestionOption> options = question.getQuestionOptions();
        if (question.getQuestionType() == 0) { // 单选
            for (ScaleQuestionOption option : options) {
                List<String> newResult = new ArrayList<>(currentResult);
                Map<String, List<String>> newCombinationMap = new HashMap<>(currentCombinationMap);
                List<Long> newQuestionOrder = new ArrayList<>(questionOrder);

                newResult.add(question.getQuestionId() + ":" + option.getOptionId());
                String questionKey = "Q" + question.getQuestionId() + "name";
                newCombinationMap.putIfAbsent(questionKey, new ArrayList<>());
                if (newCombinationMap.get(questionKey).isEmpty()) {
                    newCombinationMap.get(questionKey).add(question.getQuestionName());
                }
                newCombinationMap.get(questionKey).add(option.getOptionName());

                if (!newQuestionOrder.contains(question.getQuestionId())) {
                    newQuestionOrder.add(question.getQuestionId());
                }

                generateCombinationsRecursive(questions, index + 1, newResult, newCombinationMap, results, newQuestionOrder);
            }
        } else if (question.getQuestionType() == 1) { // 多选
            int optionCount = options.size();
            for (int i = 1; i < (1 << optionCount); i++) {
                List<String> newResult = new ArrayList<>(currentResult);
                Map<String, List<String>> newCombinationMap = new HashMap<>(currentCombinationMap);
                List<Long> newQuestionOrder = new ArrayList<>(questionOrder);

                for (int j = 0; j < optionCount; j++) {
                    if ((i & (1 << j)) > 0) {
                        newResult.add(question.getQuestionId() + ":" + options.get(j).getOptionId());
                        String questionKey = "Q" + question.getQuestionId() + "name";
                        newCombinationMap.putIfAbsent(questionKey, new ArrayList<>());
                        if (newCombinationMap.get(questionKey).isEmpty()) {
                            newCombinationMap.get(questionKey).add(question.getQuestionName());
                        }
                        newCombinationMap.get(questionKey).add(options.get(j).getOptionName());
                    }
                }
                if (!newQuestionOrder.contains(question.getQuestionId())) {
                    newQuestionOrder.add(question.getQuestionId());
                }
                generateCombinationsRecursive(questions, index + 1, newResult, newCombinationMap, results, newQuestionOrder);
            }
        }
    }




    static class   ScaleQuestion{
        private Long scaleId;
        private Long questionId;
        private String questionName;
        /**
         *   问题类型 0单选 1多选 2填空
         */
        private Integer    questionType;
        private List<ScaleQuestionOption> questionOptions;

        public Long getScaleId() {
            return scaleId;
        }

        public void setScaleId(Long scaleId) {
            this.scaleId = scaleId;
        }

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getQuestionName() {
            return questionName;
        }

        public void setQuestionName(String questionName) {
            this.questionName = questionName;
        }

        public Integer getQuestionType() {
            return questionType;
        }

        public void setQuestionType(Integer questionType) {
            this.questionType = questionType;
        }

        public List<ScaleQuestionOption> getQuestionOptions() {
            return questionOptions;
        }

        public void setQuestionOptions(List<ScaleQuestionOption> questionOptions) {
            this.questionOptions = questionOptions;
        }
    }


    static class ScaleQuestionOption{
        private Long optionId;
        private String optionName;

        public Long getOptionId() {
            return optionId;
        }

        public void setOptionId(Long optionId) {
            this.optionId = optionId;
        }

        public String getOptionName() {
            return optionName;
        }

        public void setOptionName(String optionName) {
            this.optionName = optionName;
        }
    }



    static class ScaleQuestionResult{
        private String  combinationResult;
        private String  combinations;
        private String  unSuccessMsg;
        private String  llmContent;

        public String getCombinationResult() {
            return combinationResult;
        }

        public void setCombinationResult(String combinationResult) {
            this.combinationResult = combinationResult;
        }

        public String getCombinations() {
            return combinations;
        }

        public void setCombinations(String combinations) {
            this.combinations = combinations;
        }

        public String getUnSuccessMsg() {
            return unSuccessMsg;
        }

        public void setUnSuccessMsg(String unSuccessMsg) {
            this.unSuccessMsg = unSuccessMsg;
        }

        public String getLlmContent() {
            return llmContent;
        }

        public void setLlmContent(String llmContent) {
            this.llmContent = llmContent;
        }
    }




}
