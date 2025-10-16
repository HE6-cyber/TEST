package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.settlement.purse.export.dto.BeneficialsQueryDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyDoctorServicePackageNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.service.familydoctor.FamilyDoctorRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Classname FamilyDoctorAbstractMyServiceInitData
 * @Description 家庭医生数据初始化
 * @Date 2023/1/10 6:33 下午
 * @Created by xuheng
 */
@Service("FamilyDoctorAbstractMyServiceInitData")
public class FamilyDoctorAbstractMyServiceInitData extends AbstractMyServiceInitData{
    @Autowired
    private FamilyDoctorRemoteService familyDoctorRemoteService;
    @Override
    protected int beenCount(MyServiceParam param) {
        BeneficialsQueryDTO queryDTO = new BeneficialsQueryDTO();
        queryDTO.setUserPin(param.getUserPin());
        queryDTO.setPageNo(param.getPageNum());
        queryDTO.setPageSize(1);
        Pagination<UserBeneficialDTO> userBeneficialDTOPagination = familyDoctorRemoteService.queryAllUserBeneficials(queryDTO);
        if (userBeneficialDTOPagination != null){
            return userBeneficialDTOPagination.getTotalCount();
        }
        return 0;
    }

    @Override
    protected void beenInitData(MyServiceParam param, MyDoctorServiceListNewDTO dto) {
        BeneficialsQueryDTO queryDTO = new BeneficialsQueryDTO();
        queryDTO.setUserPin(param.getUserPin());
        queryDTO.setPageNo(param.getPageNum());
        queryDTO.setPageSize(param.getPageSize());
        Pagination<UserBeneficialDTO> userBeneficialDTOPagination = familyDoctorRemoteService.queryAllUserBeneficials(queryDTO);
        Pagination<FamilyDoctorServicePackageNewDTO> familyDoctorServicePackageDTOPagination =  buildFamilyDoctorServicePackagePaginationResult(userBeneficialDTOPagination);
        if(familyDoctorServicePackageDTOPagination!=null) {
            dto.setFamilyDoctorServicePackageDTOS(familyDoctorServicePackageDTOPagination.getData());
        }
    }

    /**
     * 对象转换
     *
     * @param pagination of type Pagination<UserBeneficialDTO>
     * @return Result<Pagination < FamilyDoctorServicePackageDTO>>
     */
    private Pagination<FamilyDoctorServicePackageNewDTO> buildFamilyDoctorServicePackagePaginationResult(Pagination<UserBeneficialDTO> pagination) {

        Pagination<FamilyDoctorServicePackageNewDTO> packageDTOPagination = new Pagination<>();
        if(pagination != null) {
            packageDTOPagination.setPageNo(pagination.getPageNo());
            packageDTOPagination.setPageSize(pagination.getPageSize());
            packageDTOPagination.setTotalCount(pagination.getTotalCount());
            List<UserBeneficialDTO> data = pagination.getData();
            if(!CollectionUtil.isEmpty(data)) {
                List<FamilyDoctorServicePackageNewDTO> list = new ArrayList<>(data.size());
                packageDTOPagination.setData(list);
                for(UserBeneficialDTO userBeneficialDTO : data) {
                    list.add(buildFamilyDoctorServicePackageDTOViaUserBeneficialDTO(userBeneficialDTO));
                }
            }
        } else {
            packageDTOPagination.setPageNo(0);
            packageDTOPagination.setPageSize(0);
            packageDTOPagination.setTotalCount(0);
        }
        return packageDTOPagination;
    }

    /**
     * 对象转换
     *
     * @param userBeneficialDTO of type UserBeneficialDTO
     * @return FamilyDoctorServicePackageDTO
     */
    private FamilyDoctorServicePackageNewDTO buildFamilyDoctorServicePackageDTOViaUserBeneficialDTO(UserBeneficialDTO userBeneficialDTO) {

        FamilyDoctorServicePackageNewDTO familyDoctorServicePackageDTO = new FamilyDoctorServicePackageNewDTO();
        //因为权益系统对于未到时间的权益卡 返回的为状态是已生效未到开始时间，需要转换给前端
        Integer currentStatus = userBeneficialDTO.getCurrentStatus();
        if(userBeneficialDTO != null && userBeneficialDTO.getCurrentStatus() != null && userBeneficialDTO.getCurrentStatus() == 2 && DateUtil.compareDate(userBeneficialDTO.getEffectiveDate(), new Date()) == 1){
            currentStatus = 1;
        }
        familyDoctorServicePackageDTO
                .setBeneficialId(userBeneficialDTO.getBeneficialId())
                .setEffectiveDate(userBeneficialDTO.getEffectiveDate())
                .setExpiryDate(userBeneficialDTO.getExpiryDate())
                .setCurrStatus(currentStatus)
                .setResidueCount(userBeneficialDTO.getResidueCount())
                .setTotalCount(userBeneficialDTO.getTotalCount())
                .setHospitalGrades(userBeneficialDTO.getHospitalGrades())
                .setAdvantageDescriptions(userBeneficialDTO.getAdvantageDescriptions())
                .setBeneficialName(userBeneficialDTO.getBeneficialName())
                .setExpiryDateFormat(DateUtil.formatDate(userBeneficialDTO.getExpiryDate(), "yyyy.MM.dd"))
                .setServiceIntroduces(userBeneficialDTO.getServiceIntroduces())
                .setSkuId(userBeneficialDTO.getSkuId())
                .setUseFlag(userBeneficialDTO.getUseFlag())
                .setBeneficialType(userBeneficialDTO.getBeneficialType())
                .setDoctorPins(userBeneficialDTO.getDoctorPins())
                .setSettleAddPriceCodes(userBeneficialDTO.getSettleAddPriceCodes())
                .setBeneficialProvider(userBeneficialDTO.getBeneficialProvider());
        return familyDoctorServicePackageDTO;
    }
}
