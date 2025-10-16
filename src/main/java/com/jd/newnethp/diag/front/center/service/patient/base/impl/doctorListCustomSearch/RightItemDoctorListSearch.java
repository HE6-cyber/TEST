package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListCustomSearch;

import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchCustomService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CustomDoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 自定义医生IDs
 * @author songyuntong1
 * @date 2022-10-13 11:09
 */
@Slf4j
@Component("rightItem")
public class RightItemDoctorListSearch implements DoctorListSearchCustomService {

    /**
     * 查询健管权益RPC
     */
    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Autowired
    private DuccUtil duccUtil;




    @Override
    public CustomDoctorListInfoDTO buildCustomDoctorListInfo(String pin, Map paramMap, Map extraParamMap) {
        Long beneficialId = null;
        try {
            beneficialId = Long.valueOf((String)paramMap.get("beneficialId"));
        } catch (NumberFormatException e) {
            log.error("RightItemDoctorListSearch->buildCustomDoctorListInfo|beneficialId不可转化为long型,beneficialId:{}",beneficialId,e);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        List<Long> doctorIds = this.queryBeneficialIdDoctorList(beneficialId,pin);
        log.info("RightItemDoctorListSearch->buildCustomDoctorListInfo|doctorIds:{}", JsonUtil.toJSONString(doctorIds));

        String doctorListConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIST_RIGHT_ITEM, "");

        DoctorListSearchSupportDTO supportDTO = new DoctorListSearchSupportDTO();
        CustomDoctorListInfoDTO customDoctorListInfoDto = new CustomDoctorListInfoDTO(doctorListConfig, doctorIds,supportDTO);
        return customDoctorListInfoDto;


    }

    private List<Long> queryBeneficialIdDoctorList(Long beneficialId,String pin) {

        List<EquityCategoryDoctorDTO> itemDoctorInfo = null;
        try {
            itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(beneficialId);
        } catch (Exception e) {
            log.error("RightItemDoctorListSearch|queryBeneficialIdDoctorList|查询权益ID绑定医生出错｜beneficialId:{}",beneficialId);
        }
        if (CollectionUtil.isEmpty(itemDoctorInfo)){
            return Lists.newArrayList();
        }
        //提取所有医生ID
        List<Long> doctorIds = itemDoctorInfo.stream().filter(d->Objects.equals(pin,d.getPatientPin())).map(EquityCategoryDoctorDTO::getDoctorId) .distinct() .collect(Collectors.toList());

        return doctorIds;
    }





}
