package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.doctor.center.export.core.service.baseinfo.DoctorBaseInfoExport;
import com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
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

import javax.annotation.Resource;

/**
 * doctorInfo初始化
 * 【注】如只需要医生基本信息，请使用 DoctorBaseInfoClientDTOInit
 * @author chenweixu3
 * @date 2021-04-19 18:27
 */
@Service
@Deprecated
public class DoctorInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorInfoInit.class);

    @Autowired
    private DoctorBaseInfoExport doctorBaseInfo;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.doctorBaseInfo.getDoctorBaseInfo");
        DoctorInfoDTO doctorInfo = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DoctorInfoInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            RxClientDTO rxClientDTO = new RxClientDTO();
            String appName = FrontConstant.JDOS_APP_NAME;
            String serverIp = IpUtil.getInet4AddressNoException();
            rxClientDTO.setServerIp(serverIp);
            rxClientDTO.setClient(appName);
            String doctorPin = diagInfo.getDoctorPin();
            Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.MSG_SWITCH_DOCTORINFO,true);
            if(flag){
                logger.debug("DoctorInfoInit#getDoctorBaseInfo -> 入参 rxClientDTO={}, doctorPin={}", JsonUtil.toJSONString(rxClientDTO), doctorPin);
                Result<DoctorInfoDTO> result = doctorBaseInfo.getDoctorBaseInfo(rxClientDTO, doctorPin);
                logger.debug("DoctorInfoInit#getDoctorBaseInfo -> 返回 result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                    doctorInfo = result.getData();
                }
            }
        } catch (DataInitException de) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DoctorInfoInit#initData -> has error", e);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("DoctorInfoInit#initData -> doctorInfo={}", JsonUtil.toJSONString(doctorInfo));
        return doctorInfo;
    }



    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORINFO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORINFO_OF_MESSAGE_DATA_INIT.getKey();
    }

}