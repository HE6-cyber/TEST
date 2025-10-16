package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 查询plus权益信息
 *
 * @author pengdeman
 */
@Slf4j
@Service("pageSupportPlusBeneficialInit")
public class PageSupportPlusBeneficialInitServiceImpl implements PageSupportInitData {

    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;


    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "PageSupportInitData-pageSupportPlusBeneficialInit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void initData(PageSupportContext pageSupportContext) {
        log.info("pageSupportPlusBeneficialInit->initData->start={}", System.currentTimeMillis());
        pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_TIMES, 0);
        if (Objects.isNull(pageSupportContext.getUserPin())) {
            log.info("pageSupportPlusBeneficialInit->initData->userPin is null");
            return;
        }
        String userPin = pageSupportContext.getUserPin();
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        param.setUserPin(userPin);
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
            return;
        }
        UserRightItemAllFieldDTO userRightItemAllFieldDTO = null;
        Map<String,Integer> realResidueCountMap = new HashMap<>();
        Map<String,Integer> virtualResidueCountMap = new HashMap<>();
        for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
            if(CollectionUtils.isEmpty(userServicePackageAllFieldDTO.getRightItems())){
                continue;
            }
            List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
            for (UserRightItemAllFieldDTO rightItem : rightItems) {
                //排除非互医权益plus
                if (!(Integer.valueOf(2).equals(rightItem.getCategory()) && (rightItem.getCategoryType() == null || Integer.valueOf(4).equals(rightItem.getCategoryType())))
                        || !Objects.equals(rightItem.getStatus(), 1)){
                    continue;
                }
                if(Objects.equals(userServicePackageAllFieldDTO.getSpecialFlag(),"virtualRight")){
                    virtualResidueCountMap.put(String.valueOf(userServicePackageAllFieldDTO.getRecordId()),rightItem.getRemainingNum());
                }else{
                    realResidueCountMap.put(String.valueOf(userServicePackageAllFieldDTO.getRecordId()),rightItem.getRemainingNum());
                }
                // 只取第一个-循环里取第一个互医的plus权益，由于要做剩余次数加和，所以不中断循环
                if(Objects.isNull(userRightItemAllFieldDTO)){
                    userRightItemAllFieldDTO = rightItem;
                }
            }
        }
        if(Objects.nonNull(userRightItemAllFieldDTO)){
            if(MapUtils.isNotEmpty(realResidueCountMap)){
                pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_TIMES, realResidueCountMap.values().stream().reduce(Integer::sum).orElse(0));
                pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_SPECIAL_FLAG,Boolean.TRUE);
            }else{
                pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_TIMES, virtualResidueCountMap.values().stream().reduce(Integer::sum).orElse(0));
                pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_SPECIAL_FLAG,Boolean.FALSE);
            }

        }
    }
}
