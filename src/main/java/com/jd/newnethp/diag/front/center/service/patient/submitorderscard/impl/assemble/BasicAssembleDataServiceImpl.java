package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.assemble;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.AssembleCardDataService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service("basicAssembleDataService")
public class BasicAssembleDataServiceImpl implements AssembleCardDataService {
    @Override
    public DoctorServiceCard assemble(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        DoctorServiceCard showSkuInfoDTO = new DoctorServiceCard();
        showSkuInfoDTO.setScene(cardConfigInfo.getScene());
        showSkuInfoDTO.setSkuId(doctorSku.getSkuId());
        showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic());
        showSkuInfoDTO.setServiceSwitch(cardConfigInfo.getServiceSwitch());
        showSkuInfoDTO.setPrice(doctorSku.getOriginPrice());
        showSkuInfoDTO.setInitialPrice(cardConfigInfo.getInitialPrice());
        showSkuInfoDTO.setDuration(cardConfigInfo.getDuration());
        showSkuInfoDTO.setSceneCode(cardConfigInfo.getSceneCode());
        showSkuInfoDTO.setTitle(cardConfigInfo.getTitle());
        showSkuInfoDTO.setSubtitle(cardConfigInfo.getSubtitle());
        showSkuInfoDTO.setThirdTitle(cardConfigInfo.getThirdTitle());
        showSkuInfoDTO.setSupportCoupon(cardConfigInfo.getSupportCoupon());
        showSkuInfoDTO.setAutoSelectCoupon(cardConfigInfo.getAutoSelectCoupon());
        showSkuInfoDTO.setRecommend(cardConfigInfo.getRecommend());
        showSkuInfoDTO.setDoctorType(cardConfigInfo.getDoctorType());
        showSkuInfoDTO.setShowNumber(cardConfigInfo.getShowNumber());
        showSkuInfoDTO.setSkuImage(cardConfigInfo.getSkuImage());
        showSkuInfoDTO.setRemainingNum(cardConfigInfo.getRemainingNum());
        showSkuInfoDTO.setDesc(cardConfigInfo.getDesc());
        showSkuInfoDTO.setCardId(cardConfigInfo.getCardId());
        showSkuInfoDTO.setExtendsInfo(cardConfigInfo.getExtendsInfo());
        showSkuInfoDTO.setCardUrl(cardConfigInfo.getCardUrl());
        showSkuInfoDTO.setOccupyCodeS(getOccupyCodeS(cardConfigInfo));
        showSkuInfoDTO.setExpId(cardConfigInfo.getExpId());
        showSkuInfoDTO.setBuriedStr(cardConfigInfo.getBuriedStr());
        showSkuInfoDTO.setCardLabel(cardConfigInfo.getCardLabel());
        showSkuInfoDTO.setSubtitleList(cardConfigInfo.getSubtitleList());
        if (StringUtil.isNotBlank(cardConfigInfo.getPromotionText())) {
            showSkuInfoDTO.setPromotionText(cardConfigInfo.getPromotionText());
        }
        if (Objects.nonNull(submitOrderCardContext.getBeneficialProvider())) {
            showSkuInfoDTO.setBeneficialProvider(submitOrderCardContext.getBeneficialProvider().toString());
        }
        if (Objects.nonNull(submitOrderCardContext.getUserBeneficialDetail())) {
            showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getUserBeneficialDetail().getBeneficialId());
            showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getUserBeneficialDetail().getTotalCount());
            showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getUserBeneficialDetail().getResidueCount());
        }
        if (Objects.nonNull(submitOrderCardContext.getPlusUserBeneficial())) {
            showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getPlusUserBeneficial().getBeneficialId());
            showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getPlusUserBeneficial().getTotalCount());
            showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getPlusUserBeneficial().getResidueCount());
        }
        if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial())) {
            showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getFamilyServiceCardBeneficial().getBeneficialId());
            showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getTotalCount());
            showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getResidueCount());
            if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle())){
                showSkuInfoDTO.setTitle(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle());
            }
        }
        return showSkuInfoDTO;
    }

    private List<String> getOccupyCodeS(SubmitOrderCardInfo cardConfigInfo){
        Map<String, String> param = cardConfigInfo.getParam();
        if(MapUtils.isEmpty(param)){
            return null;
        }
        String epidemicChannel = param.get("epidemicChannel");
        if(StringUtil.isBlank(epidemicChannel)){
            return null;
        }
        List<String> codes = Lists.newArrayList();
        String allCode = param.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_ALL);
        if(StringUtil.isNotBlank(allCode)){
            codes.add(allCode);
        }
        String pinCode = param.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_PIN);
        if(StringUtil.isNotBlank(pinCode)){
            codes.add(pinCode);
        }
        if(CollectionUtil.isNotEmpty(codes)){
            return codes;
        }else{
            return null;
        }
    }
}
