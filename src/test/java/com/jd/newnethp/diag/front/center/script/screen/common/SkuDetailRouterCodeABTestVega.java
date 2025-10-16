package com.jd.newnethp.diag.front.center.script.screen.common;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 商详场routerCode策略，返回对应的routerCode
 */
public class SkuDetailRouterCodeABTestVega extends SingletonScript {
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        //skuId、pin
        logger.info("SkuDetailRouterCodeABTestVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        try {
            String routerCode = null;
            //消息体
            if (!binding.hasVariable("userPin") || !binding.hasVariable("skuId")) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String skuId = binding.getVariable("skuId").toString();
            String userPin = binding.getVariable("userPin").toString();
            Long screenItemId = (Long) binding.getVariable("screenItemId");
            List<String> skuList = new ArrayList<>();
            skuList.add(skuId);
            Map<String, ProductInfo> skuMap = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
            routerCode = null;
            if (!skuMap.isEmpty() && skuMap.containsKey(skuId)) {
                ProductInfo skuInfo = skuMap.get(skuId);
                JSONObject skuCateAiRouterObj = null;
                if (!aiFlowShuntle(screenItemId,userPin)){
                    skuCateAiRouterObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_skuCate_routerCode_ab_config", JSONObject.class, null);
                }else {
                    skuCateAiRouterObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_skuCate_routerCode_new_flow_ab_config", JSONObject.class, null);
                }

                JSONObject cidAbConfig = null;
                if (skuCateAiRouterObj.containsKey(skuInfo.getCatid().toString())) {
                    cidAbConfig = skuCateAiRouterObj.getJSONObject(skuInfo.getCatid().toString());
                }
                if (Objects.isNull(cidAbConfig) && skuCateAiRouterObj.containsKey(skuInfo.getCid2().toString())) {
                    cidAbConfig = skuCateAiRouterObj.getJSONObject(skuInfo.getCid2().toString());
                }
                if (Objects.nonNull(cidAbConfig)) {
                    if (cidAbConfig.containsKey("abId")) {
                        PageTouchstoneResult abTestResult = getAbTestResult(userPin, cidAbConfig.getString("abId"));
                        if (abTestResult.getRunning()) {
                            String bucket = abTestResult.getLabel();
                            if (cidAbConfig.containsKey(bucket)) {
                                routerCode = cidAbConfig.getString(bucket);
                                resultMap.put("abTestResult", abTestResult);
                            }
                        }
                    }
                    if (StringUtil.isEmpty(routerCode) && cidAbConfig.containsKey("default")) {
                        routerCode = cidAbConfig.getString("default");
                    }
                }
            }
            if (StringUtil.isNotEmpty(routerCode)) {
                resultMap.put("routerCode", routerCode);
            }
            logger.info("SkuDetailRouterCodeABTestVega-->result,resultMap:{}", routerCode);
        } catch (BusinessException e) {
            logger.error("SkuDetailRouterCodeABTestVega execute error", e);
        }
        return resultMap;
    }

    private PageTouchstoneResult getAbTestResult(String userPin, String abTestId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(userPin);
        logger.info("SkuDetailRouterCodeABTestVega getAbTestResult, abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult abFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("SkuDetailRouterCodeABTestVega getAbTestResult result:{}", JsonUtil.toJSONString(abFlag));
        return abFlag;
    }


    private boolean aiFlowShuntle(Long screenItemId,String userPin){
        try {
            if (Objects.isNull(screenItemId)){
                return  false;
            }
            DuccUtil  duccUtil = SpringContextHolder.getBean(DuccUtil.class);
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_item_new_flow_gray_config");
            if (StringUtil.isBlank(config)){
                logger.info("SkuDetailRouterCodeABTestVega.aiFlowShuntle config为空");
                return false;
            }
            Map<String, Map<String,String>> configMap = JsonUtil.parseObject(config, Map.class);
            String screenItemIdStr = String.valueOf(screenItemId);
            Map<String, String> shuntMap = configMap.get(screenItemIdStr);
            if (MapUtil.isEmpty(shuntMap)){
                logger.info("SkuDetailRouterCodeABTestVega.aiFlowShuntle itemId={}暂不支持新流程编排",screenItemIdStr);
                return false;
            }
            String open = shuntMap.getOrDefault("open", "false");
            if (Objects.equals(open, "false")){
                return false;
            }
            String abTestName = shuntMap.get("abTestName");

            GrayscaleService grayscaleService = SpringContextHolder.getBean(GrayscaleService.class);
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName(abTestName);
            pageABTestDTO.setPin(userPin);
            PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
            if(digitalHumanFlag.getRunning() && "new".equals(digitalHumanFlag.getLabel())){
                return true;
            }
            return false;
        }catch (Throwable ex){
            logger.error("SkuDetailRouterCodeABTestVega.aiFlow Shuntle ex",ex);
            return false;
        }
    }
}
