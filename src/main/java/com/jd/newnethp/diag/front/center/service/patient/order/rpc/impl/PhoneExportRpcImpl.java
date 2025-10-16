package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.PhoneExportRpc;
import com.jd.newnethp.media.diag.export.media.RecordExport;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.ump.annotation.JProEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-11 10:02
 */
@Service
public class PhoneExportRpcImpl implements PhoneExportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 电话类型
     */
    public static final String PHONE_COMMON_TYPE="10";

    @Autowired
    private RecordExport recordExport;

    /**
     * 电话跟问诊单关联的话businessId传问诊单号diagid,businessType传10,其他特定类型查询规则请联系接口人指定
     * https://cf.jd.com/pages/viewpage.action?pageId=802883514
     * @param diagId
     */
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.PhoneExportRpcImpl.getPhoneRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<MeetingCallRecordSumDTO> getRecordByDiagId(Long diagId){
        logger.info("PhoneExportRpcImpl.getPhoneRecord,param,diagId:{}",diagId);
        Result<List<MeetingCallRecordSumDTO>>  result=recordExport.queryRecordSumByBusIdAndType(RxClientUtil.getRxClientDTO(""),String.valueOf(diagId),PHONE_COMMON_TYPE);
        logger.info("PhoneExportRpcImpl.getPhoneRecord,param,result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

}
