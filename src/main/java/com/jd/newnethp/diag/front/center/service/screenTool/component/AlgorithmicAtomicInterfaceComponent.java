package com.jd.newnethp.diag.front.center.service.screenTool.component;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotAsyncTimeoutExecutorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.JdSsrfCheckUtil;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * @ClassName AlgorithmicAtomicInterfaceComponent
 * @Author gaoyanguo3
 * @Description 算法原子接口组件
 * @Date 18:18 2025/7/16
 **/
@Component
@Slf4j
public class AlgorithmicAtomicInterfaceComponent {

    private static final List<String> intentResultNeedKey = Arrays.asList("hospital", "department", "doctor",
            "chief_complaint", "sku_id_list", "area", "product_names", "eq_drug_generic_name",
            "sh_product_name", "target_user", "product_benefits", "indicated_symptoms", "indicated_conditions", "product_brand", "ProductName", "TargetUser", "ProductBenefits","person_name"
    );

    /**
     * 提取药品名相同的请求
     */
    private static final String chatbot_atomic_interface_existSameReqCache_prefix_drugName= "chatbot_atomic_interface_existSameReqCache_prefix_drugName:";

    /**
     * 药品说明书相同的请求
     */
    private static final String chatbot_atomic_interface_existSameReqCache_prefix_drugInstructions= "chatbot_atomic_interface_existSameReqCache_prefix_drugInstructions:";

    /**
     * 药品说明书相同的请求
     */
    private static final String chatbot_atomic_interface_existSameReqCache_prefix_drugIntent= "chatbot_atomic_interface_existSameReqCache_prefix_drugIntent:";



    @Autowired
    private AlgorithmExportRpc algorithmExportRpc;

    @Autowired
    private JimRedisService jimRedisService;



    /**
     * 主诉提取的方法
     */
    private static final String  request_method = "jdh.component.summary";

    /**
     * 提词
     */
    private static final String  request_method_tool = "jdh.component.extract.tool";

    /**
     * 猜你想问的方法
     */
    private static final String  request_method_guess = "jdh.component.guess.question";


    /**
     * 意图识别
     */
    private static final String  request_method_intent = "jdh.component.intent.robot";
    /**
     * 商品评价总结
     */
    private static final String request_method_sku_comment_summary = "jdh.component.summary.comment_summary";
    /**
     * 检索药学QA
     */
    private static final String  request_method_retrieval_drug_qa = "jdh.component.retrieval.drug_qa";
    /**
     * 药品名称提取。extract/drug_name/invoke
     */
    private static final String  request_method_extract_drug_name = "jdh.component.extract.drug_name";
    /**
     * 药学意图
     */
    private static final String  request_method_intent_drug = "jdh.component.intent.drug";
    /**
     * 拼接药学QA知识
     */
    private static final String  request_method_retrieval_drug_qa_knowledge = "jdh.component.retrieval.drug_qa_knowledge";
    /**
     * 改写
     */
    private static final String  request_method_rewrite_no_planner = "jdh.component.rewrite.no_planner";

    /**
     * 拼接药品说明书
     */
    private static final String  request_method_retrieval_drug_knowledge = "jdh.component.retrieval.drug_knowledge";
    /**
     * 药品说明书  retrieval/drug/invoke
     */
    private static final String  request_method_retrieval_drug = "jdh.component.retrieval.drug";


    /**
     * 症状疾病提取
     */
    private static final String  request_method_extract_disease_symptom = "jdh.component.extract.disease_symptom";


    /**
     * 商品词抽取
     */
    private static final String  request_method_extract_product = "jdh.component.extract.product";



    @Autowired
    private ChatbotAsyncTimeoutExecutorUtils chatbotAsyncTimeoutExecutorUtils;
    @Autowired
    private JdSsrfCheckUtil jdSsrfCheckUtil;


    /**
     * 获取主诉
     * @param param
     * @return
     */
    public Map<String, Object> getChiefComplaint(Map<String, Object> param,Integer timeout,String url) {
        param.put("method",request_method);
        log.info("AlgorithmicAtomicInterfaceComponent.getChiefComplaint param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.ChiefComplaint_MONITOR");
        try {
            Map<String, Object> chiefComplaintData = getChiefComplaintData(url, param, timeout);
            return chiefComplaintData;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getChiefComplaint ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }
    /**
     * 获取猜你追问
     * @param param
     * @return
     */
    public List<String> getGuessTraceAsk(Map<String,Object> param,Integer timeout,String url) {
        param.put("method",request_method_guess);
        log.info("AlgorithmicAtomicInterfaceComponent.getGuessTraceAsk param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);

        try {
            List<String> guessDataList = getGuessDataRequest(url, param, timeout);
            return guessDataList;
        }catch (Throwable ex) {
            log.info("AlgorithmicAtomicInterfaceComponent.getGuessTraceAsk ex",ex);
            return null;
        }
    }


    /**
     * 提词
     * @param param
     * @param timeout
     * @return
     */
    public Map<String,Object> getExtractWords(Map<String,Object> param,Integer timeout,String url) {
        param.put("method",request_method_tool);
        log.info("AlgorithmicAtomicInterfaceComponent.getExtractWords param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.extractWords_MONITOR");
        try {
            Map<String, Object> extractWordsData = getExtractWordsData(url, param, timeout);
            return extractWordsData;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractWords ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    /**
     * 提取主诉
     * @param param
     * @param url
     * @return
     */
    public CompletableFuture<Map<String,Object>> intentRecognition(Map<String,Object> param, String url) {
        param.put("method",request_method_intent);
        log.info("AlgorithmicAtomicInterfaceComponent.intentRecognition param={},url={}",JsonUtil.toJSONString(param),url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.intent_MONITOR");
        try {
            return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeoutFuture(()-> getIntentSubcommandDataByHttpRequest(url, param));
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.intentRecognition ex",ex);
            return null;
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }




    /**
     * 意图识别
     * @param param
     * @param url
     * @return
     */
    public Map<String,Object>  intentRecognition(Map<String,Object> param,Integer timeout, String url) {
        param.put("method",request_method_intent);
        log.info("AlgorithmicAtomicInterfaceComponent.intentRecognition.new param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.intent_MONITOR");
        try {
            return  getIntentSubcommandData(url,param,timeout);
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.intentRecognition ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }




    public CompletableFuture<Map<String,Object>> asyncExtractWords(Map<String,Object> param, String url) {
        param.put("method",request_method_tool);
        log.info("AlgorithmicAtomicInterfaceComponent.asyncExtractWords param={}, url={}",JsonUtil.toJSONString(param),url);
        try {
            return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeoutFuture(()-> getExtractWordsDataByHttpRequest(url, param));
        }catch (Throwable ex) {
            log.info("AlgorithmicAtomicInterfaceComponent.asyncExtractWords ex",ex);
            return null;
        }
    }


    /**
     * 查询名医问答QA
     * @param scene
     * @param body
     * @param timeout
     * @return
     */
    public Map<String,Object>  getDoctorConsultationQAList(String scene,Map<String,Object> body,Integer timeout){
        log.info("AlgorithmicAtomicInterfaceComponent.getDoctorConsultationQAList param={}, scene={},timeout={}",JsonUtil.toJSONString(body),scene,timeout);
        try {
            return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getDoctorConsultationQAListData(scene, body),timeout, TimeUnit.MILLISECONDS);
        }catch (Throwable ex) {
            log.info("AlgorithmicAtomicInterfaceComponent.getDoctorConsultationQAList ex",ex);
            return null;
        }
    }


    /**
     * 查询相似QA
     * @param scene
     * @param body
     * @return
     */
    public Map<String,Object> getDoctorConsultationQAListData(String scene, Map<String, Object> body) {
        Map<String, Object> map = algorithmExportRpc.authSearch(scene, body);
        Map<String,Object> resultMap =new HashMap<>();
        if (MapUtil.isEmpty(map)){
            return resultMap;
        }
        List<Map<String,Object>> resultList = new ArrayList<>();

        List<Map<String,Object>> searchList = (List<Map<String, Object>>) map.getOrDefault("searchList", new ArrayList<>());
        if (CollectionUtils.isEmpty(searchList)){
            log.info("AlgorithmicAtomicInterfaceComponent.getDoctorConsultationQAListData  searchList为空");
            return resultMap;
        }
        for (Map<String, Object> objectMap : searchList) {
            Map<String,Object> map1 =new HashMap<>();
            map1.put("diagId",objectMap.get("diag_id"));
            map1.put("suggestion",objectMap.get("suggestion"));
            map1.put("introduction",objectMap.get("introduction"));
            resultList.add(map1);
        }
        resultMap.put("searchList",resultList);
        return resultMap;
    }





    /**
     * 返回药品说明书。对应文档：https://joyspace.jd.com/pages/xkwb9CpYtyHTmKRYCzmV  /retrieval/drug/invoke (检索药品)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>   getDrugInstructions(Map<String,Object> param,Integer timeout,String url,String existSameReqId){
        param.put("method",request_method_retrieval_drug);
        log.info("AlgorithmicAtomicInterfaceComponent.getDrugInstructions param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getDrugInstructions_MONITOR");
        try {
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugInstructions +existSameReqId;
                String s = jimRedisService.get(sameReqKey);
                if (StringUtil.isNotBlank(s)){
                    log.info("AlgorithmicAtomicInterfaceComponent.getDrugInstructions 从缓存中获取 sameReqKey={}",sameReqKey);
                    return JsonUtil.parseObject(s,Map.class);
                }
            }
            Map<String,Object>  result =  getDrugInstructionsData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                return new HashMap<>();
            }
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugInstructions +existSameReqId;
                jimRedisService.setEx(sameReqKey,JsonUtil.toJSONString(result),20,TimeUnit.MINUTES);
            }
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugInstructions ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getDrugInstructionsData(String url, Map<String, Object> param, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getDrugInstructionsDataByHttpRequest(url, param),timeout, TimeUnit.MILLISECONDS);
    }


    private Map<String, Object> getDrugInstructionsDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {

        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getDrugInstructionsDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugInstructionsDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            resultMap.putAll(content);
                        }
                    }
                }
            }
        }
        return resultMap;
    }



    /**
     * 药学意图   /intent/drug/invoke (意图识别 - 药师场景)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>  getDrugIntent(Map<String,Object> param,Integer timeout,String url,String existSameReqId){
        param.put("method",request_method_intent_drug);
        log.info("AlgorithmicAtomicInterfaceComponent.getDrugIntent param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getDrugIntent_MONITOR");
        try {
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugIntent +existSameReqId;
                String s = jimRedisService.get(sameReqKey);
                if (StringUtil.isNotBlank(s)){
                    log.info("AlgorithmicAtomicInterfaceComponent.getDrugIntent 从缓存中获取 sameReqKey={}",sameReqKey);
                    return JsonUtil.parseObject(s,Map.class);
                }
            }
            Map<String,Object>  result =  getDrugIntentData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                return new HashMap<>();
            }
            String  intent = (String) result.getOrDefault("intent",null);
            if (StringUtil.isBlank(intent)){
                return new HashMap<>();
            }
            Map<String,Object> resultMap =new HashMap<>();
            resultMap.put("intent",intent);
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugIntent +existSameReqId;
                jimRedisService.setEx(sameReqKey,JsonUtil.toJSONString(resultMap),20,TimeUnit.MINUTES);
            }
            return resultMap;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugIntent ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getDrugIntentData(String url, Map<String, Object> param, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getDrugIntentDataDataByHttpRequest(url, param),timeout, TimeUnit.MILLISECONDS);
    }


    private Map<String, Object> getDrugIntentDataDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {

        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getDrugIntentDataDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugIntentDataDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            String intent = content.getString("intent");
                            if (StringUtil.isNotBlank(intent)){
                                resultMap.put("intent",intent);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }











    /**
     * 疾病症状提词  /extract/disease_symptom/invoke (抽取 - 疾病+症状)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>   getExtractDiseaseSymptom(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_extract_disease_symptom);
        log.info("AlgorithmicAtomicInterfaceComponent.getExtractDiseaseSymptom param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getExtractDiseaseSymptom_MONITOR");
        try {
            Map<String,Object>  result =  getExtractDiseaseSymptomData(url,param,timeout);
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractDiseaseSymptom ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getExtractDiseaseSymptomData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getExtractDiseaseSymptomDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }



    private Map<String, Object> getExtractDiseaseSymptomDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getExtractDiseaseSymptomDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractDiseaseSymptomDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("symptom_words");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("symptom_words",jsonArray);
                            }
                            JSONArray disease_wordsjsonArray = content.getJSONArray("disease_words");
                            if (!disease_wordsjsonArray.isEmpty()){
                                resultMap.put("disease_words",disease_wordsjsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }



    /**
     * 提取药品名。 /extract/drug_name/invoke (抽取 - 药品名称)
     * @param param
     * @param timeout
     * @param url
     * @return 返回的是attachment中的content中的内容
     */
    public  Map<String,Object>    extractDrugNameList(Map<String,Object> param,Integer timeout,String url,String existSameReqId){
        param.put("method",request_method_extract_drug_name);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.extractDrugName_MONITOR");
        log.info("AlgorithmicAtomicInterfaceComponent.extractDrugNameList param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        try {
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugName +existSameReqId;
                String s = jimRedisService.get(sameReqKey);
                if (StringUtil.isNotBlank(s)){
                    log.info("AlgorithmicAtomicInterfaceComponent.extractDrugNameList 从缓存中获取 sameReqKey={}",sameReqKey);
                    return JsonUtil.parseObject(s,Map.class);
                }
            }
            Map<String,Object>  result =  getExtractDrugNameListData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                log.info("AlgorithmicAtomicInterfaceComponent.extractDrugNameList 返回为空");
                return new HashMap<>();
            }
            List<String> drugNameList = (List<String>) result.getOrDefault("drug_name_list", new ArrayList<>());
            Map<String,Object> resultMap =new HashMap<>();
            resultMap.put("drug_name_list",drugNameList);
            if (StringUtil.isNotBlank(existSameReqId)){
                String sameReqKey = chatbot_atomic_interface_existSameReqCache_prefix_drugName +existSameReqId;
                jimRedisService.setEx(sameReqKey,JsonUtil.toJSONString(resultMap),20,TimeUnit.MINUTES);
            }
            return resultMap;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.extractDrugNameList ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }
    /**
     * 调用算法的接口提取数据
     * @param gatewayUrl
     * @param parameters
     * @param timeout
     * @return
     */
    private Map<String, Object> getExtractDrugNameListData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getExtractDrugNameListDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }


    private Map<String, Object> getExtractDrugNameListDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getExtractDrugNameListDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractDrugNameListDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("drug_name_list");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("drug_name_list",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }



    /**
     * 提取药品名    /rewrite/by_planner/invoke (重写 - 针对planner结果)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>    getQueryRewriteList(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_rewrite_no_planner);
        log.info("AlgorithmicAtomicInterfaceComponent.getQueryRewriteList param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getQueryRewriteList_MONITOR");
        try {
            Map<String,Object>  result =  getQueryRewriteListData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                log.info("AlgorithmicAtomicInterfaceComponent.getQueryRewriteList 返回为空");
                return new HashMap<>();
            }
            List<String> drugNameList = (List<String>) result.getOrDefault("query_rewrite_list", new ArrayList<>());
            if (CollectionUtils.isEmpty(drugNameList)){
                return new HashMap<>();
            }
            Map<String,Object> resultMap =new HashMap<>();
            resultMap.put("query_rewrite_list",drugNameList);
            return resultMap;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getQueryRewriteList ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getQueryRewriteListData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getQueryRewriteListDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String, Object> getQueryRewriteListDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getQueryRewriteListDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getQueryRewriteListDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("query_rewrite_list");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("query_rewrite_list",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }



    /**
     * 提取商品名    jdh.component.extract.product"
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>    getExtractProduct(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_extract_product);
        log.info("AlgorithmicAtomicInterfaceComponent.getExtractProduct param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getExtractProduct_MONITOR");
        try {
            Map<String,Object>  result =  getExtractProductData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                log.info("AlgorithmicAtomicInterfaceComponent.getExtractProduct 返回为空");
                return new HashMap<>();
            }
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractProduct ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getExtractProductData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getExtractProductDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String, Object> getExtractProductDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getExtractProductDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractProductDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("health_products");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("health_products",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }



    /**
     * 检索药学QA /retrieval/drug_qa/invoke (检索药学QA)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>  getDrugQaList(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_retrieval_drug_qa);
        log.info("AlgorithmicAtomicInterfaceComponent.getDrugQaList param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getDrugQaList_MONITOR");
        try {
            Map<String,Object> resultMap =new HashMap<>();
            Map<String,Object>  result =  getDrugQaListData(url,param,timeout);
            if (MapUtil.isEmpty(result)){
                log.info("AlgorithmicAtomicInterfaceComponent.getDrugQaList 返回为空");
                return resultMap;
            }
            List<Map<String,Object>> drugNameList = (List<Map<String,Object>>) result.getOrDefault("l_drug_qa_result", new ArrayList<>());
            if (CollectionUtil.isNotEmpty(drugNameList)){
                resultMap.put("l_drug_qa_result",drugNameList);
            }
            return resultMap;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugQaList ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getDrugQaListData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getDrugQaListDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String, Object> getDrugQaListDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getDrugQaListDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getDrugQaListDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("l_drug_qa_result");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("l_drug_qa_result",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }




    /**
     * 拼接药品说明书知识。 /retrieval/drug_knowledge/invoke (拼接药品说明书知识)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>    getRetrievalDrugKnowledge(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_retrieval_drug_knowledge);
        log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugKnowledge param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getRetrievalDrugKnowledge_MONITOR");
        try {
            Map<String,Object>  result =  getRetrievalDrugKnowledgeData(url,param,timeout);
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugKnowledge ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getRetrievalDrugKnowledgeData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getRetrievalDrugKnowledgeDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String, Object> getRetrievalDrugKnowledgeDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugKnowledgeDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugKnowledgeDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("knowledge_list");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("knowledge_list",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }




    /**
     * 拼接药学QA知识 /retrieval/drug_qa_knowledge/invoke (拼接药学QA知识)
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>    getRetrievalDrugQAKnowledge(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_retrieval_drug_qa_knowledge);
        log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugQAKnowledge param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getRetrievalDrugQAKnowledge_MONITOR");
        try {
            Map<String,Object>  result =  getRetrievalDrugQAKnowledgeData(url,param,timeout);
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugQAKnowledge ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getRetrievalDrugQAKnowledgeData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getRetrievalDrugQAKnowledgeDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String, Object> getRetrievalDrugQAKnowledgeDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugQAKnowledgeDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getRetrievalDrugQAKnowledgeDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("knowledge_list");
                            if (!jsonArray.isEmpty()){
                                resultMap.put("knowledge_list",jsonArray);
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }






    /**
     * 调用算法接口，获取sku的评价总结
     * @param param
     * @param url
     * @return
     */
    public List<JSONObject> getSkuCommentSummary(Map<String,Object> param, String url) {
        log.info("AlgorithmicAtomicInterfaceComponent.getSkuCommentSummary param={}, url={}", JsonUtil.toJSONString(param), url);
        param.put("method", request_method_sku_comment_summary);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLM_JDH_GETSKUCOMMENTSUMMARY);
        try {
            return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(() -> {
                if (!jdSsrfCheckUtil.jdSsrfCheck(url)) {
                    log.error("AlgorithmicAtomicInterfaceComponent.getSkuCommentSummary 地址不合法，请检查");
                    return null;
                }
                String headerReqId = (String) param.get("x_request_id");
                HttpResponse execute = HttpRequest.post(url).header("X-Request-Id", headerReqId).body(JsonUtil.toJSONString(param)).execute();
                if (Objects.nonNull(execute)) {
                    String body = execute.body();
                    log.info("AlgorithmicAtomicInterfaceComponent.getSkuCommentSummary body={}", body);
                    if (StringUtil.isNotBlank(body)) {
                        JSONObject jsonObject = JsonUtil.parseObject(body);
                        Integer code = jsonObject.getInteger("code");
                        if (Objects.equals(code, 0)) {
                            JSONObject data = jsonObject.getJSONObject("data");
                            JSONObject output = data.getJSONObject("output");
                            Integer outputCode = output.getInteger("code");
                            if (Objects.equals(outputCode, 0)) {
                                JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                                JSONObject content = attachment.getJSONObject("content");
                                log.info("AlgorithmicAtomicInterfaceComponent.getSkuCommentSummary content={}", JsonUtil.toJSONString(content));
                                if (Objects.nonNull(content) && content.containsKey("summary_infos")) {
                                    List<String> summary = JsonUtil.parseArray(content.getString("summary_infos"), String.class);
                                    if(CollectionUtil.isNotEmpty(summary)){
                                        return summary.stream().map(s->JsonUtil.parseObject(s,JSONObject.class)).collect(Collectors.toList());
                                    }
                                }
                            }
                        }
                    }
                }
                return null;
            }, 1, TimeUnit.SECONDS);
        } catch (Throwable ex) {
            log.info("AlgorithmicAtomicInterfaceComponent.getSkuCommentSummary ex", ex);
            UmpUtil.getInstance().error(callerInfo);
            return null;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    /**
     * 调用算法的接口提取数据
     * @param gatewayUrl
     * @param parameters
     * @param timeout
     * @return
     */
    private Map<String, Object> getExtractWordsData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getExtractWordsDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }




    /**
     * 调用算法的意图识别
     * @param gatewayUrl
     * @param parameters
     * @param timeout
     * @return
     */
    private Map<String, Object> getIntentSubcommandData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getIntentSubcommandDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }



    private Map<String,Object> getExtractWordsDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getExtractWordsDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getExtractWordsDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            resultMap = new HashMap<>(content.getInnerMap());
                        }
                    }

                }
            }
        }
        return resultMap;
    }

    /**
     *
     * @param httpUrl
     * @param parameters
     * @param timeout 超时时间mill
     * @return
     */
    private List<String>   getGuessDataRequest(String httpUrl, Map<String,Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        List<String> guessData= chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getGuessDataByHttpRequest(httpUrl, parameters),timeout, TimeUnit.MILLISECONDS);
        return guessData;
    }

    private List<String> getGuessDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getGuessDataRequest 地址不合法，请检查");
            return new ArrayList<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getGuessDataRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject  jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        return content.getJSONArray("questions").toJavaList(String.class);
                    }

                }
            }

        }
        return Collections.emptyList();
    }


    private Map<String,Object> getIntentSubcommandDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getIntentSubcommandDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String,Object>  intentMap =new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getIntentSubcommandDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        JSONObject intentObj = content.getJSONObject("intent");
                        String  subcommand = intentObj.getString("subcommand");
                        String  intent = (String) intentObj.getJSONArray("intent").get(0);
                        intentMap.put("intent",intent);
                        intentMap.put("subcommand",subcommand);
                        intentMap.put("intentSubcommand",intent+"_"+subcommand);
                        for (String key : intentResultNeedKey) {
                             if (intentObj.containsKey(key)){
                                 intentMap.put(key,intentObj.get(key));
                             }
                        }
                    }

                }
            }
        }
        return intentMap;
    }

    /**
     * 调用算法的接口提取数据
     * @param gatewayUrl
     * @param parameters
     * @param timeout
     * @return
     */
    private Map<String, Object> getChiefComplaintData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getChiefComplaintDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }

    private Map<String,Object> getChiefComplaintDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicAtomicInterfaceComponent.getChiefComplaintDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicAtomicInterfaceComponent.getChiefComplaintDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        log.info("AlgorithmicAtomicInterfaceComponent.getChiefComplaintDataByHttpRequest content={}",JsonUtil.toJSONString(content));
                        if (Objects.nonNull(content)){
                            resultMap.putAll(content);
                        }
                    }

                }
            }
        }
        return resultMap;
    }


}
