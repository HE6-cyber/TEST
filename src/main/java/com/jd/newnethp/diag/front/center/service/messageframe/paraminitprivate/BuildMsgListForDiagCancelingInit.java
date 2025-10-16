package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.BuildMsgListForDiagCanceling;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.in.diag.export.im.ImMessageExport;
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
 * buildMsgListForDiagCanceling初始化
 *
 * @author chenweixu3
 * @date 2021-06-29 21:27
 */
@Service
public class BuildMsgListForDiagCancelingInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(BuildMsgListForDiagCancelingInit.class);

    @Autowired
    private ImMessageExport imMessageExport;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        BuildMsgListForDiagCanceling buildMsgListForDiagCanceling = new BuildMsgListForDiagCanceling();
        buildMsgListForDiagCanceling.setAskDoctor(false);
        buildMsgListForDiagCanceling.setSp3(false);
        buildMsgListForDiagCanceling.setAskDoctorAndIsSp3(false);
        buildMsgListForDiagCanceling.setAskDoctorOrIsSp3(false);
        try {
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            if (null != innerBusinessData) {
                if (BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(innerBusinessData.getBusinessScene())) {
                    buildMsgListForDiagCanceling.setAskDoctor(true);
                }
                if (Integer.valueOf(49).equals(innerBusinessData.getBusinessScene())
                        || Integer.valueOf(50).equals(innerBusinessData.getBusinessScene())
                        || Integer.valueOf(52).equals(innerBusinessData.getBusinessScene())
                        || Integer.valueOf(53).equals(innerBusinessData.getBusinessScene())
                        || Integer.valueOf(54).equals(innerBusinessData.getBusinessScene())) {
                    buildMsgListForDiagCanceling.setSp3(true);
                }
                buildMsgListForDiagCanceling.setAskDoctorAndIsSp3(buildMsgListForDiagCanceling.getAskDoctor() && buildMsgListForDiagCanceling.getSp3());
                buildMsgListForDiagCanceling.setAskDoctorOrIsSp3(buildMsgListForDiagCanceling.getAskDoctor() || buildMsgListForDiagCanceling.getSp3());
            }
        } catch (DataInitException de) {
            logger.error("BuildMsgListForDiagCancelingInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.warn("BuildMsgListForDiagCancelingInit#initData -> has error", e);
        }
        logger.info("BuildMsgListForDiagCancelingInit#initData -> buildMsgListForDiagCanceling={}", JsonUtil.toJSONString(buildMsgListForDiagCanceling));
        return buildMsgListForDiagCanceling;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_BUILDMSGLISTFORDIAGCANCELING_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_BUILDMSGLISTFORDIAGCANCELING_DATA_INIT.getKey();
    }

}