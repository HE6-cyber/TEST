package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;

import java.util.List;
import java.util.concurrent.Future;

/**
 * 动态数据异步处理服务
 * author zhangshaodi
 *
 * @date 2023/1/18 20:27
 */
public interface DynamicInformationAsyncService {

    /**
     * @param dynamicInformationDTO
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @param dynamicInformationParam
     * @param logId
     * @return
     */
    Future<List<String>> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam, String logId, String traceId);
}
