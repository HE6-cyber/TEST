package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.nethp.doctor.side.front.export.gdiag.service.jsf.NethpGdiagInfoExportService;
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
 * consultationInfoDTO初始化
 *
 * @author chenweixu3
 * @date 2021-04-27 18:27
 */
@Service
public class ConsultationInfoDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(ConsultationInfoDTOInit.class);

    @Autowired
    private NethpGdiagInfoExportService nethpGdiagInfoExportService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        ConsultationInfoDTO consultationInfoDTO = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("ConsultationInfoDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (diagInfo.getGdiagId() != null && StringUtil.isNotBlank(diagInfo.getGdiagReceptionDoctorPin())) {
                consultationInfoDTO = getConsultationDetail(diagInfo.getGdiagReceptionDoctorPin(), diagInfo.getGdiagId());
            }
        } catch (DataInitException de) {
            logger.error("ConsultationInfoDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("ConsultationInfoDTOInit#initData -> has error", e);
        }
        logger.info("ConsultationInfoDTOInit#initData -> consultationInfoDTO={}", JsonUtil.toJSONString(consultationInfoDTO));
        return consultationInfoDTO;
    }

    public ConsultationInfoDTO getConsultationDetail(String pin, Long GDiagId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.ConsultationInfoDTOInit_getConsultationDetail");
        logger.debug("ConsultationInfoDTOInit#getConsultationDetail -> pin:{}, GDiagId:{}", pin, GDiagId);
        JsfResult<ConsultationInfoDTO> jsfResult;
        try {
            jsfResult = nethpGdiagInfoExportService.getConsultationDetail(pin, GDiagId);
            logger.debug("ConsultationInfoDTOInit#getConsultationDetail -> rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null || !jsfResult.isSuccess() || jsfResult.getData() == null) {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.nethp.doctor.side.front.export.gdiag.service.jsf.NethpGdiagInfoExportService.getConsultationDetail 返回错误");
            }
            return jsfResult.getData();
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("GDiagInfoRemoteServiceImpl-->getConsultationDetail,cause error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.nethp.doctor.side.front.export.gdiag.service.jsf.NethpGdiagInfoExportService.getConsultationDetail 调用错误");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_CONSULTATIONINFODTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_CONSULTATIONINFODTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}