package com.jd.newnethp.diag.front.center.service.rpc.hospital;

import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;

import java.util.List;

/**
 * 实体标签关系RPC
 *
 * @author pengdeman
 */
public interface EntityTagRelationExportServiceRpc {

    /**
     * 批量查询标签信息
     * 接口文档：https://joyspace.jd.com/pages/87xSyeLyeTqEIZqj8N3U
     *
     * @param param 入参
     * @return 标签集合
     */
    @Deprecated
    List<EntityTagRelationDTO> queryEntityTagRelationList(EntityTagRelationParam param);

    /**
     * 批量查询标签
     * 接口文档：https://joyspace.jd.com/pages/87xSyeLyeTqEIZqj8N3U
     * 接口文档：http://nethp.document.jd.com/docs/home/1346350057249157/1391578310727428
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param param 入参
     * @return 标签集合
     */
    List<EntityTagRelationClientDTO> queryEntityTagInfoList(String usageScenario, EntityTagRelationParam param);

}
