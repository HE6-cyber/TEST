package com.jd.newnethp.diag.front.center.script.prediagguide.guessask;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.health.patient.dto.indicator.IndicatorDetailDTO;
import com.jd.health.patient.param.indicator.IndicatorDetailQueryParam;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthReportRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PatientDiagInfoService;
import com.jd.newnethp.diag.front.center.service.recommend.RecommendService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author liliting1
 * @date 2024-03-15 14:57
 */
public class FrontFassGuessAskScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Resource
    private RecommendService recommendService;

    @Resource
    private PatientDiagInfoService patientDiagInfoService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Resource
    private PatientHealthReportRpc patientHealthReportRpc;
    //曾经问过开关
    //private static final Boolean switch_desc = false;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    private static final String QUOTA_GUESS_ASK_MONITOR = "常规猜你想问埋点上报";

    //定向猜你想问开关  14号，产品要求关闭
    private static final Boolean queryDirectedSwitch = false;
    private final Set<String> whiltePinList  = Sets.newHashSet("ignory","lovevolU");
    @Override
    public Object run(Binding binding ){
        logger.info("FrontFassGuessAskScript param:{}", binding.getVariables());
        Map variables = binding.getVariables();
        JSONObject param = new JSONObject(variables);
        String pin = param.getString("pin");
        //上报参数
        Map paramMonitor = Maps.newHashMap();
        Long patientId = param.getLong("patientId");
        try {
            //('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
            Object queryTypeObj = variables.get("queryType");
            Long drugSkuId = param.getLong("drugSkuId");
            Integer inquiryGuideScene = param.getInteger("inquiryGuideScene");
            Integer configType = param.getInteger("configType");

            String doctorIdStr = param.getString("docId");
            AdviceParamDTO paramDTO = param.toJavaObject(AdviceParamDTO.class);
            Map result = new HashMap();

            //猜你想问新逻辑: 查询患者是否有异常指标, 给前端所有异常指标
            Map noNormalResult = buildReportNoNormalResult(patientId, pin);
            logger.info("报告异常指标->noNormalResult:{}",JsonUtil.toJSONString(noNormalResult));
            result.put("noNormalResult", noNormalResult);


            String quickAnswerScene = param.getString("quickAnswerScene");
            if(Objects.equals(quickAnswerScene,"WechatSearch")){
                Map map = buildStaticResult();
                result.put("manGuessAsk",map);
                paramMonitor.put("result",result);
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("FrontFassGuessAskScript")
                        .businessData(paramMonitor)
                        .level("2")
                        .userPin(pin)
                        .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                        .build());
                return map;
            }
            paramMonitor.put("configType",configType);
            paramMonitor.put("param",param);
            //曾经问过开关
            Boolean disease_switch_desc = true;
            String comebackScene = param.getString("comebackScene");

            if (StringUtils.equals("DirectedInquiry",comebackScene) ){
                //定向场景，出曾经问过
                disease_switch_desc = true;
                logger.info("FrontFassGuessAskScript->定向猜你想问处理,doctorIdStr={},contains={}",doctorIdStr,whiltePinList.contains(pin));
                PageTouchstoneResult pageTouchstoneResult = guessAskab(pin);
                Map<String, Object> experimentResult = Maps.newHashMap();
                experimentResult.put("buriedStr",pageTouchstoneResult.getBuriedStr());
                experimentResult.put("label",pageTouchstoneResult.getLabel());
                experimentResult.put("running",pageTouchstoneResult.getRunning());
                result.put("experimentResult",experimentResult);

                //实验桶base不处理
                if (StringUtils.equals(pageTouchstoneResult.getGrayscaleResultString(),"base")){
                    logger.info("FrontFassGuessAskScript->实验桶base不处理:{}",pin);
                    return result;
                }
                if (!param.containsKey("docId")) {
                    logger.warn("FrontFassGuessAskScript->定向猜你想问缺少医生id:{}", JsonUtil.toJSONString(param));
                    return result;
                }
                String sceneCode = "jdhGuessAsk";
                Map<String, Object> paramMap = new HashMap<>();
                int pageNo = param.getInteger("pageNo") != null ? param.getInteger("pageNo") : 1;
                int pageSize = param.getInteger("pageSize") != null ? param.getInteger("pageSize") : 15;
                paramMap.put("pageNo", pageNo);
                paramMap.put("pageSize", pageSize);
                paramMap.put("pin", pin);
                paramMap.put("scene", param.get("scene").toString());
                String deviceNumFromRequest = DeviceNumUtil.getDeviceNumFromRequest(DeviceNumUtil.getAgent(param));
                paramMap.put("deviceId", deviceNumFromRequest);
                paramMap.put("querySentence", param.getString("material"));
                if (StringUtils.isEmpty(doctorIdStr)) {
                    return result;
                }

                paramMap.put("docId", doctorIdStr);
                DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Long.valueOf(doctorIdStr));
                if (doctorBaseDTO == null) {
                    return result;
                }
                //实验桶A只取人工配置
                if(StringUtils.equals(pageTouchstoneResult.getGrayscaleResultString(),"A")) {
                    logger.info("FrontFassGuessAskScript->实验桶A只取人工配置:{}",pin);
                    AdviceAssociateDTO adviceAssociateDTO = getDirectedManAdvice(paramDTO, configType, param, doctorBaseDTO.getSecondDepartName());
                    Map manGuessAsk = builManGuessAskResult(adviceAssociateDTO);
                    logger.info("DirectedInquiry实验桶A->manGuessAsk:{}",JsonUtil.toJSONString(manGuessAsk));
                    result.put("manGuessAsk", manGuessAsk);
                }
                //实验桶B--先走算法，用人工兜底(取决于是否走AI 选是)
                if (StringUtils.equals(pageTouchstoneResult.getGrayscaleResultString(),"B")){
                    logger.info("FrontFassGuessAskScript->实验桶B优先取AI:{}",pin);
                    AdviceAssociateDTO adviceAssociateDTO = getDirectedManAdvice(paramDTO, configType, param, doctorBaseDTO.getSecondDepartName());
                    if (Objects.isNull(adviceAssociateDTO)){
                        logger.error("实验桶B获取配置为空:{}",JsonUtil.toJSONString(adviceAssociateDTO));
                        return result;
                    }
                    //是否接入AI
                    if (Objects.equals(adviceAssociateDTO.getGuessAskDataSource(), 2)) {
                        paramMap.put("docName", doctorBaseDTO.getDocName());
                        paramMap.put("docGoodAt", doctorBaseDTO.getDocGoodAt());
                        paramMap.put("departId", doctorBaseDTO.getDepartId().toString());
                        paramMap.put("departName", doctorBaseDTO.getDepartName());
                        paramMap.put("secondDepartId", doctorBaseDTO.getSecondDepartId().toString());
                        paramMap.put("secondDepartName", doctorBaseDTO.getSecondDepartName());
                        paramMap.put("hospitalId", doctorBaseDTO.getHospitalId().toString());
                        paramMap.put("hospitalName", doctorBaseDTO.getHospitalName());
                        Map<String, Object> search = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
                        logger.info("DirectedInquiry->aiGuessAsk:{}",JsonUtil.toJSONString(search));
                        Map aiGuessAsk = builDirectedInquiryResult(search);
                        //Map aiGuessAsk = guessAIGuessAsk(paramDTO, param, pin, drugSkuId, result);
                        //如果查询结果为空则取后台人工配置
                        if (MapUtils.isEmpty(aiGuessAsk)) {
                            Map manGuessAsk = builManGuessAskResult(adviceAssociateDTO);
                            logger.info("DirectedInquiry接入AI->manGuessAsk:{}",JsonUtil.toJSONString(manGuessAsk));
                            result.put("manGuessAsk", manGuessAsk);
                        }else {
                            result.put("aiGuessAsk", aiGuessAsk);
                        }
                    } else {//不接入AI
                        Map manGuessAsk = builManGuessAskResult(adviceAssociateDTO);
                        logger.info("DirectedInquiry不接入AI->manGuessAsk:{}",JsonUtil.toJSONString(manGuessAsk));
                        result.put("manGuessAsk", manGuessAsk);
                    }
                }

                logger.info("DirectedInquiry->GuessAsk:{}",JsonUtil.toJSONString(result));

            }else {
                if (!Objects.equals(queryTypeObj, 2)) {
                    String scene = null;
                    if (Objects.isNull(paramDTO.getMaterial()) && Objects.isNull(drugSkuId)) {
                        scene = "guessAskNoTopic";
                    } else {
                        scene = "guessAsk";
                    }
                    //算法猜你想问
                    List<Map<String, Object>> list = recommendService.guessAskRecommend(scene, buildParamMap(param, pin));
//                    logger.info("FrontFassGuessAskScript aiGuessAsk-beforellm:{}", JsonUtil.toJSONString(list));
//                    // 通过大模型对ai猜你想问进行加工
//                    processByLLM2(pin, result, list);
//                    logger.info("FrontFassGuessAskScript aiGuessAsk-afterllm::{}", JsonUtil.toJSONString(list));
                    Map aiGuessAsk = builRecommendResult(list);
                    result.put("aiGuessAsk", aiGuessAsk);
                }

                AdviceAssociateDTO adviceAssociateDTO = null;
                if (paramDTO != null && Objects.nonNull(paramDTO.getMaterial()) && Objects.nonNull(paramDTO.getConfigId())) {
                    paramDTO.setRole(param.getInteger("askRole"));
                    adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(paramDTO);
                }else {
                    //{"queryType":1,"askRole":0,"businessModule":"","professionId":1}  秒问京医
                    paramDTO.setConfigType(6);
                    paramDTO.setTenantId("JD8888");
                    adviceAssociateDTO = adviceConfigQueryExportRpc.queryNoMaterialNoChannel(paramDTO);
                }
                Map manGuessAsk = builManGuessAskResult(adviceAssociateDTO);
                if (Objects.nonNull(manGuessAsk) && !manGuessAsk.isEmpty()){
                    result.put("manGuessAsk",manGuessAsk);
                }
            }
            if(Objects.equals("ReportInquiry",comebackScene)){
                disease_switch_desc = true;
            }
            if (disease_switch_desc) {
                try {
                    //曾经问过
                    QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
                    queryPatientDiagParam.setUserPin(pin);
                    if(Objects.nonNull(param.getLong("patientId"))){
                        queryPatientDiagParam.setPatientId(param.getLong("patientId"));
                    }
                    queryPatientDiagParam.setType(param.getInteger("type") == null ? 1 : param.getInteger("type"));
                    //"extraParams":{"tenantType":"JD8888","doctorId":413515712271},"type":1},
                    if (StringUtils.isNotEmpty(doctorIdStr)){
                        Map map = new HashMap();
                        map.put("doctorId",Long.valueOf(doctorIdStr));
                        //map.put("tenantType","JD8888");
                        queryPatientDiagParam.setExtraParams(map);
                    }
                    List<DiagDiseaseDescDTO> diagDiseaseDescDTOS = patientDiagInfoService.queryDiagDiseaseDescList(queryPatientDiagParam);
                    Map historyDiseaseDescList = new HashMap();
                    //取前50条猜你想问
                    List<DiagDiseaseDescDTO> first50Elements = diagDiseaseDescDTOS.subList(0, Math.min(diagDiseaseDescDTOS.size(), 50));
                    historyDiseaseDescList.put("diseaseDescList", first50Elements);
                    result.put("historyDiseaseDescList", historyDiseaseDescList);
                }catch (Exception e){
                    logger.error("FrontFassGuessAskScript->diseaseDescList-error", e);
                }
            }
            paramMonitor.put("result",result);
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("FrontFassGuessAskScript")
                    .businessData(paramMonitor)
                    .level("2")
                    .userPin(pin)
                    .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                    .build());

            return result;
        }catch (Exception e){
            paramMonitor.put("error",e.getMessage());
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("FrontFassGuessAskScript")
                    .businessData(paramMonitor)
                    .level("2")
                    .userPin(pin)
                    .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                    .build());
        }
        return  null;
    }

    private Map buildStaticResult(){
        String jsonObject = "[{\"relativeMaterial\":\"皮肤有小红点\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤有灼烧感\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"起疙瘩\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"长红斑\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤硬块\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"脱皮\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"瘙痒\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤凹陷\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤溃烂\",\"material\":[\"noMaterial\"]}]";
        List<Map> mapList = JsonUtil.parseArray(jsonObject, Map.class);
        Map resultMap = new HashMap();
        resultMap.put("materialList",mapList);
        return  resultMap;
    }
    private Map builManGuessAskResult(AdviceAssociateDTO adviceAssociateDTO) {
        if (adviceAssociateDTO != null && CollectionUtil.isNotEmpty(adviceAssociateDTO.getMaterialList())) {

            List materialLists = new ArrayList();
            List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
            for (AdviceMaterialDTO adviceMaterialDTO : materialList) {
                Map materialMap = new HashMap();
                if (StringUtil.isNotEmpty(adviceMaterialDTO.getRelativeMaterial())){
                    materialMap.put("relativeMaterial",adviceMaterialDTO.getRelativeMaterial());
                    materialMap.put("material", Lists.newArrayList(adviceAssociateDTO.getMaterial()));
                    materialLists.add(materialMap);
                }
            }
            Map resultMap = new HashMap();
            resultMap.put("materialList",materialLists);
            return  resultMap;
        }
        return  null;
    }

    private Map buildReportNoNormalResult(Long pid, String pin) {
        try {
            if (pid != null && pin != null) {
                List noNormalList = new ArrayList();
                IndicatorDetailQueryParam param = new IndicatorDetailQueryParam();
                param.setUserPin(pin);
                param.setPatientId(pid);
                param.setIsNormal(0);
                param.setTenantUnid("8888_3_hy-patient-Healthrecord_5_6uEUIe");
                List<IndicatorDetailDTO> dtos = patientHealthReportRpc.selectAllLastByParam(param);
                if (CollectionUtil.isNotEmpty(dtos)) {
                    for (IndicatorDetailDTO dto : dtos) {
                        logger.info("FrontFassGuessAskScript -> buildReportNoNormalResult, dto={}", JsonUtil.toJSONString(dto));
                        if (Objects.nonNull(dto.getRecordTime()) && Objects.nonNull(dto.getIndicatorName())
                                && Objects.nonNull(dto.getOrgValue()) && Objects.nonNull(dto.getAbnormalDesc())) {
                            logger.info("FrontFassGuessAskScript -> buildReportNoNormalResult, dto={}", JsonUtil.toJSONString(dto));
                            Map<String, String> noNormalMap = new HashMap();
                            String time = DateUtil.formatDate(dto.getRecordTime(), "yyyy年MM月dd日");

                            StringBuilder noNormalDesc = new StringBuilder();
                            if (Objects.nonNull(dto.getOrgUnit())) {
                                noNormalDesc = noNormalDesc.append("医生您好，我于").append(time).append("检测出")
                                               .append(dto.getIndicatorName()).append(dto.getOrgValue()).append(dto.getOrgUnit())
                                               .append(dto.getAbnormalDesc()).append("，请问应该如何治疗");
                            } else {
                                noNormalDesc = noNormalDesc.append("医生您好，我于").append(time).append("检测出")
                                        .append(dto.getIndicatorName()).append(dto.getAbnormalDesc()).append("，请问应该如何治疗");
                            }
                            noNormalMap.put("noNormalDesc", noNormalDesc.toString());
                            noNormalMap.put("tagName", "指标异常");
                            noNormalList.add(noNormalMap);
                        }
                    }


                    Map resultMap = new HashMap();
                    resultMap.put("noNormalList",noNormalList);
                    return  resultMap;
                }


            }

        } catch (Throwable th) {
            logger.error("FrontFassGuessAskScript -> buildReportNoNormalResult, th");
        }
        return null;
    }

    private Map builDirectedInquiryResult(Map<String, Object> map){
        if (!map.containsKey("searchList")){
            return null;
        }
        List materialList = new ArrayList();
        //[{"score":0.7,"questionId":"3","question":"拉肚子时有腹部胀气，希望缓解"}]
        JSONArray jsonArray = JSONObject.parseArray(JsonUtil.toJSONString(map.get("searchList")));
        if (jsonArray.size()<1){
            return null;
        }
        for (Object obj : jsonArray) {
            JSONObject jsonObject  = JSONObject.parseObject(obj.toString());
            Map materialMap = new HashMap();
            materialMap.put("relativeMaterial",jsonObject.getString("question"));
            materialList.add(materialMap);
        }
        Map resultMap = new HashMap();
        resultMap.put("materialList",materialList);
        return  resultMap;
    }
    private Map builRecommendResult(List<Map<String, Object>> list) {
        if (CollectionUtils.isEmpty(list)){
            return null;
        }
        List materialList = new ArrayList();
        for (Map<String, Object> map : list) {
            if (Objects.nonNull(map.get("recommendKey"))){
                Object o = map.get("recommendKey");
                JSONObject jsonObject  = JSONObject.parseObject(o.toString());
                String relativeMaterial = jsonObject.getString("corpus");
                String material = jsonObject.getString("material");
                Map materialMap = new HashMap();
                materialMap.put("relativeMaterial",relativeMaterial);
                materialMap.put("material",material);
                materialList.add(materialMap);
                map.putAll(materialMap);
            }
        }
        Map resultMap = new HashMap();
        resultMap.put("materialList",list);
        return  resultMap;
    }
    /**
     * {"configId":1133726150516611,"configType":7,"material":"皮肤问题","queryType":2,"askRole":0,"businessModule":"","professionId":1}
     *  {"drugSkuId":"100005443998","queryType":1,"askRole":0,"businessModule":"","professionId":"1"}
     *  {"configId":1069314892124293,"configType":4,"material":"褪黑素","queryType":1,"professionId":0,"askRole":1}
     *  秒问京医：{"queryType":1,"askRole":0,"businessModule":"","professionId":1}
     *  ["guessAsk",{"pin":"yl135798","recommendCount":20,"query":"1591","sceneSource":"drugSkuId",
     *  "useScene":"guessAsk","deviceNo":"","skuId":"7089786","scrollNum":2,"professionId":0}]
     *
     *  {"pin":"java部落","recommendCount":20,"query":"2687",
     *  "sceneSource":"drugSkuId","useScene":"guessAsk","skuId":"100099381030","scrollNum":2,"professionId":0}
     * @param jsonObject
     * @param pin
     * @return
     */
    private Map<String,Object> buildParamMap(JSONObject jsonObject,String pin){
        String drugSkuId = jsonObject.getString("drugSkuId");
        String material = jsonObject.getString("material");

        Map map = new HashMap();
        map.put("pin",pin);
        map.put("recommendCount",20);
        map.put("useScene","guessAsk");
        map.put("scrollNum",2);
        if (Objects.nonNull(drugSkuId)){
            map.put("skuId",drugSkuId);
        }
        if (Objects.isNull(material) && Objects.isNull(drugSkuId)) {
            map.put("query","askDoc10003");
        }else {
            map.put("query",material);
            if (Objects.nonNull(drugSkuId)){
                map.put("sceneSource","drugSkuId");
            }else if (Objects.nonNull(material)){
                map.put("sceneSource","query");
            }else {
                map.put("sceneSource","other");
            }
        }
        map.put("firstCatalogId",jsonObject.get("firstCatalogId"));
        map.put("professionId",jsonObject.get("professionId"));

        return map;
    }

    private void processByLLM2(String pin, Map result, List<Map<String, Object>> aiGuessAskList) {
        if (CollectionUtil.isEmpty(aiGuessAskList)) {
            return;
        }
        long start = System.currentTimeMillis();
        logger.info("FrontFassGuessAskScript->processByLLM2->start,pin:{}, time:{}, result:{}, aiGuessAskList:{}", pin, start, JsonUtil.toJSONString(result), JsonUtil.toJSONString(aiGuessAskList));
        try {
            // 进行实验，通过实验判定要不要通过大模型进行加工
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "guessAskByLLMProcess", null, false);
            logger.info("FrontFassGuessAskScript->processByLLM2->pin:{}, result:{}", pin, JsonUtil.toJSONString(pageTouchstoneResult));
//            PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
//            pageTouchstoneResult.setGrayscaleResultBool(true);
            // 实验结果
            result.put("grayscaleResultBool", pageTouchstoneResult.getGrayscaleResultBool());
            // 实验buriedStr
            result.put("guessAskByLLMBuriedStr", pageTouchstoneResult.getBuriedStr());
            if (pageTouchstoneResult.getGrayscaleResultBool()) {
                logger.info("FrontFassGuessAskScript->processByLLM2->pin:{}, result:{}", pin, JsonUtil.toJSONString(result));
                // 将ai猜你想问通过大模型进行二次加工
                // 首先提取出原始的ai猜你想问
                // 提取出ai给出的猜你想问
                List<String> aiSentenceList = new ArrayList<>();
                // 用来记录猜你想问词的位置，方便后面取对应的缓存
                Map<String, Integer> sentenceLocationMap = new HashMap<>();
                for (int i = 0; i < aiGuessAskList.size(); i++) {
                    JSONObject jsonObject = JsonUtil.parseObject((String) aiGuessAskList.get(i).get("recommendKey"));
                    String sentence = jsonObject.getString("sentence");
                    aiSentenceList.add(sentence);
                    sentenceLocationMap.put(sentence, i);
                }
                logger.info("FrontFassGuessAskScript->processByLLM2->aiSentenceList:{}, sentenceLocationMap:{}", JsonUtil.toJSONString(aiSentenceList), JsonUtil.toJSONString(sentenceLocationMap));
                if (CollectionUtil.isNotEmpty(aiSentenceList)) {
                    // 放入标识，本次猜你想问由大模型输出
                    result.put("guessAskByLLMFlag", "basicProcess");
                    // 使用ai猜你想问拼接缓存key，缓存key上带有ai猜你想问的词
                    String[] llmSentenceKeyArray = aiSentenceList.stream().map(e -> new StringBuilder("").append(e).toString()).toArray(String[]::new);
                    // 批量从缓存获取
                    List<String> llmSentenceList = jimRedisService.getJimClient().mGet(llmSentenceKeyArray);
                    logger.info("FrontFassGuessAskScript->processByLLM2->llmSentenceList:{}", JsonUtil.toJSONString(llmSentenceList));
                    for (int i = 0; i < aiGuessAskList.size(); i++) {
                        Map map = aiGuessAskList.get(i);
                        JSONObject jsonObject = JsonUtil.parseObject((String) map.get("recommendKey"));
                        // 原始的ai猜你想问
                        String originSentence = jsonObject.getString("sentence");
                        // 原始ai猜你想问的位置
                        Integer location = sentenceLocationMap.get(originSentence);
                        // 大模型加工的猜你想问
                        String llmSentence = llmSentenceList.get(location);
                        // 如果有大模型加工的结果，就替换掉ai猜你想问
                        if (StringUtil.isNotBlank(llmSentence)) {
                            jsonObject.put("sentence", llmSentence);
                            jsonObject.put("corpus", jsonObject.getString("corpus"));
                            map.put("recommendKey", jsonObject.toJSONString());
                        }
                    }
                    // 异步调用大模型，加工ai猜你想问
                    asyncProcessByLLM(llmSentenceKeyArray, aiSentenceList);
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassGuessAskScript->processByLLM2->业务异常, pin:{}", pin, e);
        }
        long end = System.currentTimeMillis();
        result.put("llmCoast", end - start);
        logger.info("FrontFassGuessAskScript->processByLLM2->end,pin:{}, time:{}, coast:{}", pin, end, end - start);
    }

    /**
     * 异步调用大模型，对ai猜你想问进行加工，加工结果放入缓存中
     * @param llmSentenceKeyArray
     * @param aiSentenceList
     */
    private void asyncProcessByLLM(String[] llmSentenceKeyArray, List<String> aiSentenceList) {
        commonThreadPoolTaskExecutor.submit(new Runnable() {
            @Override
            public void run() {
                // 调用大模型，对ai猜你想问进行加工
                ShanHeLlmCompletionsRequest request = new ShanHeLlmCompletionsRequest();
                request.setAppId(249L);
                request.setAppToken("5CE1CDDB81DB12F48FA63864B9629BF2");
                request.setQuery(JsonUtil.toJSONString(aiSentenceList));
                ShanHeLlmCompletionsDto dto = shanHeLlmRpcService.llmCompletionsCall(request);
                // 将大模型加工结果进行缓存
                if (Objects.nonNull(dto) || CollectionUtil.isNotEmpty(dto.getChoices())) {
                    String msgContent = dto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotEmpty(msgContent)) {
                        logger.info("FrontFassGuessAskScript->asyncProcessByLLM->msgContent:{}", msgContent);
                        Map<String, String> llmMap = JsonUtil.parseObject(msgContent, new TypeReference<Map<String, String>>() {});
                        logger.info("FrontFassGuessAskScript->largeScaleModelProcess->llmMap:{}", JsonUtil.toJSONString(llmMap));
                        logger.info("FrontFassGuessAskScript->largeScaleModelProcess->llmMap-aiSentenceList:{}", JsonUtil.toJSONString(aiSentenceList));
                        for (int i = 0; i < llmSentenceKeyArray.length; i++) {
                            String key = llmSentenceKeyArray[i];
                            String aiSentence = aiSentenceList.get(i);
                            String llmSentence = llmMap.get(aiSentence);
                            // 缓存1天，缓存value是大模型加工的猜你想问
                            jimRedisService.setEx(key, llmSentence, 1, TimeUnit.DAYS);
                        }
                    }
                }
            }
        });
    }

    private PageTouchstoneResult guessAskab(String userPin) {
        PageABTestDTO pageABTestDTOTwoInOne = new PageABTestDTO();
        pageABTestDTOTwoInOne.setPin(userPin);
        pageABTestDTOTwoInOne.setPageName("guessAsk");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTOTwoInOne);
        logger.info("guessAskab->result:{}",JsonUtil.toJSONString(result));
        return result;
    }

    private AdviceAssociateDTO getDirectedManAdvice(AdviceParamDTO paramDTO, Integer configType,JSONObject param,String secondDepartName){
        //查询配置模版入参
        if (Objects.isNull(paramDTO)) {
            paramDTO = new AdviceParamDTO();
        }
        //按query词查询
        if (Objects.isNull(configType)){
            configType = 4;
        }
        paramDTO.setConfigType(configType);
        paramDTO.setChannel(24);
        paramDTO.setTenantId("JD8888");
        String queryWord = param.getString("material");
        //1 根据query词查询 如果query词不为空-
        AdviceAssociateDTO adviceAssociateDTO = null;
        if (StringUtils.isNotBlank(queryWord)) {
            paramDTO.setMaterial(queryWord);
            adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(paramDTO);
        }
        //如果query词为空或者adviceAssociateDTO为空那么用医生二级科室名称查询
        if (Objects.isNull(adviceAssociateDTO)) {
            paramDTO.setMaterial(secondDepartName);
            adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(paramDTO);
        }
        logger.info("getDirectedManAdvice->获取后台配置:{}", JsonUtil.toJSONString(adviceAssociateDTO));
        return adviceAssociateDTO;
    }
}