package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import IceInternal.Ex;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.browse.history.domain.BrowseHistory;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import com.jd.newnethp.diag.front.center.common.constants.ScreenItemConfigKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.ScreenRecordInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.ScreenRecordQueryParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.impl.BrowseHistoryApiRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.*;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RealtimeStreamMsgDto;
import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.UpdateRobotLiveConfigParam;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateStrategyFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.base.ChatMessageUser;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @Classname ScreenToolServiceImpl
 * @Description 自检工具服务impl
 * @Date 2023/8/14 5:16 下午
 * @Created by xuheng
 */
@Service
public class ScreenToolServiceImpl implements ScreenToolService {
    /**
     * log
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private MessageCenterService messageCenterService;
    @Resource
    private ExecutorService commonThreadPoolTaskExecutor;
    @Autowired
    private ScreenChatManageService screenChatManageService;
    @Resource
    private RedisLock redisLock;
    @Autowired
    UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Autowired
    private RobotCreateStrategyFactory robotCreateStrategyFactory;

    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;
    @Autowired
    private VegaService vegaService;

    /**
     * 检测工具-信息补充脚本
     */
    private static String SCREENINFO_FASS = "screenInfoFass";
    private static String CHECK_SCREENINFO_FASS = "checkScreenFass";

    private static String CREATE_JDH_CHAT_FASS = "createJDHChatFass";
    /**
     * 检测工具-会话流程序号
     */
    private static String SCREEN_CHATPROCESS_SORT = "screenChatSort";
    /**
     * 检测工具-会话节点状态
     */
    private static String SCREEN_CHATSTATUS = "chatStatus";
    /**
     * 检测工具-会话回传方
     */
    private static String MSGBACK_SOURCE = "msgBackSource";
    /**
     * 流式展示完成后回调脚本
     */
    private static String SHOW_END_BACK_SOURCE = "showEndBackSource";
    /**
     * 停止流式消息后置回调
     */
    private static String STOP_STREAM_BACK_SOURCE = "stopStreamBackSource";
    /**
     * 进入会话时配置的脚本
     */
    private static String SESSION_ENTER_FASS = "sessionEnterFass";

    /**
     * 异步执行的脚本
     */
    private static final String SCREEN_BASEINFO_ASYNC = "screenBaseInfoAsyncVega";
    @Value("${screenTool.JDH.chatBot}")
    private String JDH_CHATBOT;

    private static Map<String, String> matchedIconMap = new HashMap();

    static {
        matchedIconMap.put("高", "https://img12.360buyimg.com/imagetools/jfs/t1/192944/10/39768/44489/65212b8fF0937a1f1/25db76735cdcb6e2.png");
        matchedIconMap.put("中", "https://img10.360buyimg.com/imagetools/jfs/t1/72482/26/25895/95770/65212bcfFad2e8873/5653de9224446707.png");
        matchedIconMap.put("低", "https://img14.360buyimg.com/imagetools/jfs/t1/104175/33/33746/50308/65212b96F26c43505/7973344caad5a269.png");
    }

    @Override
    public ScreenBaseInfoDTO getScreenBaseInfo(String userPin, Long pid, Long screenItemId, Long screenRecordId, String url, Integer role, String classId, String chapterId) {
        if (StringUtil.isBlank(userPin) || (screenItemId == null && screenRecordId == null)) {
            return null;
        }
        /*
         * 1、检测项基础配置信息
         * 2、检测工具校验
         * 2、创建检测记录
         * 3、构建ScreenBaseInfoDTO
         * 4、脚本补充ScreenBaseInfoDTO
         * 5、执行会话流程
         */
        //加并发锁
        final String currentLockKey = RobotRedisKeyUtil.getScreenBaseInfoConCurrentLockKey(screenItemId, userPin);
        final boolean lock = redisLock.tryLockWithRetry(currentLockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.SECONDS, 3, 100);
        if (!lock) {
            logger.info("ScreenToolServiceImpl -> getScreenBaseInfo | 当前获取并发锁失败");
            return null;
        }
        //1
        ScreenItemInfo screenItemInfo = getScreenItemInfo(screenItemId, userPin, pid, screenRecordId, classId, chapterId);
        Map screenExtInfo = getScreenItemExtInfo(screenItemId,screenItemInfo, userPin);
        screenItemInfo.setRole(role);
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("param", screenItemInfo);
        checkParam.put("pin", userPin);
        Map<String, Object> checkMap = screenItemInfo.getScreenDetailsExt().get(CHECK_SCREENINFO_FASS);
        if (MapUtils.isNotEmpty(checkMap)) {
            fassExecuteService.checkFaasScriptList(checkParam, new ArrayList<>(checkMap.keySet()));
        }
        //2
        createScreenRecord(screenItemInfo, url);
        //创建完会话后释放锁
        redisLock.unLock(currentLockKey, PfinderContext.getInstance().traceId());
        //3
        Map extInfo = screenItemInfo.getExtInfo();
        if (!CollectionUtils.isEmpty(extInfo)){
            screenExtInfo.putAll(extInfo);
        }
        logger.info("ScreenToolServiceImpl -> getScreenBaseInfo screenExtInfo={}",JsonUtil.toJSONString(screenExtInfo));
        ScreenBaseInfoDTO screenBaseInfoDTO = convertScreenBaseInfoDTO(screenItemInfo);
        screenBaseInfoDTO.setExtInfo(screenExtInfo);

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("param", screenItemInfo);
        faasParam.put("userPin", screenItemInfo.getPin());
        faasParam.put("screenBaseInfoDTO", screenBaseInfoDTO);
        faasParam.put("url", url);
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(SCREENINFO_FASS);
        //4
        if (MapUtils.isNotEmpty(objectMap)) {
            //修改screenBaseInfoDTO内的信息并返回
            fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        //5 执行会话流程
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenItemInfo.getScreenRecordId().toString());
        boolean isChat = false;
        String value = jimRedisService.get(key);
        //如果是第一次进来，并且itemInfo缓存也不存在：即是新建的record；
        if (StringUtil.isBlank(value)) {
            if (screenRecordId == null) {
                isChat = true;
            }
            value = JsonUtil.toJSONString(screenItemInfo);
        }
        jimRedisService.setEx(key, value, 30, TimeUnit.DAYS);

        if(screenItemInfo.getScreenDetailsExt().containsKey(SCREEN_BASEINFO_ASYNC)) {
            String asyncVega = screenItemInfo.getScreenDetailsExt().get(SCREEN_BASEINFO_ASYNC).keySet().iterator().next();
            Map<String, Object> vegaParam = Maps.newHashMap();
            vegaParam.put("screenItemInfo", screenItemInfo);
            commonThreadPoolTaskExecutor.submit(() -> {
                        vegaService.executeScript(asyncVega, vegaParam);
                    }
            );
        }
        String bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        Boolean forceStart = false;
        if (Objects.nonNull(chatbotUrlBizEnum)) {
            forceStart = chatbotUrlBizEnum.getForceStartSession();
        }
        //请求参数中带入screenRecordId，则不执行脚本
        //只取配置中的MsgPush标记，注意：发送接口有修改该值并存入缓存
        //itemInfo缓存过期（30天无访问），且请求接口时未指定recordId参数，ischat=true
        if ((isChat && screenItemInfo.getMsgPush().equals(1)) || forceStart) {
            ScreenItemInfo info = JsonUtil.parseObject(value, ScreenItemInfo.class);
            //重置缓存的DetailsExt信息为ducc配置的信息
            screenItemInfo.setScreenDetailsExt(info.getScreenDetailsExt());
            commonThreadPoolTaskExecutor.submit(FrontRunable.get(new Runnable() {
                @Override
                public void run() {
                    try {
                        //新消息缓存的mid
                        Long mid = runChatVega(screenItemInfo);
                        if (StringUtil.isNotEmpty(bizCode)) {
                            Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(SESSION_ENTER_FASS);
                            if (MapUtils.isNotEmpty(objectMap)) {
                                Map<String, Object> faasParam = Maps.newHashMap();
                                faasParam.put("param", screenItemInfo);
                                faasParam.put("url", url);
                                faasParam.put("mid", mid);
                                fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
                            }
                        }
                    } catch (Exception e) {
                        logger.error("ScreenToolServiceImpl.getScreenBaseInfo.异步执行会话推送错误", e);
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENTOOLSERVICEIMPL_GETSCREENBASEINFO_RUNCHAT_ERROR, String.format("ScreenToolServiceImpl# getScreenBaseInfo 异步执行会话推送错误, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                    }
                }
            }));
        }
        return screenBaseInfoDTO;
    }

    private Long runChatVega(ScreenItemInfo screenItemInfo) {
        //获取缓存消息发送标记
        String recordStartFlagKey = ScreenItemInfo.getRecordStartFlagCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
        String recordStartFlag = jimRedisService.get(recordStartFlagKey);
        if (StringUtil.isEmpty(recordStartFlag)) {
            recordStartFlag = "0";
        }
        logger.info("ScreenToolServiceImpl-->startRecordSession-->recordStartFlagKey:{},recordStartFlag:{}", recordStartFlagKey, recordStartFlag);
        if (recordStartFlag.equals("0")) {
            //开始启动，先改缓存标记
            recordStartFlag = "1";
            long expireSecond = screenItemInfo.getRecordStrategyDurationSecond();
            logger.info("ScreenToolServiceImpl-->startRecordSession-->expireSecond:{}", expireSecond);
            jimRedisService.setEx(recordStartFlagKey, recordStartFlag, expireSecond, TimeUnit.SECONDS);
            List<JSONObject> jsonObjects = getChatList(screenItemInfo);
            if (CollectionUtil.isNotEmpty(jsonObjects)) {
                String sessionCacheKey = ScreenItemInfo.getScreenItemSessionCacheKey(screenItemInfo.getPin(), screenItemInfo.getSid());
                String sessionCache = jimRedisService.get(sessionCacheKey);
                ScreenItemSessionCacheDto sessionCacheDto = new ScreenItemSessionCacheDto();
                if (StringUtil.isNotEmpty(sessionCache)) {
                    sessionCacheDto = JsonUtil.parseObject(sessionCache, ScreenItemSessionCacheDto.class);
                }
                if (Objects.isNull(sessionCacheDto.getSessionStartFlag()) || !sessionCacheDto.getSessionStartFlag()) {
                    sessionCacheDto.setSessionStartFlag(true);
                    long expireSeconds = screenItemInfo.getSessionStrategyDurationSecond();
                    jimRedisService.setEx(sessionCacheKey, JsonUtil.toJSONString(sessionCacheDto), expireSeconds, TimeUnit.SECONDS);
                }
                JSONObject jsonObject = jsonObjects.stream().filter(o -> !"finish".equals(o.getString(SCREEN_CHATSTATUS))).findFirst().orElse(null);
                executeChat(screenItemInfo, null, jsonObject);
                //启动时，返回缓存的消息id，前端用于发送消息时写入customJsonData
                String midStr = jimRedisService.get(ScreenItemInfo.getRecordLastMidKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString()));
                if (StringUtil.isNotEmpty(midStr)) {
                    return Long.parseLong(midStr);
                }
            }
        }
        return null;
    }

    /**
     * 类型转换
     *
     * @param info
     * @return ScreenBaseInfoDTO
     */
    private ScreenBaseInfoDTO convertScreenBaseInfoDTO(ScreenItemInfo info) {
        ScreenBaseInfoDTO dto = new ScreenBaseInfoDTO();
        if (info != null) {
            BeanUtil.copyProperties(info, dto);
        }
        return dto;
    }

    @Override
    public Pagination<ScreenRecordInfoDTO> listScreenRecord(ScreenRecordQueryParam screenRecordQueryParam) {

        ScreenRecordPageParam param = buildScreenRecordPageParam(screenRecordQueryParam);
        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination == null || CollectionUtil.isEmpty(pagination.getData())) {
            return null;
        }
        List<ScreenRecordInfo> collect = pagination.getData().stream().map(dto -> {
            ScreenRecordInfo screenRecordInfo = new ScreenRecordInfo();
            BeanUtil.copyProperties(dto, screenRecordInfo);
            return screenRecordInfo;
        }).collect(Collectors.toList());

        List<ScreenRecordInfoDTO> dtoList = convertScreenRecordDTO(collect);

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("sourceCollect", collect);
        faasParam.put("tagCollect", dtoList);
        fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("ScreenRecordBaseInfoBuildVega", "ScreenRecordButtonBuildVega"));

        Pagination<ScreenRecordInfoDTO> result = new Pagination<>();
        result.setPageNo(pagination.getPageNo());
        result.setPageSize(pagination.getPageSize());
        result.setTotalCount(pagination.getTotalCount());
        result.setData((List<ScreenRecordInfoDTO>) faasParam.get("tagCollect"));
        return result;
    }

    @Override
    public boolean delScreenRecord(String userPin, Long screenRecordId) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenRecordId);
        param.setUserPin(userPin);
        return screenToolExportRpc.delScreenRecord(param);
    }

    @Override
    public boolean dealScreenChat(CommonChatMessage chatMessage) {
        logger.info("ScreenToolServiceImpl.dealScreenChat,param={}", JsonUtil.toJSONString(chatMessage));
        if (chatMessage == null) {
            return true;
        }
        ChatMessageUser from = chatMessage.getFrom();
        if (from != null && !"jd.dyf".equals(from.getApp())) {
            //设置流式消息id对应关系
            Long mid = chatMessage.getMid();
            if (mid != null) {
                String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
                JSONObject jsonObject = JsonUtil.parseObject(customJsonData);
                String streamChatId = jsonObject.getString("streamChatId");
                Long screenRecordId = jsonObject.getLong("screenRecordId");
                String key = ScreenItemInfo.getStreamChatMidkey(screenRecordId, streamChatId);
                jimRedisService.setEx(key, mid + "", 30, TimeUnit.DAYS);
            }
            return true;
        }
        String diagId = chatMessage.getBody().getChatinfo().getDiagId();
        if (StringUtil.isBlank(diagId)) {
            return true;
        }
        Long screenRecordId = Long.valueOf(diagId);
        String pin = chatMessage.getFrom().getPin();
        Long mid = chatMessage.getMid();
        String sid = chatMessage.getGid() == null ? chatMessage.getBody().getChatinfo().getSid() : chatMessage.getGid();
        if (screenRecordId == null || mid == null || StringUtil.isAnyBlank(pin, sid)) {
            return true;
        }
        //业务消息识别
        /*
         * 1、获取检测项id，用于确定检查项
         * 2、获取问答序号，用于确定当前问答
         * 3、处理当前问答
         * 4、执行下一步问答
         * */

        Integer screenChatSort = getScreenChatSort(chatMessage);
        if (screenChatSort == null) {
            return true;
        }

        String key = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId.toString());
        String s = jimRedisService.get(key);
        if (StringUtil.isBlank(s)) {
            return true;
        }
        ScreenItemInfo info = JsonUtil.parseObject(s, ScreenItemInfo.class);
        String recordUserMsgFlagKey = ScreenItemInfo.getRecordUserMsgFlagKey(info.getPin(), info.getScreenRecordId().toString());
        if (!jimRedisService.exsits(recordUserMsgFlagKey)) {
            Long duration = info.getRecordStrategyDurationSecond();
            jimRedisService.setEx(recordUserMsgFlagKey, "1", duration, TimeUnit.SECONDS);
        }
        executeCurrentChat(info, chatMessage, screenChatSort);
        return true;
    }

    @Override
    public Map getRealTimeMsgContent(String streamChatId, String userPin, Long screenRecordId) {
        String key = ChatStreamResponseTool.getRealTimeMsgkey(userPin, "screen", screenRecordId.toString(), streamChatId);
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenRecordId);
        param.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            return null;
        }
        String newMsg = screenChatManageService.getRealTimeMsg(key, screenRecord.getStartTime().getTime(), System.currentTimeMillis());
        if (StringUtil.isBlank(newMsg)) {
            return null;
        }
        logger.info("ScreenToolServiceImpl-->getRealTimeMsgContent-->key:{},newMsg:{}", key, newMsg);
        Map map = JsonUtil.parseObject(newMsg, Map.class);

        if (MapUtils.isNotEmpty(map) && map.containsKey("isfinish") && map.containsKey("text")) {
            Boolean isError = (Boolean) map.get("isError");
            Boolean isfinish = (Boolean) map.get("isfinish");
            if (!isError && !isfinish) {
                String content = map.get("text").toString();
                String symbolConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screentool_chatcontent_symbol_config", "");
                if (StringUtil.isNotEmpty(symbolConfig)) {
                    logger.info("ScreenToolServiceImpl-->getRealTimeMsgContent--> symbolConfig:{}", symbolConfig);
                    char[] symbolList = symbolConfig.toCharArray();
                    Integer symbolIndex = getLastSymbolIndex(content, symbolList);
                    //如果标点符号位置大于0，截断内容后返回
                    if (symbolIndex > 0) {
                        content = content.substring(0, symbolIndex + 1);
                        map.put("text", content);
                    }
                }
            }
        }
        return map;
    }

    @Override
    public boolean cacheRealTimeMsgContent(String json) {
        //todo 入参待调整
        /* 1、缓存zset结构
         * 2、校验消息输出完成
         * 3、变更历史消息
         * */
        JSONObject jsonObject = JsonUtil.parseObject(json);
        String userPin = jsonObject.getString("userPin");
        if (StringUtil.isBlank(userPin)) {
            return true;
        }
        String content = jsonObject.getString("content");
        if (StringUtil.isNotBlank(content)) {
            content = StringUtil.replace(content, "$$$", "");
        }
        Object info = jsonObject.get("info");
        if (Objects.isNull(info)) {
            return true;
        }
        JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(info));
        String streamChatId = jsonObject1.getString("streamChatId");
        Long screenRecordId = jsonObject1.getLong("screenRecordId");
        Long businessTime = jsonObject.getLong("businessTime");
        if (StringUtil.isBlank(streamChatId) || screenRecordId == null || businessTime == null) {
            return true;
        }
        Integer isEnd = jsonObject.getInteger("isEnd");
        RealtimeStreamMsgDto msgDto = buildRealTimeMsgDto(json);
        if (Objects.isNull(msgDto)) {
            return true;
        }
        double score = businessTime;
        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(userPin, "screen", screenRecordId.toString(), streamChatId);
        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, msgDto);
        if (!Integer.valueOf(1).equals(isEnd)) {
            return true;
        }
        //如果已经结束，则继续向下执行
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null) {
            return true;
        }
        Long questionMid = getMidByStreamChatId(screenRecordId, streamChatId);
        if (questionMid == null) {
            return true;
        }
        String sid = screenRecord.getSid();
        QueryChatParam chatParam = new QueryChatParam();
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            return false;
        }
        JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject2.getString("tenantType")).getDoctorApp());
        chatParam.setSid(sid);
        chatParam.setMid(questionMid);
        chatParam.setPin(userPin);
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(chatParam);
        if (commonChatMessage == null) {
            //解决查询太快，咚咚消息查询不到的问题
            return false;
        }

        String change = commonChatMessage.getBody().getChange();
        JSONObject jsonObject3 = new JSONObject();
        if (StringUtil.isNotBlank(change)) {
            jsonObject3 = JsonUtil.parseObject(change);
        }
        if (BooleanUtils.isTrue(jsonObject3.getBoolean("chatStop"))) {
            //流式消息已停止，终止后续操作
            return true;
        }
        //尝试回调
        String customJsonData = commonChatMessage.getBody().getChatinfo().getCustomJsonData();
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        String value = jimRedisService.get(key);
        if (StringUtil.isNotBlank(customJsonData) && StringUtil.isNotBlank(value)) {
            ScreenItemInfo screenItemInfo = JsonUtil.parseObject(value, ScreenItemInfo.class);
            JSONObject customJsonDataJson = JsonUtil.parseObject(customJsonData);
            Integer screenChatSort = customJsonDataJson.getInteger(SCREEN_CHATPROCESS_SORT);
            JSONObject chatByChatSort = getChatByChatSort(screenItemInfo, screenChatSort);
            if (Objects.nonNull(chatByChatSort) && chatByChatSort.containsKey(MSGBACK_SOURCE)) {
                String string = chatByChatSort.getString(MSGBACK_SOURCE);
                if (StringUtil.isNotBlank(string)) {
                    Map<String, Object> faasParam = Maps.newHashMap();
                    faasParam.put("param", screenItemInfo);
                    faasParam.put("streamChatFinish", streamChatId);
                    faasParam.put("userPin", userPin);
                    faasParam.put("mqContent", json);
                    fassExecuteService.executeFaasScriptList(faasParam, Collections.singletonList(string));
                }
            }
        }
        return true;
//        //更新历史消息
//        JSONObject jsonObject4 = new JSONObject();
//        content = content.replaceAll("\\n{2}$", "");
//        jsonObject4.put("content", content);
//        if (msgDto.getIsError()) {
//            jsonObject4.put("hideMessageTool", true);
//        }
//        return updateChatMsg(screenRecordId, questionMid, userPin, jsonObject4);
    }

    @Override
    public boolean cacheRealTimeMsgContentForSse(JSONObject jsonObject) {
        if (Objects.isNull(jsonObject) || jsonObject.isEmpty()) {
            return true;
        }
        String userPin = jsonObject.getString("userPin");
        if (StringUtil.isBlank(userPin)) {
            return true;
        }
        Object info = jsonObject.get("info");
        if (Objects.isNull(info)) {
            return true;
        }
        JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(info));
        String streamChatId = jsonObject1.getString("streamChatId");
        Long screenRecordId = jsonObject1.getLong("screenRecordId");

        Long seqNumber = jsonObject.getLong("seqNumber");
        String sceneCode = jsonObject.getString("sceneCode");
        if (StringUtil.isBlank(streamChatId) || screenRecordId == null || seqNumber == null) {
            return true;
        }
        final JSONObject cacheJson = ScreenItemInfo.buildRealTimeJSONObject(jsonObject, streamChatId);
        if (Objects.isNull(cacheJson)) {
            return true;
        }
        double score = seqNumber;
        if (!Objects.equals(jsonObject.getString("msgType"), "sseError")) {
            String realTimeMsgKey = ChatStreamResponseTool.getRealTimeSseMsgkey(userPin, sceneCode, streamChatId);
            screenChatManageService.cacheRealTimeMsg(realTimeMsgKey, score, cacheJson);
        }
        Integer isEnd = jsonObject.getInteger("isEnd");
        //如果没结束 return
        if (!Integer.valueOf(1).equals(isEnd)) {
            return true;
        }

        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null) {
            return true;
        }
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        String value = jimRedisService.get(key);
        if (StringUtil.isBlank(value)) {
            return false;
        }
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(value, ScreenItemInfo.class);
        final Integer screenChatSort = ScreenItemInfoUtil.getScreenChatSort(screenItemInfo);
        JSONObject chatByChatSort = getChatByChatSort(screenItemInfo, screenChatSort);
        if (Objects.nonNull(chatByChatSort) && chatByChatSort.containsKey(MSGBACK_SOURCE)) {
            String string = chatByChatSort.getString(MSGBACK_SOURCE);
            if (StringUtil.isNotBlank(string)) {
                Map<String, Object> faasParam = Maps.newHashMap();
                faasParam.put("param", screenItemInfo);
                faasParam.put("streamChatFinish", streamChatId);
                faasParam.put("mqContent", jsonObject);
                fassExecuteService.executeFaasScriptList(faasParam, Collections.singletonList(string));
            }
        }
        return true;
    }

    private RealtimeStreamMsgDto buildRealTimeMsgDto(String json) {
        if (StringUtil.isEmpty(json)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(json);
        if (Objects.isNull(jsonObject) || jsonObject.keySet().isEmpty()) {
            return null;
        }
        String content = jsonObject.getString("content");
        if (StringUtil.isNotBlank(content)) {
            content = StringUtil.replace(content, "$$$", "");
        }
        RealtimeStreamMsgDto msgDto = new RealtimeStreamMsgDto();
        if (jsonObject.containsKey("isEnd") && Integer.valueOf(1).equals(jsonObject.getInteger("isEnd"))) {
            msgDto.setIsfinish(true);
            content = content.replaceAll("\\n{2}$", "");
        } else {
            msgDto.setIsfinish(false);
        }
        msgDto.setText(content);
        if (jsonObject.containsKey("isError")) {
            msgDto.setIsError(jsonObject.getBoolean("isError"));
        } else {
            boolean equals = "网络异常，请稍后重试...".equals(content);
            msgDto.setIsError(equals);
        }
        if (jsonObject.containsKey("intent")) {
            msgDto.setIntent(jsonObject.getString("intent"));
        }
        if (jsonObject.containsKey("isCustomText")) {
            msgDto.setIsCustomText(jsonObject.getInteger("isCustomText"));
        }
        return msgDto;
    }

    public boolean updateChatMsg(Long screenRecordId, Long mid, String userPin, JSONObject jsonObject) {
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null) {
            return true;
        }
        QueryChatParam chatParam = new QueryChatParam();
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            return true;
        }
        JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject2.getString("tenantType")).getDoctorApp());
        chatParam.setSid(screenRecord.getSid());
        chatParam.setMid(mid);
        chatParam.setPin(userPin);
        chatParam.setOriginalChange(true);
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(chatParam);
        if (commonChatMessage == null) {
            return true;
        }
        SessionMidParam param = new SessionMidParam();
        param.setSid(screenRecord.getSid());
        param.setMid(mid.toString());
        param.setApp(commonChatMessage.getFrom().getApp());
        param.setClientType(commonChatMessage.getFrom().getClientType());

        String chatBotPin = getChatBotPin(screenRecord);
        param.setPin(chatBotPin);
        String change = StringUtil.isNotBlank(commonChatMessage.getOriginalChangeString()) ? commonChatMessage.getOriginalChangeString() : commonChatMessage.getBody().getChange();
        JSONObject jsonObject3 = new JSONObject();
        if (StringUtil.isNotBlank(change)) {
            jsonObject3 = JsonUtil.parseObject(change);
        }
        jsonObject3.putAll(jsonObject);
        param.setChangeJson(JsonUtil.toJSONString(jsonObject3));
        if (StringUtil.isNotBlank(change)) {
            JSONObject jsonObject4 = JsonUtil.parseObject(change);
            if (jsonObject4.containsKey("timeStamp")) {
                param.setTimeStamp(jsonObject4.getLong("timeStamp"));
            }
        }
        final boolean msg = imQueryExportRpc.updateMsgByMid(param);
        if (!msg) {
            Profiler.businessAlarm("RobotUpdateChatMsg", String.format("RobotUpdateChatMsg error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), "更新咚咚消息失败"));
        }
        return true;
    }

    private String getChatBotPin(ScreenRecordDTO screenRecord) {
        String chatBotPin = "JDHchatbot";
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isNotBlank(extInfo)) {
            JSONObject jsonObject1 = JsonUtil.parseObject(extInfo);
            String string = jsonObject1.getString("chatbotPin");
            if (StringUtil.isNotBlank(string)) {
                chatBotPin = string;
            }
        }

        return chatBotPin;
    }


    @Override
    public boolean updateChatMultiTurnId(String chatMultiTurnId, String userPin, Long screenRecordId) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenRecordId);
        param.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord != null) {
            ScreenRecordParam aiChatMultiTurnIdParam = new ScreenRecordParam();
            aiChatMultiTurnIdParam.setScreenRecordId(screenRecord.getScreenRecordId());
            aiChatMultiTurnIdParam.setScreenItemId(screenRecord.getScreenItemId());
            aiChatMultiTurnIdParam.setUserPin(screenRecord.getUserPin());

            String extInfo = screenRecord.getExtInfo();
            if (StringUtil.isNotBlank(extInfo)) {
                JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
                jsonObject2.put("AIChatMultiTurnId", chatMultiTurnId);
                aiChatMultiTurnIdParam.setExtInfo(JsonUtil.toJSONString(jsonObject2));
                screenToolExportRpc.saveScreenRecord(aiChatMultiTurnIdParam);
            }
        }
        return true;
    }

    @Override
    public Map getScreenRecordInfo(String userPin, Long screenRecordId) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenRecordId);
        param.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord != null && StringUtil.isNotBlank(screenRecord.getScreenResult())) {
            Map map = JsonUtil.parseObject(screenRecord.getScreenResult(), Map.class);
            Object diags = map.get("diags");
            if (Objects.isNull(diags)) {
                return null;
            }
            List<Map> mapList = JsonUtil.parseArray(JsonUtil.toJSONString(diags), Map.class);
            if (CollectionUtil.isEmpty(mapList)) {
                return null;
            }
            for (Map map1 : mapList) {
                if (map1.containsKey("level")) {
                    map1.put("matchedIcon", matchedIconMap.get(map1.get("level").toString()));
                }
            }
            map.put("diags", mapList);
            return map;
        }
        return null;
    }

    /**
     * 获取用户浏览历史记录列表
     *
     * @param userPin 用户PIN
     * @return
     */
    @Override
    @AngelEyeInvoker(description = "获取用户浏览历史记录列表", paraDesc = "userPin")
    public Map getBrowseHistoryByPin(String userPin) {
        // 拼装入参
        ScreenRecordParam param = new ScreenRecordParam();
        param.setUserPin(userPin);
        // 根据医生PIN查询用户浏览记录列表
        List<BrowseHistory> browseHistoryList = browseHistoryApiRpc.getBrowseHistoryByPin(userPin);
        if (CollectionUtil.isEmpty(browseHistoryList)) {
            return null;
        }
        // 获取到浏览历史记录的skuid
        List<String> skuIdList = new ArrayList<>();
        for (BrowseHistory browseHistory : browseHistoryList) {
            // 最多获取100条浏览记录
            if (skuIdList.size() > 100) {
                break;
            }
            skuIdList.add(browseHistory.getBizId());
        }
        logger.info("ScreenToolServiceImpl.getBrowseHistoryByPin -> skuIdList={}", JsonUtil.toJSONString(skuIdList));
        // 商品map
        Map<String, ProductInfo> productInfoMap = new HashMap();
        // 查询缓存 并收集没有查到的skuID集合
        List<String> rpcIds = new ArrayList<>();
        for (String skuId : skuIdList) {
            // 读取该skuid是否有缓存过
            String productStr = jimRedisService.get(BrowseHistoryApiRpcImpl.NHD_PRODUCT_DETAIL + skuId);
            if (StringUtil.isBlank(productStr)) {
                rpcIds.add(skuId);
            } else {
                ProductInfo productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
                productInfo.setSkuId(skuId);
                productInfo.setLinkUrl(getSkuUrlConfig(skuId));
                productInfoMap.put(skuId, productInfo);
            }
        }
        logger.info("ScreenToolServiceImpl ->getProductInfo 从缓存中获取到商品数量={}，要去查新的skuId数量={}", productInfoMap.size(), rpcIds.size());
        // 如果set值不为空，则去rpc查询
        if (CollectionUtil.isNotEmpty(rpcIds)) {
            logger.info("ScreenToolServiceImpl ->getProductInfo 调用rpc获取 skuID={}", JsonUtil.toJSONString(rpcIds));
            Map<String, ProductInfo> productInfoBySkuIds;
            try {
                productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIds(rpcIds);
                Set<String> ids = productInfoBySkuIds.keySet();
                for (String skuId : ids) {
                    ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                    productInfo.setSkuId(skuId);
                    productInfo.setLinkUrl(getSkuUrlConfig(skuId));
                    productInfoMap.put(skuId, productInfo);
                }
            } catch (Exception e) {
                logger.error("ScreenToolServiceImpl ->getProductInfo productInfoMap.error.e", e);
            }
        }
        logger.info("ScreenToolServiceImpl ->getProductInfo productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
        // 排序的map
        Map productInfoMapOrder = new LinkedHashMap();
        if (MapUtils.isNotEmpty(productInfoMap)) {
            String config = getSkuItemConfig();
            String id2BlackConfig = getSkuItemcatId2BlackConfig();
            for (String skuId : skuIdList) {
                ProductInfo productInfo = productInfoMap.get(skuId);
                if (productInfo != null) {
                    //下架过滤
                    if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                        continue;
                    }
                    //一级类目白名单
                    if (productInfo.getCid1() == null || !config.contains(productInfo.getCid1().toString())) {
                        // 如果不是医药类目的记录 直接过滤掉
                        continue;
                    }
                    //二级类目黑名单
                    if (productInfo.getCid2() == null || id2BlackConfig.contains(productInfo.getCid2().toString())) {
                        // 二级类目黑名单 直接过滤掉
                        continue;
                    }
                    productInfoMapOrder.put(skuId, productInfo);
                }
            }
        }
        logger.info("ScreenToolServiceImpl ->getProductInfo productInfoMapOrder={}", JsonUtil.toJSONString(productInfoMapOrder));
        return productInfoMapOrder;
    }

    /**
     * 获取一级类目商品配置
     *
     * @return
     */
    private String getSkuItemConfig() {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_yiyao_catid1", "");
        if (StringUtil.isBlank(config)) {
            return "13314";
        }
        return config;
    }

    /**
     * 获取二级类目黑名单商品配置
     *
     * @return
     */
    private String getSkuItemcatId2BlackConfig() {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_yiyao_back_catid2", "");
        if (StringUtil.isBlank(config)) {
            return "15056";
        }
        return config;
    }

    private String getBrowseHistoryConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_BrowseHistory_config_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            return "";
        }
        return config;
    }

    /**
     * 获取商品跳转链接
     *
     * @return
     */
    private String getSkuUrlConfig(String skuId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_yiyao_url", "");
        if (StringUtil.isBlank(config)) {
            return "https://item.jd.com/" + skuId + ".html";
        }
        return config.replace("{skuId}", skuId);
    }

    @Override
    public boolean updateChatMsgEvaluation(EvaluationEvent evaluationEvent) {
        ScreenRecordParam recordParam = new ScreenRecordParam();
        recordParam.setScreenRecordId(evaluationEvent.getDetectRecordId());
        recordParam.setUserPin(evaluationEvent.getUserPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(recordParam);
        if (screenRecord == null) {
            return true;
        }
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            return false;
        }
        JSONObject jsonObject1 = JsonUtil.parseObject(extInfo);
        QueryChatParam chatParam = new QueryChatParam();
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject1.getString("tenantType")).getDoctorApp());
        chatParam.setSid(evaluationEvent.getSid());
        chatParam.setMid(Long.valueOf(evaluationEvent.getMid()));
        chatParam.setPin(evaluationEvent.getUserPin());
        chatParam.setOriginalChange(true);
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(chatParam);
        if (commonChatMessage == null) {
            return true;
        }

        SessionMidParam param = new SessionMidParam();
        param.setSid(evaluationEvent.getSid());
        param.setMid(evaluationEvent.getMid());
        param.setApp(commonChatMessage.getFrom().getApp());
        param.setClientType(commonChatMessage.getFrom().getClientType());
        param.setPin(evaluationEvent.getUserPin());
        String change = StringUtil.isNotBlank(commonChatMessage.getOriginalChangeString()) ? commonChatMessage.getOriginalChangeString() : commonChatMessage.getBody().getChange();
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(change)) {
            jsonObject = JsonUtil.parseObject(change);
        }
        Map map = new HashMap();
        map.put("evaluationId", evaluationEvent.getEvaluationId());
        map.put("evaluationHelpCode", evaluationEvent.getEvaluationHelpCode());
        jsonObject.put("evaluationInfo", map);
        param.setChangeJson(JsonUtil.toJSONString(jsonObject));
        if (StringUtil.isNotBlank(change)) {
            JSONObject jsonObject4 = JsonUtil.parseObject(change);
            if (jsonObject4.containsKey("timeStamp")) {
                param.setTimeStamp(jsonObject4.getLong("timeStamp"));
            }
        }
        return imQueryExportRpc.updateMsgByMid(param);

    }

    @Override
    public boolean streamChatShowEnd(Long mid, String userPin, Long screenRecordId) {
        CommonChatMessage commonChatMessage = getDDMsgForRecordIdAndMid(userPin, screenRecordId, mid);
        if (commonChatMessage == null) {
            return true;
        }
        String change = commonChatMessage.getBody().getChange();
        if (StringUtil.isNotBlank(change)) {
            JSONObject jsonObject = JsonUtil.parseObject(change);
            if (BooleanUtils.isTrue(jsonObject.getBoolean("showEnd"))) {
                //已标记过展示完成，快速成功
                return true;
            }
        }

        JSONObject jsonObject = new JSONObject();

        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        String streamChatId = null;
        String value = jimRedisService.get(key);
        ScreenItemInfo info = null;
        String bizCode = null;
        Integer bizRound = null;
        if (StringUtil.isNotBlank(value)) {
            info = JsonUtil.parseObject(value, ScreenItemInfo.class);
            String customJsonData = commonChatMessage.getBody().getChatinfo().getCustomJsonData();
            if (StringUtil.isNotBlank(customJsonData)) {
                JSONObject customJsonObj = JsonUtil.parseObject(customJsonData);
                //获取消息流id
                streamChatId = customJsonObj.getString("streamChatId");
                Integer screenChatSort = customJsonObj.getInteger(SCREEN_CHATPROCESS_SORT);
                JSONObject chatByChatSort = getChatByChatSort(info, screenChatSort);
                logger.info("ScreenToolServiceImpl.streamChatShowEnd -> screenChatSort:{},info:{}", screenChatSort, value);
                if (Objects.nonNull(chatByChatSort) && chatByChatSort.containsKey(MSGBACK_SOURCE)) {
                    logger.info("ScreenToolServiceImpl.streamChatShowEnd -> chatByChatSort:{}", JsonUtil.toJSONString(chatByChatSort));
                    String string = chatByChatSort.getString(MSGBACK_SOURCE);
                    if (StringUtil.isNotBlank(string)) {
                        //尝试回调
                        Map<String, Object> faasParam = Maps.newHashMap();
                        faasParam.put("param", info);
                        faasParam.put("streamChatShowEnd", streamChatId);
                        faasParam.put("userPin", userPin);
                        fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList(string));
                    }
                }
                bizCode = customJsonObj.getString("bizCode");
                bizRound = customJsonObj.getInteger("round");
            }
        }

        jsonObject.put("showEnd", true);
        Map realTimeMsgContent = getRealTimeMsgContent(streamChatId, userPin, screenRecordId);
        if (MapUtils.isNotEmpty(realTimeMsgContent)) {
            jsonObject.put("content", realTimeMsgContent.get("text"));
            jsonObject.put("isError", realTimeMsgContent.get("isError"));
            if (realTimeMsgContent.containsKey("intent") && Objects.nonNull(realTimeMsgContent.get("intent"))) {
                String intent = realTimeMsgContent.get("intent").toString();
                if (Objects.equals(intent, "manual_service")) {
                    jsonObject.put("hideMessageTool", true);
                }
                if (realTimeMsgContent.containsKey("isCustomText")) {
                    Integer isCustomText = (Integer) realTimeMsgContent.get("isCustomText");
                    if (isCustomText.equals(1)) {
                        jsonObject.put("hideMessageTool", true);
                    }
                }
            }
        } else {
            jsonObject.put("isError", false);
        }

        //showEnd后置回调
        if (Objects.nonNull(info)) {
            Map<String, Object> showEndMap = info.getScreenDetailsExt().get(SHOW_END_BACK_SOURCE);
            logger.info("ScreenToolServiceImpl.streamChatShowEnd -> showEndMap:{}", JsonUtil.toJSONString(showEndMap));
            if (MapUtils.isNotEmpty(showEndMap)) {
                Map<String, Object> faasParam = Maps.newHashMap();
                faasParam.put("userPin", userPin);
                faasParam.put("streamChatId", streamChatId);
                faasParam.put("screenRecordId", screenRecordId);
                JSONObject bizParam = new JSONObject();
                bizParam.put("bizCode", bizCode);
                bizParam.put("round", bizRound);
                bizParam.put("isError", jsonObject.getBoolean("isError"));
                faasParam.put("bizParam", bizParam);
                faasParam.put("commonChatMessage", commonChatMessage);
                logger.info("ScreenToolServiceImpl.streamChatShowEnd -> faasParam:{}", JsonUtil.toJSONString(faasParam));
                final Map map = fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(showEndMap.keySet()));
                if (Objects.nonNull(map) && !map.isEmpty()) {
                    jsonObject.putAll(map);
                }
            }
        }
        logger.info("ScreenToolServiceImpl.streamChatShowEnd -> jsonObject:{}", JsonUtil.toJSONString(jsonObject));
        if (jsonObject.containsKey("isError") && jsonObject.getBoolean("isError")) {
            jsonObject.put("hideMessageTool", true);
        }
        return updateChatMsg(screenRecordId, mid, userPin, jsonObject);
    }

    @Override
    public boolean stopStreamChat(String streamChatId, String userPin, Long screenRecordId, String content,Long diagId) {
        // 先查询检测screenItemInfo
        final String screenItemInfoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        final String string = jimRedisService.get(screenItemInfoCacheKey);
        final ScreenItemInfo screenItemInfo = JSON.parseObject(string, ScreenItemInfo.class);
        Map sseConfig = screenItemInfo.getSseConfig();
        boolean sseHandler = false;
        if (!CollectionUtils.isEmpty(sseConfig)){
            sseHandler = (boolean) sseConfig.getOrDefault("sseHandler",false);
        }
        logger.info("ScreenToolServiceImpl.stopStreamChat sseHandler:{}",sseHandler);
        if (sseHandler){
             String  sseStopStreamVega = (String) sseConfig.getOrDefault("sseStopMsgBackSource",null);
             logger.info("ScreenToolServiceImpl.stopStreamChat sseHandler:{},sseStopStreamVega={}",sseHandler,sseStopStreamVega);
             Map<String, Object> faasParam = Maps.newHashMap();
             faasParam.put("param", screenItemInfo);
             faasParam.put("userPin", screenItemInfo.getPin());
             faasParam.put("streamChatId", streamChatId);
             faasParam.put("content", content);
             faasParam.put("screenRecordId", screenRecordId);
             faasParam.put("diagId",diagId);
             fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList(sseStopStreamVega));
             return true;
        }
        //推送当前已生成消息，标记停止、结束，清除后续操作，等待用户下次输入
        Long mid = getMidByStreamChatId(screenRecordId, streamChatId);
        if (mid == null) {
            return true;
        }
        CommonChatMessage commonChatMessage = getDDMsgForRecordIdAndMid(userPin, screenRecordId, mid);
        if (commonChatMessage == null) {
            return true;
        }
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isEmpty(content)) {
            content = "已停止回答";
            Map realTimeMsgContent = getRealTimeMsgContent(streamChatId, userPin, screenRecordId);
            if (MapUtils.isNotEmpty(realTimeMsgContent)) {
                content = realTimeMsgContent.get("text").toString();
            }
        }
        jsonObject.put("content", content);
        jsonObject.put("showEnd", true);
        jsonObject.put("chatStop", true);
        //点击停止即不露出评价按钮
        jsonObject.put("hideMessageTool", true);
        //stopStream后置回调
        Map<String, Object> showEndMap = screenItemInfo.getScreenDetailsExt().get(STOP_STREAM_BACK_SOURCE);
        logger.info("ScreenToolServiceImpl.stopStreamChat -> showEndMap:{}", JsonUtil.toJSONString(showEndMap));
        if (MapUtils.isNotEmpty(showEndMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("streamChatId", streamChatId);
            faasParam.put("screenItemInfo", screenItemInfo);
            faasParam.put("commonChatMessage", commonChatMessage);
            logger.info("ScreenToolServiceImpl.stopStreamChat -> faasParam:{}", JsonUtil.toJSONString(faasParam));
            final Map map = fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(showEndMap.keySet()));
            if (Objects.nonNull(map) && !map.isEmpty()) {
                jsonObject.putAll(map);
            }
        }
        //推送当前已生成消息，标记停止、结束
        updateChatMsg(screenRecordId, mid, userPin, jsonObject);
        //清除暂存的临时信息
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        screenRecordParam.setScreenRecordId(screenRecord.getScreenRecordId());
        screenRecordParam.setUserPin(screenRecord.getUserPin());
        screenRecordParam.setScreenItemId(screenRecord.getScreenItemId());
        if (screenRecord != null && StringUtil.isNotBlank(screenRecord.getTempContent())) {
            List<JSONObject> list = JsonUtil.parseArray(screenRecord.getTempContent(), JSONObject.class);
            if (CollectionUtil.isNotEmpty(list)) {
                screenRecordParam.setTempContent(JsonUtil.toJSONString(new ArrayList<>()));
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }
        return true;
    }

    @Override
    public Map getBrowseHistory(String userPin, Long screenItemId) {
        // 拼装入参
        ScreenRecordParam param = new ScreenRecordParam();
        param.setUserPin(userPin);
        if (screenItemId == null) {
            //上线过程中兼容，下次上线移除
            return getBrowseHistoryByPin(userPin);
        }
        // 根据医生PIN查询用户浏览记录列表
        List<BrowseHistory> browseHistoryList = browseHistoryApiRpc.getBrowseHistoryByPin(userPin);
        if (CollectionUtil.isEmpty(browseHistoryList)) {
            return null;
        }
        // 获取到浏览历史记录的skuid
        List<String> skuIdList = new ArrayList<>();
        for (BrowseHistory browseHistory : browseHistoryList) {
            // 最多获取100条浏览记录
            if (skuIdList.size() > 100) {
                break;
            }
            skuIdList.add(browseHistory.getBizId());
        }
        logger.info("ScreenToolServiceImpl.getBrowseHistory -> skuIdList={}", JsonUtil.toJSONString(skuIdList));
        // 商品map
        Map<String, ProductInfo> productInfoMap = null;
        try {
            productInfoMap = browseHistoryApiRpc.getProductInfoIncludePrice(skuIdList, userPin);
            if (MapUtils.isNotEmpty(productInfoMap)) {
                for (Map.Entry<String, ProductInfo> entry : productInfoMap.entrySet()) {
                    String key = entry.getKey();
                    ProductInfo value = entry.getValue();
                    value.setSkuId(key);
                    value.setLinkUrl(getSkuUrlConfig(key));
                }
            }
        } catch (Exception e) {
            logger.error("ScreenToolServiceImpl.getBrowseHistory ->getProductInfo productInfoMap.error.e", e);
        }
        logger.info("ScreenToolServiceImpl.getBrowseHistory ->getProductInfo productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
        // 排序的map
        Map<String, ProductInfo> productInfoMapOrder = new LinkedHashMap();
        if (MapUtils.isNotEmpty(productInfoMap)) {
            String browseHistoryConfig = getBrowseHistoryConfig(screenItemId);
            logger.info("ScreenToolServiceImpl.getBrowseHistory ->browseHistoryConfig={}", browseHistoryConfig);
            List<JSONObject> configList = null;
            if (StringUtil.isNotBlank(browseHistoryConfig)) {
                configList = JsonUtil.parseArray(browseHistoryConfig, JSONObject.class);
            }
            for (String skuId : skuIdList) {
                ProductInfo productInfo = productInfoMap.get(skuId);
                //下架过滤
                if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                    continue;
                }
                if (!checkSkuCid(productInfo, configList)) {
                    continue;
                }
                productInfoMapOrder.put(skuId, productInfo);
            }
        }
        logger.info("ScreenToolServiceImpl.getBrowseHistory ->getProductInfo productInfoMapOrder={}", JsonUtil.toJSONString(productInfoMapOrder));
        return productInfoMapOrder;
    }

    /**
     * 获取用户浏览记录skuId，并根据类目配置，过滤skuId
     * @param userPin
     * @param skuCategoryMap
     * @param limit
     * @return
     */
    @Override
    public Map<String, List<String>> getProductIdBrowseHistory(String userPin, Map<String, List<JSONObject>> skuCategoryMap, Integer limit) {
        Map<String, List<String>> productIds = new HashMap<>();
        // 拼装入参
        ScreenRecordParam param = new ScreenRecordParam();
        param.setUserPin(userPin);
        // 根据医生PIN查询用户浏览记录列表
        List<BrowseHistory> browseHistoryList = browseHistoryApiRpc.getBrowseHistoryByPin(userPin);
        if (CollectionUtil.isEmpty(browseHistoryList)) {
            return productIds;
        }
        // 获取到浏览历史记录的skuid
        List<String> skuIdList = new ArrayList<>();
        for (BrowseHistory browseHistory : browseHistoryList) {
            // 最多获取100条浏览记录
            if (skuIdList.size() > 100) {
                break;
            }
            skuIdList.add(browseHistory.getBizId());
        }
        logger.info("ScreenToolServiceImpl.getProductIdBrowseHistory -> skuIdList={}", JsonUtil.toJSONString(skuIdList));
        for (Map.Entry<String, List<JSONObject>> skuCategoryEntry : skuCategoryMap.entrySet()) {
            productIds.put(skuCategoryEntry.getKey(), filterSku(limit, skuIdList, skuCategoryEntry.getValue()));
        }
        return productIds;
    }

    private List<String> filterSku(Integer limit, List<String> skuIdList, List<JSONObject> configList) {
        List<String> result = new ArrayList<>();
        Map<String, ProductInfo> productInfos = new HashMap<>();
        for (int i = 0; i < skuIdList.size(); i++) {
            String skuId = skuIdList.get(i);
            ProductInfo productInfo = null;
            // 读取该skuid是否有缓存过
            String productStr = jimRedisService.get(BrowseHistoryApiRpcImpl.NHD_PRODUCT_ID_LIST + skuId);
            if (StringUtil.isBlank(productStr)) {
                //如果缓存中没有，则直接截取30个sku信息获取，后续即可从缓存中取到
                if (!productInfos.containsKey(skuId)) {
                    int endIndex = Math.min(i + 30, skuIdList.size());
                    productInfos.putAll(browseHistoryApiRpc.getProductIdsBySkuIds(skuIdList.subList(i, endIndex)));
                }
                productInfo = productInfos.get(skuId);
            } else {
                productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
            }
            if (Objects.isNull(productInfo)) {
                continue;
            }
            //下架过滤
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }
            if (!checkSkuCid(productInfo, configList)) {
                continue;
            }
            result.add(skuId);
            if (result.size() >= limit) {
                break;
            }
        }
        return result;
    }

    @Override
    public Object executeMiddleAction(String userPin, Long screenItemId) {
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemId", screenItemId);
        faasParam.put("userPin", userPin);

        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("ScreenMiddlePageVega"));
        logger.info("com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolServiceImpl.executeMiddleAction==>result={}", JsonUtil.toJSONString(map));
        return map;
    }

    @Override
    public Map getCountdown(String userPin, Long screenRecordId, Long screenItemId) {
        Map<String, Object> result = new HashMap<>();
        result.put("isShowCountdown", false);

        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenRecordId);
        param.setUserPin(userPin);
        param.setScreenItemId(screenItemId);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);

        if (Objects.nonNull(screenRecord) && Objects.nonNull(screenRecord.getExpireTime())) {

            ScreenItemInfo info = getScreenItemInfo(screenItemId, userPin, null, screenRecordId, "", "");

            if (info.getExtInfo().containsKey("isShowCountdown") && info.getExtInfo().containsKey("countdownStrategy")) {
                boolean isShowCountdown = (boolean) info.getExtInfo().get("isShowCountdown");
                long expire = screenRecord.getExpireTime().getTime();
                long now = new Date().getTime();
                if (isShowCountdown && expire > now) {
                    long diffInTime = expire - now;
                    result.put("timeLeft", diffInTime);
                    result.put("isShowCountdown", true);
                }
            }
        }
        return result;
    }

    @Override
    public Long startRecordSession(ScreenRecordSessionParam screenRecordSessionParam) {
        //TODO 并发如何处理
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(screenRecordSessionParam.getUserPin(), screenRecordSessionParam.getScreenRecordId().toString());
        logger.info("ScreenToolServiceImpl-->startRecordSession-->startRecordSessionParam:{}", JsonUtil.toJSONString(screenRecordSessionParam));
        String value = jimRedisService.get(key);
        //缓存一定存在，由getScreenBaseInfo接口缓存
        if (StringUtil.isBlank(value)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        logger.info("ScreenToolServiceImpl-->startRecordSession-->screenItemInfo cache:{}", value);
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(value, ScreenItemInfo.class);
        screenItemInfo.setChatBotPin(screenRecordSessionParam.getChatBotPin());
        screenItemInfo.setRobotSceneFlag(screenRecordSessionParam.getRobotSceneFlag());
        //配置中的msgPush标记为1时，不需要调用此方法
        if (screenItemInfo.getMsgPush().equals(1)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordSessionParam.getScreenRecordId());
        screenRecordParam.setUserPin(screenRecordSessionParam.getUserPin());
        screenRecordParam.setScreenItemId(screenRecordSessionParam.getScreenItemId());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        //配置中的msgPush标记为1时，不需要调用此方法
        if (Objects.isNull(screenRecord)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //修改当前角色
        if (StringUtil.isNotBlank(screenRecord.getExtInfo())) {
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            String chatbotPin = jsonObject.getString("chatbotPin");
            if (!Objects.equals(chatbotPin, screenRecordSessionParam.getChatBotPin())) {
                jsonObject.put("chatbotPin", screenRecordSessionParam.getChatBotPin());
                screenRecordParam.setExtInfo(jsonObject.toJSONString());
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }
        jimRedisService.setEx(key, JsonUtil.toJSONString(screenItemInfo), 30, TimeUnit.DAYS);
        try {
            Long mid = runChatVega(screenItemInfo);
            if (Objects.nonNull(mid)) {
                return mid;
            } else {
                //返回最后一条消息的mid
                QueryMsgParam queryMsgParam = new QueryMsgParam();
                queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
                queryMsgParam.setPin(screenRecordSessionParam.getUserPin());
                queryMsgParam.setSid(screenItemInfo.getSid());
                queryMsgParam.setStartTime(screenRecord.getStartTime().getTime());
                queryMsgParam.setEndTime(System.currentTimeMillis());
                logger.info("ScreenToolServiceImpl->startRecordSession queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
                List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
                if (CollectionUtil.isNotEmpty(chatMessages)) {
                    return chatMessages.get(0).getMid();
                }
            }
        } catch (Exception e) {
            logger.error("ScreenToolServiceImpl.startRecordSession.异步执行会话推送错误", e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        logger.info("ScreenToolServiceImpl-->startRecordSession-->end, screenItemInfo:{}", JsonUtil.toJSONString(screenItemInfo));
        return null;
    }

    @Override
    public Boolean createNewTopic(ScreenRecordSessionParam screenRecordSessionParam) {
        logger.info("ScreenToolServiceImpl-->createNewTopic-->screenRecordSessionParam:{}", JsonUtil.toJSONString(screenRecordSessionParam));

        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordSessionParam.getScreenRecordId());
        screenRecordParam.setUserPin(screenRecordSessionParam.getUserPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);

        if (Objects.nonNull(screenRecord)) {
            String key = ScreenItemInfo.getScreenItemInfoCacheKey(screenRecord.getUserPin(), screenRecord.getScreenRecordId().toString());
            String value = jimRedisService.get(key);
            if (StringUtil.isNotEmpty(value)) {
                ScreenItemInfo screenItemInfo = JsonUtil.parseObject(value, ScreenItemInfo.class);
                // 插入新的业务逻辑处理脚本
                ScreenItemInfo templateScreenItemInfo = screenItemConfigInfoCacheService.getScreenItemConfig(screenItemInfo.getScreenItemId());

                Map<String, Object> filterAttachmentMap = templateScreenItemInfo.getScreenDetailsExt().get("createNewTopicBusinessVega");
                if (!CollectionUtils.isEmpty(filterAttachmentMap)){
                    String executeVega = filterAttachmentMap.keySet().iterator().next();
                    Map<String,Object> faasMap =new HashMap<>();
                    faasMap.put("screenRecordId",screenRecordSessionParam.getScreenRecordId());
                    faasMap.put("userPin",screenRecordSessionParam.getUserPin());
                    faasMap.put("screenItemInfo",screenItemInfo);
                    Map<String,Object> res= fassExecuteService.executeFaasScriptList(faasMap,Collections.singletonList(executeVega));
                    logger.info("ScreenToolServiceImpl-->createNewTopic businessVega res={}",JsonUtil.toJSONString(res));
                }
                String recordUserMsgFlagKey = ScreenItemInfo.getRecordUserMsgFlagKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
                logger.info("ScreenToolServiceImpl-->createNewTopic businessVega recordUserMsgFlagKey={}",recordUserMsgFlagKey);

                String recordUserMsg = jimRedisService.get(recordUserMsgFlagKey);
                //如果用户没有过回复，返回false
                if (StringUtil.isEmpty(recordUserMsg) || !recordUserMsg.equals("1")) {
                    return false;
                }
                //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
                QueryMsgParam queryMsgParam = new QueryMsgParam();
                queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
                queryMsgParam.setPin(screenRecordSessionParam.getUserPin());
                queryMsgParam.setSid(screenItemInfo.getSid());
                queryMsgParam.setStartTime(screenItemInfo.getStartTime().getTime());
                queryMsgParam.setEndTime(new Date().getTime());
                List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
                if (CollectionUtil.isNotEmpty(chatMessages)) {
                    ChatMessage lastMsg = chatMessages.get(0);
                    if (Objects.nonNull(lastMsg.getBody()) && Objects.nonNull(lastMsg.getBody().getChatinfo())) {
                        String customJsonDataStr = lastMsg.getBody().getChatinfo().getCustomJsonData();
                        if (StringUtil.isNotEmpty(customJsonDataStr)) {
                            JSONObject customJsonData = JsonUtil.parseObject(customJsonDataStr);
                            if (Objects.nonNull(customJsonData) && customJsonData.containsKey("newTopic")) {
                                Boolean newTopicFlag = (Boolean) customJsonData.get("newTopic");
                                if (newTopicFlag) {
                                    return false;
                                }
                            }
                        }
                    }
                }
                String extInfo = screenRecord.getExtInfo();
                if (StringUtil.isNotEmpty(extInfo)) {
                    JSONObject extMap = JsonUtil.parseObject(extInfo);
                    boolean isNewTopic = MapUtils.getBooleanValue(templateScreenItemInfo.getExtInfo(),"newTopicSwitch",true);
                    Map chatCodeMap = createAiChatCode(screenItemInfo, screenRecord.getSid(), isNewTopic);
                    if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
                        extMap.putAll(chatCodeMap);
                    } else {
                        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
                    }
                    //更新chatcode至数据库
                    ScreenRecordParam updateParam = new ScreenRecordParam();
                    updateParam.setUserPin(screenRecord.getUserPin());
                    updateParam.setExtInfo(JsonUtil.toJSONString(extMap));
                    updateParam.setScreenRecordId(screenRecord.getScreenRecordId());
                    updateParam.setScreenItemId(screenRecord.getScreenItemId());
                    logger.info("ScreenToolServiceImpl-->createNewTopic-->updateParam:{}", JsonUtil.toJSONString(updateParam));
                    ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(updateParam);
                    if (dto == null || dto.getScreenRecordId() == null) {
                        logger.error("ScreenToolServiceImpl.createNewTopic is error,screenRecordSessionParam={}", JsonUtil.toJSONString(screenRecordSessionParam));
                        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
                    }
                }
            }
        }
        return true;
    }

    @Override
    public String getRobotDoctorCardComplaint(String robotUUid, String pin) {
        logger.info("ScreenToolServiceImpl -> getRobotDoctorCardComplaint | robotUUid:{},pin:{}", robotUUid, pin);
        if (StringUtil.isBlank(robotUUid) || StringUtil.isBlank(pin)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(pin,robotUUid);
        final boolean exist = jimRedisService.exsits(redisKey);
        if (!exist) {
            return null;
        }
        final String complaint = jimRedisService.get(redisKey);
        logger.info("ScreenToolServiceImpl -> getRobotDoctorCardComplaint | complaint:{}", complaint);
        return complaint;
    }

    @Override
    public Map getRobotLiveConfig(RobotBaseParam param) {
        Map result = new HashMap();
        Map robotLiveConfig = getRobotLiveConfig(param.getScreenItemId());
        if (MapUtils.isNotEmpty(robotLiveConfig)) {
            //获取用户新话题按钮提示配置
            String newTopicTipKey = ScreenItemConfigKeyConstant.SCREENTOOL_LIVE_ID_TOPICTIPKEY;
            if (robotLiveConfig.containsKey(newTopicTipKey)) {
                JSONObject newTopicTip = (JSONObject) robotLiveConfig.get(newTopicTipKey);
                UserOperateMarkDTO operateMarkDTO = new UserOperateMarkDTO();
                operateMarkDTO.setOperateType(newTopicTip.getLong("operateType"));
                if (newTopicTip.containsKey("userPinFormat") && newTopicTip.getBoolean("userPinFormat")) {
                    operateMarkDTO.setPin(String.format("%s_%s", param.getUserPin(), param.getScreenItemId()));
                } else {
                    operateMarkDTO.setPin(param.getUserPin());
                }
                operateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                operateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                boolean read = userOperateMarkExportRpc.isRead(operateMarkDTO);
                if (!read) {
                    result.put(newTopicTipKey, newTopicTip);
                }
            }

            //获取语音播报按钮开关状态
            String voiceBtnKey = ScreenItemConfigKeyConstant.SCREENTOOL_LIVE_ID_SPEECHPAUSE;
            if (robotLiveConfig.containsKey(voiceBtnKey)) {
                JSONObject voiceBtn = (JSONObject) robotLiveConfig.get(voiceBtnKey);
                UserOperateMarkDTO operateMarkDTO = new UserOperateMarkDTO();
                operateMarkDTO.setOperateType(voiceBtn.getLong("operateType"));
                if (voiceBtn.containsKey("userPinFormat") && voiceBtn.getBoolean("userPinFormat")) {
                    operateMarkDTO.setPin(String.format("%s_%s", param.getUserPin(), param.getScreenItemId()));
                } else {
                    operateMarkDTO.setPin(param.getUserPin());
                }
                operateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                operateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                UserOperateMarkDTO userOperateMarkDTO = userOperateMarkExportRpc.operateDetail(operateMarkDTO);
                if (userOperateMarkDTO != null && Objects.nonNull(userOperateMarkDTO.getDiagId())) {
                    voiceBtn.put("status", userOperateMarkDTO.getDiagId());
                } else {
                    if (voiceBtn.containsKey("defaultValue")) {
                        voiceBtn.put("status", voiceBtn.getIntValue("defaultValue"));
                    } else {
                        //默认打开
                        voiceBtn.put("status", 1);
                    }
                }
                result.put(voiceBtnKey, voiceBtn);
            }
        }

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("param", param);
        Map resultMap = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotLiveConfigVega"));
        result.putAll(resultMap);
        return result;
    }

    @Override
    public Boolean updateRobotLiveConfig(UpdateRobotLiveConfigParam param) {
        Map robotLiveConfig = getRobotLiveConfig(param.getScreenItemId());
        if (MapUtils.isNotEmpty(robotLiveConfig)) {
            if (robotLiveConfig.containsKey(param.getConfigKey())) {
                JSONObject configValue = (JSONObject) robotLiveConfig.get(param.getConfigKey());
                if (configValue.containsKey("operateType")) {
                    UserOperateMarkDTO operateMarkDTO = new UserOperateMarkDTO();
                    operateMarkDTO.setOperateType(configValue.getLong("operateType"));
                    if (configValue.containsKey("userPinFormat") && configValue.getBoolean("userPinFormat")) {
                        operateMarkDTO.setPin(String.format("%s_%s", param.getUserPin(), param.getScreenItemId()));
                    } else {
                        operateMarkDTO.setPin(param.getUserPin());
                    }
                    operateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                    operateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                    operateMarkDTO.setDiagId(param.getIntValue().longValue());
                    return userOperateMarkExportRpc.markRead(operateMarkDTO);
                }
            }
        }
        return true;
    }

    @Override
    public String createJDHAiChatCodeAndUpdate(ScreenItemInfo screenItemInfo) {
        if (Objects.isNull(screenItemInfo) || Objects.isNull(screenItemInfo.getScreenRecordId())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());

        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            logger.error("ScreenToolServiceImpl -> createJDHAiChatCodeAndUpdate | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map chatCodeMap = createAiChatCode(screenItemInfo, screenRecord.getSid(), false);
        String extInfo = screenRecord.getExtInfo();
        JSONObject extMap = JsonUtil.parseObject(extInfo);
        if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
            extMap.putAll(chatCodeMap);
        } else {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        //更新chatcode至数据库
        ScreenRecordParam updateParam = new ScreenRecordParam();
        updateParam.setUserPin(screenRecord.getUserPin());
        updateParam.setExtInfo(JsonUtil.toJSONString(extMap));
        updateParam.setScreenRecordId(screenRecord.getScreenRecordId());
        updateParam.setScreenItemId(screenRecord.getScreenItemId());
        logger.info("ScreenToolServiceImpl-->createJDHAiChatCodeAndUpdate-->updateParam:{}", JsonUtil.toJSONString(updateParam));
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(updateParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            logger.error("ScreenToolServiceImpl.createJDHAiChatCodeAndUpdate is error,recordDTO={}", JsonUtil.toJSONString(screenRecord));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return extMap.get("chatCode").toString();
    }

    private static boolean checkSkuCid(ProductInfo productInfo, List<JSONObject> list) {
        if (CollectionUtil.isEmpty(list)) {
            return true;
        }
        for (JSONObject jsonObject : list) {
            if (Objects.isNull(jsonObject)) {
                continue;
            }
            List<Integer> white_cid1 = null;
            List<Integer> white_cid2 = null;
            List<Integer> white_cid3 = null;
            List<Integer> black_cid1 = null;
            List<Integer> black_cid2 = null;
            List<Integer> black_cid3 = null;
            if (jsonObject.containsKey("white_cid1")) {
                white_cid1 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("white_cid1")), Integer.class);
            }
            if (jsonObject.containsKey("white_cid2")) {
                white_cid2 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("white_cid2")), Integer.class);
            }
            if (jsonObject.containsKey("white_cid3")) {
                white_cid3 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("white_cid3")), Integer.class);
            }
            if (jsonObject.containsKey("black_cid1")) {
                black_cid1 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("black_cid1")), Integer.class);
            }
            if (jsonObject.containsKey("black_cid2")) {
                black_cid2 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("black_cid2")), Integer.class);
            }
            if (jsonObject.containsKey("black_cid3")) {
                black_cid3 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("black_cid3")), Integer.class);
            }
            if ((CollectionUtil.isEmpty(white_cid1) || white_cid1.contains(productInfo.getCid1())) && (CollectionUtil.isEmpty(white_cid2) || white_cid2.contains(productInfo.getCid2())) && (CollectionUtil.isEmpty(white_cid3) || white_cid3.contains(productInfo.getCatid())) && (CollectionUtil.isEmpty(black_cid1) || !black_cid1.contains(productInfo.getCid1())) && (CollectionUtil.isEmpty(black_cid2) || !black_cid2.contains(productInfo.getCid2())) && (CollectionUtil.isEmpty(black_cid3) || !black_cid3.contains(productInfo.getCatid()))) {
                return true;
            }
        }
        return false;
    }

    private Long getMidByStreamChatId(Long screenRecordId, String streamChatId) {
        Long questionMid = null;
        try {
            String streamChatMidkey = ScreenItemInfo.getStreamChatMidkey(screenRecordId, streamChatId);
            if (StringUtil.isBlank(streamChatMidkey)) {
                return null;
            }
            String mid = jimRedisService.get(streamChatMidkey);
            if (StringUtil.isBlank(mid)) {
                return null;
            }
            questionMid = Long.valueOf(mid);
        } catch (Exception e) {
        }
        return questionMid;
    }

    private CommonChatMessage getDDMsgForRecordIdAndMid(String userPin, Long screenRecordId, Long mid) {
        ScreenRecordParam recordParam = new ScreenRecordParam();
        recordParam.setScreenRecordId(screenRecordId);
        recordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(recordParam);
        if (screenRecord == null) {
            return null;
        }
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            return null;
        }
        JSONObject jsonObject1 = JsonUtil.parseObject(extInfo);
        QueryChatParam chatParam = new QueryChatParam();
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject1.getString("tenantType")).getDoctorApp());
        chatParam.setSid(screenRecord.getSid());
        chatParam.setMid(mid);
        chatParam.setPin(screenRecord.getUserPin());
        return dongDongMessageExportRpc.queryMsgBymid(chatParam);
    }


    /**
     * 处理当前问答
     *
     * @param info
     * @param chatMessage
     * @param screenChatSort
     */
    private void executeCurrentChat(ScreenItemInfo info, CommonChatMessage chatMessage, Integer screenChatSort) {
        if (screenChatSort == null) {
            return;
        }
        List<JSONObject> jsonObjects = getChatList(info);
        logger.info("ScreenToolServiceImpl -> executeCurrentChat | jsonObjects:{}", JSON.toJSONString(jsonObjects));
        // 策略模式+脚本 实现
        /**
         * 1、提取当前聊天内容、角色
         * 2、处理当前问答
         */
        //1
        JSONObject current = jsonObjects.stream().filter(o -> screenChatSort.equals(o.getInteger(SCREEN_CHATPROCESS_SORT))).findFirst().orElse(null);
        if (current.containsKey("chatStatus") && current.getString("chatStatus").equals("finish")) {
            current = jsonObjects.stream().filter(o -> !"finish".equals(o.getString(SCREEN_CHATSTATUS))).findFirst().orElse(null);
        }
        executeChat(info, chatMessage, current);
    }

    private Integer getScreenChatSort(CommonChatMessage chatMessage) {
        Integer screenChatSort = null;

        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isBlank(customJsonData)) {
            return null;
        }
        final JSONObject jsonObject = JsonUtil.parseObject(customJsonData);
        final Integer screenChatSort1 = jsonObject.getInteger("screenChatSort");
        if (Objects.nonNull(screenChatSort1)) {
            return screenChatSort1;
        }
        Long questionMid = jsonObject.getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);
        if (commonChatMessage != null && commonChatMessage.getBody() != null && commonChatMessage.getBody().getChatinfo() != null) {
            String customJsonData1 = commonChatMessage.getBody().getChatinfo().getCustomJsonData();
            screenChatSort = JsonUtil.parseObject(customJsonData1).getInteger(SCREEN_CHATPROCESS_SORT);
        }
        return screenChatSort;
    }

    private void executeChat(ScreenItemInfo info, CommonChatMessage chatMessage, JSONObject current) {
        logger.info("ScreenToolServiceImpl.executeChat,info={},current={}", JsonUtil.toJSONString(info), JsonUtil.toJSONString(current));
        if (current == null) {
            return;
        }
        /**
         * 1、根据问答类型将内容回传给第三方,并获取追问信息
         * 2、更新当前问题消息的处理标识
         * 3、更新检测记录
         * 4、当前问答未结束时继续处理
         */
        JSONObject msg = null;
        if (!"finish".equals(current.getString(SCREEN_CHATSTATUS))) {
            msg = current;
        }
        //1
        String chatStatus = "finish";
        //执行不同脚本回传结果
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("param", info);
        faasParam.put("userPin", info.getPin());
        faasParam.put("chatBotPin", info.getChatBotPin());
        faasParam.put("chatMessage", chatMessage);
        faasParam.put("current", current);
        //todo 脚本待实现
        String string = current.getString(MSGBACK_SOURCE);
        Map map = new HashMap();
        List<JSONObject> resultAddChatList = new ArrayList<>();
        if (StringUtil.isNotBlank(string)) {
            map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList(string));
            logger.info("ScreenToolServiceImpl.executeChat 脚本执行结束,vageName={}", string);
            if (MapUtils.isNotEmpty(map)) {
                /**
                 * resultAddChat = {}   => 不发送消息
                 * resultAddChatList = []  => 不发送消息
                 */
                chatStatus = (String) map.get("chatStatus");
                Object resultAddChat = map.get("resultAddChat");
                JSONObject jsonObject = null;
                if (Objects.nonNull(resultAddChat)) {
                    jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(resultAddChat));

                }
                Object chatList = map.get("resultAddChatList");
                if (Objects.nonNull(chatList)) {
                    msg = null;
                    resultAddChatList = JsonUtil.parseArray(JsonUtil.toJSONString(chatList), JSONObject.class);
                    for (JSONObject object : resultAddChatList) {
                        //用于监听咚咚消息，根据mid获取咚咚消息，定位该消息处于会话流程的节点顺序
                        object.put(SCREEN_CHATPROCESS_SORT, current.get(SCREEN_CHATPROCESS_SORT));
                    }
                }
                if (Objects.nonNull(jsonObject)) {
                    msg = jsonObject;
                    //用于监听咚咚消息，根据mid获取咚咚消息，定位该消息处于会话流程的节点顺序
                    msg.put(SCREEN_CHATPROCESS_SORT, current.get(SCREEN_CHATPROCESS_SORT));
                }
            } else {
                //如果执行了脚本并且返回空map，则认为执行失败，修改状态为执行中，确保下次继续执行
                chatStatus = "ing";
            }
        }
        resultAddChatList.add(msg);
        logger.info("executeChat.resultAddChatList={}", JsonUtil.toJSONString(resultAddChatList));
        current.put(SCREEN_CHATSTATUS, chatStatus);
        //2
        updateExecuteElement(info, chatMessage, current);
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(info.getPin(), info.getScreenRecordId().toString());
        jimRedisService.setEx(key, JsonUtil.toJSONString(info), 30, TimeUnit.DAYS);

        //3
        ScreenRecordParam param = buildScreenRecordParam(map, info, current, chatStatus, chatMessage);
        if (param != null) {
            screenToolExportRpc.saveScreenRecord(param);
        }
        //4
        //ToDo 消息提与前端约定
        if (CollectionUtil.isNotEmpty(resultAddChatList)) {
            for (JSONObject jsonObject : resultAddChatList) {
                //SCREEN_CHATPROCESS_SORT用于监听咚咚消息，根据mid获取咚咚消息，定位该消息处于会话流程的节点顺序
                if (MapUtils.isNotEmpty(jsonObject) && jsonObject.containsKey(SCREEN_CHATPROCESS_SORT) && jsonObject.containsKey("msgType")) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = info.buildTextMessage(jsonObject);
                    Long mid = messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
                    //记录最后一条系统消息的mid，在startRecordSession中返回给前端，用于前端发起用户消息时带上此id
                    if (mid != null) {
                        jimRedisService.setEx(ScreenItemInfo.getRecordLastMidKey(info.getPin(), info.getScreenRecordId().toString()), mid.toString(), 5, TimeUnit.MINUTES);
                    }
                    if (mid != null && jsonObject.containsKey("streamChatId")) {
                        //记录mid与streamChatId的关系
                        String streamChatId = jsonObject.getString("streamChatId");
                        String streamChatMidkey = ScreenItemInfo.getStreamChatMidkey(info.getScreenRecordId(), streamChatId);
                        jimRedisService.setEx(streamChatMidkey, mid + "", 30, TimeUnit.DAYS);
                    }
                }
            }
        }
        //当前消息不为空并且当前消息已完成（执行脚本时，会用脚本返回的status修改current中的status值），继续向下执行
        if (current != null && "finish".equals(current.getString(SCREEN_CHATSTATUS))) {
            Integer integer = current.getInteger(SCREEN_CHATPROCESS_SORT);
            JSONObject nextExecuteElement = getNextExecuteElement(getChatList(info), integer);
            if (nextExecuteElement == null || integer.equals(nextExecuteElement.getInteger(SCREEN_CHATPROCESS_SORT))) {
                //无流程、是当前流程不处理
                return;
            }
            executeChat(info, null, nextExecuteElement);
        }
    }


    private ScreenRecordParam buildScreenRecordParam(Map map, ScreenItemInfo info, JSONObject current, String chatStatus, CommonChatMessage chatMessage) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(info.getScreenRecordId());
        param.setScreenItemId(info.getScreenItemId());
        param.setUserPin(info.getPin());
        //是否更新数据 true=更新 false=不跟新
        boolean isUpdate = Boolean.FALSE;
        if (MapUtils.isNotEmpty(map) && map.containsKey("screenResult")) {
            isUpdate = Boolean.TRUE;
            param.setScreenStatus(2);
            param.setScreenResult((String) map.get("screenResult"));

        }
        if (MapUtils.isNotEmpty(map) && map.containsKey("resultTempList")) {
            isUpdate = Boolean.TRUE;
            param.setTempContent(JsonUtil.toJSONString(map.get("resultTempList")));

        }
        if (chatMessage != null) {
            Long pid = getPidByCommonChatMessage(chatMessage);
            if (pid != null) {
                param.setPid(pid);
                isUpdate = Boolean.TRUE;
            }
        }

        List<JSONObject> chatList = getChatList(info);
        if (CollectionUtil.isEmpty(chatList)) {
            //检测项无消息消息流
            param.setScreenStatus(2);
            isUpdate = Boolean.TRUE;
        } else {
            //最后一个问题结束说明检测完成
            JSONObject jsonObject1 = chatList.get(chatList.size() - 1);
            if ("finish".equals(chatStatus) && jsonObject1.get(SCREEN_CHATPROCESS_SORT).equals(current.get(SCREEN_CHATPROCESS_SORT))) {
                param.setScreenStatus(2);
                Map<String, Object> faasParam = Maps.newHashMap();
                faasParam.put("ScreenItemInfo", info);
                faasParam.put("ScreenRecordParam", param);
                Map<String, Object> objectMap = info.getScreenDetailsExt().get("screenFinishFlow");
                if (MapUtils.isNotEmpty(objectMap)) {
                    ArrayList<String> strings = new ArrayList<>(objectMap.keySet());
                    fassExecuteService.executeFaasScriptList(faasParam, strings);
                }
                isUpdate = Boolean.TRUE;
            }
        }
        if (Integer.valueOf(2).equals(param.getScreenStatus())) {
            param.setEndTime(new Date());
        }
        if (!isUpdate) {
            param = null;
        }
        logger.info("ScreenToolServiceImpl.buildScreenRecordParam,param={}", JsonUtil.toJSONString(param));
        return param;
    }


    /**
     * 构建查询参数
     *
     * @param screenRecordQueryParam
     * @return ScreenRecordPageParam
     */
    private ScreenRecordPageParam buildScreenRecordPageParam(ScreenRecordQueryParam screenRecordQueryParam) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(screenRecordQueryParam.getUserPin());
        param.setScreenItemIds(getScreenItemInfo(screenRecordQueryParam.getScreenItemId(), screenRecordQueryParam.getUserPin(), null, null, "", "").getScreenItemIds());
        param.setScreenStatus(screenRecordQueryParam.getScreenStatus());
        param.setIndex(screenRecordQueryParam.getIndex());
        param.setPageSize(screenRecordQueryParam.getPageSize());
        param.setPid(screenRecordQueryParam.getPatientId());
        return param;
    }

    /**
     * 类型转换
     *
     * @param collect
     * @return
     */
    private List<ScreenRecordInfoDTO> convertScreenRecordDTO(List<ScreenRecordInfo> collect) {
        List<ScreenRecordInfoDTO> collect1 = collect.stream().map(v -> {
            ScreenRecordInfoDTO dto = new ScreenRecordInfoDTO();
            BeanUtil.copyProperties(v, dto);
            return dto;
        }).collect(Collectors.toList());

        return collect1;
    }


    /**
     * 创建检测记录
     *
     * @param screenItemInfo
     * @param url
     * @return 记录id
     */
    public void createScreenRecord(ScreenItemInfo screenItemInfo, String url) {

        //1.指定记录ID查看
        if (screenItemInfo == null || screenItemInfo.getScreenItemId() == null) {
            logger.error("ScreenToolServiceImpl.createScreenRecord is error,screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        if (screenItemInfo.getScreenRecordId() != null) {
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord != null) {
                screenItemInfo.setScreenDesc(screenRecord.getScreenDesc());
                screenItemInfo.setSid(screenRecord.getSid());
                screenItemInfo.setScreenDepartmentId(screenRecord.getScreenDepartmentId());
                screenItemInfo.setPid(screenRecord.getPid());
                screenItemInfo.setStartTime(screenRecord.getStartTime());
                screenItemInfo.setRecordExtInfo(screenRecord.getExtInfo());
                logger.info("ScreenToolServiceImpl.createScreenRecord 查看指定检测记录，screenRecordId={}", screenItemInfo.getScreenRecordId());
                return;
            }
        }

        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();

        screenItemInfo.setUrl(url);

        final String strategyConfigName = getStrategyConfigName(screenDetailsExt, url);
        if (StringUtil.isBlank(strategyConfigName)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        final RobotCreateServiceStrategy strategy = robotCreateStrategyFactory.getStrategyByName(strategyConfigName);
        strategy.createService(screenItemInfo);
        strategy.handlerChatCodeRenewal(screenItemInfo);
    }

    private String getStrategyConfigName(Map<String, Map<String, Object>> screenDetailsExt, String url) {
        String configName = null;
        final Set<String> stringSet = screenDetailsExt.keySet();
        for (String key : stringSet) {
            if (key.startsWith("getScreen_strategy")) {
                configName = key;
                break;
            }
        }

        if (StringUtil.isNotBlank(url) && url.contains("biz")) {
            final Map<String, Object> map = screenDetailsExt.get(configName);
            final String locationId = CreateServiceUtil.getValueFromUrl(url, "biz");
            if (map.containsKey(locationId)) {
                configName = String.valueOf(map.get(locationId));
            }

        }
        return configName;
    }

    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(CREATE_JDH_CHAT_FASS);
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }

    /**
     * 获取指定检测配置信息
     *
     * @param screenItemId
     * @param userPin
     * @param pid
     * @param screenRecordId
     * @return
     */
    public ScreenItemInfo getScreenItemInfo(Long screenItemId, String userPin, Long pid, Long screenRecordId, String classId, String chapterId) {
        //String config = getScreenConfig(screenItemId);
        ScreenItemInfo dto = screenItemConfigInfoCacheService.getScreenItemConfig(screenItemId);
        if (Objects.isNull(dto)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        List<Long> collect = getScreenItemIds(dto);
        dto.setPin(userPin);
        dto.setPid(pid);

        dto.setScreenRecordId(screenRecordId);
        dto.setScreenItemIds(collect);
        if (StringUtil.isEmpty(dto.getChatBotPin())) {
            dto.setChatBotPin(JDH_CHATBOT);
        }
        dto.getExtInfo().put("classId", classId);
        dto.getExtInfo().put("chapterId", chapterId);
        logger.info("ScreenToolServiceImpl.getScreenItemInfo,ScreenItemInfo:{}", JsonUtil.toJSONString(dto));
        return dto;
    }

    /**
     * 获取流程ID的扩展信息
     * @param screenItemId
     * @return
     */
    private Map  getScreenItemExtInfo(Long screenItemId,ScreenItemInfo screenItemInfo, String userPin){
        String config = getScreenExtInfoConfig(screenItemId);
        if (StringUtil.isBlank(config)){
            config = JsonUtil.toJSONString(screenItemInfo.getExtInfo());
            if (StringUtil.isBlank(config)){
                return new HashMap();
            }
        }
        Map<String,Object> extInfoMap =JsonUtil.parseObject(config,Map.class);
        try{
            Map<String, Object> param = new HashMap<>();
            param.put("userPin", userPin);
            param.put("screenItemId", screenItemId);
            param.put("extInfoMap", extInfoMap);
            vegaService.executeScript("RobotChatExtInfoExtraScript", param);
        }catch (Exception e){
            logger.error("ScreenToolServiceImpl.getScreenItemInfo,getScreenItemExtInfo,error",e);
        }
        logger.info("ScreenToolServiceImpl.getScreenItemInfo,getScreenItemExtInfo:{}", JsonUtil.toJSONString(extInfoMap));
        return extInfoMap;

    }


    /**
     * 获取检测配置
     *
     * @param screenItemId
     * @return
     */
    private String getScreenExtInfoConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_extInfo_itemId_" + screenItemId, "");
        return config;
    }

    private List<Long> getScreenItemIds(ScreenItemInfo dto) {
        if (dto == null || dto.getParentId() == null) {
            return null;
        }
        String config = getScreenParentConfig(dto.getParentId());
        if (StringUtil.isBlank(config)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(config, JSONObject.class);

        Object itemIds = jsonObject.get("itemIds");
        if (itemIds == null) {
            return null;
        }
        List<Long> list = JsonUtil.parseArray(JsonUtil.toJSONString(itemIds), Long.class);
        return list;
    }

    private String getScreenParentConfig(Long parentId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_Parent_" + parentId, "");
        if (StringUtil.isBlank(config)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return config;
    }

    /**
     * 获取检测配置
     *
     * @param screenItemId
     * @return
     */
    private String getScreenConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return config;
    }

    /**
     * 1、更新会话消息标识
     * 2、更新本地提问流程状态
     *
     * @param info
     * @param chatMessage
     * @param currentChat
     * @return
     */
    private boolean updateExecuteElement(ScreenItemInfo info, CommonChatMessage chatMessage, JSONObject currentChat) {
        if (currentChat == null || info == null) {
            return true;
        }
        if (info.getPid() == null && chatMessage != null) {
            Long pid = getPidByCommonChatMessage(chatMessage);
            if (pid != null) {
                info.setPid(pid);
            }
        }

        List<JSONObject> chatList = getChatList(info);
        if (CollectionUtil.isEmpty(chatList)) {
            return true;
        }
        for (JSONObject object : chatList) {
            if (currentChat.getInteger(SCREEN_CHATPROCESS_SORT).equals(object.getInteger(SCREEN_CHATPROCESS_SORT))) {
                object.put(SCREEN_CHATSTATUS, currentChat.get(SCREEN_CHATSTATUS));
                break;
            }
        }
        return true;
    }

    private Long getPidByCommonChatMessage(CommonChatMessage chatMessage) {
        if (chatMessage == null || chatMessage.getBody() == null || chatMessage.getBody().getChatinfo() == null || StringUtil.isBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
            return null;
        }
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long patientId = JsonUtil.parseObject(customJsonData).getLong("patientId");
        return patientId;
    }

    private static JSONObject getNextExecuteElement(List<JSONObject> objects, Integer screenChatSort) {
        int index2 = -1;
        if (screenChatSort == null || CollectionUtil.isEmpty(objects)) {
            return null;
        }

        int size = objects.size();
        index2 = IntStream.range(0, size).filter(i -> Objects.equals(screenChatSort, objects.get(i).getInteger(SCREEN_CHATPROCESS_SORT))).findFirst().orElse(-1);
        JSONObject jsonObject1 = objects.get(index2);
        if ("finish".equals(jsonObject1.getString(SCREEN_CHATSTATUS))) {
            index2 = index2 < size - 1 ? ++index2 : size - 1;
        }
        if (index2 < 0) {
            //当前数据不在列表中，无法定位下一个元素
            return null;
        }
        return objects.get(index2);
    }

    @Override
    public Object executePreAction(String userPin, Long screenItemId) {
        Map<String, Object> resultMap = new HashMap<>();
        ScreenPreActionConfig config = getPreCheckConfig(screenItemId);
        if (config != null) {
            List<ScreenPreActionItem> checkQueue = config.getCheckQueue();
            if (CollectionUtil.isNotEmpty(checkQueue)) {
                Map<String, Object> scriptContext = Maps.newHashMap();
                scriptContext.put("param", config);
                scriptContext.put("pin", userPin);
                List<String> scriptList = checkQueue.stream().map(ScreenPreActionItem::getScript).collect(Collectors.toList());
                //获取脚本的执行结果
                Map<String, Object> resultTagMap = fassExecuteService.executeFaasScriptList(scriptContext, scriptList);
                if (MapUtils.isNotEmpty(resultTagMap)) {
                    for (ScreenPreActionItem checkItem : checkQueue) {
                        //脚本名称
                        String scriptKey = checkItem.getScript();
                        //脚本的响应结果需要按照 checkItem.actionName
                        //成功了啥也别输出
                        Object o = resultTagMap.get(scriptKey);
                        if (Objects.nonNull(o) && !o.equals("Pass")) {
                            logger.info("{}校验未通过,result={}", scriptKey, JSON.toJSONString(resultMap));
                            Object result = checkItem.getScriptOutputMap().get(o);
//                            if (result != null) {
//                                resultMap.put(getShortScriptKey(scriptKey), result);
//                            } else {
//                                resultMap.put(getShortScriptKey(scriptKey), o);
//                            }
                            if (result == null) {
                                result = o;
                            }
                            //兼容旧逻辑
                            resultMap.put(getShortScriptKey(scriptKey), result);
                            if (StringUtil.isNotBlank(checkItem.getActionName())) {
                                resultMap.put(checkItem.getActionName(), result);
                            }
                            break;
                        }
                    }
                }
            }
        }
        return resultMap;
    }

    private String getShortScriptKey(String scriptKey) {
        return scriptKey.replace("ScreenPreAction", "").replace("Vega", "");
    }

    private ScreenPreActionConfig getPreCheckConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_preAction_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            return null;
        }
        return JSON.parseObject(config, ScreenPreActionConfig.class);
    }

    private List<JSONObject> getChatList(ScreenItemInfo info) {
        int sort = 0;
        List<JSONObject> jsonObjects = new ArrayList<>();
        Map<String, Object> objectMap = info.getScreenDetailsExt().get("chatConfig");
        if (MapUtils.isNotEmpty(objectMap)) {
            Collection<Object> values = objectMap.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (Object obj : values) {
                    if (Objects.isNull(obj)) {
                        continue;
                    }
                    List<JSONObject> jsonObjects1 = (List<JSONObject>) obj;
                    if (CollectionUtil.isNotEmpty(jsonObjects1)) {
                        for (JSONObject jsonObject : jsonObjects1) {
                            if (jsonObject == null) {
                                continue;
                            }
                            if (Objects.isNull(jsonObject.get(SCREEN_CHATPROCESS_SORT))) {
                                jsonObject.put(SCREEN_CHATPROCESS_SORT, sort);
                            }
                            sort++;
                        }
                        jsonObjects.addAll(jsonObjects1);
                    }
                }
            }
        }
        return jsonObjects;
    }

    private JSONObject getChatByChatSort(ScreenItemInfo info, Integer sort) {
        List<JSONObject> jsonObjects = getChatList(info);
        JSONObject current = jsonObjects.stream().filter(o -> sort.equals(o.getInteger(SCREEN_CHATPROCESS_SORT))).findFirst().orElse(null);
        return current;
    }

    private Map getRobotLiveConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_live_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            return null;
        }
        return JSON.parseObject(config, Map.class);
    }

    private Integer getLastSymbolIndex(String content, char[] chars) {
        Integer symbolIndex = -1;
        if (StringUtil.isNotEmpty(content) && Objects.nonNull(chars) && chars.length > 0) {
            for (int i = content.length() - 1; i >= 0; i--) {
                char currentChar = content.charAt(i);
                // 找到一个设定标点的位置
                for (char c : chars) {
                    if (c == currentChar) {
                        symbolIndex = i;
                        break;
                    }
                }
                if (symbolIndex != -1) {
                    break;
                }
            }
        }
        return symbolIndex;
    }

    private <T> List<List<T>> splitToPieces(Collection<T> data, int eachPieceSize) {
        if (CollectionUtils.isEmpty(data)) {
            return new ArrayList<>(0);
        }
        if (eachPieceSize <= 0) {
            throw new IllegalArgumentException("参数错误");
        }
        List<List<T>> result = new ArrayList<>();
        for (int index = 0; index < data.size(); index += eachPieceSize) {
            result.add(data.stream().skip(index).limit(eachPieceSize).collect(Collectors.toList()));
        }
        return result;
    }
}
