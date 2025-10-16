package com.jd.newnethp.diag.front.center.service.docotrlist.impl.getdoctorListInfo;

import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 通过权益查询医生列表
 *
 * @author songyuntong1
 * @date 2022-10-13 11:09
 */
@Slf4j
@Component("rightItemNew")
public class RightItemImpl implements GetDoctorListInfoService {

    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Override
    @JProfiler(jKey = "newnethpfront_component_GetDoctorListInfoService_rightItemNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param) {
        if (Objects.isNull(param.getExtendInfo())) {
            return null;
        }
        Map<String, Object> extendInfo = param.getExtendInfo();
        if (Objects.isNull(extendInfo.get("beneficialId"))) {
            return null;
        }
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        Long beneficialId = Long.valueOf(extendInfo.get("beneficialId").toString());
        List<Long> doctorIds = this.queryBeneficialIdDoctorList(beneficialId);
        log.info("GetDoctorIdsService->rightItemImpl->getDoctorIds->doctorIds={}", JsonUtil.toJSONString(doctorIds));
        doctorListInfo.setDoctorIds(doctorIds);
        return doctorListInfo;
    }

    private List<Long> queryBeneficialIdDoctorList(Long beneficialId) {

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
        return itemDoctorInfo.stream().map(EquityCategoryDoctorDTO::getDoctorId).collect(Collectors.toList());
    }

}
