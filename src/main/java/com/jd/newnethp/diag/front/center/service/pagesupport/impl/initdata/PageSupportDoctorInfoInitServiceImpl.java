package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForAppExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportDoctorInfoInit")
public class PageSupportDoctorInfoInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorInfoInitServiceImpl.class);

    @Autowired
    private DoctorInfoForAppExportServiceRpc doctorInfoForAppExportServiceRpc;

    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        //设置默认值
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AVERAGE_RESPONSEZ_TIME, 0);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_PROFESSION_DOCTOR, false);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportDoctorInfoInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        Long doctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId();
        //查医生详情，获取平均接诊时长
        DoctorDetailParam doctorDetailParam = new DoctorDetailParam();
        doctorDetailParam.setDoctorId(doctorId);
        doctorDetailParam.setPin(pageSupportContext.getUserPin());
        DoctorInfoDetailDTO doctorInfoDetailDTO = doctorInfoForAppExportServiceRpc.queryDoctorDetail(doctorDetailParam);
        if(doctorInfoDetailDTO == null){
            return;
        }
        if (doctorInfoDetailDTO != null && doctorInfoDetailDTO.getAverageResponseTime() != null) {
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AVERAGE_RESPONSEZ_TIME, doctorInfoDetailDTO.getAverageResponseTime().longValue());
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorInfoDetailDTO.getDoctorId());
            if (responseTimeDTO != null) {
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AVERAGE_RESPONSE_TIME_DTO, responseTimeDTO);
            }
            for(ProfessionInfoDTO professionInfo : doctorInfoDetailDTO.getProfessionInfoList()) {
                if (professionInfo != null && professionInfo.getProfessionType() != null && professionInfo.getProfessionType() == 1) {
                    pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_PROFESSION_DOCTOR, true);
                    break;
                }
            }
        }
    }
}
