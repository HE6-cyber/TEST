package com.jd.newnethp.diag.front.center.service.patient.user.initData.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 新用户
 */
@Service("plusInitData")
public class PlusInitDataServiceImpl implements UserTagInitData {

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public UserTagVO initData(UserTagContext userTagContext) {
        if(userTagContext == null || StringUtil.isBlank(userTagContext.getUserPin())){
            return null;
        }
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        param.setUserPin(userTagContext.getUserPin());
        List<BeneficialProviderExportEnum> beneficialProviderExportEnumList = new ArrayList<>();
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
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
                //排除非互医权益plus
                if (!(Integer.valueOf(2).equals(rightItem.getCategory()) && (rightItem.getCategoryType() == null || Integer.valueOf(4).equals(rightItem.getCategoryType())))){
                    continue;
                }
                if(rightItem.getRemainingNum() > 0 && rightItem.getStatus() == 1){
                    String defaultConfig = "{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}";
                    JSONObject newUserConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_TAG_COMPONENT_CONFIG_PLUS, JSONObject.class, JSON.parseObject(defaultConfig));
                    UserTagVO userTagVO = newUserConfig.getObject(userTagContext.getPageId(), UserTagVO.class);
                    if (userTagVO == null){
                        userTagVO = new UserTagVO();
                        userTagVO.setIconUrl(newUserConfig.getString("defaultIconUrl"));
                        userTagVO.setName(newUserConfig.getString("defaultName"));
                        userTagVO.setTagType(newUserConfig.getInteger("defaultTagType"));
                    }
                    return userTagVO;
                }
            }
        }
        return null;
    }
}
