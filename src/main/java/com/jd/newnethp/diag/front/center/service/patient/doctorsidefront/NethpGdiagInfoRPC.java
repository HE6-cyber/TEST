package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront;

import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2020-05-20 14:42
 */
public interface NethpGdiagInfoRPC {

    /**
     * 会诊详情
     * @param doctorPin
     * @param gdiagId
     * @return
     */
    ConsultationInfoDTO getConsultationDetail(String doctorPin, Long gdiagId);


}
