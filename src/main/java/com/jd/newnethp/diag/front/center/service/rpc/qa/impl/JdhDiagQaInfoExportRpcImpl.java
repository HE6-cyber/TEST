package com.jd.newnethp.diag.front.center.service.rpc.qa.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.qa.JdhDiagQaInfoExportRpc;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.content.common.dto.DiagQaDTO;
import com.jdh.content.qa.export.JdhDiagQaInfoExport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author liliting1
 * @Date 2024/10/16
 * @Description:
 * @Version 1.0
 */
@Service
public class JdhDiagQaInfoExportRpcImpl implements JdhDiagQaInfoExportRpc {

    private static final Logger logger = LoggerFactory.getLogger(JdhDiagQaInfoExportRpcImpl.class);

    @Resource
    private JdhDiagQaInfoExport jdhDiagQaInfoExport;


    @JProfiler(jKey = "com.jd.front.JdhDiagQaInfoExportRpcImpl.queryQaList")
    public List<DiagQaDTO> queryQaList(List<Long> diagIdList){
        logger.info("JdhDiagQaInfoExportRpcImpl-->queryQaList start, param={}", JsonUtil.toJSONString(diagIdList));
        try{
            JsfResult<List<DiagQaDTO>> listJsfResult = jdhDiagQaInfoExport.queryQaList(diagIdList, ClientUtil.getRxClientDTO(null));
            logger.info("JdhDiagQaInfoExportRpcImpl-->queryQaList end, result={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())){
                throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
            }
            return listJsfResult.getData();
        }catch (Throwable t){
            logger.error("JdhDiagQaInfoExportRpcImpl-->queryQaList 业务异常, exception:", t);
            Profiler.businessAlarm(UmpKeyConstant.COMMON_LIST_QUERY, "查询医患交流列表异常,logId=" + MDC.get(SystemConstant.RX_LOGID));
        }
        return null;
    }

}
