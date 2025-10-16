package com.jd.newnethp.diag.front.center.service.docotrlist.impl.getdoctorListInfo;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 解忧树洞获取医生列表id组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("treeHole")
public class TreeHoleImpl implements GetDoctorListInfoService {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "newnethpfront_component_GetDoctorListInfoService_treeHole", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param) {
        log.info("GetDoctorListInfoService->TreeHoleImpl->getDoctorIds->start");
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        List<Long> doctorIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.TREE_HOLE_DOCTOR_ID, Long.class);
        log.info("GetDoctorListInfoService->TreeHoleImpl->getDoctorIds->doctorIds={}", JsonUtil.toJSONString(doctorIds));
        doctorListInfo.setDoctorIds(doctorIds);
        return doctorListInfo;
    }
}
