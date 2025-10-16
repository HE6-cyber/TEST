package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.impage.dto.PatientImPageSwitch;

import java.util.List;

/**
 * 互医患者IM页JSF接口
 * @author ：zhangna12
 * @date ：2023/12/4 11:18 下午
 */
public interface PatientImPageExportRpc {

    Object pageSupport(Long diagId, String userPin, String pageId);

    /**
     * 患者进入问诊切量接口
     * @param patientImPageSwitchList
     * @return
     */
    Object getEnterDiagSwitchJsf(List<PatientImPageSwitch> patientImPageSwitchList);

}