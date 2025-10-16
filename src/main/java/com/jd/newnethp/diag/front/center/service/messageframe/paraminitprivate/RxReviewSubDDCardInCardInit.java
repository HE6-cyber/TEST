package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * rxReviewSubDDCardInCard初始化
 *
 * @author chenweixu3
 * @date 2022-12-2 18:27
 */
@Slf4j
@Service
public class RxReviewSubDDCardInCardInit implements MessageDataInit {

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Boolean rxReviewSubDDCardInCard = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                log.info("RxReviewSubDDCardInCardInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            rxReviewSubDDCardInCard = afterPreDiagorderService.judgePrescriptionClinicShow(diagInfo.getUserPin(), diagInfo.getDoctorId());
        } catch (DataInitException de) {
            log.error("RxReviewSubDDCardInCardInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("RxReviewSubDDCardInCardInit#initData -> has error", e);
        }
        log.info("RxReviewSubDDCardInCardInit#initData -> rxReviewSubDDCardInCard={}", rxReviewSubDDCardInCard);
        return rxReviewSubDDCardInCard;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.RX_REVIEW_SUB_DD_CARD_IN_CARD_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.RX_REVIEW_SUB_DD_CARD_IN_CARD_INIT.getKey();
    }

}