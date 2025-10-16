package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagReplyCommonMsgContent;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.LocaleResource;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;


/**
 * diagReplyCommonMsgContent初始化
 *
 * @author chenweixu3
 * @date 2021-04-26 15:55
 */
@Service
public class DiagReplyCommonMsgContentInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyCommonMsgContentInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagReplyCommonMsgContent diagReplyCommonMsgContent = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyCommonMsgContentInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String sysMsgPatient, sysMsgDoctor;
            int diagDuration;
            Integer replyLimitNumbers = null;
            // 可持续问诊时间 秒转换成天 云dtp和家庭服务包 根据问诊单数据计算
            if (DiagTypeEnum.IMAGE_TEXT_YUN_DTP.getId().equals(diagInfo.getDiagType()) ||
                    DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType()) ||
                    DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagInfo.getDiagType())
            ) {
                diagDuration = (diagInfo.getDiagLimitTimes() == null || diagInfo.getDiagLimitTimes() <= 0) ? 3 : diagInfo.getDiagLimitTimes() / 1440;
            }
            // 普通图文是3天
            else if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(diagInfo.getDiagType()) ||
                    DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(diagInfo.getDiagType()) ||
                    DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(diagInfo.getDiagType())) {
                diagDuration = 3;
            }
            // 其他类型问诊单是1天
            else {
                diagDuration = 1;
            }
            // 兼容新逻辑
            if (diagInfo.getDiagLimitTimes() != null && diagInfo.getDiagLimitTimes() > 0) {
                diagDuration = diagInfo.getDiagLimitTimes() / 1440;
            }
            if (diagInfo.getReplyLimitNumbers() != null && diagInfo.getReplyLimitNumbers() > 0) {
                replyLimitNumbers = diagInfo.getReplyLimitNumbers();
            }
            if (diagDuration < 0) {
                diagDuration = 0;
            }
            sysMsgPatient = String.format(LocaleResource.getI18nMsg("问诊已开始，本次问诊可持续%s天", diagInfo.getLocale()), diagDuration == 0 ? 1 : diagDuration);
            if (StringUtil.isBlank(diagInfo.getGid())) {
                if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(diagInfo.getDiagType()) ||
                        DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(diagInfo.getDiagType()) ||
                        DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(diagInfo.getDiagType())
                ) {
                    sysMsgPatient = LocaleResource.getI18nMsg("问诊已开始，为提升沟通质量，请您尽量详尽的描述你的问题", diagInfo.getLocale());
                }
                if (replyLimitNumbers != null && replyLimitNumbers > 0 && !DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagInfo.getDiagType())) {
                    sysMsgPatient = String.format("医生已接诊。本次问诊只有%s次对话机会，医生回复后1次对话结束，尽量一次性描述完整病情，便于医生解答。", replyLimitNumbers);
                }
            }
            sysMsgDoctor = String.format("您已接诊，本次问诊可持续%s天", diagDuration == 0 ? 1 : diagDuration);
            if (replyLimitNumbers != null && replyLimitNumbers > 0 && !DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagInfo.getDiagType())) {
                sysMsgDoctor = String.format("您已接诊，本次问诊支持%s次对话，医生回复后一次对话结束。请尽量一次回复完整，节约问诊次数。", replyLimitNumbers);
            }
            if (DiagTypeEnum.PHONE.getId().equals(diagInfo.getDiagType())) {
                sysMsgPatient = "问诊已开始";
                sysMsgDoctor = "您已接诊";
            }
            diagReplyCommonMsgContent = new DiagReplyCommonMsgContent();
            diagReplyCommonMsgContent.setSysMsgPatient(sysMsgPatient);
            diagReplyCommonMsgContent.setSysMsgDoctor(sysMsgDoctor);
        } catch (DataInitException de) {
            logger.error("DiagReplyCommonMsgContentInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyCommonMsgContentInit#initData -> has error", e);
        }
        logger.info("DiagReplyCommonMsgContentInit#initData -> diagReplyCommonMsgContent={}", JsonUtil.toJSONString(diagReplyCommonMsgContent));
        return diagReplyCommonMsgContent;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYCOMMONMSGCONTENT_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYCOMMONMSGCONTENT_OF_MESSAGE_DATA_INIT.getKey();
    }

}