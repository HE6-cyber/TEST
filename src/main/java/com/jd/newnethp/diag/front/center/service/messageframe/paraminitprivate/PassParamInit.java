package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 复诊提醒参数
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class PassParamInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(PassParamInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> param= sendMessageData.getParam();
            Object obj=param.get(MessageConstants.MSG_PARAM_DIAG_EVENT);
            if(obj == null){
                return new Object();
            }
            NethpDiagEventParam eventParam= (NethpDiagEventParam) obj;
            String passParam=eventParam.getPassParam();
            if(StringUtil.isBlank(passParam)){
                return new Object();
            }
            JSONObject result=JsonUtil.parseObject(passParam);
            logger.info("PassParamInit_result:{}",result);
            return result;
        } catch (Exception de) {
            logger.error("PassParamInit#initData -> has error", de);
            return new Object();
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PASS_PARAM_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PASS_PARAM_INIT.getKey();
    }

}