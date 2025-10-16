package com.jd.newnethp.diag.front.center.service.rpc.lbs;

import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;

/**
 * @Classname lbsServiceRpc
 * @Description IP/GIS服务
 * @Date 2021/12/23 9:07 AM
 * @Created by xuheng
 */
public interface LbsServiceRpc {

    /**
     * 根据经纬度查询地址信息(获取我侧维护GIS数据，性能优)
     * https://cf.jd.com/pages/viewpage.action?pageId=311060873
     * @param request
     * @return
     */
    Division getDivisionByP2p(P2pServiceRequest request);
}
