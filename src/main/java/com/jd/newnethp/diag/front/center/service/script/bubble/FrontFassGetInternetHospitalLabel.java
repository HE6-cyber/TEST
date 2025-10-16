package com.jd.newnethp.diag.front.center.service.script.bubble;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CommonCacheUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.IconBubbleService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.DiagnoseBubble;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 看病买药的页面 身份标识
 * @author pengdeman
 */
public class FrontFassGetInternetHospitalLabel extends SingletonScript {

    private String bubbleCacheKey = "InternetHospitalBubble_%s";

    @Autowired
    private IconBubbleService iconBubbleService;
    @Autowired
    private CommonCacheUtil commonCacheUtil;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        DiagnoseBubble diagnoseBubble = new DiagnoseBubble();
        diagnoseBubble.setBubbleType(0);
        Boolean degradationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.INTERNET_HOSPITAL_LABBLE_DEGRADATION_SWITCH, false);
        if (degradationSwitch || Objects.isNull(binding.getVariable("pin"))) {
            return JsonUtil.parseObject(JsonUtil.toJSONString(diagnoseBubble), Map.class);
        }
        String userPin = binding.getVariable("pin").toString();
        String cacheKey = String.format(bubbleCacheKey, userPin);
        diagnoseBubble = commonCacheUtil.getCache(() -> iconBubbleService.getDiagnoseBubble(userPin, "getInternetHospitalLabel"), cacheKey, DiagnoseBubble.class,1);
        logger.info("FrontFassGetInternetHospitalLabel-》pin:{},result:{}",userPin, JsonUtil.toJSONString(diagnoseBubble));
        return JsonUtil.parseObject(JsonUtil.toJSONString(diagnoseBubble), Map.class);
    }
}
