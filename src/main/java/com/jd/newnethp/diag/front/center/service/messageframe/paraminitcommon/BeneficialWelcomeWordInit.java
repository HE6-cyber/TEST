package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.FamilyServiceCardInnerData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;

import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;


/**
 * 非医权益引导语
 */
@Service
public class BeneficialWelcomeWordInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(BeneficialWelcomeWordInit.class);

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String beneficialWelcomeWord = null;
        try {

            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            if (null == innerBusinessData || !checkBusinessScene297(innerBusinessData)) {
                logger.info("innerBusinessData is null || 不是297场景");
                return null;
            }
            JSONObject businessData = (JSONObject) messageDataMap.get(MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            if (businessData == null || !this.checkBeneficialConfigType(businessData)) {
                logger.info("businessData is null || 非医配置不为8");
                return null;
            }
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("BeneficialWelcomeWordInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            AdviceParamDTO paramDTO = this.buildAdviceQueryParam(messageDataMap, businessData);
            paramDTO.setPin(diagInfo.getUserPin());
            AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(paramDTO);
            if (Objects.isNull(adviceAssociateDTO)) {
                logger.info("adviceAssociateDTO is null");
                return null;
            }
            List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
            if (CollectionUtils.isEmpty(materialList)) {
                logger.info("materialList is null");
                return null;
            }
            if (StringUtil.isBlank(materialList.get(0).getExtendData())) {
                logger.info("materialList.get(0).getExtendData() is null");
                return null;
            }
            JSONObject extendJsonData = JsonUtil.parseObject(materialList.get(0).getExtendData());
            if (Objects.isNull(extendJsonData)) {
                logger.info("extendJsonData is null");
                return null;
            }
            beneficialWelcomeWord = extendJsonData.getString("diagWelcomeWord");
        } catch (DataInitException de) {
            logger.error("BeneficialWelcomeWordInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("BeneficialWelcomeWordInit#initData -> has error", e);
        }
        logger.info("BeneficialWelcomeWordInit#initData -> beneficialWelcomeWord={}", beneficialWelcomeWord);
        return beneficialWelcomeWord;
    }

    private AdviceParamDTO buildAdviceQueryParam(MessageDataMap messageDataMap, JSONObject businessData) {

        String material = businessData.getString("material");

        String configId = businessData.getString("configId");


        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();

        //物料ID
        adviceParamDTO.setMaterial(material);

        adviceParamDTO.setConfigId(Long.valueOf(configId));


        DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap
                .get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());

        adviceParamDTO.setTenantId(diagInfo.getTenantType());

        adviceParamDTO.setConfigType(businessData.getInteger("configType"));

        return adviceParamDTO;
    }

    private boolean checkBusinessScene297(InnerBusinessData innerBusinessData) {
        //校验场景值 297
        return Objects.equals(innerBusinessData.getBusinessScene(), BusinessSceneEnum.ASK_PHARMACIST.getType());
    }

    private boolean checkBeneficialConfigType(JSONObject businessData) {
        Integer configType = businessData.getInteger("configType");
        //校验configType
        return Objects.equals(configType, 8);
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_NON_DOCTOR_BENEFICIAL_VENDER_MESSAGE.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_NON_DOCTOR_BENEFICIAL_VENDER_MESSAGE.getKey();
    }

}