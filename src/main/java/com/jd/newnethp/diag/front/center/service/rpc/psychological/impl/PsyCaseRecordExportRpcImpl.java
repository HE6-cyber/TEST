package com.jd.newnethp.diag.front.center.service.rpc.psychological.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.components.zootopia.joy.export.domain.CommonParam;
import com.jd.newnethp.diag.front.center.service.rpc.psychological.PsyCaseRecordExportRpc;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.diag.client.psycaserecord.dto.DoctorWorkInfo;
import com.jdh.nethp.doctor.diag.client.psycaserecord.param.PsyCaseRecordParam;
import com.jdh.nethp.doctor.diag.client.psycaserecord.service.PsyCaseRecordExport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2023-07-21 21:30
 */
@Service
public class PsyCaseRecordExportRpcImpl implements PsyCaseRecordExportRpc {

    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(PsyCaseRecordExportRpcImpl.class);

    @Resource
    private PsyCaseRecordExport psyCaseRecordExport;

    /**
     * 查询问诊单的推荐咨询师集合
     *
     * @param psyCaseRecordParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.psychological.impl.PsyCaseRecordExportRpcImpl.getRecommendDoctorInfo")
    public List<DoctorWorkInfo> getRecommendDoctorInfo(PsyCaseRecordParam psyCaseRecordParam) {
        logger.info("PsyCaseRecordExportRpcImpl-->getRecommendDoctorInfo start, psyCaseRecordParam={}", JsonUtil.toJSONString(psyCaseRecordParam));
        try{
            JsfResult<List<DoctorWorkInfo>> result = psyCaseRecordExport.getRecommendDoctorInfo(new CommonParam(), psyCaseRecordParam);
            logger.info("PsyCaseRecordExportRpcImpl-->getRecommendDoctorInfo end, result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
            }
            return result.getData();
        }catch (Throwable t){
            logger.error("PsyCaseRecordExportRpcImpl-->getRecommendDoctorInfo 业务异常, exception:", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }
}
