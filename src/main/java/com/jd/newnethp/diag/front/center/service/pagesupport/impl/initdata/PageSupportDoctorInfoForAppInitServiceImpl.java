package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportDoctorInfoForAppInit")
public class PageSupportDoctorInfoForAppInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorInfoForAppInitServiceImpl.class);

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long doctorId = paramMap.get("doctorId") != null ? Long.valueOf(paramMap.get("doctorId").toString()) : null;
        String tenantId = paramMap.get("tenantId") != null ? paramMap.get("tenantId").toString() : null;
        if(doctorId != null) {
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(doctorId);
            doctorDetailClientParam.setTenantId(StringUtil.isBlank(tenantId) ? "JD8888" : tenantId);
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO_CLIENT, doctorBaseInfoClientDTO);
            return;
        }
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportDoctorInfoInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
        queryParam.setDoctorPin(diagInfoDTO.getReceptionDoctorPin() != null ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
        queryParam.setTenantId(diagInfoDTO.getTenantType());
        queryParam.setDoctorId(diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId());
        queryParam.setStatus(-1);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO_CLIENT, doctorBaseInfoClientDTO);
    }
}
