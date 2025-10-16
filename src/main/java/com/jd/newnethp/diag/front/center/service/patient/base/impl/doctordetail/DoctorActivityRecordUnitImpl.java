package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 医生最近活跃记录
 *
 * 该组件已废弃，性能差，禁止使用
 * 新版本医生主页提供了单独查询接口查询医生问诊记录：NHPFCore_getDynamicInformationFront
 *
 * @author dupenglun
 * @date 2021-04-19 19:01
 */
@Deprecated
@Slf4j
@Component("activityRecord")
public class DoctorActivityRecordUnitImpl implements DoctorDetailServiceUnit {

    /**
     * 医生信息服务
     */
    @Autowired
    private DoctorInfoService doctorInfoService;

    /**
     * 全职医生类型
     */
    private static final Integer FULL_TIME = 2;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_activityRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        //全职医生不展示
        if (FULL_TIME.equals(doctorDetail.getJobType())) {
            log.info("doctor_detail_frame_activityRecord->doctor is fullTime");
            return;
        }
        try {
            List<String> activityRecords = new ArrayList<>();
            DiagESQueryExportParam queryParam = new DiagESQueryExportParam();
            Date now = new Date();
            //根据当前时间获取30分钟之前时间值
            Date queryTime = new Date(now.getTime() - 1800000);
            queryParam.setDoctorId(doctorDetail.getDoctorId());
            queryParam.setMinActivityTime(queryTime);
            queryParam.setUserPin(queryDoctorDetailParam.getPin());
            Pagination<NethpDiagVO> pageNethpDiagVO = doctorInfoService.queryDiagInfoList(queryParam);
            log.info("doctor_detail_frame_activityRecord->pageNethpDiagVO={}", JsonUtil.toJSONString(pageNethpDiagVO));
            if (pageNethpDiagVO.getData() != null) {
                List<NethpDiagVO> nethpDiags = pageNethpDiagVO.getData();
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                for (NethpDiagVO nethpDiag : nethpDiags) {
                    try {
                        //下单时间为空，跳出循环
                        if (StringUtils.isBlank(nethpDiag.getOrderTime())) {
                            continue;
                        }
                        Date activityTime = simpleDateFormat.parse(nethpDiag.getOrderTime());
                        String activity = "";
                        if (StringUtils.isNotBlank(nethpDiag.getDiagnoseStartTime())) {
                            activityTime = simpleDateFormat.parse(nethpDiag.getDiagnoseStartTime());
                        }
                        Long timeDiff = ((now.getTime() - activityTime.getTime()) / 1000);
                        String maskPatientName = MaskUtil.maskFirstName(nethpDiag.getPatientName());
                        //如果距当前时间小于一分钟，提示为S，否则为分钟
                        if (timeDiff < 60) {
                            activity = String.format("%s%s%s咨询过", timeDiff.toString(), "秒前", maskPatientName);
                        } else {
                            timeDiff = timeDiff / 60;
                            activity = String.format("%s%s%s咨询过", timeDiff.toString(), "分钟前", maskPatientName);
                        }
                        activityRecords.add(activity);
                    } catch (ParseException e) {
                        log.error("doctor_detail_frame_activityRecord-> ParseException error=", e);
                    }
                }
            }
            doctorDetailResponse.setActivityRecords(activityRecords);
        } catch (Exception e) {
            log.error("doctor_detail_frame_activityRecord-> error=", e);
        }
    }
}
