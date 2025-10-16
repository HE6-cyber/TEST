package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryDoctorDiagNumExportRpc;
import com.jd.newnethp.in.diag.export.diaglist.DoctorDiagNumExport;
import com.jd.newnethp.in.diag.export.diaglist.dto.DoctorDiagNumDto;
import com.jd.newnethp.in.diag.export.diaglist.param.DoctorDiagNumParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 诊中会话查询rpc
 * <p>
 * author zhangshaodi
 *
 * @date 2022/7/5 17:32
 */
@Service
public class ImQueryDoctorDiagNumExportRpcImpl implements ImQueryDoctorDiagNumExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 查询医生待接诊数+待回复数
     */
    @Autowired
    private DoctorDiagNumExport doctorDiagNumExport;

    /**
     * 查询医生的待接诊数
     * @param doctorDiagNumParam
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.diagIn.ImQueryDoctorDiagNumExportRpcImpl.queryTabelCount", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDiagNumDto queryTabelCount(DoctorDiagNumParam doctorDiagNumParam) {
        try {
            logger.info("ImQueryDoctorDiagNumExportRpcImpl-->queryTabelCount doctorDiagNumParam={}", JsonUtil.toJSONString(doctorDiagNumParam));
            JsfResult<DoctorDiagNumDto> listResult = doctorDiagNumExport.queryTabelCount(RxClientUtil.getRxClientDTO("queryTabelCount"), doctorDiagNumParam);
            logger.info("ImQueryDoctorDiagNumExportRpcImpl-->queryTabelCount listResult={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && listResult.getData() != null) {
                return listResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryDoctorDiagNumExportRpcImpl-->queryTabelCount error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}
