package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.param.QuerySaveRxParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 复诊续方催医生开方系统延时消息发送规则
 *
 * @author chenweixu3
 * @date 2023-2-23 5:35 PM
 */
@Slf4j
@Component("urgeDocRxDelaySendRule")
public class UrgeDocRxDelaySendRule extends AbstractSendMsgRule {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        // 获取上下文中的问诊单信息
        if (Objects.isNull(messageDataMap)) {
            log.warn("UrgeDocRxDelaySendRule#executing -> messageDataMap为空");
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        log.debug("UrgeDocRxDelaySendRule#executing -> 上下文获取 diagInfoTransferDTO={}", JsonUtil.toJSONString(diagInfoTransferDTO));
        if (Objects.isNull(diagInfoTransferDTO)) {
            log.warn("UrgeDocRxDelaySendRule#executing -> 上下文中不存在问诊单信息");
            return false;
        }
        // 判断是否符合场景值要求
        if (!duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.URGE_DOC_RX_DELAY_MSG_SCENT_LIST, diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene() + "")) {
            return false;
        }
        // 判断问诊单是否已开方
        QuerySaveRxParam querySaveRxParam = new QuerySaveRxParam();
        querySaveRxParam.setDiagId(diagInfoTransferDTO.getPlatformDiagId());
        querySaveRxParam.setDoctorPin(StringUtil.isNotBlank(diagInfoTransferDTO.getReceptionDoctorPin()) ? diagInfoTransferDTO.getReceptionDoctorPin() : diagInfoTransferDTO.getDoctorPin());
        Boolean isOpenRx = rxCenterDoctorExportServiceRpc.querySaveRxInfoByDiagId(querySaveRxParam);
        if (Objects.equals(Boolean.TRUE, isOpenRx)) {
            return false;
        }
        return true;
    }

}