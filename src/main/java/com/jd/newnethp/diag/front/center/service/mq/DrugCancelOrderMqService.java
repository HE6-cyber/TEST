package com.jd.newnethp.diag.front.center.service.mq;

import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.export.mq.dto.DrugMqCancelDTO;

/**
 * MQ项目所需接口服务
 *
 * @author yinqikuo
 * @date 2021-01-18 11:24
 */
public interface DrugCancelOrderMqService {

    /**
     * 问诊单状态变更事件
     *
     * @return
     */
    Boolean drugCancelOrder(DrugMqCancelDTO drugMqCancelDTO);
}
