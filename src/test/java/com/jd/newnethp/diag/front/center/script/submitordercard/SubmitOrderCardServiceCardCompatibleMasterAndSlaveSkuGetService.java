package com.jd.newnethp.diag.front.center.script.submitordercard;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 家医服务卡片skuGetService组件
 */
public class SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService extends SingletonScript {

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInfo cardConfigInfo = (SubmitOrderCardInfo) binding.getVariable("cardConfigInfo");
        logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->cardConfigInfo={}", JsonUtil.toJSONString(cardConfigInfo));
        SubmitOrderCardParam submitOrdersCardParam = (SubmitOrderCardParam) binding.getVariable("submitOrdersCardParam");
        logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->submitOrdersCardParam={}", JsonUtil.toJSONString(submitOrdersCardParam));
        SubmitOrderCardContext submitOrderCardContext = (SubmitOrderCardContext) binding.getVariable("submitOrderCardContext");
        logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->submitOrderCardContext={}", JsonUtil.toJSONString(submitOrderCardContext));

        String userPin = submitOrdersCardParam.getUserPin();
        Long beneficialId = submitOrdersCardParam.getBeneficialId();

        if (Objects.isNull(beneficialId) || Objects.isNull(cardConfigInfo.getParam())) {
            logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->beneficialId or cardConfigInfo.getParam() is null");
            return false;
        }

        UserBeneficialDTO userBeneficialDTO = null;
        try {
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, beneficialId);
        } catch (Exception e) {
            Profiler.businessAlarm("getShowSkuInfoDTO_queryBeneficial",
                    String.format("预问诊页提单卡片根据权益id查询权益信息异常。活动id=%s,权益Id=%s,userPin=%s,卡片对应提单场景值=%s",
                            MDC.get(SystemConstant.RX_LOGID),beneficialId+"",userPin, cardConfigInfo.getScene()+""));
        }
        logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->userBeneficialDTO={}", JsonUtil.toJSONString(userBeneficialDTO));

        if (Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getBeneficialProvider())) {
            logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->userBeneficialDTO or userBeneficialDTO.getBeneficialProvider() is null");
            return null;
        }

        String beneficialProviderListString = cardConfigInfo.getParam().get("beneficialProviderList");
        if (StringUtil.isBlank(beneficialProviderListString)){
            return null;
        }
        List<String> providerIds = Arrays.asList(beneficialProviderListString.split(","));
        if (providerIds.contains(userBeneficialDTO.getBeneficialProvider().toString())) {
            UserBeneficialDetailDTO userBeneficialDetail = new UserBeneficialDetailDTO();
            userBeneficialDetail.setBeneficialId(userBeneficialDTO.getBeneficialId());
            userBeneficialDetail.setTotalCount(userBeneficialDTO.getTotalCount());
            userBeneficialDetail.setResidueCount(userBeneficialDTO.getResidueCount());
            logger.info("SubmitOrderCardServiceCardCompatibleMasterAndSlaveSkuGetService->userBeneficialDetail={}", JsonUtil.toJSONString(userBeneficialDetail));
            submitOrderCardContext.setUserBeneficialDetail(userBeneficialDetail);
        }
        return null;
    }
}
