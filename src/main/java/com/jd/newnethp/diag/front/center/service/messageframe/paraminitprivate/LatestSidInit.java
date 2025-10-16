package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantDataAccessScope;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DrugCommodityInfoInnerData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * LatestSidInit,获取问诊单最近的会话id
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class LatestSidInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(LatestSidInit.class);
    /**
     * 会话查询
     */
    @Autowired
    private ReportExportRpc reportExportRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.error("InnerBusinessDataInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String latestSid = reportExportRpc.getLatestSid(diagInfo.getDoctorPin(),diagInfo.getPatientId());
            return latestSid;
        } catch (Exception de) {
            logger.error("InnerBusinessDataInit#initData -> has error", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.LATEST_SID_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.LATEST_SID_INIT.getKey();
    }

}