package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationParam;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.service.DoctorTwDiagAvgDurationExportService;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorDiagAvgDurationExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author liliting1
 * @Date 2024/3/5
 * @Description:
 * @Version 1.0
 */
@Service
public class DoctorDiagAvgDurationExportServiceRpcImpl implements DoctorDiagAvgDurationExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private DoctorTwDiagAvgDurationExportService doctorTwDiagAvgDurationExportService;

    /**
     * 查询医生和同级别大盘医生待接诊等待时间
     *
     * @param doctorId
     * @return
     */
    @JProfiler(jKey = "rpc.DoctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public DoctorTwReceptDiagDurationDTO queryPersonTwReceptDuration(Long doctorId) {
        try {
            DoctorTwReceptDiagDurationParam param = new DoctorTwReceptDiagDurationParam();
            param.setDoctorId(doctorId);
            logger.info("DoctorDiagAvgDurationExportServiceRpcImpl->queryPersonTwReceptDuration-rpc-before,param={}", JsonUtil.toJSONString(param));
            JsfResult<DoctorTwReceptDiagDurationDTO> result = doctorTwDiagAvgDurationExportService.queryPersonTwReceptDuration(param, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorDiagAvgDurationExportServiceRpcImpl->queryPersonTwReceptDuration-rpc-end,result={}", JsonUtil.toJSONString(result));
            if (result.isSuccess() && result.getData() != null){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("DoctorDiagAvgDurationExportServiceRpcImpl->queryPersonTwReceptDuration-error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMON_QUERY_DOCTOR_DETAIL_ERROR,
                    String.format("医生待接诊等待时间查询服务出错，logid=%s,doctorId=%d", MDC.get(SystemConstant.RX_LOGID),doctorId));
        }
        return null;
    }
}
