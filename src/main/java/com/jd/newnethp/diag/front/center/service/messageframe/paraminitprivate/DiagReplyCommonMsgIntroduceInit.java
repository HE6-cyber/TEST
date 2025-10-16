package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.ScaleInfoReadExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * diagReplyCommonMsgIntroduce初始化
 *
 * @author chenweixu3
 * @date 2021-04-26 19:55
 */
@Service
public class DiagReplyCommonMsgIntroduceInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyCommonMsgIntroduceInit.class);

    @Autowired
    private ScaleInfoReadExportService scaleInfoReadExportService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        SurveyScaleIntroduceDTO diagReplyCommonMsgIntroduce = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyCommonMsgIntroduceInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            diagReplyCommonMsgIntroduce = queryScaleIntroduceByToolId(diagInfo.getDiagToolId(), diagInfo.getDiagTicketId());
        } catch (DataInitException de) {
            logger.error("DiagReplyCommonMsgIntroduceInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyCommonMsgIntroduceInit#initData -> has error", e);
        }
        logger.info("DiagReplyCommonMsgIntroduceInit#initData -> diagReplyCommonMsgIntroduce={}", JsonUtil.toJSONString(diagReplyCommonMsgIntroduce));
        return diagReplyCommonMsgIntroduce;
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.initparamimpl.DiagReplyCommonMsgIntroduceInit.queryScaleIntroduceByToolId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyScaleIntroduceDTO queryScaleIntroduceByToolId(Long toolId, Long ticketId) {
        logger.info("DiagReplyCommonMsgIntroduceInit#queryScaleIntroduceByToolId -> toolId:{}, ticketId:{}", toolId, ticketId);
        if (toolId == null) {
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyCommonMsgIntroduceInit.queryScaleIntroduceByToolId");
        try {
            JsfResult<SurveyScaleIntroduceDTO> introduce = scaleInfoReadExportService.queryScaleIntroduceByToolId(toolId, ticketId);
            logger.info("DiagReplyCommonMsgIntroduceInit#queryScaleIntroduceByToolId -> rpc result:{}", JsonUtil.toJSONString(introduce));
            if (introduce != null && BusinessErrorCode.SUCCESS.getCode().equals(introduce.getCode())) {
                return introduce.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplyCommonMsgIntroduceInit#queryScaleIntroduceByToolId -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.JSF_CALL_ERROR, "call scaleInfoReadExportService.queryScaleIntroduceByToolId error");
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYCOMMONMSGINTRODUCE_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYCOMMONMSGINTRODUCE_OF_MESSAGE_DATA_INIT.getKey();
    }

}