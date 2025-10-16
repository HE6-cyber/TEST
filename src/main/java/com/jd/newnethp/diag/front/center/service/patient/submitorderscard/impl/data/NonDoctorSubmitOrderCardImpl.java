package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection.CardTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.AdviceAssociate;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author zhangqi1011
 * @Date 2023/2/16 18:14
 * @PackageName: com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data
 * @ClassName: NonDoctorSubmitOrderCardCofingImpl
 * @Description: 非医提单卡片配置信息获取
 * @Version 1.0
 */
@Slf4j
@Service("nonDoctorSubmitOrderCard")
public class NonDoctorSubmitOrderCardImpl implements GetCardInfoService {

    @Resource
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;


    /**
     * 构建服务卡片信息
     *
     * @param submitOrderCardContext 服务卡片信息上下文
     * @param submitOrdersCardParam  获取提单卡片接口入参
     * @param cardConfigInfo         提单卡片配置信息
     */
    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        if(paramException(submitOrdersCardParam)){
            return;
        }
        AdviceParamDTO paramDTO = buildAdviceQueryParam(submitOrdersCardParam);
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(paramDTO);
        List<AdviceCardDTO> cardList = getAdviceCardDTOS(adviceAssociateDTO);
        if (cardList == null){
            return;
        }
        Map<Integer, AdviceCardDTO> adviceCardDTOMap = cardList.stream().collect(Collectors.toMap(AdviceCardDTO::getCardType, AdviceCardDTO -> AdviceCardDTO));
        AdviceCardDTO adviceCardDTO = adviceCardDTOMap.get(CardTypeEnum.GUIDE_AI_PRE_CARD.getType());
        if (Objects.isNull(adviceCardDTO)){
            log.info("NonDoctorSubmitOrderCardImpl -> buildCardInfo, adviceCardDTO is null ");
            return;
        }
        AdviceAssociate submitOrderCardInfo = buildAdviceAssociate(adviceCardDTO);
        submitOrderCardContext.setAdviceAssociate(submitOrderCardInfo);
        submitOrderCardContext.put(SubmitOrderCardConstant.PAY_TYPE, adviceAssociateDTO.getPayType());
        submitOrderCardContext.put(SubmitOrderCardConstant.EXPERIMENTAL_SCHEME, adviceAssociateDTO.getExperimentalScheme());
    }

    /**
     * 构建SubmitOrderCardInfo
     * @param adviceCardDTO 配置中的卡片配置信息
     * @return SubmitOrderCardInfo
     */
    private AdviceAssociate buildAdviceAssociate(AdviceCardDTO adviceCardDTO) {
        AdviceAssociate submitOrderCardInfo = new AdviceAssociate();
        submitOrderCardInfo.setTitle(adviceCardDTO.getTitle());
        submitOrderCardInfo.setSubtitle(adviceCardDTO.getSubTitle());
        submitOrderCardInfo.setThirdTitle(adviceCardDTO.getSubTitle2());
        submitOrderCardInfo.setSkuImage(adviceCardDTO.getImgUrl());
        return submitOrderCardInfo;
    }


    private List<AdviceCardDTO> getAdviceCardDTOS(AdviceAssociateDTO adviceAssociateDTO) {
        if (Objects.isNull(adviceAssociateDTO)){
            log.info("NonDoctorSubmitOrderCardImpl -> buildCardInfo, adviceAssociateDTO is null ");
            return null;
        }
        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        if (CollectionUtils.isEmpty(cardList)) {
            log.info("NonDoctorSubmitOrderCardImpl -> buildCardInfo, cardList 卡片配置 is null ");
            return null;
        }
        return cardList;
    }

    /**
     * 校验参数
     * @param submitOrdersCardParam  前端入参
     * @return true 参数异常
     */
    private boolean paramException(SubmitOrderCardParam submitOrdersCardParam) {
        Long configId = submitOrdersCardParam.getConfigId();
        if(Objects.isNull(configId)){
            log.info("NonDoctorSubmitOrderCardImpl -> paramException, configId is null");
            return true;
        }
        return false;
    }

    /**
     * 构建获取man端配置信息
     *
     * @param submitOrdersCardParam 前端入参
     * @return
     */
    private AdviceParamDTO buildAdviceQueryParam(SubmitOrderCardParam submitOrdersCardParam) {
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setConfigId(submitOrdersCardParam.getConfigId());
        adviceParamDTO.setConfigType(submitOrdersCardParam.getConfigType());
        adviceParamDTO.setMaterial(submitOrdersCardParam.getMaterial());
        String tenantType = submitOrdersCardParam.getTenantType();
        adviceParamDTO.setTenantId(StringUtil.isBlank(tenantType) ? "JD8888" : tenantType);
        adviceParamDTO.setPin(submitOrdersCardParam.getUserPin());
        return adviceParamDTO;
    }
}
