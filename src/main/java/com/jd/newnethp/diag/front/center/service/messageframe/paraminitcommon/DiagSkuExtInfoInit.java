package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * diagSkuExtInfo初始化
 *
 * @author chenweixu3
 * @date 2022-12-27 16:27
 */
@Slf4j
@Service
public class DiagSkuExtInfoInit implements MessageDataInit {

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        JSONObject diagSkuExtInfo = null;
        try {
            DoctorServiceInfoClientDTO diagSkuInfo = (DoctorServiceInfoClientDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAG_SKU_INFO_INIT.getKey());
            if (diagSkuInfo != null && StringUtil.isNotBlank(diagSkuInfo.getExtAttr())) {
                diagSkuExtInfo = JsonUtil.parseObject(diagSkuInfo.getExtAttr());
            }
        } catch (DataInitException de) {
            log.error("DiagSkuExtInfoInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("DiagSkuExtInfoInit#initData -> has error", e);
        }
        log.info("DiagSkuExtInfoInit#initData -> diagSkuExtInfo={}", JsonUtil.toJSONString(diagSkuExtInfo));
        return diagSkuExtInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DIAG_SKU_EXT_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DIAG_SKU_EXT_DATA_INIT.getKey();
    }

}