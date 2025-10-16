package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description:  问诊单被医生取消且患者离线 给用户发送短信提醒
 *                订单场景值：297、347、348
 *                问诊渠道（channel）=2、3；2-手机；3-M站
 * @Author:liuliangliang1
 * @date:2022/9/7 16:16
 */
@Component("diagCancelWhenUserOfflinePushMessageRule")
public class DiagCancelWhenUserOfflinePushMessageRule extends AbstractSendMsgRule{

    @Autowired
    private DongDongMessageExport dongDongMessageExport;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("DiagCancelWhenUserOfflinePushMessageRule#executing -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            //获取问诊单信息
//            DiagDetailDTO diagDetailDTO = getDiagDetail(diagInfo.getPlatformDiagId());
//            DiagExtendsInfoDTO diagExtendsInfoDTO = diagInfo.getDiagExtendsInfoDTO();
//            DiagInfoDTO diagInfoDTO = diagInfo.getDiagInfoDTO();
            logger.info("DiagCancelWhenUserOfflinePushMessageRule#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
            //如果问诊单取消原因是不是医生取消  不发送短信
            //如果不是被医生取消  不发送
            List<Integer> cancelCodeList = getCancelCodeList();
            if (!cancelCodeList.contains(diagInfo.getCancelCode())) {
                logger.info("DiagCancelWhenUserOfflinePushMessageRule#executing -> 订单不是被医生取消 不发送消息");
                return false;
            }
            //如果用户在线 不发送短信
            if (whetherOnline(diagInfo.getUserPin())) {
                logger.info("DiagCancelWhenUserOfflinePushMessageRule#executing -> 用户在线, 取消本次消息发送, diagId={}", diagInfo.getPlatformDiagId());
                return false;
            }
        } catch (DataInitException de) {
            logger.error("DiagCancelWhenUserOfflinePushMessageRule#executing -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DiagCancelWhenUserOfflinePushMessageRule#executing -> has error", e);
        }
        logger.info("DiagCancelWhenUserOfflinePushMessageRule#executing -> pass");
        return true;
    }


    private boolean whetherOnline(String userPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.NPSLastTenMinutesSendRule.whetherOnline");
        boolean result = false;
        logger.info("DiagCancelWhenUserOfflinePushMessageRule#whetherOnline -> userPin:{}", userPin);
        try {
            Result<Boolean> jsfResult = dongDongMessageExport.whetherOnline(RxClientUtil.getRxClientDTO(null), userPin, "PATIENT");
            logger.info("DiagCancelWhenUserOfflinePushMessageRule#whetherOnline -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                result = jsfResult.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DiagCancelWhenUserOfflinePushMessageRule#whetherOnline -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }


    //获取允许发送的问诊单场景值集合
    private List<Integer> getCancelCodeList(){
        List<Integer> cancelCodeList = new ArrayList<>();
        cancelCodeList.add(CancelCodeEnum.REJECT_DIAG.getCancelCode());
        cancelCodeList.add(CancelCodeEnum.BACK_DIAG.getCancelCode());
        return cancelCodeList;
    }


}
