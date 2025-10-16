package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * plus查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryPlusScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryPlusScript.class);
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private UserInfoSDKService userInfoService;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        Map<String,Object> result = Maps.newConcurrentMap();
        String userPin = context.getUserPin();
        try {
//            boolean plusYn = userInfoService.isPlus(userPin);
//            if(!plusYn){
//                return null;
//            }
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if (Objects.isNull(userBeneficialDTO)) {
                return null;
            }
            result.put("plusBeneficial",userBeneficialDTO);
            return result;
        } catch (Exception e) {
            logger.error("SubmitOrderCardQueryPlusScript -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials error", e);
        }
        return null;
    }
}
