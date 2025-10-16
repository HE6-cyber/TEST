package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;

/**
 *
 *门诊大厅 问诊单状态取消 逻辑处理
 * @author liujiangshan1
 * @date 2022-04-08 10:05
 */
public interface PatientHallHandler {
    /**
     * 处理问诊单取消事件
     * @param param
     * @return
     */
    boolean handlerOrderCancel(NethpDiagEventParam param);

    /**
     * 处理问诊单结束事件
     * @param param
     * @return
     */
    boolean handlerOrderFinish(NethpDiagEventParam param);


    /**
     * 缓存用户提单记录
     *
     * @param param
     * @return
     */
    boolean cacheUserOrderScore(NethpDiagEventParam param);

}
