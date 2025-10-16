package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.BusinessConfigCommonExportRpc;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonQueryPropDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author liliting1
 * @Date 2024/3/8
 * @Description:
 * @Version 1.0
 */
@Slf4j
@Component
public class PreDiagBeneficialInit extends AbstractPreDiagGuideCodeInitComponent{

    @Resource
    private BusinessConfigCommonExportRpc businessConfigCommonExportRpc;

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private DepartmentRpc departmentRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_BENEFICIAL_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object beneficialId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.BENEFICIAL_ID, Object.class);
        if (Objects.isNull(beneficialId)){
            log.debug("PreDiagBeneficialInit -> getPreDiagExecuteInitData beneficialId is null return!");
            return null;
        }
        String userPin = preDiagGuideBaseParam.getUserPin();
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, Long.valueOf(beneficialId.toString()));
        BusinessConfigCommonQueryPropDTO queryPropDTO = new BusinessConfigCommonQueryPropDTO();
        queryPropDTO.setConfigId(userBeneficialDTO.getBusinessBeneficialAttributeId().toString());
        queryPropDTO.setPropAliasList(Lists.newArrayList(PreDiagGuideConstant.PROP_ALIAS));
        Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> stringListMap = businessConfigCommonExportRpc.queryPropByConfigId(queryPropDTO);
        if(MapUtils.isEmpty(stringListMap)){
            return null;
        }
        List<BusinessConfigCommonInstRelPropResultDTO> businessConfigCommonInstRelPropResultDTOS = stringListMap.get(PreDiagGuideConstant.PROP_ALIAS);
        if(CollectionUtil.isEmpty(businessConfigCommonInstRelPropResultDTOS)){
            return null;
        }
        List<Long> values = businessConfigCommonInstRelPropResultDTOS.stream().map(e -> Long.valueOf(e.getPropValue())).collect(Collectors.toList());
        List<String> propAlias = businessConfigCommonInstRelPropResultDTOS.stream().map(BusinessConfigCommonInstRelPropResultDTO::getPropValueAlias).collect(Collectors.toList());
        ConcurrentMap<String, Object> map = new ConcurrentHashMap<>();
        map.put(PreDiagGuideConstant.BENEFICIAL_DEPARTMENT_LIST,values);
        map.put(PreDiagGuideConstant.BENEFICIAL_DEPARTMENTNAME_LIST,propAlias);
        map.put(PreDiagGuideConstant.USER_BENEFICIAL,userBeneficialDTO);
        return map;
    }
}
