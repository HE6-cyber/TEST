package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.media.dto.AppointmentChangeRecordDTO;

import java.util.List;


/**
* @ClassName : InDiagMobileExportRpc
* @Description : 诊中查询历次问诊单修改记录
* @Author : ext.guoshuai5
* @Date: 2022/7/12 14:49
*/
public interface InDiagMobileExportRpc {


    /**
     * 查询历次问诊单修改记录
     * @param diagId
     * @return
     */
    List<AppointmentChangeRecordDTO> queryAppointTimeRecordList(Long diagId);
}
