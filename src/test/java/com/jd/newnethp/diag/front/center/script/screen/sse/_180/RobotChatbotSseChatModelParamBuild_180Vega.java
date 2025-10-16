package com.jd.newnethp.diag.front.center.script.screen.sse._180;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 171 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_180Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private JimRedisService jimRedisService;

    private static final List<String> DOCTOR_SERVICE = Lists.newArrayList("1-0","2-0","3-0","4-19");

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_180Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_180Vega chatModelParam={}",JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        ChatbotStreamRequestParam streamRequestParam = listener.getParam();

        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
            parameter.setOutputFormat("1. 尽可能使用 markdown 格式化段落、列表、表格和引号。\n" +
                    " 2.回答时先以正文形式开始，过程中根据需要使用二级和三级标题分隔回答的分点内容，如\"## 标题\"，禁止以任何标题形式作为整个回答的开头。\n" +
                    " 3.对于分点描述中的标题请使用加粗文本。\n" +
                    " 4.对于分点描述中需要强调的关键词请使用加粗文本，关键词必选是疾病词、症状词、产品词。例如：**阿莫西林胶囊**\n" +
                    " 5.列表使用单个换行符，段落使用双换行符。\n" +
                    " 6.使用 markdown 渲染搜索结果中给出的图像。\n" +
                    " 7.永远不要写 URL 或链接。");
        }

        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();

        logger.info("RobotChatbotSseChatModelParamBuild_180Vega.buildStreamParam msg customJsonData：{}", customJsonData1);

        ChatbotStreamRequestParam param = listener.getParam();
        Map<String, Object> businessData = param.getBusinessData();
        if (businessData.containsKey("whiteList")){
            List<String> whiteList = (List<String>) businessData.getOrDefault("whiteList", new ArrayList<>());
            String whiteListStr = String.join(",", whiteList);
            parameter.setWhiteList(whiteListStr);
        }
        if (businessData.containsKey("blackList")){
            List<String> blackList = (List<String>) businessData.getOrDefault("blackList", new ArrayList<>());
            String blackListStr = String.join(",", blackList);
            parameter.setBlackList(blackListStr);
        }
        // 透传大模型历史消息
        if (businessData.containsKey("message_history")){
            parameter.setMessage_history(businessData.get("message_history"));
        }

        if(businessData.containsKey("doctorId")){
            // 查询医生以及服务信息
            DoctorBatchClientParam doctorBatchClientParam = new DoctorBatchClientParam();
            doctorBatchClientParam.setDoctorIdSet(new HashSet<>(Collections.singletonList(Long.valueOf((String) businessData.get("doctorId")))));
            doctorBatchClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            doctorBatchClientParam.setQueryType("11");
            List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOs = doctorSearchRpc.queryDoctorListFromCache(doctorBatchClientParam);
            if(CollectionUtil.isNotEmpty(nethpDoctorCombinedDTOs)){
                NethpDoctorCombinedDTO doctorInfo = nethpDoctorCombinedDTOs.get(0);
                if(doctorInfo!=null){
                    List<DoctorServiceBasicClientDTO> doctorServiceInfoClientDTO = doctorInfo.getDoctorSkuDTOList();
                    Set<String> distinctServiceTypeName = new HashSet<>();
                    if(CollectionUtil.isNotEmpty(doctorServiceInfoClientDTO)){
                        List<DoctorServiceBasicClientDTO> onDoctorService = doctorServiceInfoClientDTO.stream()
                                .filter(o -> Objects.equals(o.getOnSellStatus(), 8))
                                .filter(o-> DOCTOR_SERVICE.contains(o.getServiceType()+"-"+o.getBusinessType()))
                                .collect(Collectors.toList());
                        // 将onDoctorSer中的serviceTypeName去重，将去重后的结果按照、隔开拼接成字符串
                        distinctServiceTypeName = onDoctorService.stream().map(DoctorServiceBasicClientDTO::getServiceTypeName).filter(StringUtil::isNotBlank).collect(Collectors.toSet());
                    }
                    parameter.setAdopt(doctorInfo.getDocGoodAt());
                    parameter.setDepartment(doctorInfo.getSecondDepartName());
                    parameter.setDoctorId(doctorInfo.getDocId().toString());
                    parameter.setIntroduction(doctorInfo.getDocIntro());
                    parameter.setName(doctorInfo.getDocName());
                    parameter.setOccupation(doctorInfo.getProfessionTypeName());
                    parameter.setQaDetail(chatMessage.getBody().getContent());
                    parameter.setService(JsonUtil.toJSONString(distinctServiceTypeName));
                    listener.putVariable("afterDiagDoctorInfo",doctorInfo);
                }
            }
        }
        if(businessData.containsKey("patientId")){
            parameter.setPatient_id((String) businessData.get("patientId"));
        }
        if(businessData.containsKey("intent")){
            parameter.setIntent((String) businessData.get("intent"));
        }
        if(businessData.containsKey("subcommand")){
            parameter.setSubcommand((String) businessData.get("subcommand"));
        }
        if(businessData.containsKey("qaDetail")){
            parameter.setQaDetail((String) businessData.get("qaDetail"));
        }else{
            parameter.setQaDetail(chatMessage.getBody().getContent());
        }
//        parameter.setSwitch_role(false);
        if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
            AtomicBoolean containImgUrl = new AtomicBoolean(false);
            ChatModelParam.Message message   = getMessage(chatMessage,containImgUrl);
            chatModelParam.setMessages(Collections.singletonList(message));
        }

        String doctorId = (String) businessData.get("doctorId");
        String patientId = (String) businessData.get("patientId");
        String redisKey = "afterDoctorAgentRunningRound_"+doctorId+"_"+ param.getUserPin()+"_"+patientId;
        String round = jimRedisService.get(redisKey);
        if(StringUtil.isNotBlank(round) && Integer.parseInt(round) <=0){
            parameter.setDetailed_qa_status("stop");
        }
        String routerCode = streamRequestParam.getRouterCode();
        if (StringUtil.isBlank(routerCode)){
            chatModelParam.setRouter_code("C_QYWeChat_Robot");
        }else {
            chatModelParam.setRouter_code(routerCode);
        }
        chatModelParam.setParameter(parameter);
        logger.info("RobotChatbotSseChatModelParamBuild_180Vega.run chatModelParam={}",JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }



    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage,AtomicBoolean containImgUrl) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    containImgUrl.set(true);
                    List<Map> msgList = new ArrayList<>();
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            case "template2":
                final String content = chatMessage.getBody().getContent();
                final JSONObject jsonObject = JSON.parseObject(content);
                final String text = jsonObject.getString("text");
                final String imgUrl1 = jsonObject.getString("imgUrl");
                if (StringUtil.isBlank(imgUrl1)) {
                    message.setContent(text);
                } else {
                    containImgUrl.set(true);
                    List<Map> msgList = new ArrayList<>();
                    Map txtMsg = new HashMap();
                    txtMsg.put("type", "text");
                    txtMsg.put("text", text);

                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl1);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(txtMsg);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_180Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }
}
