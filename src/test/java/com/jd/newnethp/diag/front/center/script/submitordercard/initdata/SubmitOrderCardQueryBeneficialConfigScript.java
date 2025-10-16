package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.review.BusinessConfigCommonExportRpc;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonQueryPropDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 权益配置查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryBeneficialConfigScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryBeneficialConfigScript.class);
    @Resource
    private BusinessConfigCommonExportRpc businessConfigCommonExportRpc;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("userBeneficial",UserBeneficialDTO.class);
        Map<String,Object> result = Maps.newConcurrentMap();
        if(Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getBusinessBeneficialAttributeId())){
            return null;
        }
        BusinessConfigCommonQueryPropDTO queryPropDTO = new BusinessConfigCommonQueryPropDTO();
        queryPropDTO.setConfigId(userBeneficialDTO.getBusinessBeneficialAttributeId().toString());
        queryPropDTO.setPropAliasList(Lists.newArrayList(
                SubmitOrderCardConstant.ORDER_BUSINESS_SCENE,
                SubmitOrderCardConstant.ORDER_DIAGTYPE,
                "doctorDepartment","submitCardTitle","submitCardSecondTitle1","submitCardSecondTitle2"));
        Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> beneficialConfig = businessConfigCommonExportRpc.queryPropByConfigId(queryPropDTO);
        if(Objects.isNull(beneficialConfig)){
            return null;
        }
        result.put("beneficialConfig",beneficialConfig);
        return result;
    }
}
