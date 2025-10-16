package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname ScreenSkuConsultVega
 * @Description 检测工具-商品咨询脚本(前端直调，直接返回true,服务端推送咚咚卡片)
 * @Date 2023/8/28 6:16 下午
 * @Created by xuheng
 */
public class FrontFassScreenSkuConsultVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private DuccUtil duccUtil;
//    private static Map<Long, String> sceneCodeMap = new HashMap();
//    static {
//        sceneCodeMap.put(125L, "050000");
//        sceneCodeMap.put(126L, "050000");
//        sceneCodeMap.put(127L, "050000");
//        sceneCodeMap.put(129L, "050001");
//        sceneCodeMap.put(131L, "050000");
//    }
    private static Map<Long, String> skuConsult_Card_bgImg = new HashMap();
    static {
        skuConsult_Card_bgImg.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
        skuConsult_Card_bgImg.put(135L, "https://img13.360buyimg.com/imagetools/jfs/t1/97904/23/43855/207331/65b36314F86d75ce8/919eb5a11d4ded09.png");
    }
    private static Map<Long, String> skuConsult_Card_leftIcon = new HashMap();
    static {
        skuConsult_Card_leftIcon.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        skuConsult_Card_leftIcon.put(135L, "https://img10.360buyimg.com/imagetools/jfs/t1/241616/14/3868/2520/65b361d7Fc4f8b081/6ddff793cdbafda3.png");
    }
    private static Map<Long, String> skuConsult_Card_title = new HashMap();
    static {
        skuConsult_Card_title.put(129L, "商品咨询");
        skuConsult_Card_title.put(135L, "商品咨询");
    }
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassScreenSkuConsultVega-->inter，binding={}",JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            if (!binding.hasVariable("pin")) {
                logger.error("FrontFassScreenSkuConsultVega pin is null");
                throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            String pin =(String) binding.getVariable("pin");

            if (!binding.hasVariable("screenRecordId")) {
                logger.error("FrontFassScreenSkuConsultVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String screenRecordId =(String) binding.getVariable("screenRecordId");

            List<String> skuList = new ArrayList<>();
            if (binding.hasVariable("skuList")){
                Object skuListObj = binding.getVariable("skuList");
                skuList = (List<String>) skuListObj;
            }

            String key = getScreenItemInfoCacheKey(pin, screenRecordId);
            String value = jimRedisService.get(key);
            ScreenItemInfo info = JsonUtil.parseObject(value, ScreenItemInfo.class);

            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIdsPin(skuList,pin);

//            String sceneCode = sceneCodeMap.get(info.getScreenItemId());
//            if (StringUtil.isBlank(sceneCode)) {
//                return map;
//            }
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)){
                sceneCode = (String)JsonUtil.parseObject(config).get(info.getScreenItemId().toString());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene", "shoppingAssistant");
            jsonObject.put("chainName", "guessAsk");
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("sceneCode", sceneCode);
            paramsMap.put("userPin", pin);
            paramsMap.put("skuid", skuList);
            paramsMap.put("card", "YES");
            jsonObject.put("body", paramsMap);
            String jsonString = JsonUtil.toJSONString(jsonObject);
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            List<String> queList = null;
            if (Objects.nonNull(o)) {
                Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
                if (MapUtils.isNotEmpty(map1) && map1.containsKey("questions")){
                    Object questions = map1.get("questions");
                    queList = JsonUtil.parseArray(JsonUtil.toJSONString(questions), String.class);

                }
            }

            JSONObject jsonObject1 = buildChat(productInfoBySkuIds,queList,info);
            if (jsonObject1 != null){
                jsonObject1.put("screenChatSort",info.getChatIndexByChatBackSource("ScreenGuideShoppingVega"));
                jsonObject1.put("chatbotMsg",true);
            }


            DongDongMsgChannelDTO dongDongMsgChannelDTO = info.buildTextMessage(jsonObject1);
            dongDongMsgChannelDTO.setFromPin(pin);
            dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(info.getTenantType()).getPatientApp());
            dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(info.getTenantType()).getDoctorApp());
            Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            map.put("code",BusinessErrorCode.SUCCESS.getCode());
            map.put("msg",BusinessErrorCode.SUCCESS.getDescription());
            map.put("date",true);
        } catch (Exception e) {
            logger.error("HistorySkuListToGuessAskVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDISEASEDESCVEGA_ERROR, String.format("ScreenDiseaseDescVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private String getScreenItemInfoCacheKey(String pin, String screenRecordId) {
        String key = "screenBaseInfo_"+pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     *
     *
     * @param productInfoBySkuIds
     * @param queList
     * @param info
     * @return
     */
    private JSONObject buildChat(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo info) {
        if (CollectionUtil.isEmpty(queList) && MapUtils.isEmpty(productInfoBySkuIds)){
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType","template2");
        resultAddChat.put("nativeId","00010168");
        resultAddChat.put("templateData",buildTemplateData(productInfoBySkuIds,queList,info));
        resultAddChat.put("skuIdList",productInfoBySkuIds.keySet());

        return resultAddChat;
    }


    /**
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       title: '药品咨询',
     *     },
     *     content: {
     *       skuList: [
     *          {
     *             skuImg: 'https://fasfsdfsd.com/sdfafsfsa.png',
     *             iconText: '自营',
     *             skuName: '撒旦法水电发发是发大水发放sad分手饭辅导费',
     *             skuPrice: '9.90',
     *             skuDesc: '80条评价·100%好评率',
     *             clickType: 'link',
     *             linkUrl: 'https://1232131312.com'
     *           }
     *       ],
     *       lightTextArray: [
     *         { text: '热门问题：' },
     *       ],
     *       healthList: [
     *         {
     *           text: '什么是健康值',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *         {
     *           text: '什么是健康值',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *       ],
     *     },
     *     footer: {
     *       // 灰色文本带特殊色高亮
     *       textArray: [
     *         { icon: 'https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png' }, // light高亮文本，值为高亮颜色
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案', light: '#ccc' }, // light高亮文本，值为高亮颜色
     *       ],
     *     }
     *   }
     *
     *
     * @param productInfoBySkuIds
     * @param queList
     * @param info
     * @return
     */
    private Object buildTemplateData(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo info) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        if (CollectionUtil.isNotEmpty(queList)){
            for (String que : queList) {
                if (StringUtil.isBlank(que)){
                    continue;
                }
                Map map = new HashMap();
                String clickType = "event";
                String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
                map.put("text",que);
                map.put("rightIcon",rightIcon);
                map.put("clickType",clickType);
                healthList.add(map);
            }
        }
        List skuList = new ArrayList();
        for (Map.Entry<String, ProductInfo> entry : productInfoBySkuIds.entrySet()) {
            Map map = new HashMap();
            ProductInfo productInfo = entry.getValue();
            String key = entry.getKey();
            Long aLong = null;
            try {
                aLong = Long.valueOf(key);
                int goodsType = goodsTypeDiscerner.discern(aLong);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText",goodsType == 10 ? "自营":null);
            } catch (NumberFormatException e) {

            }
            map.put("skuImg",productInfo.getImgDfsUrl());
            map.put("skuId",productInfo.getSkuId());
            map.put("skuName",productInfo.getSkuName());
            map.put("skuPrice",productInfo.getJdPrice());
            map.put("showPrice", productInfo.getShowPrice());
            map.put("linePrice", productInfo.getLinePrice());
            String s = "https://item.jd.com/"+entry.getKey()+".html";
            map.put("linkUrl",s);
            if (map.containsKey("linkUrl")){
                map.put("clickType","link");
            }
            skuList.add(map);

        }
        String lightTextArrayString = "[{\"text\":\"热门问题:\"}]";


        String textArrayString = "[{\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png\"},{\"text\":\"您也可在输入框输入想咨询的问题\"}]";
        if (CollectionUtil.isEmpty(healthList)){
            //无热门问题时，不展示标题，同时修改底部文案
            lightTextArrayString = "[{}]";
            textArrayString = "[{\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png\"},{\"text\":\"您可在输入框输入想咨询的问题\"}]";
        }
        List<Map> lightTextArray = JsonUtil.parseArray(lightTextArrayString, Map.class);
        List<Map> textArray = JsonUtil.parseArray(textArrayString, Map.class);

        Map content = new HashMap();
        content.put("skuList",skuList);
        content.put("healthList",healthList);
        content.put("lightTextArray",lightTextArray);
        Map header = new HashMap();
        String title = skuConsult_Card_title.get(info.getScreenItemId());
        if (StringUtil.isBlank(title)){
            title = "药品咨询";
        }
        header.put("title",title);
        String leftIcon = skuConsult_Card_leftIcon.get(info.getScreenItemId());
        if (StringUtil.isBlank(leftIcon)){
            leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        }
        header.put("leftIcon",leftIcon);
        Map footer = new HashMap();
        footer.put("textArray",textArray);
        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("footer",footer);
        String bgImg = skuConsult_Card_bgImg.get(info.getScreenItemId());
        if (StringUtil.isBlank(bgImg)){
            bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        }
        templateData.put("bgImg",bgImg);
        templateData.put("theme","green");
        return templateData;
    }

}
