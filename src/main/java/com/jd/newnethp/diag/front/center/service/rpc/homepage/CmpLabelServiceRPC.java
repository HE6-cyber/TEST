package com.jd.newnethp.diag.front.center.service.rpc.homepage;

import com.jd.newnethp.diag.patient.center.export.core.dto.CmpLabelDTO;

import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-09-18 14:48
 */
public interface CmpLabelServiceRPC {

    /**
     * 获取患者疾病分类标签
     * @param parentId
     * @return
     */
    List<CmpLabelDTO> getDiseaseClassifyTagByParentId(String parentId);

}
