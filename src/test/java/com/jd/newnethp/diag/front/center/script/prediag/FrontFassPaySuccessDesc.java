package com.jd.newnethp.diag.front.center.script.prediag;

import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 电话支付成功返回的文案
 */
public class FrontFassPaySuccessDesc extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("FrontFassPaySuccessDesc script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();
        Map param = binding.getVariables();
        if (Objects.isNull(param) || Objects.isNull(param.get("diagId")) || Objects.isNull(param.get("pin"))) {
            logger.error("FrontFassPaySuccessDesc script param is null");
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        DiagInfoDTO diagInfo = diagDetailInfoRpc.queryDiagInfoByDiagId((String) param.get("pin"), (Long) param.get("diagId"));
        if (Objects.nonNull(diagInfo) && Objects.nonNull(diagInfo.getDiagType()) && Objects.equals(diagInfo.getDiagType(), DiagTypeEnum.PHONE.getId())) {
            result.put("paySuccessDesc", "支付成功");
        }

        logger.info("FrontFassPaySuccessDesc script result={}", JsonUtil.toJSONString(result));
        return result;
    }
}
