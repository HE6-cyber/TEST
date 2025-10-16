package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生服务包
 * author zhangkai317
 *
 * @date 2022/4/6 15:31
 */
@Service("pageSupportServicePackageInit")
public class PageSupportServicePackageInitServiceImpl implements PageSupportInitData {
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    @Autowired
    private DuccUtil duccUtil;


    /**
     * 医生服务包
     */
    @Resource
    private DoctorServicePackageRpc doctorServicePackageRpc;
    @Override
    public void initData(PageSupportContext pageSupportContext) {

        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long doctorId = paramMap.get("doctorId") != null ? Long.valueOf(paramMap.get("doctorId").toString()) : null;
        String onLineChannelName = paramMap.get("onLineChannelName") != null ? String.valueOf(paramMap.get("onLineChannelName").toString()) : "nethp";
        if(Objects.nonNull(doctorId)){
            servicePackageProcess(pageSupportContext,doctorId,onLineChannelName);
            return;
        }

        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(Objects.isNull(diagInfoDTO)){
            return;
        }
        if(!Objects.equals(TenantTypeEnum.JD_JD.getCode(),diagInfoDTO.getTenantType())){
            return;
        }
        Long relDoctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId() ;
        if(Objects.isNull(relDoctorId)){
           return;
        }
        servicePackageProcess(pageSupportContext,relDoctorId,onLineChannelName);
    }

    private void servicePackageProcess(PageSupportContext pageSupportContext,Long doctorId,String onLineChannelName){

        boolean queryPackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SERVICE_PACKAGE_SWITCH, false);
        if (!queryPackageSwitch) {
            return;
        }
        List<ServicePackageClientDTO> servicePackageClientDTOS = doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(doctorId, onLineChannelName);
        if (CollectionUtil.isEmpty(servicePackageClientDTOS)) {
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_SERVICE_PACKAGE, servicePackageClientDTOS);
    }
}
