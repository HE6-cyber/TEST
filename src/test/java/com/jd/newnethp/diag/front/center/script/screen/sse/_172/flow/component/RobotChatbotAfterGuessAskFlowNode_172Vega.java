package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.component;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.common.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @ClassName RobotChatbotAfterGuessAskFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description  后置-营养师猜你想问： 历史+用户输入+模型回复
 * @Date 20:10 2025/7/17
 **/
public class RobotChatbotAfterGuessAskFlowNode_172Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Autowired
    private ScreenToolClientService screenToolClientService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    // 全局静态Map，类加载时初始化
    private static final Map<String, String> TAG_MAP = new HashMap<>();

    // 静态初始化块，在类加载时执行一次
    static {
        TAG_MAP.put("jdh0033746", "拐杖,助行器,轮椅");
        TAG_MAP.put("jdh0033750", "智能健康,心电/血氧仪");
        TAG_MAP.put("jdh0033754", "助听器");
        TAG_MAP.put("jdh0033756", "呼吸辅助");
        TAG_MAP.put("jdh0033758", "针灸理疗");
        TAG_MAP.put("jdh0033790", "养生食补");
        TAG_MAP.put("jdh0033791", "养生茶饮");
        TAG_MAP.put("jdh0033793", "免疫增强");
        TAG_MAP.put("jdh0033794", "蛋白补充");
        TAG_MAP.put("jdh0033795", "抗疲劳");
        TAG_MAP.put("jdh0033796", "抵抗力增强");
        TAG_MAP.put("jdh0033797", "补肾强身");
        TAG_MAP.put("jdh0033798", "补充维生素");
        TAG_MAP.put("jdh0033799", "补充矿物质");
        TAG_MAP.put("jdh0033820", "孕产营养");
        TAG_MAP.put("jdh0033821", "叶酸");
        TAG_MAP.put("jdh0033822", "鱼油");
        TAG_MAP.put("jdh0033823", "益生菌");
        TAG_MAP.put("jdh0033824", "胎心仪");
        TAG_MAP.put("jdh0033826", "婴童营养");
        TAG_MAP.put("jdh0033827", "婴童维生素");
        TAG_MAP.put("jdh0033828", "婴童矿物质");
        TAG_MAP.put("jdh0033829", "婴童益生菌");
        TAG_MAP.put("jdh0033830", "婴童DHA");
        TAG_MAP.put("jdh0034226", "辅助睡眠");
        TAG_MAP.put("jdh0033837", "蛋白增肌");
        TAG_MAP.put("jdh0033839", "体重控制");
        TAG_MAP.put("jdh0033840", "减肥塑身");
        TAG_MAP.put("jdh0033841", "饮食减脂");
        TAG_MAP.put("jdh0033842", "疤痕护理");
        TAG_MAP.put("jdh0033844", "美容养颜");
        TAG_MAP.put("jdh0033845", "防衰抗老");
        TAG_MAP.put("jdh0033864", "防脱育发");
        TAG_MAP.put("jdh0034227", "生发养发");
        TAG_MAP.put("jdh0033865", "口腔护理");
        TAG_MAP.put("jdh0034228", "抗敏");
        TAG_MAP.put("jdh0034229", "口腔清洁");
        TAG_MAP.put("jdh0034230", "清新口气");
        TAG_MAP.put("jdh0034231", "美白去垢");
        TAG_MAP.put("jdh0034232", "防蛀固齿");
        TAG_MAP.put("jdh0034233", "口腔治疗");
        TAG_MAP.put("jdh0034235", "防晒降温");
        TAG_MAP.put("jdh0033866", "避孕");
        TAG_MAP.put("jdh0033867", "验孕");
        TAG_MAP.put("jdh0033868", "男性情趣");
        TAG_MAP.put("jdh0033870", "女性情趣");
        TAG_MAP.put("jdh0016752", "补钙");
        TAG_MAP.put("jdh0034299", "关节防护");
        TAG_MAP.put("jdh0033812", "血压调节");
        TAG_MAP.put("jdh0033813", "血脂调节");
        TAG_MAP.put("jdh0033807", "养胃护胃");
        TAG_MAP.put("jdh0033808", "润肠通便");
        TAG_MAP.put("jdh0033809", "健胃消食");
        TAG_MAP.put("jdh0033803", "润肺养肺");
        TAG_MAP.put("jdh0033805", "平喘抗炎");
        TAG_MAP.put("jdh0033817", "清咽利喉");
        TAG_MAP.put("jdh0033816", "抗敏舒敏");
        TAG_MAP.put("jdh0033838", "能量补充");
        TAG_MAP.put("jdh0033836", "睡眠改善");
        TAG_MAP.put("jdh0033843", "遮瑕淡斑");
        TAG_MAP.put("jdh0033846", "卵巢养护");
        TAG_MAP.put("jdh0033814", "血糖调节");
        TAG_MAP.put("jdh0033815", "尿酸调节");
        TAG_MAP.put("jdh0033800", "护眼抗疲劳");
        TAG_MAP.put("jdh0033806", "解酒护肝");
        TAG_MAP.put("jdh0033801", "健脑益智");
        TAG_MAP.put("jdh0033818", "清热去火");
        TAG_MAP.put("jdh0033819", "特殊医学用途配方食品,特殊医学用途配方食品");
        TAG_MAP.put("jdh0033780", "枸杞");
        TAG_MAP.put("jdh0033781", "黄芪");
        TAG_MAP.put("jdh0033782", "红景天");
        TAG_MAP.put("jdh0033783", "党参");
        TAG_MAP.put("jdh0033784", "藏红花");
        TAG_MAP.put("jdh0033785", "辣木籽");
        TAG_MAP.put("jdh0033786", "桃胶雪燕皂角米");
        TAG_MAP.put("jdh0033787", "燕窝");
        TAG_MAP.put("jdh0033788", "阿胶");
        TAG_MAP.put("jdh0033789", "参茸");
        TAG_MAP.put("jdh0033847", "杀菌消毒");
        TAG_MAP.put("jdh0033849", "防寒保暖");
        TAG_MAP.put("jdh0033850", "伤口护理");
        TAG_MAP.put("jdh0033851", "消炎镇痛");
        TAG_MAP.put("jdh0033852", "情绪改善");
        TAG_MAP.put("jdh0033853", "风寒感冒");
        TAG_MAP.put("jdh0033856", "痔疮防护");
        TAG_MAP.put("jdh0033857", "耐缺氧");
        TAG_MAP.put("jdh0033858", "视力防控");
        TAG_MAP.put("jdh0033859", "视力矫正");
        TAG_MAP.put("jdh0033860", "眼部护理");
        TAG_MAP.put("jdh0033861", "鼻部护理");
        TAG_MAP.put("jdh0033863", "咽喉护理");
        TAG_MAP.put("jdh0033747", "血糖监测");
        TAG_MAP.put("jdh0033748", "血压监测");
        TAG_MAP.put("jdh0033762", "颈肩腰腿康复");
        TAG_MAP.put("jdh0033763", "膏贴理疗");
        TAG_MAP.put("jdh0033764", "骨科术后康复");
        TAG_MAP.put("jdh0033765", "产后盆底康复");
        TAG_MAP.put("jdh0033770", "常规体检");
        TAG_MAP.put("jdh0033771", "癌症筛查");
        TAG_MAP.put("jdh0033772", "病毒筛查");
        TAG_MAP.put("jdh0033774", "幽门螺旋杆菌筛查");
        TAG_MAP.put("jdh0033776", "过敏筛查");
        TAG_MAP.put("jdh0033777", "基因检测");
        TAG_MAP.put("jdh0033778", "妇科检测");
        TAG_MAP.put("jdh0033792", "职场养生");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run binding={}", JsonUtil.toJSONString(binding));

        Map<String,Object> result = new HashMap<>();
        result.put("isFinish",false);

        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | listener={}", JsonUtil.toJSONString(listener));
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | processContext={}", JsonUtil.toJSONString(processContext));
        // 上报监控
        CallerInfo callerInfo = UmpUtil.getInstance().start( "screenTool.after.guess.ask_MONITOR"+ "_" + listener.getScreenItemInfo().getScreenItemId());

        boolean success = false;
        try {
            // 猜你想问追加参数
            Map<String, Object> extraParam = new HashMap<>();

            // 关联用户健康档案
            String patientInfo = getHealthRecord(listener, processContext);
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | 用户健康档案={}", patientInfo);
            if (StringUtil.isNotBlank(patientInfo)) {
                extraParam.put("Health_Record", patientInfo);
            }

            // 历史对话记忆
            String historyMemory = getHistoryMemory(listener);
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | 历史对话记忆={}", historyMemory);
            if (StringUtil.isNotBlank(historyMemory)) {
                extraParam.put("memory", historyMemory);
            }

            // 用户标签
            List<String> userTagCodes = screenToolClientService.getUserTagCode(listener.getScreenItemInfo().getPin());
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | userTagCodes={}", userTagCodes);
            if (CollectionUtils.isNotEmpty(userTagCodes)) {
                StringBuilder userTags = new StringBuilder(userTagCodes.size() * 10);
                for (String userTagCode : userTagCodes) {
                    String userTag = TAG_MAP.get(userTagCode);
                    if (StringUtils.isNotBlank(userTag)) {
                        if (userTags.length() > 0) {
                            userTags.append(",");
                        }
                        userTags.append(userTag);
                    }
                }
                logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | 用户标签={}", userTags);
                if (userTags.length() > 0) {
                    extraParam.put("user_Tags", userTags.toString());
                }
            }

            // 08.25之前的部分
            List<String> guessTraceAsk = new ArrayList<>();
            Map<String, Object> llmResult = invokeGuessLlm(listener, processContext, extraParam);
            String llmContent = (String) llmResult.get("llmContent");
            if (StringUtil.isNotBlank(llmContent)){
                llmContent = llmContent.replace("```json","").replace("```","");
                JSONObject jsonObject = JSONObject.parseObject(llmContent);
                JSONArray jsonArray = jsonObject.getJSONArray("questions");
                for (int i = 0; i < jsonArray.size(); i++) {
                    guessTraceAsk.add(jsonArray.getString(i));
                }
            }
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega.run guessTraceAsk={}", JsonUtil.toJSONString(guessTraceAsk));
            if (CollectionUtil.isNotEmpty(guessTraceAsk)){
                processContext.putCompResult(RobotConstants.GUESS_TRACE_ASK_KEY,guessTraceAsk);
                success = true;
            }
        } catch (Throwable ex){
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega.run ex",ex);
            result.put("success", false);
        } finally {
            if (!success) {
                UmpUtil.getInstance().error(callerInfo);
            }
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }


    /**
     * 请求山河模型
     * @param listener
     * @param processContext
     * @return
     */
    private Map<String,Object> invokeGuessLlm(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, Map<String, Object> extraParam) {
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        String streamLLmResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);

        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildByEnvironment(environmentInfo);
        chatModelParam.setRouterCode("chatbot.nutritionist.trace_ask");
        chatModelParam.setBizCode("猜你追问");
        chatModelParam.setTimeout(2000);

        // 最后一轮QA
        List<ChatMessageDTO> chatMessage = new ArrayList<>();
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        if (Objects.nonNull(userChatMessage)){
            chatMessage.add(userChatMessage);
        }
        if (StringUtil.isNotBlank(streamLLmResult)) {
            ChatMessageDTO llmResultMessage = new ChatMessageDTO();
            llmResultMessage.setContent(streamLLmResult);
            llmResultMessage.setRole("assistant");
            chatMessage.add(llmResultMessage);
        }

        Map<String,Object> userInputs =new HashMap<>();
        userInputs.put("last_round", chatMessage);
        userInputs.putAll(extraParam);

        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }

    private String getHistoryMemory(StreamEventSourceListener listener) {
        String haveHistory = "";
        // 查询历史-回顾历史用
        try {
            // 设置时间范围（当前时间-3个月 至 当前时间）
            Calendar calendar = Calendar.getInstance();
            Date queryEndTime = calendar.getTime();
            calendar.add(Calendar.MONTH, -3);
            Date queryStartTime = calendar.getTime();

            HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam =new HistoryMsgSummaryQueryParam();
            historyMsgSummaryQueryParam.setUserPin(listener.getScreenItemInfo().getPin());
            historyMsgSummaryQueryParam.setScreenItemId(listener.getScreenItemInfo().getScreenItemId());
            historyMsgSummaryQueryParam.setPageNo(1);
            historyMsgSummaryQueryParam.setPageSize(10);
            historyMsgSummaryQueryParam.setStartTime(queryStartTime);
            historyMsgSummaryQueryParam.setEndTime(queryEndTime);
            Pagination<HistoryMsgSummaryDocument> historyMsgSummaryDocumentPagination = screenToolExportRpc.queryChatHistoryMsgSumByES(historyMsgSummaryQueryParam);
            if (Objects.nonNull(historyMsgSummaryDocumentPagination) && CollectionUtils.isNotEmpty(historyMsgSummaryDocumentPagination.getData())) {
                List<HistoryMsgSummaryDocument> data = historyMsgSummaryDocumentPagination.getData();
                List<Map<String, Object>> historyDataList = new ArrayList<>();
                for (HistoryMsgSummaryDocument datum : data) {
                    Map<String, Object> map =new HashMap<>();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
                    String startTime = sdf.format(datum.getStartTime());
                    map.put("咨询时间", startTime);
                    map.put("咨询内容", datum.getSummaryContent());
                    historyDataList.add(map);
                }
                if (CollectionUtil.isNotEmpty(historyDataList)){
                    haveHistory = JsonUtil.toJSONString(historyDataList);
                }
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotAfterGuessAskFlowNode_172Vega -> getHistoryMemory | 查询历史失败 ex", ex);
        }
        return haveHistory;
    }

    private String getHealthRecord(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        String patientInfo = "";

        try {
            Map patientSelectResult = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | patientSelectResult={}", JSONObject.toJSONString(patientSelectResult));

            if (MapUtil.isNotEmpty(patientSelectResult)) {
                patientInfo = JsonUtil.toJSONString(patientSelectResult);
                logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | 当前存在关联档案对应，获取用户健康档案={}",
                        JsonUtil.toJSONString(patientInfo));
            } else if (MapUtil.isEmpty(patientSelectResult) && StringUtil.isNotBlank(listener.getScreenItemInfo().getPin())) {
                List<Map<String, Object>> patientInfoUnderPin = aiChatPatientInfoForSelectComponent
                        .buildAllPatientInfoForModelSelect(listener.getScreenItemInfo().getPin());
                logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | 当前没有关联档案，获取PIN下所有用户健康档案={}",
                        JsonUtil.toJSONString(patientInfoUnderPin));
                if (CollectionUtil.isNotEmpty(patientInfoUnderPin)) {
                    patientInfo = JsonUtil.toJSONString(patientInfoUnderPin);
                } else {
                    logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | PIN下无用户健康档案");
                }
            }

            logger.info("RobotChatbotAfterGuessAskFlowNode_172Vega -> run | patientInfo={}", patientInfo);
        } catch (Throwable ex) {
            logger.error("RobotChatbotAfterGuessAskFlowNode_172Vega -> getHistoryMemory | 获取健康档案失败 ex", ex);
        }

        return patientInfo;
    }

}