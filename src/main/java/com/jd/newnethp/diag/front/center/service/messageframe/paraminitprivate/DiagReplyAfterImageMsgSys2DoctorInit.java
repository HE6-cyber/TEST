package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.PropertyInfoDTO;
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfAppIdEnum;
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfSceneEnum;
import com.jd.newnethp.diag.doctor.center.export.core.param.PropertyConfParam;
import com.jd.newnethp.diag.doctor.center.export.core.service.NhdPropertyExport;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * diagReplyAfterImageMsgSys2Doctor初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class DiagReplyAfterImageMsgSys2DoctorInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyAfterImageMsgSys2DoctorInit.class);

    @Autowired
    private NhdPropertyExport nhdPropertyExport;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String diagReplyAfterImageMsgSys2Doctor = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyAfterImageMsgSys2DoctorInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            // 免费提问次数
            Integer replyLimitNumbers = getRights(diagInfo.getDoctorPin());
            diagReplyAfterImageMsgSys2Doctor = "患者报到成功，可免费与您沟通" + replyLimitNumbers + "次（30天内有效），请及时回复患者";
        } catch (DataInitException de) {
            logger.error("DiagReplyAfterImageMsgSys2DoctorInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyAfterImageMsgSys2DoctorInit#initData -> has error", e);
        }
        logger.info("DiagReplyAfterImageMsgSys2DoctorInit#initData -> diagReplyAfterImageMsgSys2Doctor={}", diagReplyAfterImageMsgSys2Doctor);
        return diagReplyAfterImageMsgSys2Doctor;
    }

    /**
     * 获取追问包次数
     *
     * @param doctorPin
     * @return
     */
    private Integer getRights(String doctorPin) {
        logger.info("DiagReplyAfterImageMsgSys2DoctorInit#getRights -> doctorPin={}", doctorPin);
        Integer rights = null;
        if (StringUtil.isNotBlank(doctorPin)) {
            // 获取次数字段 app2.0
            // 入参封装
            PropertyConfParam propertyConfParam = new PropertyConfParam();
            propertyConfParam.setPin(doctorPin);
            propertyConfParam.setKey("reportRigths");
            propertyConfParam.setAppId(PropertyConfAppIdEnum.NEW_APP_2.getCode().toString());
            propertyConfParam.setScene(PropertyConfSceneEnum.RIGHT_PACKAGE_SCENE.getCode());
            // 获取追问包次数
            Result<List<PropertyInfoDTO>> listResult = nhdPropertyExport.queryNhdProperties(propertyConfParam);
            logger.info("DiagReplyAfterImageMsgSys2DoctorInit#getRights -> nhdPropertyExport.queryNhdProperties listResult={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && !CollectionUtils.isEmpty(listResult.getData())) {
                for (PropertyInfoDTO datum : listResult.getData()) {
                    if ("reportRigths".equals(datum.getKey()) && StringUtils.isNotBlank(datum.getValue()) && StringUtils.isNumeric(datum.getValue())) {
                        rights = Integer.valueOf(datum.getValue());
                    }
                }
            }
            if (rights == null) {
                propertyConfParam.setPin("system");
                listResult = nhdPropertyExport.queryNhdProperties(propertyConfParam);
                logger.info("DiagReplyAfterImageMsgSys2DoctorInit#getRights -> nhdPropertyExport.queryNhdProperties listResult={}", JsonUtil.toJSONString(listResult));
                if (listResult != null && !CollectionUtils.isEmpty(listResult.getData())) {
                    for (PropertyInfoDTO datum : listResult.getData()) {
                        if ("reportRigths".equals(datum.getKey()) && StringUtils.isNotBlank(datum.getValue()) && StringUtils.isNumeric(datum.getValue())) {
                            rights = Integer.valueOf(datum.getValue());
                        }
                    }
                }
            }
            logger.info("DiagReplyAfterImageMsgSys2DoctorInit#getRights -> rights={}", rights);
        }
        // 如果rpc未取到追问包次数设置或医生Pin为空
        if (rights == null) {
            rights = 3;
        }
        return rights;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYAFTERIMAGEMSGSYS2DOCTOR_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYAFTERIMAGEMSGSYS2DOCTOR_OF_MESSAGE_DATA_INIT.getKey();
    }

}