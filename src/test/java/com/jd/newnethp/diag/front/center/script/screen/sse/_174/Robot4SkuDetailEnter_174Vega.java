package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.impl.DiagDetailInfoRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * @author lijinzhao6
 * @description: 营养师机器人商详进入执行逻辑
 * @date 2024/6/13 14:50
 */
public class Robot4SkuDetailEnter_174Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private JimRedisService jimRedisService;
    private static final String sku_url = "http://g.jsf.jd.local/com.jdh.medicine.instrument.platform.export.medicine.export.drug.BpDrugInfoExport/medicine-instrument-platform/getBpDrugDetailInfo/1330549/jsf/3000";
    private static final String sku_url_token = "zxcvbnm369";
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private DiagDetailInfoRpcImpl diagDetailInfoRpc;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    //使用大模型异步提取商品的流程ID配置
    private static final List<Long> EXTRACTSKUNAME_ITEM_IDS = Arrays.asList(163L, 168L);

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4SkuDetailEnter_174Vega -> run,binding:{}", JSON.toJSONString(binding));
        try {
            ScreenItemInfo screenItemInfo = (ScreenItemInfo)binding.getVariable("screenItemInfo");
            if(Objects.isNull(screenItemInfo)){
                logger.info("Robot4SkuDetailEnter_174Vega -> run,screenItemInfo is null");
                return null;
            }
            String url = screenItemInfo.getUrl();
            if(StringUtil.isBlank(url)){
                logger.info("Robot4SkuDetailEnter_174Vega -> run,url is null");
                return null;
            }
            String skuId = HttpUtil.getParamFromUrl(url, "drugskuId");
            //查询商品通用名和sku名称
            if (StringUtil.isEmpty(skuId)) {
                logger.error("Robot4SkuDetailEnter_174Vega -> run | 无skuId");
                return null;
            }
            //添加商品名作为首轮对话
            addSkuMsgToChat(skuId, screenItemInfo);
        } catch (Throwable throwable) {
            logger.error("Robot4SkuDetailEnter_174Vega -> run | error", throwable);
            Profiler.businessAlarm("CUSTOM_UMP_KYE_Robot4SkuDetailEnter_174Vega", String.format("Robot4SkuDetailEnter_174Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), throwable.getMessage()));
        }
        return null;
    }

    /**
     * 先取商品名：如果是药师，调用药品库接口获取通用名；
     * 如果没有通用名，调用商品接口，查询sku名称；
     * 如果是器械助手，查询缓存中的商品名，如果不存在，调用大模型提取商品名并写入缓存；
     * 如果商品名不为空，调用算法接口，写入一轮对话（商品名作为用户query）
     * 调用商品知识库接口，并将商品说明书信息和qa信息写入缓存，在每轮对话时，传参给算法侧，带入到提示词
     *
     * @param skuId
     * @param screenItemInfo
     */
    private void addSkuMsgToChat(String skuId, ScreenItemInfo screenItemInfo) {
        try {
            CompletableFuture.runAsync(() -> {
                String skuName = getSkuName(skuId, screenItemInfo);
                if (StringUtil.isNotBlank(skuName)) {
                    //调用算法对话接口
                    JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, skuName);
                    if (Objects.nonNull(chatLlmBaseReqDto)) {
                        jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                        monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                                .classMethods("Robot4SkuDetailEnter_174Vega.run")
                                .businessData(chatLlmBaseReqDto)
                                .orderId(screenItemInfo.getScreenRecordId().toString())
                                .diagId(screenItemInfo.getScreenItemId().toString())
                                .traceId(PfinderContext.getInstance().traceId())
                                .userPin(screenItemInfo.getPin())
                                .businessQuota(ScreenRecordConstant.BUSITAGMONITOR_BUSINESSQUOTA_SKUDETAIL_ADDMESSAGE).level("1").build());
                    }
                }
            }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                logger.error("Robot4SkuDetailEnter_174Vega addSkuMsgToChat error", e);
                Profiler.businessAlarm("CUSTOM_UMP_KYE_Robot4SkuDetailEnter_174Vega_addSkuMsg", String.format("Robot4SkuDetailEnter_174Vega addSkuMsgToChat error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                return null;
            });
        } catch (Throwable throwable) {
            logger.error("Robot4SkuDetailEnter_174Vega -> addSkuMsgToChat | 添加商品信息到算法会话中报错", throwable);
        }
    }

    public String getSkuName(String skuId, ScreenItemInfo itemInfo) {
        String skuName = null;
        List<String> skuList = new ArrayList<>();
        skuList.add(skuId);
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
        if (!CollectionUtils.isEmpty(productInfoBySkuIds)) {
            ProductInfo productInfo = productInfoBySkuIds.get(skuId);
            if (Objects.nonNull(productInfo)) {
                skuName = productInfo.getSkuName();
            }
        }
        logger.info("Robot4SkuDetailEnter_174Vega.getSkuName | skuName：{}", skuName);
        return skuName;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String skuName) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
            logger.error("buildStreamParam -> run | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final JSONObject extIn = JSON.parseObject(screenRecord.getExtInfo());
        final Object chatCode = extIn.get("chatCode");
        if (Objects.isNull(chatCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
        reqDto.setPin(screenItemInfo.getPin());
        reqDto.setScene_code(sceneCode);
        reqDto.setChat_code((String) chatCode);
        reqDto.setKeep_first_round(true);
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, skuName));
        //默认回复：“您可以针对这个商品或其他营养问题自由提问”
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, "好的，请问您想要针对这个商品咨询什么问题呢？"));
        return reqDto;
    }
}
