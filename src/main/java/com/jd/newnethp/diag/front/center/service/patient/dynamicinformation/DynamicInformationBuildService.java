package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation;

import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;

/**
 * 动态信息构建
 * author zhangshaodi
 *
 * @date 2022/9/20 10:34
 */
public interface DynamicInformationBuildService {

    /**
     *
     * @param information
     * @param dynamicInformationParam
     * @param dynamicInformationConfigDTO
     * @param dynamicInformation
     */
    void dynamicInformationBuild(String information,DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO,DynamicInformationDTO dynamicInformation);

}
