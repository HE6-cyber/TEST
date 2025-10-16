package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * picArray初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class PicArrayInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(PicArrayInit.class);

    private static final String spliter = ",";

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String[] picArray = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("PicArrayInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (StringUtil.isNotBlank(diagInfo.getDiseasePic())) {
                if (StringUtil.split(diagInfo.getDiseasePic(), spliter).length > 0) {
                    picArray = StringUtil.split(diagInfo.getDiseasePic(), spliter);
                }
            }
        } catch (DataInitException de) {
            logger.error("PicArrayInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("PicArrayInit#initData -> has error", e);
        }
        logger.info("PicArrayInit#initData -> picArray={}", Arrays.toString(picArray));
        return picArray;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_PICARRAY_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_PICARRAY_OF_MESSAGE_DATA_INIT.getKey();
    }

    public static void main(String[] args) {
        String[] a = new String[]{"a","b"};
        String aa = JsonUtil.toJSONString(a);
        List<String> jsonObjects = JsonUtil.parseArray(aa, String.class);
        System.out.println(jsonObjects.get(0));
        System.out.println(aa.split(",")[0]);
    }

}