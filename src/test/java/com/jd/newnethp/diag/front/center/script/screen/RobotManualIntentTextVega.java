package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Array;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: 机器人人工意图自定义文案
 * @date 2024/9/4 18:09
 */
public class RobotManualIntentTextVega extends SingletonScript {

    private static final List<Long>  not_handler_item_ids = Arrays.asList(171L,172L,178L,180L,184L,185L,186L,187L);

    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {

        logger.info("RobotManualIntentTextVega -> run:{}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();

        if (!binding.hasVariable("streamParam")) {
            logger.error("RobotManualIntentTextVega streamParam is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ChatModelParam chatStreamParam = (ChatModelParam) binding.getVariable("streamParam");

        if (!binding.hasVariable("attachmentItem")) {
            logger.error("RobotManualIntentTextVega attachmentItem is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject cardContent = (JSONObject) binding.getVariable("attachmentItem");
        Long screenItemId = chatStreamParam.getScreenItemId();
        if (not_handler_item_ids.contains(screenItemId)) {
            return null;
        }


        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(chatStreamParam.getUserPin(), chatStreamParam.getBusinessId());
        final String string = jimRedisService.get(cacheKey);
        final ScreenItemInfo screenItemInfo = JSON.parseObject(string, ScreenItemInfo.class);
        final String url = screenItemInfo.getUrl();
        final String biz = HttpUtil.getParamFromUrl(url, "biz");

        final JSONArray intentArray = cardContent.getJSONArray("intent");
        if (CollectionUtil.isEmpty(intentArray)) {
            return null;
        }
        ChatbotRoleEnum chatbotRole = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
        if (chatbotRole == null) {
            return null;
        }
        final String intent = (String) intentArray.get(0);
        String subCommand = cardContent.getString("subcommand");
        switch (intent) {
            case "service_consult":
                if (chatbotRole.getCode().equals("tcm")) {
                    map.put("customText", "您好，我是AI中医，主要针对于您的健康相关问题做解答，订单相关问题烦请咨询店铺客服哦");
                    break;
                }
                logger.error("此客服意图暂时无法处理");
                break;
            case "manual_service":
                final JSONArray personName = cardContent.getJSONArray("person_name");
                if (CollectionUtil.isEmpty(personName)) {
                    return null;
                }
                String role = (String) personName.get(0);
                //分别处理不同流程id下的不同意图
                final String itemIdRoleBiz = getItemId_role_biz(screenItemInfo.getScreenItemId(), role, biz);
                logger.info("RobotManualIntentTextVega -> run | itemId_role:{}", itemIdRoleBiz);
                final String customManualText = getCustomManualText(itemIdRoleBiz);
                logger.info("RobotManualIntentTextVega -> run | customManualText:{}", customManualText);
                map.put("customText", customManualText);
            case "shop_assistant":
                //仅营养师
                if (chatbotRole == ChatbotRoleEnum.NUTRITIONIST_ROBOT && "导购-商品对比".equals(subCommand)) {
                    map.put("customText", "了解您的需求，为您推荐优选营养师服务，您可以点击咨询。");
                }
                break;
            case "symptom_consult":
                if (chatbotRole == ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
                    if ("问诊咨询-效果不佳".equals(subCommand)) {
                        map.put("customText", "我们很重视您的使用体验，以下是为您推荐的优选营养师服务，您可以点击咨询。");
                    }
                }
                if (chatbotRole.getCode().equals("tcm") && "问诊咨询-效果不佳".equals(subCommand)) {
                    map.put("customText", "我们很重视您的使用体验，以下是为您推荐的资深中医服务，您可以点击咨询。");
                }
                break;
            case "product_info_consult":
                if (chatbotRole == ChatbotRoleEnum.NUTRITIONIST_ROBOT && StringUtil.isNotEmpty(subCommand)) {
                    if ("合理用药-药物相互作用".equals(subCommand) || "合理用药-不良反应-处理".equals(subCommand)) {
                        map.put("customText", "了解您的需求，为您推荐优选营养师服务，您可以点击咨询。");
                    }
                    if ("合理用药-有效性-效果不佳".equals(subCommand)) {
                        map.put("customText", "我们很重视您的使用体验，以下是为您推荐的优选营养师服务，您可以点击咨询。");
                    }
                }
                if (chatbotRole.getCode().equals("tcm") && StringUtil.isNotEmpty(subCommand)) {
                    if ("合理用药-不良反应-处理".equals(subCommand)) {
                        map.put("customText", "了解您的需求，为您推荐资深中医服务，您可以点击咨询。");
                    }
                    if ("合理用药-有效性-效果不佳".equals(subCommand)) {
                        map.put("customText", "我们很重视您的使用体验，以下是为您推荐的资深中医服务，您可以点击咨询。");
                    }


                }
                break;
            default:
                break;
        }
        return map;

    }


    private String getItemId_role_biz(Long itemId, String role, String biz) {
        StringBuilder stringBuilder = new StringBuilder();
        if (StringUtil.isBlank(biz)) {
            return stringBuilder.append(itemId).append("_").append(role).toString();
        }
        return stringBuilder.append(itemId).append("_").append(role).append("_").append(biz).toString();
    }


    private String getCustomManualText(String key) {
        if (StringUtil.isBlank(key)) {
            return null;
        }
        switch (key) {
            //148泛场域
            case "148_医生":
            case "148_药师":
                return "您好，我是智能营养师，专门为您解答营养保健品问题，提供专业选购建议。如果您有任何营养方面的问题或需要建议，请随时告诉我，我很乐意为您提供帮助。";
            case "148_营养师":
            case "148_人工":
            case "148_医生_skuDetail":
            case "148_药师_skuDetail":
            case "148_营养师_skuDetail":
            case "148_人工_skuDetail":
            case "148_客服_skuDetail":
            case "148_医生_jdsearch":
            case "148_药师_jdsearch":
            case "148_营养师_jdsearch":
            case "148_人工_jdsearch":
                return "好的，以下是我为您推荐的优选营养师服务，您可以点击咨询呀~";
            case "167_营养师":
            case "167_人工":
            case "167_医生_tcmSkuDetail":
            case "167_药师_tcmSkuDetail":
            case "167_营养师_tcmSkuDetail":
            case "167_人工_tcmSkuDetail":
            case "167_客服_tcmSkuDetail":
            case "167_医生":
            case "167_药师":
                return "好的，以下是我为您推荐的资深中医服务，您可以点击咨询呀~";
            case "148_客服":
            case "148_客服_jdsearch":
            case "167_客服":
                return "您可以拨打以下客服热线寻求帮助，京东健康人工客服：950619，京东人工客服：950618或400-606-5500";
            case "163_医生_qxSkuDetail":
            case "163_药师_qxSkuDetail":
            case "163_营养师_qxSkuDetail":
            case "163_人工_qxSkuDetail":
                return "好嘞，以下是我为您推荐的优选医生服务，您可以点击咨询呀~";
//            case "165_医生":
//                return "好的，请告诉我您哪里不舒服，我将为您推荐合适的医生。";
//            case "165_药师":
//                return "好的，以下是我为您推荐的优选药师服务，您可以点击咨询。";
//            case "165_营养师":
//                return "好的，以下是我为您推荐的优选营养师服务，您可以点击咨询。";
//            case "165_人工":
//            case "165_客服":
//                return "您可以在【我的】页面点击“客户服务”进行咨询，或拨打以下客服热线寻求帮助。\n京东健康人工客服：950619\n京东人工客服：950618或400-606-5500";
            default:
                logger.error("RobotManualIntentTextVega -> getCustomManualText | 此意图暂时无法处理:{}", key);
        }
        return null;
    }


}
