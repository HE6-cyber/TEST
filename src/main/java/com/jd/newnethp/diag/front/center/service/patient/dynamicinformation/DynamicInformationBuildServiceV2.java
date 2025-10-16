package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation;

import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;

import java.util.List;

/**
 * 构建对应的动态数据
 * author zhangshaodi
 *
 * @date 2023/1/18 16:06
 */
public interface DynamicInformationBuildServiceV2 {

    /**
     *
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @param dynamicInformationParam
     * @return
     */
    List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam);
}
