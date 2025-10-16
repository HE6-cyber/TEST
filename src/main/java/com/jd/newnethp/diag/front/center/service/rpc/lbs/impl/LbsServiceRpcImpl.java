package com.jd.newnethp.diag.front.center.service.rpc.lbs.impl;

import com.jd.lbs.position.rpc.export.LbsRpcService;
import com.jd.lbs.position.rpc.export.request.LbsServiceRequest;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.lbs.position.rpc.export.response.LbsServiceResponse;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Classname lbsServiceRpcImpl
 * @Description IP/GIS服务
 * @Date 2021/12/23 9:11 AM
 * @Created by xuheng
 */
@Service
public class LbsServiceRpcImpl implements LbsServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());


    /**
     * IP/GIS服务
     */
    @Autowired
    private LbsRpcService lbsRpcService;
    /**
     * 根据经纬度查询地址信息(获取我侧维护GIS数据，性能优)
     * https://cf.jd.com/pages/viewpage.action?pageId=311060873
     *
     * @param request
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.Lbs.LbsServiceRpcImpl.getDivisionByP2p", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Division getDivisionByP2p(P2pServiceRequest request) {
        LbsServiceRequest lbsServiceRequest = new LbsServiceRequest();
        lbsServiceRequest.setAppId("bf19829c996ff26778a2b140f66b1245");
        lbsServiceRequest.setRequest(request);
        try {
            logger.info("LbsServiceRpcImpl.getDivisionByP2p before,param={}",JsonUtil.toJSONString(lbsServiceRequest));
            LbsServiceResponse<Division> divisionByP2p = lbsRpcService.getDivisionByP2p(lbsServiceRequest);
            logger.info("LbsServiceRpcImpl.getDivisionByP2p after,result={}",JsonUtil.toJSONString(divisionByP2p));
            if (divisionByP2p != null && Integer.valueOf(0).equals(divisionByP2p.getCode())){
                return divisionByP2p.getData();
            }
        } catch (Exception e) {
            logger.error("LbsServiceRpcImpl.getDivisionByP2p is error",e);
        }
        return null;
    }
}
