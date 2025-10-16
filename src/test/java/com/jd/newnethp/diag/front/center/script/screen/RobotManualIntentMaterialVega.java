package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lijinzhao6
 * @description: 机器人人工意图处理
 * @date 2024/9/4 16:35
 */
public class RobotManualIntentMaterialVega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotManualIntentMaterialVega -> run:{}", JsonUtil.toJSONString(binding));

        if (!binding.hasVariable("streamChatId")) {
            logger.error("RobotManualIntentMaterialVega streamChatId is null");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        String streamChatId = (String) binding.getVariable("streamChatId");

        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("RobotManualIntentMaterialVega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        final String url = screenItemInfo.getUrl();
        final String biz = HttpUtil.getParamFromUrl(url, "biz");

        if (!binding.hasVariable("attachmentItem")) {
            logger.error("RobotManualIntentMaterialVega cardContent is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject attachmentItem = (JSONObject) binding.getVariable("attachmentItem");

        final JSONArray personName = attachmentItem.getJSONArray("person_name");
        if (CollectionUtil.isEmpty(personName)) {
            return null;
        }
        String role = (String) personName.get(0);
        //分别处理不同流程id下的不同意图
        final String itemIdRoleBiz = getItemId_role_biz(screenItemInfo.getScreenItemId(), role, biz);
        logger.info("RobotManualIntentMaterialVega -> run | itemId_role:{}", itemIdRoleBiz);
        String chiefComplaint = null;
        if (binding.hasVariable("chiefComplaint")) {
            chiefComplaint = (String) binding.getVariable("chiefComplaint");
        }
        return processItemIdRole(itemIdRoleBiz, screenItemInfo, streamChatId, chiefComplaint);

    }

    private String getItemId_role_biz(Long itemId, String role, String biz) {
        logger.info("RobotManualIntentMaterialVega -> getItemId_role_biz | itemId:{},role:{},biz:{}", itemId, role, biz);
        StringBuilder stringBuilder = new StringBuilder();
        if (StringUtil.isBlank(biz)) {
            return stringBuilder.append(itemId).append("_").append(role).toString();
        }
        return stringBuilder.append(itemId).append("_").append(role).append("_").append(biz).toString();
    }


    private Object processItemIdRole(String key, ScreenItemInfo screenItemInfo, String streamChatId, String chiefComplaint) {
        if (StringUtil.isBlank(key)) {
            return null;
        }
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        Map<String, Object> cardParams = new HashMap<>();
        cardParams.put("streamChatId", streamChatId);
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            cardParams.put("chief_complaint", chiefComplaint);
        }
        checkParam.put("cardParams", cardParams);
        switch (key) {
            //148泛场域
            case "148_医生":
                break;
            case "148_药师":
                break;
            case "148_客服":
                break;
            //148商详
            case "148_人工":
            case "148_营养师":
            case "148_医生_skuDetail":
            case "148_药师_skuDetail":
            case "148_营养师_skuDetail":
            case "148_人工_skuDetail":
            case "148_客服_skuDetail":
                //148主搜
            case "148_医生_jdsearch":
            case "148_药师_jdsearch":
            case "148_营养师_jdsearch":
            case "148_人工_jdsearch":
                checkParam.put("cardType", "1");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "148_客服_jdsearch":
                //不推
                break;
            case "163_医生_qxSkuDetail":
            case "163_药师_qxSkuDetail":
            case "163_营养师_qxSkuDetail":
            case "163_人工_qxSkuDetail":
                checkParam.put("cardType", "2");
                logger.info("RobotManualIntentMaterialVega -> processItemIdRole | checkParam:{}", JsonUtil.toJSONString(checkParam));
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));

            case "165_营养师":
            case "165_营养师_inquiryGuide_default":
            case "165_营养师_jdMessageList":
                checkParam.put("cardType", "4");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "165_药师":
            case "165_药师_inquiryGuide_default":
            case "165_药师_jdMessageList":
                checkParam.put("cardType", "3");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "170_医生":
            case "170_医生_jdMessageList":
            case "170_医生_SymptomDrug":
            case "170_医生_drugdetail":
                checkParam.put("cardType", "5");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "167_中医_tcmSkuDetail":
            case "167_人工_tcmSkuDetail":
            case "167_医生_tcmSkuDetail":
            case "167_营养师_tcmSkuDetail":
            case "167_药师_tcmSkuDetail":
            case "167_客服_tcmSkuDetail":
                checkParam.put("cardType", "6");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "168_医生_qxSkuDetail":
            case "168_人工_qxSkuDetail":
                checkParam.put("cardType", "7");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "168_药师_qxSkuDetail":
                checkParam.put("cardType", "7");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "168_营养师_qxSkuDetail":
                checkParam.put("cardType", "7");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "168_医生_qxQuery":
            case "168_药师_qxQuery":
            case "168_营养师_qxQuery":
            case "168_人工_qxQuery":
            case "168_医生_noQuery":
            case "168_医生":
            case "168_人工":
            case "168_营养师":
            case "168_药师_noQuery":
            case "168_营养师_noQuery":
            case "168_人工_noQuery":
            case "168_医生_jdMessageList":
            case "168_药师_jdMessageList":
            case "168_营养师_jdMessageList":
            case "168_人工_jdMessageList":
                checkParam.put("cardType", "9");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "169_药师_kbmyPopUpContent":
            case "169_药师_kbmySendContent":
            case "169_药师":
            case "174_药师_kbmyPopUpContent":
            case "174_药师_kbmySendContent":
            case "174_药师":
            case "174_药师_HYJump":
            case "174_药师_DJJump":
            case "174_药师_HY":
            case "174_药师_HYTask":
            case "174_药师_jdMessageList":
            case "174_药师_OSD":
                checkParam.put("cardType", "3");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "170_药师":
            case "170_药师_SymptomDrug":
            case "170_药师_jdMessageList":
            case "170_药师_drugdetail":
                checkParam.put("cardType", "8");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "169_营养师_kbmyPopUpContent":
            case "169_营养师_kbmySendContent":
            case "169_营养师":
            case "174_营养师_kbmyPopUpContent":
            case "174_营养师_kbmySendContent":
            case "174_营养师_HYJump":
            case "174_营养师_DJJump":
            case "174_营养师_HY":
            case "174_营养师_HYTask":
            case "174_营养师_jdMessageList":
            case "174_营养师_OSD":
            case "174_营养师":
                checkParam.put("cardType", "4");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "177_药师":
                checkParam.put("cardType", "1773");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "177_医生":
                checkParam.put("cardType", "1772");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            case "177_营养师":
                checkParam.put("cardType", "1771");
                return fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
            default:
                logger.error("RobotManualIntentMaterialVega -> processItemIdRole | 此意图暂时无法处理:{}", key);
        }
        return null;
    }

}
