package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

/**
 * 热门搜索rpc
 *
 * @author jinxin25
 * @date 2018-12-11 19:52:33
 */
public interface HotSearchRpc {

    /**
     * rpc获取热搜词
     *
     * @param channelId
     * @return String
     */
    String getHotSearchWord(Integer channelId);
}
