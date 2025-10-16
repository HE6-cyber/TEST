package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

import java.util.List;
import java.util.Map;

/**
 * 描述 用户操作标记RPC
 * author zhangshaodi
 *
 * @date 2021/7/8 11:21
 */
public interface UserOperateMarkExportRpc {
    /**
     * 是否标记过
     * @param userOperateMarkDTO
     * @return
     */
    Boolean isRead(UserOperateMarkDTO userOperateMarkDTO);

    /**
     * 批量查询是否标记过
     * @param userOperateMarkDTOList
     * @return
     */
    Map<Long,Boolean> isReadBatch(List<UserOperateMarkDTO> userOperateMarkDTOList);

    /**
     * 标记
     * @param userOperateMarkDTO
     * @return
     */
    Boolean markRead(UserOperateMarkDTO userOperateMarkDTO);

    /**
     * 用户标记详情
     * @param userOperateMarkDTO
     * @return
     */
    UserOperateMarkDTO operateDetail(UserOperateMarkDTO userOperateMarkDTO);
}
