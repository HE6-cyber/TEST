package com.jd.newnethp.diag.front.center.service.patient.plus.impl;

import com.jd.medicine.settlement.purse.export.dto.CheckAndGetPlusBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * export - facade - service - 此处调用rpc远程接口
 *
 * @author wangyongpeng11
 * @date 2019-12-20 14:56
 */
@Slf4j
@Service
public class PatientPlusServiceImpl implements PatientPlusService {

   @Autowired
   private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

   @Autowired
   private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private UserInfoSDKService userInfoService;
    /**
     * @param userPin
     * @return Boolean
     */
    @Override
    public Boolean getPlusBeneficial(String userPin) {
        return beneficialJdPlusExportServiceRpc.getPlusBeneficial(userPin);
    }

    /**
     *
     * @param userPin 用户pin
     * @return
     */
    @Override
    public CheckAndGetPlusBeneficialDTO checkCanGetPlusBeneficial(String userPin) {
        return beneficialJdPlusExportServiceRpc.checkCanGetPlusBeneficial(userPin);
    }

    /**
     *
     * @param userPin
     * @return
     */
    @Override
    public List<UserBeneficialDTO> queryUseableJdPlusBeneficials(String userPin) {
        return userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
    }

    /**
     * 是否plus
     * @param userPin
     * @return
     */
    @Override
    public Boolean isPlus(String userPin) {
        return userInfoService.isPlus(userPin);
    }


}
