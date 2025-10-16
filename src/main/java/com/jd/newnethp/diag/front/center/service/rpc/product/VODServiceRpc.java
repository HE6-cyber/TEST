package com.jd.newnethp.diag.front.center.service.rpc.product;

import com.jd.newnethp.diag.front.center.service.rpc.product.param.VideoMarkResultDTO;


public interface VODServiceRpc {

    /**
     * 根据流量信息获取视频播放信息
     * @param vid 视频ID
     * @return VideoMarkResultDTO 对象，包含视频播放相关信息
     */
    VideoMarkResultDTO getVideoPlayInfoByTrafficForCPlus(String vid);

    /**
     * 根据视频ID获取视频播放信息（按流量计费）
     * @param vid 视频ID
     * @return 视频播放信息
     */
    VideoMarkResultDTO getVideoPlayInfoByTraffic(Long vid);
}
