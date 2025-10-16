package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.BeneficialConvertUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 权益查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQuerySkinAllergyUserBeneficialScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQuerySkinAllergyUserBeneficialScript.class);
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private DepartmentRpc departmentRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam submitOrdersCardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String,Object> result = Maps.newConcurrentMap();
        UserBeneficialDTO userBeneficialDTO = null;
        try {
            userBeneficialDTO = getUserBeneficialDTO(submitOrdersCardParam.getUserPin());
        } catch (Exception e) {
            logger.error("SubmitOrderCardQueryUserBeneficialScript -> buildCardInfo -> userAccountForAppExportServiceRpc.queryBeneficial error", e);
        }
        logger.info("SubmitOrderCardQueryUserBeneficialScript -> buildCardInfo -> userBeneficialDTO={}", JsonUtil.toJSONString(userBeneficialDTO));
        if(Objects.nonNull(userBeneficialDTO)){
            result.put("userBeneficial",userBeneficialDTO);
        }
        return result;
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
