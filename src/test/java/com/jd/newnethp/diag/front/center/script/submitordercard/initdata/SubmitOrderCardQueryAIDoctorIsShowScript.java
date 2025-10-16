package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * AI医生是否展示判断逻辑
 * @author zhangkai317
 * @data 2025年07月29日
 */
public class SubmitOrderCardQueryAIDoctorIsShowScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryAIDoctorIsShowScript.class);

    private static List<String> PLUS_CHANNEL = Lists.newArrayList("Zy_Plus","Plus_Doctorask","PLUS_shfwpay","PLUS_qyhzdpay","PLUS_pay","List_Pet","AIDoc_PLUS");
    @Override
    public Object run(Binding binding) {

        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam submitOrdersCardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        logger.info("SubmitOrderCardQueryAIDoctorIsShowScript-run:{}", JsonUtil.toJSONString(submitOrdersCardParam));
        Map<String,Object> extendedParam = submitOrdersCardParam.getExtendedParam();
        Boolean isPlusChannel = false;
        Boolean isHarmonyos = false;
        Boolean isOut = false;
        Map<String,Object> result = Maps.newConcurrentMap();
        if(Objects.nonNull(extendedParam)){

            String hyEnry = (String) extendedParam.get("hy_entry");
            if(PLUS_CHANNEL.contains(hyEnry)){
                isPlusChannel = true;
            }
            // 外投的不展示AI医生大为
            if(StringUtil.isNotBlank(hyEnry)){
                if(hyEnry.startsWith("Wechat_Askquick") || hyEnry.startsWith("WechatSearch_Zy") ||
                        hyEnry.startsWith("Baidu_SearchSkin") || hyEnry.startsWith("Baidu_SearchTCM") ||
                        hyEnry.startsWith("Baidu_SearchMental") || hyEnry.startsWith("wangmeng") || hyEnry.startsWith("UC_SearchSkin")){
                    isOut = true;
                }
            }
            String systemId = (String) extendedParam.get("systemId");
            if(Objects.equals(systemId,"harmonyos")){
                isHarmonyos = true;
            }
        }
        if(isPlusChannel || isHarmonyos || isOut){
            result.put("isShowAIDoctor",Boolean.FALSE);
        }else{
            result.put("isShowAIDoctor",Boolean.TRUE);
        }
        return result;
    }

}
