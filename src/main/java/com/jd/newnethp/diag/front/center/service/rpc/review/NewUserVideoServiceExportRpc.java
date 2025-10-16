package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.VideoDiagNewUserDataDTO;

/**
 * 根据用户PIN查询是否下过视频单RPC
 *
 * @author liuxioaye9
 */
public interface NewUserVideoServiceExportRpc {

    /**
     * 根据用户PIN查询是否下过视频单。
     * @param videoDiagNewUserDataDTO 包含用户PIN的数据传输对象。
     * @return 如果查询成功，返回包含查询结果的数据传输对象；否则返回null。
     */
    VideoDiagNewUserDataDTO queryVideoDiagInfoByUserPin(VideoDiagNewUserDataDTO videoDiagNewUserDataDTO) ;

}
