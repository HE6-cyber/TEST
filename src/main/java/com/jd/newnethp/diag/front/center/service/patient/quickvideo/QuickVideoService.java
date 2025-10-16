package com.jd.newnethp.diag.front.center.service.patient.quickvideo;

/**
 *
 */

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.quickvideo.FindDoctorResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.quickvideo.PatientCallVideoResultDTO;

/**
 * 急速视频相关功能接口
 *
 * @author wangyongpeng11
 * @date 2019-12-20 14:55
 */
public interface QuickVideoService {

    /**
    * @Description: 急速视频寻找空闲医生
    * @param: userPin
    * @param: diagId
    * @return:
    * @Author: zhangkai317
    * @Date: 2020/7/16
    */
    FindDoctorResultDTO findQuickVideoDoctor(String userPin, Long diagId);

    /**
    * @Description: 患者呼叫医生
    * @Param: 
    * @return: 
    * @Author: zhangkai317
    * @Date: 2020/7/17
    */
    PatientCallVideoResultDTO patientCallVideo(String userPin, Long diagId);

}
