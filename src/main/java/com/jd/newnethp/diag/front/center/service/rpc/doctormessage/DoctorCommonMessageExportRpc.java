package com.jd.newnethp.diag.front.center.service.rpc.doctormessage;

import com.jd.jdh.doctor.message.export.param.TemplateMessageParam;

/**
 * 医生端通用消息发送接口
 * @author chenweixu3
 * @date 2023/2/23 2:30 PM
 **/
public interface DoctorCommonMessageExportRpc {

    /**
     * 医生端-通用咚咚模板消息发送接口
     * @param templateMessageParam
     * @return
     */
    Boolean sendTemplateMessage(TemplateMessageParam templateMessageParam);

}