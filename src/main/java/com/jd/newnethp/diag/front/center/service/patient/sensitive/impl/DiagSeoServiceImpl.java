package com.jd.newnethp.diag.front.center.service.patient.sensitive.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagSeoSessionNativeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagSeoMapFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DesensitizeDiagInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DiagSeoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DiagSessionDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DoctorDiagSessionSeoDTO;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.DiagSeoService;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.SeoResultFilter;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.AiSensitiveDiagSessionParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.QueryDiagSeoMapFrontParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.QueryDiagSeoParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.SensitiveDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.SensitiveHttp;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.DiagSummaryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.DiagSeoMapDTO;
import com.jd.newnethp.diag.man.center.export.dto.SeoResultDTO;
import com.jd.newnethp.diag.man.center.export.enums.UgcRuleTypeEnum;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoMapParam;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoResultParam;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.DongDongMessageQueryDTO;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyTplData;
import com.jd.newnethp.in.diag.export.summary.dto.DiagSummaryDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 问诊单SEO及脱敏
 *
 * @author dupenglun
 * @date 2021-12-15 16:23
 */
@Slf4j
@Service
public class DiagSeoServiceImpl implements DiagSeoService {


    /**
     * 消息触达
     */
    @Resource
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    /**
     * 订单敏感信息相关服务
     */
    @Resource
    private SensitiveDiagInfoRpc sensitiveDiagInfoRpc;

    /**
     * AI脱敏http服务
     */
    @Resource
    private SensitiveHttp sensitiveHttp;

    /**
     * 问诊小结
     */
    @Resource
    private DiagSummaryExportRpc diagSummaryExportRpc;

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private List<SeoResultFilter> seoResultFilters;

    private static final String TDK_TITLE_SUFFIX = "-京东互联网医院";

    private static final String TDK_KEYWORDS_SUFFIX = "医生";

    /**
     * 消息撤回标识
     */
    private static final Integer MESSAGE_REVOKE = 1;

    /**
     * 消息撤回类型
     */
    private static final String MESSAGE_REVOKE_TYPE = "revoke_message";

    /**
     * 默认会话起始ID
     */
    private static final Long DEFAULT_START_MID = -1L;

    /**
     * 默认查询会话条数
     */
    private static final Integer DEFAULT_SESSION_NUM = 30;



    /**
     * 获取问诊单SEO及会话脱敏信息
     * @param queryDiagSeoParam
     * @return
     */
    @Override
    public DoctorDiagSessionSeoDTO getDoctorDiagSessionSeo(QueryDiagSeoParam queryDiagSeoParam) {
        if (queryDiagSeoParam == null || queryDiagSeoParam.getDiagId() == null) {
            return null;
        }
        DoctorDiagSessionSeoDTO doctorDiagSessionSeoDTO = new DoctorDiagSessionSeoDTO();

        DiagSeoDTO diagSeoDTO = new DiagSeoDTO();
        doctorDiagSessionSeoDTO.setDiagSeo(diagSeoDTO);
        //获取订单SEO信息
        QueryDiagSeoResultParam queryDiagSeoResultParam = new QueryDiagSeoResultParam();
        queryDiagSeoResultParam.setDiagId(queryDiagSeoParam.getDiagId());
        queryDiagSeoResultParam.setRuleType(UgcRuleTypeEnum.OUT_RULE.getCode());

        List<CompletableFuture<Void>> list = new ArrayList<>();
        SeoResultDTO seoResultDTO = sensitiveDiagInfoRpc.queryDiagSEOResult(queryDiagSeoResultParam);
        diagSeoDTO.setUseSeo(seoResultDTO.getSeoFlag());
        //如果该订单SEO标识为false，直接返回
        if (!diagSeoDTO.getUseSeo()) {
            return doctorDiagSessionSeoDTO;
        }
        DesensitizeDiagInfoDTO desensitizeDiagInfoDTO = covertDesensitizeDiagInfoDTO(seoResultDTO);
        doctorDiagSessionSeoDTO.setDiagInfo(desensitizeDiagInfoDTO);

        //获取问诊单会话记录
        List<ChatMessage> chatMessages = getChatMessages(queryDiagSeoParam, seoResultDTO);
        if (CollectionUtil.isNotEmpty(chatMessages)) {
            doctorDiagSessionSeoDTO.setLastMid(chatMessages.get(chatMessages.size() - 1).getMid());
        }
        //查询问诊小结
        DiagSummaryDTO diagSummaryDTO = getDiagSummary(seoResultDTO);

        //定义会话map，后续替换会话中脱敏内容时使用
        Map<Long, ChatMessage> messageMap = new LinkedHashMap<>();
        //定义调用AI脱敏入参-会话集合
        List<AiSensitiveDiagSessionParam> aiSensitiveDiagSessionParams = new ArrayList<>();
        //转换获取会话map集合与AI脱敏入参-会话集合
        covertMessageMapAndSensitiveParam(messageMap, aiSensitiveDiagSessionParams, chatMessages, seoResultDTO, diagSummaryDTO);
        log.info("DiagSeoServiceImpl-->getDoctorDiagSessionSeo, messageMap:{}", JsonUtil.toJSONString(messageMap));
        StringBuilder post = new StringBuilder();
        StringBuilder postSummary = new StringBuilder();
        //获取脱敏后会话信息
        List<DiagSessionDTO> sessionList = getDiagSessionList(messageMap, aiSensitiveDiagSessionParams, desensitizeDiagInfoDTO, post, postSummary);
        log.info("DiagSeoServiceImpl-->getDoctorDiagSessionSeo, desensitizeDiagInfoDTO:{}", JsonUtil.toJSONString(desensitizeDiagInfoDTO));
        //根据消息ID排序
        sessionList.sort(Comparator.comparing(o -> o.getMid()));
        doctorDiagSessionSeoDTO.setSessionList(sessionList);
        doctorDiagSessionSeoDTO.setDiagInfo(desensitizeDiagInfoDTO);
        //设置TDK规则信息
        setTDK(doctorDiagSessionSeoDTO, seoResultDTO, post, postSummary);
        //结果过滤
        seoResultFilters.stream().forEach(item->{item.filter(doctorDiagSessionSeoDTO);});
        log.info("DiagSeoServiceImpl-->getDoctorDiagSessionSeo, doctorDiagSessionSeoDTO:{}", JsonUtil.toJSONString(doctorDiagSessionSeoDTO));
        return doctorDiagSessionSeoDTO;
    }

    /**
     * 查询问诊单SEO网站地图
     * @param queryDiagSeoMapFrontParam
     * @return
     */
    @Override
    public Pagination<DiagSeoMapFrontDTO> queryDiagSEOMap(QueryDiagSeoMapFrontParam queryDiagSeoMapFrontParam) {
        Pagination<DiagSeoMapFrontDTO> pagination = new Pagination<>();
        QueryDiagSeoMapParam queryDiagSeoMapParam = new QueryDiagSeoMapParam();
        BeanUtil.copyProperties(queryDiagSeoMapFrontParam, queryDiagSeoMapParam);
        Pagination<DiagSeoMapDTO> diagMapPagination = sensitiveDiagInfoRpc.queryDiagSEOMap(queryDiagSeoMapParam);
        if (diagMapPagination == null) {
            return pagination;
        }
        pagination.setPageSize(diagMapPagination.getPageSize());
        pagination.setPageNo(diagMapPagination.getPageNo());
        pagination.setTotalCount(diagMapPagination.getTotalCount());
        if (CollectionUtil.isEmpty(diagMapPagination.getData())) {
            return pagination;
        }
        List<DiagSeoMapFrontDTO> diagSeoMapFrontDTOS = new ArrayList<>();
        diagMapPagination.getData().forEach(diagMap ->{
            DiagSeoMapFrontDTO diagSeoMapFrontDTO = new DiagSeoMapFrontDTO();
            BeanUtil.copyProperties(diagMap, diagSeoMapFrontDTO);
            diagSeoMapFrontDTOS.add(diagSeoMapFrontDTO);
        });
        pagination.setData(diagSeoMapFrontDTOS);
        return pagination;
    }

//    private void getSeoResultAndChatMessages(QueryDiagSeoParam queryDiagSeoParam,
//                                             QueryDiagSeoResultParam queryDiagSeoResultParam, SeoResultDTO seoResultDTO, List<ChatMessage> chatMessages) {
//        //获取当前日志ID
//        String logId = MDC.get(SystemConstant.RX_LOGID);
//        String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
//        List<CompletableFuture<Void>> list = new ArrayList<>();
//        CompletableFuture<List<Void>> cf = CompletableFuture.supplyAsync(()->{
//            if (StringUtil.isNotBlank(logId)) {
//                MDC.put(SystemConstant.RX_LOGID, logId);
//            }
//            if(StringUtil.isNotBlank(nhpTraceLogId)){
//                MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
//            }
//            seoResultDTO = sensitiveDiagInfoRpc.queryDiagSEOResult(queryDiagSeoResultParam);
//        }, threadPoolTaskExecutor);
//        futureList.add(cf);
//    }


    /**
     * 获取问诊单会话记录
     * @param queryDiagSeoParam
     * @return
     */
    private List<ChatMessage> getChatMessages(QueryDiagSeoParam queryDiagSeoParam, SeoResultDTO seoResultDTO) {
        DongDongMessageQueryDTO dongDongMessageQueryDTO = new DongDongMessageQueryDTO();
        dongDongMessageQueryDTO.setDiagId(queryDiagSeoParam.getDiagId());
        dongDongMessageQueryDTO.setUserPin(seoResultDTO.getDiagUserPin());
        dongDongMessageQueryDTO.setPreCount(DEFAULT_SESSION_NUM);
        dongDongMessageQueryDTO.setStartMid(wrapperMid(queryDiagSeoParam));
        List<ChatMessage> chatMessages = Collections.EMPTY_LIST;
        try {
            chatMessages = dongDongMessageExportRpc.queryMsg(dongDongMessageQueryDTO);
        } catch (Throwable t) {
            log.error("DiagSeoServiceImpl-->getChatMessages, queryMsg error", t);
        }
        return chatMessages;
    }

    private Long wrapperMid(QueryDiagSeoParam queryDiagSeoParam){
        //如果为 -1 或者空，需要先查询 第一条mid
        if(queryDiagSeoParam.getMid() == null || DEFAULT_START_MID.equals(queryDiagSeoParam.getMid())){
            if(!duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_DIAG_MESSAGE_FIRST_MID, false)){
                return DEFAULT_START_MID;
            }
            try{
                return dongDongMessageExportRpc.getImStartMidByDiagId(queryDiagSeoParam.getDiagId())-20;
            }catch (Exception e){
                log.error("DiagSeoServiceImpl-->wrapperMid,error:{}",e.getMessage());
            }
            return  DEFAULT_START_MID;

        }
        return queryDiagSeoParam.getMid();
    }
    /**
     * 查询问诊单小结信息
     * @param seoResultDTO
     * @return
     */
    private DiagSummaryDTO getDiagSummary(SeoResultDTO seoResultDTO) {
        DiagSummaryDTO diagSummaryDTO = null;
        try {
            diagSummaryDTO = diagSummaryExportRpc.queryDiagSummary(seoResultDTO.getDiagUserPin(), seoResultDTO.getDiagId());
        } catch (Throwable t) {
            log.error("DiagSeoServiceImpl-->getDiagSummary, queryDiagSummary error", t);
        }
        return diagSummaryDTO;
    }

    /**
     * 转换获取会话map集合与AI脱敏入参-会话集合
     * @param messageMap 会话map集合
     * @param aiSensitiveDiagSessionParams AI脱敏入参
     * @param chatMessages 会话集合
     * @param seoResultDTO 问诊单SEO结果
     */
    private void covertMessageMapAndSensitiveParam(Map<Long, ChatMessage> messageMap,
                                                   List<AiSensitiveDiagSessionParam> aiSensitiveDiagSessionParams,
                                                   List<ChatMessage> chatMessages, SeoResultDTO seoResultDTO, DiagSummaryDTO diagSummaryDTO) {
        AiSensitiveDiagSessionParam aiSensitiveDiagDeseaseParam = new AiSensitiveDiagSessionParam();
        aiSensitiveDiagDeseaseParam.setDiagId(seoResultDTO.getDiagId());
        aiSensitiveDiagDeseaseParam.setMessageId(FrontConstant.AI_SENEITIVE_DESEASE_MSGID);
        aiSensitiveDiagDeseaseParam.setKey(FrontConstant.AI_SENEITIVE_DESEASE_KEY);
        aiSensitiveDiagDeseaseParam.setContent(seoResultDTO.getDiseaseDesc());
        aiSensitiveDiagSessionParams.add(aiSensitiveDiagDeseaseParam);
        //问诊小结中拟诊、医生建议需脱敏处理
        if (diagSummaryDTO != null) {
            if (StringUtil.isNotBlank(diagSummaryDTO.getPossible())) {
                aiSensitiveDiagSessionParams.add(new AiSensitiveDiagSessionParam().setDiagId(seoResultDTO.getDiagId())
                        .setMessageId(FrontConstant.AI_SENEITIVE_POSSIBLE_MSGID).setKey(FrontConstant.AI_SENEITIVE_POSSIBLE_KEY)
                        .setContent(diagSummaryDTO.getPossible()));
            }
            if (StringUtil.isNotBlank(diagSummaryDTO.getDoctorAdvise())) {
                aiSensitiveDiagSessionParams.add(new AiSensitiveDiagSessionParam().setDiagId(seoResultDTO.getDiagId())
                        .setMessageId(FrontConstant.AI_SENEITIVE_DOCTOR_ADVISE_MSGID).setKey(FrontConstant.AI_SENEITIVE_DOCTOR_ADVISE_KEY)
                        .setContent(diagSummaryDTO.getDoctorAdvise()));
            }
        }

        if (CollectionUtil.isEmpty(chatMessages)) {
            return;
        }
        Iterator<ChatMessage> chatMessagesIterator = chatMessages.iterator();
        boolean addRxCard=false;
        //遍历问诊单会话
        while (chatMessagesIterator.hasNext()) {
            ChatMessage chatMessage = chatMessagesIterator.next();
            //如果是系统消息，直接过滤
            if (ImMsgTypeEnum.NOTICE.getCode().equals(chatMessage.getType())) {
                continue;
            }
            //判断消息是否撤回
            if (MESSAGE_REVOKE.equals(chatMessage.getRevokeFlag()) || MESSAGE_REVOKE_TYPE.equals(chatMessage.getType())) {
                continue;
            }
            if (chatMessage.getBody() == null) {
                continue;
            }
            //如果是系统或者提醒消息跳过
            if(chatMessage.getBody().getRender() != null && !"user".equals(chatMessage.getBody().getRender())){
                continue;
            }
            AiSensitiveDiagSessionParam aiSensitiveDiagSessionParam = new AiSensitiveDiagSessionParam();
            aiSensitiveDiagSessionParam.setDiagId(seoResultDTO.getDiagId());
            aiSensitiveDiagSessionParam.setMessageId(chatMessage.getMid());
            aiSensitiveDiagSessionParam.setKey(FrontConstant.AI_SENEITIVE_COMMON_KEY);
            aiSensitiveDiagSessionParam.setContent(StringUtil.isBlank(chatMessage.getBody().getContent()) ? "" : chatMessage.getBody().getContent());
            //只传卡片或者文本消息
            if(ImMsgTypeEnum.TEXT.getCode().equals(chatMessage.getBody().getType())){
                aiSensitiveDiagSessionParams.add(aiSensitiveDiagSessionParam);
            }
            //卡片类型消息处理,过滤未配置的nativeID类型
            if (ImMsgTypeEnum.TEMPLATE2.getCode().equals(chatMessage.getBody().getType())) {
                //nativeId未包含在枚举中时，过滤处理
                if (chatMessage.getBody().getTemplate() == null ||
                        DiagSeoSessionNativeEnum.fromCode(chatMessage.getBody().getTemplate().getNativeId()) == null) {
                    continue;
                }
                DiagSeoSessionNativeEnum nativeEnum=DiagSeoSessionNativeEnum.fromCode(chatMessage.getBody().getTemplate().getNativeId());
                //问诊小结 卡片去掉处理
                if(DiagSeoSessionNativeEnum.DIAG_SUMMARY.equals(nativeEnum)){
                    continue;
                }
                //卡片类型为"问诊小结"、"标准处方"、"咨询总结"时，特殊处理（body-data中cause字段也需要脱敏处理）
                if (nativeEnum.isUseCause()
                        && chatMessage.getBody().getData() != null) {
                    //处方卡片会发送两条消息，需要过滤掉一条.已经增加了一条，不需要再增加一条
                    if(addRxCard && DiagSeoSessionNativeEnum.DIAG_RX.equals(nativeEnum)){
                        continue;
                    }
                    aiSensitiveDiagSessionParam.setKey(FrontConstant.AI_SENEITIVE_TEMPLATE_CONTENT_KEY);
                    aiSensitiveDiagSessionParams.add(aiSensitiveDiagSessionParam);
                    AiSensitiveDiagSessionParam aiSensitiveDiagSessionSummaryParam = new AiSensitiveDiagSessionParam();
                    aiSensitiveDiagSessionSummaryParam.setDiagId(seoResultDTO.getDiagId());
                    aiSensitiveDiagSessionSummaryParam.setMessageId(chatMessage.getMid());
                    aiSensitiveDiagSessionSummaryParam.setContent(StringUtil.isBlank(chatMessage.getBody().getData().getCause()) ? "" : chatMessage.getBody().getData().getCause());
                    aiSensitiveDiagSessionSummaryParam.setKey(FrontConstant.AI_SENEITIVE_TEMPLATE_CAUSE_KEY);
                    aiSensitiveDiagSessionParams.add(aiSensitiveDiagSessionSummaryParam);
                    messageMap.put(chatMessage.getMid(), chatMessage);
                    if(!addRxCard && DiagSeoSessionNativeEnum.DIAG_RX.equals(nativeEnum)){
                        addRxCard=true;
                    }
                    continue;
                }
                //问诊卡片处理敏感信息字段
                if (DiagSeoSessionNativeEnum.DIAG_DIAGNOSE.getNativeId().equals(chatMessage.getBody().getTemplate().getNativeId())) {
                    ChatMessageBodyChatInfo chatMessageBodyChatInfo = chatMessage.getBody().getChatinfo();
                    chatMessageBodyChatInfo.setDiseasePic(null);
                    chatMessageBodyChatInfo.setPatientName(null);
                    chatMessage.getBody().setChatinfo(chatMessageBodyChatInfo);
                    ChatMessageBodyTplData chatMessageBodyTplData = chatMessage.getBody().getData();
                    chatMessageBodyTplData.setNickname(null);
                    chatMessage.getBody().setData(chatMessageBodyTplData);
                    aiSensitiveDiagSessionParam.setKey(FrontConstant.AI_SENEITIVE_TEMPLATE_DATA_CONTENT_KEY);
                    aiSensitiveDiagSessionParam.setContent(chatMessage.getBody().getData().getContent());
                }
                aiSensitiveDiagSessionParams.add(aiSensitiveDiagSessionParam);
            }
            messageMap.put(chatMessage.getMid(), chatMessage);
        }
    }

    /**
     * 获取脱敏后会话信息
     * @param messageMap 消息map集合
     * @param aiSensitiveDiagSessionParams AI脱敏入参
     * @param desensitizeDiagInfoDTO 问诊单信息
     * @return
     */
    private List<DiagSessionDTO> getDiagSessionList(Map<Long, ChatMessage> messageMap,
        List<AiSensitiveDiagSessionParam> aiSensitiveDiagSessionParams, DesensitizeDiagInfoDTO desensitizeDiagInfoDTO,
                                                    StringBuilder post, StringBuilder postSummary) {
        List<DiagSessionDTO> sessionList = new ArrayList<>();
        try {
            List<AiSensitiveDiagSessionParam> sensitiveDatas = sensitiveHttp.diagSessionSensitive(aiSensitiveDiagSessionParams);
            if (CollectionUtil.isEmpty(sensitiveDatas)) {
                return sessionList;
            }
            //遍历脱敏后会话信息
            sensitiveDatas.forEach(sensitiveData -> {
                //问诊单疾病描述，并不是真实会话
                if (FrontConstant.AI_SENEITIVE_DESEASE_KEY.equals(sensitiveData.getKey())) {
                    desensitizeDiagInfoDTO.setDiseaseDesc(sensitiveData.getContent());
                    return;
                }
                if (FrontConstant.AI_SENEITIVE_POSSIBLE_KEY.equals(sensitiveData.getKey())) {
                    postSummary.append(",").append(sensitiveData.getContent());
                    return;
                }
                if (FrontConstant.AI_SENEITIVE_DOCTOR_ADVISE_KEY.equals(sensitiveData.getKey())) {
                    postSummary.append(",").append(sensitiveData.getContent());
                    return;
                }
                ChatMessage chatMessage = messageMap.get(sensitiveData.getMessageId());
                if (chatMessage == null || chatMessage.getBody() == null) {
                    return;
                }
                if (FrontConstant.AI_SENEITIVE_COMMON_KEY.equals(sensitiveData.getKey())) {
                    chatMessage.getBody().setContent(sensitiveData.getContent());
                    messageMap.put(sensitiveData.getMessageId(), chatMessage);
                }
                if (FrontConstant.AI_SENEITIVE_TEMPLATE_CONTENT_KEY.equals(sensitiveData.getKey())) {
                    chatMessage.getBody().setContent(sensitiveData.getContent());
                    messageMap.put(sensitiveData.getMessageId(), chatMessage);
                }
                if (FrontConstant.AI_SENEITIVE_TEMPLATE_CAUSE_KEY.equals(sensitiveData.getKey())) {
                    chatMessage.getBody().getData().setCause(sensitiveData.getContent());
                    messageMap.put(sensitiveData.getMessageId(), chatMessage);
                }
                if (FrontConstant.AI_SENEITIVE_TEMPLATE_DATA_CONTENT_KEY.equals(sensitiveData.getKey())) {
                    chatMessage.getBody().getData().setContent(sensitiveData.getContent());
                    messageMap.put(sensitiveData.getMessageId(), chatMessage);
                }
            });
            Set<Map.Entry<Long, ChatMessage>> entries = messageMap.entrySet();
            for(Map.Entry<Long, ChatMessage> entry : entries){
                ChatMessage chatMessage = entry.getValue();
                DiagSessionDTO diagSessionDTO = new DiagSessionDTO();
                diagSessionDTO.setMid(chatMessage.getMid());
                diagSessionDTO.setContent(JsonUtil.toJSONString(entry.getValue()));
                diagSessionDTO.setType(chatMessage.getBody().getType());
                sessionList.add(diagSessionDTO);
                ChatMessageBody chatMessageBody = chatMessage.getBody();
                if (chatMessageBody == null) {
                    continue;
                }
                //设置图片、语音、处方卡片等消息为隐私状态
                setMsgDisplayStatus(chatMessageBody, diagSessionDTO);
                if (post.length() > 100) {
                    continue;
                }
                if (ImMsgTypeEnum.TEXT.getCode().equals(chatMessageBody.getType()) && post.length() > 0) {
                    post.append(",");
                }
                if (ImMsgTypeEnum.TEXT.getCode().equals(chatMessageBody.getType()) && post.length() < 100) {
                    post.append(entry.getValue().getBody().getContent());
                }
            }

        } catch (Throwable t) {
            log.error("DiagSeoServiceImpl-->getDiagSessionList, diagSessionSensitive error", t);
        }
        return sessionList;
    }

    /**
     * 设置图片、语音、处方卡片等消息为隐私状态
     * @param chatMessageBody
     * @param diagSessionDTO
     */
    private void setMsgDisplayStatus (ChatMessageBody chatMessageBody, DiagSessionDTO diagSessionDTO) {
        //判断消息类型是否为语音、图片
        if (ImMsgTypeEnum.IMAGE.getCode().equals(chatMessageBody.getType()) || ImMsgTypeEnum.VOICE.getCode().equals(chatMessageBody.getType())) {
            diagSessionDTO.setPublicDisplay(false);
        }
        if (chatMessageBody.getTemplate() == null) {
            return;
        }
        //判断卡片是否为处方
        if (DiagSeoSessionNativeEnum.DIAG_RX.getNativeId().equals(chatMessageBody.getTemplate().getNativeId())) {
            diagSessionDTO.setPublicDisplay(false);
        }
    }

    /**
     * 转换脱敏问诊单信息
     * @param seoResultDTO
     * @return
     */
    private DesensitizeDiagInfoDTO covertDesensitizeDiagInfoDTO(SeoResultDTO seoResultDTO) {
        DesensitizeDiagInfoDTO desensitizeDiagInfoDTO = new  DesensitizeDiagInfoDTO();
        if (seoResultDTO == null) {
            return desensitizeDiagInfoDTO;
        }
        desensitizeDiagInfoDTO.setDiagId(seoResultDTO.getDiagId());
        desensitizeDiagInfoDTO.setOrderTime(seoResultDTO.getOrderTime());
        desensitizeDiagInfoDTO.setPatientAge(seoResultDTO.getPatientAge());
        if (seoResultDTO.getPatientSex() != null) {
            desensitizeDiagInfoDTO.setPatientSex(seoResultDTO.getPatientSex().toString());
        }
        return desensitizeDiagInfoDTO;
    }

    /**
     * 设置TDK规则信息
     * @param doctorDiagSessionSeoDTO
     */
    private void setTDK(DoctorDiagSessionSeoDTO doctorDiagSessionSeoDTO, SeoResultDTO seoResultDTO, StringBuilder post, StringBuilder postSummary) {
        try {
            DiagSeoDTO diagSeoDTO = doctorDiagSessionSeoDTO.getDiagSeo();
            String diseaseDesc = doctorDiagSessionSeoDTO.getDiagInfo().getDiseaseDesc();
            diagSeoDTO.setTitle(seoResultDTO.getReceptionSecondDepartmentName() + "_"
                    + (diseaseDesc.length() > 40 ? diseaseDesc.substring(0, 40) : diseaseDesc) + TDK_TITLE_SUFFIX);
            if (StringUtil.isNotBlank(doctorDiagSessionSeoDTO.getDiagInfo().getDiseaseDesc())) {
                if (diseaseDesc.length() > 100) {
                    diagSeoDTO.setDescription(diseaseDesc.substring(0, 100) + postSummary.toString());
                } else if (diseaseDesc.length() < 100 && post.length() < 1) {
                    diagSeoDTO.setDescription(diseaseDesc + postSummary.toString());
                } else {
                    post.append(postSummary.toString());
                    diagSeoDTO.setDescription(post.toString());
                }
            }
            diagSeoDTO.setKeywords(seoResultDTO.getHospitalName() + "-" + seoResultDTO.getReceptionDoctorName() + TDK_KEYWORDS_SUFFIX);
            doctorDiagSessionSeoDTO.setDiagSeo(diagSeoDTO);
        } catch (Exception e) {
            log.error("DiagSeoServiceImpl-->getDiagSessionList, setTDK error", e);
        }
    }

}
