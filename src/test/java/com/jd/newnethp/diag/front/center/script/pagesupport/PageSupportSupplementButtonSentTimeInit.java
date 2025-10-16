package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.MessageSendExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;


/**
 * @author zhangyafeng1
 * @date 2023-04-25 01:34
 */
public class PageSupportSupplementButtonSentTimeInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportSupplementButtonSentTimeInit.class);
    @Autowired
    private MessageSendExportRpc messageSendExportRpc;
    @Override
    public Object run(Binding binding) {
        JSONObject map = new JSONObject();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        //区分一下是没返回还是返回了但是时间已到了
        Long supplementButtonCountDownTime = -1L;
        if(diagInfoDTO != null) {
            //获取消息发送时间
            Long supplementButtonSentTime = messageSendExportRpc.getSupplementButtonSentTime(diagInfoDTO.getPlatformDiagId());
            if (supplementButtonSentTime != null) {
                long nowTime = System.currentTimeMillis();
                supplementButtonCountDownTime = 20 - (nowTime - supplementButtonSentTime)/1000  >= 0 ? 20 - (nowTime - supplementButtonSentTime)/1000 : 0;
            }
        }
        map.put(PageSupportConstant.CONTEXT_PARAM_SUPPLEMENT_BUTTON_COUNT_DOWN_TIME, supplementButtonCountDownTime);
        return map;
    }
}
