package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.RightPropsRelationDTO;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.BeneficialConvertUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.BusinessConfigCommonExportRpc;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonQueryPropDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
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

/**
 * @Author zhangkai317
 * @Date 2025年03月24日
 * @Description:
 * @Version 1.0
 */
@Slf4j
@Component
public class PreDiagSkinAllergyBeneficialInit extends AbstractPreDiagGuideCodeInitComponent{

    @Resource
    private BusinessConfigCommonExportRpc businessConfigCommonExportRpc;

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private DepartmentRpc departmentRpc;



    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_SKIN_ALLERGY_BENEFICIAL_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object beneficialId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.BENEFICIAL_ID, Object.class);
        UserBeneficialDTO userBeneficialDTO = null;
        String userPin = preDiagGuideBaseParam.getUserPin();
        if(Objects.nonNull(beneficialId)){
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, Long.valueOf(beneficialId.toString()));
        }

        if(Objects.isNull(userBeneficialDTO)){
            // 查询用户的权益
            userBeneficialDTO = getUserBeneficialDTO(userPin);
        }
        if(Objects.isNull(userBeneficialDTO)){
            return null;
        }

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

    private UserBeneficialDTO getUserBeneficialDTO(String userPin){
        // 查询用户的权益
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        param.setUserPin(userPin);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnumList = new ArrayList<>();
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.ALLERGIES_SERVICE);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnumList);

        List<ServicePackageStatusExportEnum> servicePackageStatusExportEnums = new ArrayList<>();
        servicePackageStatusExportEnums.add(ServicePackageStatusExportEnum.EXCHANGED);
        param.setServicePackageStatusExportEnums(servicePackageStatusExportEnums);
        param.setIsQueryVirtualRight(Boolean.TRUE);
        List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS = userAccountForAppExportServiceRpc.queryUserServicePackageAllFieldDTO(param);

        if (CollectionUtils.isEmpty(userServicePackageAllFieldDTOS)) {
            return null;
        }

        for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
            if(CollectionUtils.isEmpty(userServicePackageAllFieldDTO.getRightItems())){
                continue;
            }
            List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
            for (UserRightItemAllFieldDTO rightItem : rightItems) {
                return BeneficialConvertUtil.covertUserBeneficialDTO(rightItem,userServicePackageAllFieldDTO);
            }
        }
        return null;
    }
}
