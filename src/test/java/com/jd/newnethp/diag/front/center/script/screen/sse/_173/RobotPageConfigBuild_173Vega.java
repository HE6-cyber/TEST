package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class RobotPageConfigBuild_173Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    private final static Map<String, String> pageSlotConfigMap = new HashMap();
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    private final static Map<Long, List<String>> ROBOT_REPORT_ABTEST_ID = new HashMap<>();
    @Autowired
    private GrayscaleService grayscaleService;

    static {
        pageSlotConfigMap.put("beforeMessageLayer", "BeginScreen");
        ROBOT_REPORT_ABTEST_ID.put(173L, Arrays.asList("JDHNethpPatient_99144"));
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuild_173Vega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuild_173Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuild_173Vega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuild_173Vega param:{}", JsonUtil.toJSONString(info));

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_173Vega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuildVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, String url) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        Map slotMap = new HashMap();
        slotMap.putAll(pageSlotConfigMap);

        //是否进入历史
        isPullHistory(itemInfo, baseInfoDTO, slotMap);

        //是否播放数字人欢迎语
        isPlayWelcomeVideo(itemInfo, baseInfoDTO, cacheItem);

        abTestHandle(itemInfo, baseInfoDTO);

        logger.info("RobotPageConfigBuild_173Vega setPageConfig, slotMap:{}", JsonUtil.toJSONString(slotMap));
        //补充副标题数据
        baseInfoDTO.getExtInfo().put("slot", slotMap);
    }


    private void abTestHandle(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO) {
        //统一上报AB实验，注意ab实验的分桶参数是字符串类型
        List<String> abIds = ROBOT_REPORT_ABTEST_ID.get(itemInfo.getScreenItemId());
        PageTouchstoneResult touchstoneResult = null;
        StringBuilder buriedStr = new StringBuilder();
        if (CollectionUtil.isNotEmpty(abIds)) {
            for (String abId : abIds) {
                touchstoneResult = getPageTouchstoneResult(itemInfo, abId, TraceUtils.getTraceId());
                if (touchstoneResult.getRunning()) {
                    buriedStr.append(touchstoneResult.getBuriedStr());
                    buriedStr.append(",");
                }
            }
        }


        if (Objects.nonNull(touchstoneResult) && buriedStr.length() > 0) {
            buriedStr = buriedStr.deleteCharAt(buriedStr.length() - 1);
            touchstoneResult.setBuriedStr(buriedStr.toString());
            PageTouchstoneResult abResult = (PageTouchstoneResult) baseInfoDTO.getExtInfo().get("abTestInfo");
            if (Objects.nonNull(abResult) && StringUtil.isNotBlank(abResult.getBuriedStr())) {
                touchstoneResult.setBuriedStr(touchstoneResult.getBuriedStr() + "," + abResult.getBuriedStr());
            }
            baseInfoDTO.getExtInfo().put("abTestInfo", touchstoneResult);
        }

    }

    private PageTouchstoneResult getPageTouchstoneResult(ScreenItemInfo itemInfo, String abTestId, String traceId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(itemInfo.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotPageConfigBuild_173Vega getPageTouchstoneResult, abtest param:{},traceId={}", JsonUtil.toJSONString(pageABTestDTO), traceId);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotPageConfigBuild_173Vega getPageTouchstoneResult result:{},traceId={}", JsonUtil.toJSONString(grayResult), traceId);
        return grayResult;
    }


    private void isPlayWelcomeVideo(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, ScreenItemInfo cacheItem) {
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(itemInfo.getRecordExtInfo(), "drugskuId");

        boolean isNewChat = false;
        if (cacheItem.getExtInfo().containsKey("isNewChat")) {
            isNewChat = (boolean) cacheItem.getExtInfo().get("isNewChat");
        }
        boolean isNewRecord = false;
        if (cacheItem.getExtInfo().containsKey("isNewRecord")) {
            isNewRecord = (boolean) cacheItem.getExtInfo().get("isNewRecord");
        }
        logger.info("RobotPageConfigBuild_173Vega -> setPageConfig | isNewChat:{},isNewRecord:{}", isNewChat, isNewRecord);
        if (isNewChat || isNewRecord) {
            baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", true);
        }

        final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(itemInfo.getPin(), itemInfo.getSid());
        final String lastSkuId = jimRedisService.get(skuRedisKey);
        if (Objects.equals(lastSkuId, skuId)) {
            baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", false);
        }
    }

    private void isPullHistory(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, Map slotMap) {
        //判断最后一条消息是否30分钟，如果在30分钟内，进入历史页面
        ChatMessage userLastMsg = getUserLastMsg(itemInfo, System.currentTimeMillis() - 60 * 30 * 1000);
        if (Objects.nonNull(userLastMsg)) {
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            slotMap.remove("beforeMessageLayer");
        }

        //商详场景直接进入消息页面
        String bizCode = HttpUtil.getParamFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        if (Objects.nonNull(chatbotUrlBizEnum) && chatbotUrlBizEnum.getForceStartSession()) {
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            slotMap.remove("beforeMessageLayer");
        }

    }

    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotPageConfigBuild_173Vega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_173Vega#run getUserLastMsg error", e);
        }
        return null;
    }
}
