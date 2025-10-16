package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * AI意图识别
 *
 */
@Service
public class IntentIdentificationInit implements MessageDataInit {
    private static final Logger log = LoggerFactory.getLogger(IntentIdentificationInit.class);

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 灰度
     */
    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Resource
    private GrayscaleService grayscaleService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Map result = new HashMap();
        try{
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            Map<String, Object> param = new HashMap<>();
            param.put("userPin", diagInfo.getUserPin());
            param.put("sourceCode", 1);
            param.put("diseaseDesc", diagInfo.getDiseaseDesc());
            param.put("sceneCode", "psychologyIntent");
            result = intentIdentificationExportRpc.intentIdentification(param);
        } catch (Throwable t){
            log.error("IntentIdentificationInit -> initData error.", t);
        }
        return result;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PSYCHOLOGY_INTENT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PSYCHOLOGY_INTENT.getKey();
    }

}