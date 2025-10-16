package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

/**
 * @author anyongcong
 * @description: 构建药师文字链入口
 * @date 2025/4/4 16:08
 */
public class BuildPharmacistLineEnterAttachment extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        logger.info("BuildPharmacistLineEnterAttachment -> run | binding:{}", JSON.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String linkText = (String) binding.getVariable("linkText");
        String jumpUrl = (String) binding.getVariable("jumpUrl");

        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        logger.info("BuildPharmacistLineEnterAttachment -> buildPharmacistLineData | bizCode:{}", bizCode);
        if (StringUtil.isEmpty(bizCode) && StringUtil.isEmpty(jumpUrl)) {
            return null;
        }
        if (StringUtil.isEmpty(linkText)) {
            linkText = "问药师";
        }
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isEmpty(jumpUrl)) {
            jsonObject.put("interfaceFlag", "1");
        }
        jsonObject.put("defaultText", "AI回答仅供参考，详细咨询可 ");
        //跳转地址
        //营养师商详入口
        //药师商详、买后必看、复诊续方入口
        jsonObject.put("linkText", linkText);
        //实际链接从接口获取，减少占用咚咚的字符长度数
        jsonObject.put("jumpUrl", jumpUrl);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "DoctorLineEnterCard");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", true);
        logger.info("BuildPharmacistLineEnterAttachment.buildPharmacistLineData | buildPharmacistLineData:{}", JSON.toJSONString(resultAddChat));
        return resultAddChat;
    }



}
