package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * @author lijinzhao6
 * @description: 构建医生文字链入口
 * @date 2025/4/4 16:08
 */
public class BuildDoctorLineEnterAttachment extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private static final List<String> BIZ_LIST = Arrays.asList(
            ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode(),
            ChatbotUrlBizEnum.PAGE_DRUG_DRUGDETAIL.getCode(),
            ChatbotUrlBizEnum.PAGE_DRUG_COMPREHENSIVE.getCode(),
            ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode()
    );

    @Override
    public Object run(Binding binding) {
        logger.info("BuildDoctorLineEnterAttachment -> run | binding:{}", JSON.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        return buildDoctorLineData(screenItemInfo);
    }


    private JSONObject buildDoctorLineData(ScreenItemInfo screenItemInfo) {
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        logger.info("BuildDoctorLineEnterAttachment -> buildDoctorLineData | bizCode:{}", bizCode);
        if (StringUtil.isEmpty(bizCode)) {
            return null;
        }
        if (!BIZ_LIST.contains(bizCode)) {
            return null;
        }
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String lastSkuId = jimRedisService.get(skuRedisKey);
        logger.info("BuildDoctorLineEnterAttachment -> buildDoctorLineData | lastSkuId:{}", lastSkuId);
        if (StringUtil.isBlank(lastSkuId)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("interfaceFlag", "1");
        jsonObject.put("defaultText", "AI回答仅供参考，详细咨询可 ");
        //跳转地址
        //营养师商详入口
        if (bizCode.equals("skuDetail")) {
            jsonObject.put("linkText", "问人工营养师");
        } else if (bizCode.equals("qxSkuDetail")) {
            jsonObject.put("linkText", "问医生");
        } else {
            //药师商详、买后必看、复诊续方入口
            jsonObject.put("linkText", "问人工药师");
        }
        //实际链接从接口获取，减少占用咚咚的字符长度数
        String jump_url = "";
        jsonObject.put("jumpUrl", jump_url);
        logger.info("BuildDoctorLineEnterAttachment.buildDoctorLineData | buildDoctorLineData:{}", JSON.toJSONString(jsonObject));
        return jsonObject;
    }

}
