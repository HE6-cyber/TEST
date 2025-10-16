package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *FrontFassQueryItemByItemIdFass
 * 查询答卷跳转地址
 */
public class QueryItemByItemIdFass extends SingletonScript {


    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "yanfa03_online", token = "authorization9527")
    private JsfActuatorProxy jsfActuatorProxy;

    public static String surveyMethodName = "queryItemByItemId";


    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = new JSONObject(variables);
        Long itemId = param.getLong("itemId");
        Long diagId = param.getLong("diagId");
        String userPin = param.getString("pin");
        if(diagId == null || itemId == null || StringUtil.isBlank(userPin)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
        if(diagInfoDTO == null || !Objects.equals(diagInfoDTO.getUserPin(), userPin)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String[] itemParameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemQueryParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        Map paramMap = new HashMap();
        paramMap.put("itemId",itemId);
        paramMap.put("tenantType",diagInfoDTO.getTenantType());
        Map buildClientInfo = buildClientInfo();
        Object[] itemArgs = new Object[2];
        itemArgs[0] = paramMap;
        itemArgs[1] = buildClientInfo;
        logger.info("QueryItemByItemIdFass->run,itemArgs={}", JsonUtil.toJSONString(itemArgs));
        Object itemJsfResultObj = jsfActuatorProxy.generalizationInvoke(surveyMethodName, itemParameterTypes, itemArgs);
        logger.info("QueryItemByItemIdFass->run,itemJsfResultObj={}", JsonUtil.toJSONString(itemJsfResultObj));
        Map result = new HashMap();
        if (Objects.nonNull(itemJsfResultObj)) {
            JSONObject surveyItem = JsonUtil.parseObject(JsonUtil.toJSONString(itemJsfResultObj));
            JSONObject item = surveyItem.getJSONObject("data");
            if(item != null) {
                String answerUrl = item.getString("jumpUrl");
                String returnUrl = "https://im.healthjd.com/im/?diagId=" + diagInfoDTO.getPlatformDiagId();
                try {
                    returnUrl = URLEncoder.encode(returnUrl, "UTF-8");
                } catch (Throwable e) {
                    logger.error("量表链接转换异常");
                }
                //String buttonUrl = answerUrl + "&ReturnUrl=" + returnUrl;
                String buttonUrl = answerUrl + "&ReturnUrl=-1";
                result.put("buttonUrl", buttonUrl);
            }
        }
        return result;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "QueryItemByItemIdFass");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }
}
