package com.jd.newnethp.diag.front.center.service.patient.mq;

/**
 *
 * @author wangmeng247
 * @date 2019/12/10 18:06:33
 */
public interface DiagService {

    /**
     * 发送追问包
     * @param diagId
     * @return
     */
    Boolean sendGoAskPackage(Long diagId);





}
