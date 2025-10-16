package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 权益查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryUserBeneficialScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryUserBeneficialScript.class);
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam submitOrdersCardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String,Object> result = Maps.newConcurrentMap();
        UserBeneficialDTO userBeneficialDTO = null;
        try {
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(context.getUserPin(), submitOrdersCardParam.getBeneficialId());
        } catch (Exception e) {
            logger.error("SubmitOrderCardQueryUserBeneficialScript -> buildCardInfo -> userAccountForAppExportServiceRpc.queryBeneficial error", e);
        }
        if (!validateUserBeneficial(userBeneficialDTO)) {
            userBeneficialDTO = null;
        }
        logger.info("SubmitOrderCardQueryUserBeneficialScript -> buildCardInfo -> userBeneficialDTO={}", JsonUtil.toJSONString(userBeneficialDTO));
        if(Objects.nonNull(userBeneficialDTO)){
            result.put("userBeneficial",userBeneficialDTO);
        }
        return result;
    }

    /**
     * 校验新用户权益是否有效
     *
     * @param userBeneficialDTO 用户权益详情
     * @return 校验结果
     */
    private boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (Objects.isNull(userBeneficialDTO)) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable e) {
            logger.info("SubmitOrderCardQueryUserBeneficialScript -> validateUserBeneficial -> error", e);
        }
        return false;
    }
}
