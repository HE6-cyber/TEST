package com.jd.newnethp.diag.front.center.service.rpc.scale;

import com.jd.health.scale.export.dto.AnswerSheetDTO;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.AnswerSheetParam;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.ScaleSearchParam;
import com.jd.health.scale.export.param.TenantParam;

import java.util.List;

/**
 * 量表
 *
 * @author zhangkai317
 */
public interface ScaleExportServiceRpc {

    /**
     * 查询量表
     *
     * @param scaleInfoParam
     * @param tenantParam
     * @return
     */
    ScaleInfoDTO queryScaleInfo(ScaleInfoParam scaleInfoParam, TenantParam tenantParam);

    /**
     * 根据量表Id批量查询量表
     *
     * @param scaleParam
     * @param tenantParam
     * @return
     */
    List<ScaleInfoDTO> queryScaleInfoList(ScaleInfoParam scaleParam, TenantParam tenantParam);


    AnswerSheetDTO queryAnswerSheet(AnswerSheetParam param, TenantParam tenantParam);

    /**
     * 根据医患查询量表
     * @param scaleSearchParam
     * @return
     */
    List<ScaleInfoDTO> searchScale(ScaleSearchParam scaleSearchParam);


    /**
     * 根据量表查询
     */
    List<ScaleInfoDTO> batchQueryScaleInfo(ScaleInfoParam scaleInfoParam);

}
