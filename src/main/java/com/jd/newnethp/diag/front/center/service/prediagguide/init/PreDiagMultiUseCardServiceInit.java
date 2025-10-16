package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2025/9/2
 * @Description:
 * @Version 1.0
 */
@Component("preDiagMultiUseCardServiceInit")
public class PreDiagMultiUseCardServiceInit extends AbstractPreDiagGuideCodeInitComponent{

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PreDiagMultiUseCardServiceInit.class);


    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_MULTI_USE_CARD_SERVICE;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        // 查询用户的次卡服务包，如果存在次卡服务包，展示次卡剩余次数等
        List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(preDiagGuideBaseParam.getUserPin()));
        // 如果次卡服务包配置不为null
        if (CollectionUtils.isNotEmpty(userServicePackageAllField)) {
            Set<UserServicePackageAllFieldDTO> imageTimesCardServicePackage = userServicePackageAllField.stream().filter(this::checkConfig).collect(Collectors.toSet());
            //对剩余次数求和
            if (CollectionUtils.isNotEmpty(imageTimesCardServicePackage)) {
                Integer sum = imageTimesCardServicePackage.stream().map(e -> e.getRemainingNum()).reduce(Integer::sum).get();
                logger.info("PreDiagMultiUseCardServiceInit->getPreDiagExecuteInitData|图文次卡服务不为null,pin={},sum={}", preDiagGuideBaseParam.getUserPin(), sum);
                if (sum > 0) {
                    context.put(PreDiagGuideConstant.HAS_MULTI_USE_CARD,true);
                }
            }
        }
        return context;
    }

    private Boolean checkConfig(UserServicePackageAllFieldDTO packageAllFieldDTO){
        Date now = new Date();
        return  DateUtil.compareDate(packageAllFieldDTO.getServiceEnd(),now) > 0 && packageAllFieldDTO.getRemainingNum() > 0;
    }


    private UserServicePackageCommonParam getUserServicePackageCommonParam(String userPin) {
        UserServicePackageCommonParam userServicePackageCommonParam = new UserServicePackageCommonParam();
        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        userServicePackageCommonParam.setUserPin(userPin);
        userServicePackageCommonParam.setIsQueryVirtualRight(Boolean.TRUE);
        userServicePackageCommonParam.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JDDOCTOR_CARD);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.QUICKVIDEO_CARD);
        userServicePackageCommonParam.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        return userServicePackageCommonParam;
    }
}
