package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetailafter;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 屏蔽返回字段
 *
 * @author pengdeman
 */
@Slf4j
@Component("setReturnField")
public class SetReturnFieldUnitImpl implements DoctorDetailAfterBuildServiceUnit {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_after_setReturnField", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        List<String> fieldConfig = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, "doctor_detail_frame_after_setReturnField", String.class);
        if (CollectionUtils.isEmpty(fieldConfig)) {
            return;
        }
        log.info("doctor_detail_frame_after_setReturnField fieldConfig={}", JsonUtil.toJSONString(fieldConfig));
        Field[] fields = doctorDetailResponse.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (fieldConfig.contains(field.getName())) {
                field.setAccessible(true);
                try {
                    field.set(doctorDetailResponse, null);
                } catch (IllegalAccessException e) {
                    log.error("doctor_detail_frame_after_setReturnField error=", e);
                }
            }
        }
    }
}
