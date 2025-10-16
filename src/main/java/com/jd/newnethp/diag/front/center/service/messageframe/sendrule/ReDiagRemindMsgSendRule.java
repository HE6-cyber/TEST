package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.CustomerTagEnum;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 复诊提醒，判断逻辑
 *
 * @author liujiangshan1
 * @date 2021-11-03 14:18
 */
@Component("reDiagRemindMsgSendRule")
public class ReDiagRemindMsgSendRule extends AbstractSendMsgRule{
    /**
     * 打印日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (messageDataMap == null) {
            logger.warn("ReDiagRemindMsgSendRule#executing -> 订单信息为空，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信");
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        logger.debug("ReDiagRemindMsgSendRule#executing -> 上下文获取 diagInfoTransferDTO={}", JsonUtil.toJSONString(diagInfoTransferDTO));
        if (null == diagInfoTransferDTO) {
            logger.error("ReDiagRemindMsgSendRule#executing -> 上下文中不存在问诊单信息，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信");
            return false;
        }
        if(whetherHealthProductsOrder(diagInfoTransferDTO) || whetherWuhanFastDiag(diagInfoTransferDTO)
        || whetherOverseasDiag(diagInfoTransferDTO) || whetherShuanghuanglianFastDiag(diagInfoTransferDTO)
        || whetherWuhanTextDiag(diagInfoTransferDTO)){
            return false;
        }
        return true;
    }

    /**
     * Method whetherHealthProductsOrder
     * 是否保健品咨询订单
     *
     * @param diagInfoDTO of type DiagInfoDTO
     * @return boolean
     */
    public static boolean whetherHealthProductsOrder(DiagInfoTransferDTO diagInfoDTO) {
        if(diagInfoDTO == null || StringUtil.isEmpty(diagInfoDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
        }

        if(innerBusinessData != null && BusinessSceneEnum.HEALTH.getType().equals(innerBusinessData.getBusinessScene())){
            return true;
        }
        return false;
    }

    /**
     * @param diagInfoDTO
     * @return boolean
     */
    public static boolean whetherWuhanFastDiag(DiagInfoTransferDTO diagInfoDTO) {
        if(diagInfoDTO == null || StringUtil.isEmpty(diagInfoDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
        }
        if(innerBusinessData != null && BusinessSceneEnum.FEVER_FREE.getType().equals(innerBusinessData.getBusinessScene())){
            return true;
        }
        return false;
    }

    /**
     * Method whetherOverseasDiag
     * 是否海外订单
     *
     * @param diagInfoDTO of type DiagInfoDTO
     * @return boolean
     */
    public static boolean whetherOverseasDiag(DiagInfoTransferDTO diagInfoDTO) {
        if(diagInfoDTO == null || StringUtil.isEmpty(diagInfoDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
        }
        if(innerBusinessData != null && innerBusinessData.getCustomerTags() != null &&
                innerBusinessData.getCustomerTags().contains(CustomerTagEnum.OVERSEA.getTagType())){
            return true;
        }
        return false;
    }

    /**
     * @param diagInfoDTO
     * @return boolean
     */
    public static boolean whetherShuanghuanglianFastDiag(DiagInfoTransferDTO diagInfoDTO) {
        if(diagInfoDTO == null || StringUtil.isEmpty(diagInfoDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
        }
        if(innerBusinessData != null && BusinessSceneEnum.SHL.getType().equals(innerBusinessData.getBusinessScene())){
            return true;
        }
        return false;
    }

    /**
     * @param diagInfoDTO
     * @return boolean
     */
    public static boolean whetherWuhanTextDiag(DiagInfoTransferDTO diagInfoDTO) {
        if(diagInfoDTO == null) {
            return false;
        }
        try {
            if (diagInfoDTO.getOrderSum().compareTo(BigDecimal.ZERO) == 0) {
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }
}
