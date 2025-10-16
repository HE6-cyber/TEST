package com.jd.newnethp.diag.front.center.script.screen.pagesupport;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.impl.DiagDetailInfoRpcImpl;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * pageSupport -- 智能药师按钮初始化逻辑
 */
public class PageSupportSmartPharmacistButtonInitVega extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportSmartPharmacistButtonInitVega.class);

    private static final String   UNION_BUTTON_BIZ_QUERY ="%s的联合用药搭配方案";
    private static final String   HELP_CHOOSE_BUTTON_BIZ_QUERY ="%s怎么挑";

    private static Map<Long, String> COMBINATION_MEDICATION_BTN_MAP = new HashMap();
    static {
        COMBINATION_MEDICATION_BTN_MAP.put(147L, ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN.getCode());
        COMBINATION_MEDICATION_BTN_MAP.put(170L, ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode());
    }

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;
    @Autowired
    private DiagDetailInfoRpcImpl diagDetailInfoRpc;



    @Override
    public Object run(Binding binding) {
        Map<String,Object> resultMap =new HashMap<>();
        resultMap.put("showUnionButton",false);
        resultMap.put("showHelpChooseButton",false);
        resultMap.put("showFinalEvaluateButton",false);
        try {
            logger.info("PageSupportSmartPharmacistButtonInitVega->run->开始执行, param:{}", binding.getVariable("param"));
            JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
            PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
            logger.info("PageSupportSmartPharmacistButtonInitVega->run->pin2:{}, pageSupportContext:{}", pageSupportContext.getUserPin(), JsonUtil.toJSONString(pageSupportContext));
            Long screenRecordId = pageSupportContext.find("screenRecordId", Long.class);
            String userPin = pageSupportContext.getUserPin();
            logger.info("PageSupportSmartPharmacistButtonInitVega->run->userPin:{}, screenRecordId:{}", userPin, screenRecordId);
            if (StringUtil.isBlank(userPin)){
                return null;
            }
            if (Objects.isNull(screenRecordId)){
                return null;
            }
            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
            final String screenItemInfoCacheStr = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(screenItemInfoCacheStr)){
                return null;
            }
            ScreenItemInfo screenItemInfo = JsonUtil.parseObject(screenItemInfoCacheStr, ScreenItemInfo.class);
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            String drugSkuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
            if (StringUtil.isBlank(drugSkuId)) {
                String diagIdStr = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "diagId");
                if (StringUtil.isNotEmpty(diagIdStr)) {
                    DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), Long.parseLong(diagIdStr));
                    if (Objects.nonNull(diagInfoDTO) && StringUtil.isNotEmpty(diagInfoDTO.getBusinessData())) {
                        JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
                        if (Objects.nonNull(businessData) && businessData.containsKey("drugSkuInfos")) {
                            JSONArray drugSkuInfos = businessData.getJSONArray("drugSkuInfos");
                            if (CollectionUtil.isNotEmpty(drugSkuInfos)) {
                                //取第一个sku
                                JSONObject sku = (JSONObject) drugSkuInfos.get(0);
                                drugSkuId = sku.getString("skuId");
                            }
                        }
                    }
                }
            }
            logger.info("PageSupportSmartPharmacistButtonInitVega->run->bizCode:{}, drugSkuId:{}", bizCode, screenRecordId);
            if (StringUtil.isBlank(drugSkuId)){
                return null;
            }
            if (StringUtil.isBlank(bizCode)){
                return null;
            }
            Map<String, String> drugInfoMap = drugInfoCacheService.getDrugInfoFromCache(Long.valueOf(drugSkuId));
            String genericName = drugInfoMap.get("genericName");
            // 处理联合用药按钮展示逻辑
            handlerUnionButton(bizCode,genericName,resultMap,drugSkuId,screenItemInfo);

            // 处理帮你挑按钮展示逻辑
            handlerHelpChooseButton(bizCode,genericName,resultMap,drugSkuId,screenItemInfo);

            // 处理整单评价按钮
            if (Objects.equals(bizCode,"drugdetail")){
                resultMap.put("showFinalEvaluateButton",false);
            }

            logger.info("PageSupportSmartPharmacistButtonInitVega->run resultMap={}",JsonUtil.toJSONString(resultMap));
            return resultMap;
        }catch (Throwable ex){
            logger.error("PageSupportSmartPharmacistButtonInitVega->run->ex",ex);
        }
        return resultMap;
    }

    /**
     * 帮你挑
     * @param bizCode
     * @param genericName
     * @param resultMap
     */
    private void handlerHelpChooseButton(String bizCode, String genericName, Map<String, Object> resultMap,String drugSkuId,ScreenItemInfo screenItemInfo) {
        if (StringUtil.isBlank(drugSkuId)){
            logger.error("PageSupportSmartPharmacistButtonInitVega.handlerHelpChooseButton==>drugSkuId 为空");
            return;
        }
        if (StringUtil.isBlank(genericName)){
            logger.error("PageSupportSmartPharmacistButtonInitVega.handlerHelpChooseButton==>genericName 为空");
            return;
        }
        if (!Objects.equals("drugdetail",bizCode)){
            logger.error("PageSupportSmartPharmacistButtonInitVega.handlerHelpChooseButton==>bizCode 不是drugdetail");
            return;
        }
        String cacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_DRUG_HELP_CHOOSE_CACHE,genericName);
        String cacheValue= jimRedisService.get(cacheKey);
        logger.info("PageSupportSmartPharmacistButtonInitVega->handlerHelpChooseButton cacheKey:{}, cacheValue:{}",cacheKey,cacheValue);
        if (StringUtil.isBlank(cacheValue)){
            return;
        }
        Map<String,String>  helpChooseConfig =JsonUtil.parseObject(cacheValue,Map.class);
        resultMap.put("showHelpChooseButton",true);
        Map<String,Object> buttonBizInfo = new HashMap<>();
        buttonBizInfo.put("buttonBizCode","");
        buttonBizInfo.put("action","jumpUrl");
        buttonBizInfo.put("jumpUrl",helpChooseConfig.get("jumpUrl"));
        buttonBizInfo.put("genericName",genericName);
        resultMap.put("helpChooseButtonBizInfo",buttonBizInfo);

    }

    /**
     * 联合用药
     *
     * @param bizCode
     * @param genericName
     * @param resultMap
     * @param screenItemInfo
     */
    private   void  handlerUnionButton(String bizCode, String genericName, Map<String,Object> resultMap, String drugSkuId, ScreenItemInfo screenItemInfo){
          if (StringUtil.isBlank(drugSkuId)){
              logger.error("PageSupportSmartPharmacistButtonInitVega.handlerUnionButton==>drugSkuId 为空");
              return;
          }
          if (StringUtil.isBlank(genericName)){
              logger.error("PageSupportSmartPharmacistButtonInitVega.handlerUnionButton==>genericName 为空");
              return;
          }
          if (!Objects.equals("drugdetail",bizCode)){
              logger.error("PageSupportSmartPharmacistButtonInitVega.handlerUnionButton==>bizCode 不是drugdetail");
              return;
          }
          DpgDetailInfoQueryParam dpgDetailInfoQueryParam = new DpgDetailInfoQueryParam();
          dpgDetailInfoQueryParam.setGenericName(genericName);
          List<DpgInfoDetailDTO> dpgInfoDetailDTOS = skuStockServiceRpc.queryDpgDetailInfo(dpgDetailInfoQueryParam);
          if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)){
              logger.error("PageSupportSmartPharmacistButtonInitVega.handlerUnionButton==>查询联合用药为空");
              return;
          }
          List<DpgInfoDetailDTO> infoDetailDTOS = dpgInfoDetailDTOS.stream().filter(a -> Objects.equals(a.getMainGenericName(), genericName)).collect(Collectors.toList());
          if (CollectionUtil.isEmpty(infoDetailDTOS)){
              logger.error("PageSupportSmartPharmacistButtonInitVega.handlerUnionButton==>按照主品过滤后联合用药为空");
              return;
          }

          String buttonBizCode = COMBINATION_MEDICATION_BTN_MAP.get(screenItemInfo.getScreenItemId());
          resultMap.put("showUnionButton",true);
          Map<String,Object> buttonBizInfo = new HashMap<>();
          buttonBizInfo.put("buttonBizCode", buttonBizCode);
          buttonBizInfo.put("query",String.format(UNION_BUTTON_BIZ_QUERY,genericName));
          buttonBizInfo.put("genericName",genericName);

          Map<String,Object> customBiz =new HashMap<>();
          customBiz.put("bizCode", buttonBizCode);
          customBiz.put("query",String.format(UNION_BUTTON_BIZ_QUERY,genericName));
          customBiz.put("genericName",genericName);
          buttonBizInfo.put("customBiz",customBiz);
          resultMap.put("unionButtonBizInfo",buttonBizInfo);
    }


}
