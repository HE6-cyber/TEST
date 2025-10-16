package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.NethpDoctorTagRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpDoctorTagQueryParam;
import com.jdh.nethp.doctor.base.client.service.relation.NethpDoctorTagQueryExportClient;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * @Classname NethpDoctorTagRpcImpl
 * @Description 医生标签RpcImpl
 * @Date 2024/2/23 6:13 下午
 * @Created by xuheng
 */
@Service
public class NethpDoctorTagRpcImpl implements NethpDoctorTagRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private NethpDoctorTagQueryExportClient nethpDoctorTagQueryExportClient;


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.doctor.impl.NethpDoctorTagRpcImpl.queryDoctorTagAggList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, List<EntityTagRelationDTO>> queryDoctorTagAggList(NethpDoctorTagQueryParam param) {
        logger.info("NethpDoctorTagRpcImpl-->queryDoctorTagAggList param={}", JsonUtil.toJSONString(param));
        JsfResult<Map<Long, List<EntityTagRelationDTO>>> result = nethpDoctorTagQueryExportClient.queryDoctorTagAggList(param, RxClientUtil.getNhpClientInfo(FrontConstant.APP_NAME));
        logger.info("NethpDoctorTagRpcImpl-->queryDoctorTagAggList result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }
}
