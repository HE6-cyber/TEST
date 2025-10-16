package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 问诊单扩展字段faas实现
 *
 * @author buminghui
 * @date 2023-5-18 16:27
 */

@Service
public class DiagCommonExtInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagCommonExtInfoInit.class);

    @Resource
    private VegaService vegaService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        JSONObject diagExtInfo = new JSONObject();
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            // 扩展数据增加faas
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("diagInfo", diagInfo);
            scriptParam.put("diagExtInfo", diagExtInfo);
            vegaService.executeScript("DiagMessageCommonExt", scriptParam);

        } catch (Throwable e) {
            logger.error("DiagCommonExtInfoInit#initData -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR,String.format("execute fass scriptDiagMessageCommonExt error, logId=%s, error info=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));

        }
        logger.info("DiagCommonExtInfoInit#initData -> diagExtInfo={}", JsonUtil.toJSONString(diagExtInfo));
        return diagExtInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DIAG_EXT_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DIAG_EXT_DATA_INIT.getKey();
    }

}