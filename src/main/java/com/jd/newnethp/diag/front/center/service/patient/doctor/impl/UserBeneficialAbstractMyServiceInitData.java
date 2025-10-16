package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.BeneficialSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialSummaryInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.UserBeneficialPackageSummaryInfoPCNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.UserBeneficialSummaryInfoPCNewDTO;
import com.jd.newnethp.diag.front.center.service.familydoctor.FamilyDoctorRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Classname UserBeneficialAbstractMyServiceInitData
 * @Description 权益数据初始化
 * @Date 2023/1/10 7:25 下午
 * @Created by xuheng
 */
@Service("UserBeneficialAbstractMyServiceInitData")
public class UserBeneficialAbstractMyServiceInitData extends AbstractMyServiceInitData{
    @Autowired
    private FamilyDoctorRemoteService familyDoctorRemoteService;
    @Override
    protected int beenCount(MyServiceParam param) {
        BeneficialSummaryInfoDTO beneficialES = familyDoctorRemoteService.queryAllBeneficialES(param.getUserPin());
        int count = 0;
        if (beneficialES != null && CollectionUtil.isNotEmpty(beneficialES.getExpiredBeneficialList())){
            count = count + beneficialES.getExpiredBeneficialList().size();
        }
        if (beneficialES != null && CollectionUtil.isNotEmpty(beneficialES.getUsableBeneficialList())){
            count = count + beneficialES.getUsableBeneficialList().size();
        }
        if (beneficialES != null && CollectionUtil.isNotEmpty(beneficialES.getExpiredPackageList())){
            count = count + beneficialES.getExpiredPackageList().size();
        }
        if (beneficialES != null && CollectionUtil.isNotEmpty(beneficialES.getUsablePackageList())){
            count = count + beneficialES.getUsablePackageList().size();
        }
        return count;
    }

    @Override
    protected void beenInitData(MyServiceParam param, MyDoctorServiceListNewDTO dto) {
        BeneficialSummaryInfoDTO beneficialSummaryInfoDTO = familyDoctorRemoteService.queryAllBeneficialES(param.getUserPin());
        if(beneficialSummaryInfoDTO != null){

            List<UserBeneficialPackageSummaryInfoDTO> usablePackageList1 = beneficialSummaryInfoDTO.getUsablePackageList();
            List<UserBeneficialSummaryInfoDTO> usableBeneficialList1 = beneficialSummaryInfoDTO.getUsableBeneficialList();
            List<UserBeneficialPackageSummaryInfoDTO> expiredPackageList1 = beneficialSummaryInfoDTO.getExpiredPackageList();
            List<UserBeneficialSummaryInfoDTO> expiredBeneficialList1 = beneficialSummaryInfoDTO.getExpiredBeneficialList();
            /**
             * 可用的用户权益包摘要信息
             */
            List<UserBeneficialPackageSummaryInfoPCNewDTO> usablePackageList = null;
            if(CollectionUtil.isNotEmpty(usablePackageList1)) {
                usablePackageList = new ArrayList<>();
                for (UserBeneficialPackageSummaryInfoDTO userBeneficialPackageSummaryInfoDTO : usablePackageList1) {
                    UserBeneficialPackageSummaryInfoPCNewDTO userBeneficialPackageSummaryInfoPCDTO = new UserBeneficialPackageSummaryInfoPCNewDTO();
                    BeanUtil.copyProperties(userBeneficialPackageSummaryInfoDTO, userBeneficialPackageSummaryInfoPCDTO);
                    usablePackageList.add(userBeneficialPackageSummaryInfoPCDTO);
                }
            }

            /**
             * 可用的用户权益摘要信息【仅包含不再权益包下的权益信息】
             */
            List<UserBeneficialSummaryInfoPCNewDTO> usableBeneficialList = null;
            if(CollectionUtil.isNotEmpty(usableBeneficialList1)) {
                usableBeneficialList = new ArrayList<>();
                for (UserBeneficialSummaryInfoDTO userBeneficialSummaryInfoDTO : usableBeneficialList1) {
                    UserBeneficialSummaryInfoPCNewDTO userBeneficialSummaryInfoPCDTO = new UserBeneficialSummaryInfoPCNewDTO();
                    BeanUtil.copyProperties(userBeneficialSummaryInfoDTO, userBeneficialSummaryInfoPCDTO);
                    usableBeneficialList.add(userBeneficialSummaryInfoPCDTO);
                }
            }
            /**
             * 过期的用户权益摘要信息
             */
            List<UserBeneficialPackageSummaryInfoPCNewDTO> expiredPackageList = null;
            if(CollectionUtil.isNotEmpty(expiredPackageList1)) {
                expiredPackageList = new ArrayList<>();
                for (UserBeneficialPackageSummaryInfoDTO userBeneficialPackageSummaryInfoDTO : expiredPackageList1) {
                    UserBeneficialPackageSummaryInfoPCNewDTO userBeneficialPackageSummaryInfoPCDTO = new UserBeneficialPackageSummaryInfoPCNewDTO();
                    BeanUtil.copyProperties(userBeneficialPackageSummaryInfoDTO, userBeneficialPackageSummaryInfoPCDTO);
                    expiredPackageList.add(userBeneficialPackageSummaryInfoPCDTO);
                }
            }
            /**
             * 过期的用户权益信息【仅包含不再权益包下的权益信息】
             */
            List<UserBeneficialSummaryInfoPCNewDTO> expiredBeneficialList = null;
            if(CollectionUtil.isNotEmpty(expiredBeneficialList1)) {
                expiredBeneficialList = new ArrayList<>();
                for (UserBeneficialSummaryInfoDTO userBeneficialPackageSummaryInfoDTO : expiredBeneficialList1) {
                    UserBeneficialSummaryInfoPCNewDTO userBeneficialSummaryInfoPCDTO = new UserBeneficialSummaryInfoPCNewDTO();
                    BeanUtil.copyProperties(userBeneficialPackageSummaryInfoDTO, userBeneficialSummaryInfoPCDTO);
                    expiredBeneficialList.add(userBeneficialSummaryInfoPCDTO);
                }
            }
            dto.setUsablePackageList(usablePackageList);
            dto.setUsableBeneficialList(usableBeneficialList);
            dto.setExpiredPackageList(expiredPackageList);
            dto.setExpiredBeneficialList(expiredBeneficialList);
        }
    }
}
