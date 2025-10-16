package com.jd.newnethp.diag.front.center.service.rpc.jingbean;

import com.jd.newnethp.diag.front.center.common.domain.JPeasRequestParam;

/**
 * 京豆交易接口
 * author zhangshaodi
 *
 * @date 2022/8/24 10:12
 */
public interface JingBeanJsfFacadeRpc {
    /**
     * 藏经阁配置 http://cjg.jd.com/admin/integration/demand/demandTplDetail?id=1177320
     * 接口文档 http://cjg.jd.com/web/methodextend/11735?interId=11730
     * 查用户京豆余额
     * @param userPin
     * @return
     */
    Integer balanceBeans(String userPin);

    /**
     * 发放京豆
     * @param userPin
     * @return
     */
    Boolean incomeBeans(JPeasRequestParam jPeasRequestParam);
}
