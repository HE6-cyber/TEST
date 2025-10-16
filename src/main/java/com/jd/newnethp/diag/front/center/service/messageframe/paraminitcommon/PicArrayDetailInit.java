package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.PicInfoDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * picArrayDetail初始化
 *
 * @author chenweixu3
 * @date 2021-08-12 12:19
 */
@Service
public class PicArrayDetailInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(PicArrayDetailInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        PicInfoDTO[] picArrayDetail = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("PicArrayDetailInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (!CollectionUtils.isEmpty(diagInfo.getPicInfos())) {
                picArrayDetail = diagInfo.getPicInfos().toArray(new PicInfoDTO[0]);
            }
        } catch (DataInitException de) {
            logger.error("PicArrayDetailInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("PicArrayDetailInit#initData -> has error", e);
        }
        logger.info("PicArrayDetailInit#initData -> picArrayDetail={}", Arrays.toString(picArrayDetail));
        return picArrayDetail;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_PICARRAYDETAIL_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_PICARRAYDETAIL_OF_MESSAGE_DATA_INIT.getKey();
    }

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("dog");
        list.add("cat");
        list.add("cow");
        String[] animals = list.toArray(new String[0]);
        for (String animal : animals) {
            System.out.println(animal);
        }
    }

}