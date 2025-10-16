package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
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
 * 问诊单信息详情（含自定义扩展信息）初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class ParentDiagInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(ParentDiagInfoInit.class);

    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagInfoDTO parentDiagInfo = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("ParentDiagInfoInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (diagInfo.getParentDiagId() != null) {
                logger.debug("ParentDiagInfoInit#initData -> orderServiceRpc.getNethpDiagDetailByDiagId 入参 parentDiagId={}, userPin={}", diagInfo.getParentDiagId(), diagInfo.getUserPin());
                DiagDetailDTO nethpDiagDetailByDiagId = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagInfo.getParentDiagId(), diagInfo.getUserPin());
                logger.debug("ParentDiagInfoInit#initData -> orderServiceRpc.getNethpDiagDetailByDiagId 返回 result={}", JsonUtil.toJSONStringWithDateFormat(nethpDiagDetailByDiagId));
                if (nethpDiagDetailByDiagId != null && nethpDiagDetailByDiagId.getDiagInfoDTO() != null) {
                    parentDiagInfo = nethpDiagDetailByDiagId.getDiagInfoDTO();
                }
            }
        } catch (Exception e) {
            logger.error("ParentDiagInfoInit#initData -> has error", e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
        logger.info("ParentDiagInfoInit#initData -> parentDiagInfo={}", JsonUtil.toJSONString(parentDiagInfo));
        return parentDiagInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_PARENT_DIAG_INFO_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_PARENT_DIAG_INFO_INIT.getKey();
    }

}
