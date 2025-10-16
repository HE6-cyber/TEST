package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.tp.common.utils.Objects;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 服务卡家医权益（兼容主子pin）
 * @author pengdeman
 */
public class CheckRuleServiceCardCompatibleMasterAndSlave extends SingletonScript {

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardParam submitOrdersCardParam = (SubmitOrderCardParam) binding.getVariable("submitOrdersCardParam");
        logger.info("CheckRuleServiceCardCompatibleMasterAndSlave->submitOrdersCardParam={}", JsonUtil.toJSONString(submitOrdersCardParam));
        SubmitOrderCardInfo cardConfigInfo = (SubmitOrderCardInfo) binding.getVariable("cardConfigInfo");
        logger.info("CheckRuleServiceCardCompatibleMasterAndSlave->cardConfigInfo={}", JsonUtil.toJSONString(cardConfigInfo));

        String userPin = submitOrdersCardParam.getUserPin();
        Long beneficialId = submitOrdersCardParam.getBeneficialId();

        try{
            if (Objects.isNull(beneficialId) || Objects.isNull(cardConfigInfo.getParam())) {
                logger.info("CheckRuleServiceCardCompatibleMasterAndSlave->beneficialId or cardConfigInfo.getParam() is null");
                return false;
            }

            UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, beneficialId);
            logger.info("CheckRuleServiceCardCompatibleMasterAndSlave->userBeneficialDTO={}", JsonUtil.toJSONString(userBeneficialDTO));
            if(Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getBeneficialProvider())){
                return false;
            }

            String beneficialProviderList = cardConfigInfo.getParam().get("beneficialProviderList");
            logger.info("CheckRuleServiceCardCompatibleMasterAndSlave->beneficialProviderList={}", beneficialProviderList);
            if(StringUtil.isBlank(beneficialProviderList)){
                return false;
            }
            List<String> providerIds = Arrays.asList(beneficialProviderList.split(","));
            if (providerIds.contains(userBeneficialDTO.getBeneficialProvider().toString())) {
                logger.error("CheckRuleServiceCardCompatibleMasterAndSlave->check result is true");
                return true;
            }
        }catch (Exception e){
            logger.error("CheckRuleServiceCardCompatibleMasterAndSlave->card beneficial error");
        }
        return false;
    }
}
