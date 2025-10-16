package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation;

import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CurrentContentFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;

import java.util.List;

/**
 * 动态信息
 * author zhangshaodi
 *
 * @date 2022/6/9 21:59
 */
public interface DynamicInformationService {
    /**
     * 获取首页头部动态信息
     * @param dynamicInformationParam
     * @return
     */
    DynamicInformationDTO getDynamicInformation(DynamicInformationParam dynamicInformationParam);

    /**
     * @param dynamicInformationParam
     * @return
     */
    DynamicInformationDTO getDynamicInformationFront(DynamicInformationParam dynamicInformationParam);

    /**
     * 获取医患最新会话
     * @param userPin
     * @param tenantType
     * @param startTime
     * @param endTime
     * @return
     */
    List<CurrentContentFrontDTO> queryCurrentSessionList(String userPin, String tenantType,String startTime,String endTime);


}
