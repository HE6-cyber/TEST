package com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsLabelRuleServiceImpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsDTO;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBits;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsContext;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsLabelRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 描述 新人专享
 * author zhangshaodi
 *
 * @date 2022/5/8 16:04
 */
@Service("exclusiveForNewcomers")
public class ExclusiveForNewcomersImpl implements ConfigBitsLabelRuleService {
    private Logger logger = LogUtil.getLogger(ExclusiveForNewcomersImpl.class);

    private static final String SUPPLEMENT_KEY = "newCustomer";

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;
    @Override
    public Boolean runCheck(ConfigBitsDTO configBitsDTO, ConfigBits configBits, ConfigBitsContext preDiagContext, Map<String, JSONObject> supplementConfig) {
        logger.info("ExclusiveForNewcomersImpl-->runCheck");
        String userPin = preDiagContext.getUserPin();

        Boolean newUser = rightsInfoExportRpc.isNewUser(userPin);
        logger.info("ExclusiveForNewcomersImpl newUser userPin={},newUser={}",preDiagContext.getUserPin(),newUser);
        if(newUser){
            logger.info("ExclusiveForNewcomersImpl userPin={},展示新人专享",preDiagContext.getUserPin());
            configBitsDTO.setCardLabel("新人专享");
            configBitsDTO.setInitialPrice(configBits.getPrice());
            configBitsDTO.setPrice(new BigDecimal(1));
            if(MapUtils.isNotEmpty(supplementConfig) && Objects.nonNull(supplementConfig.get(SUPPLEMENT_KEY))){
                JSONObject jsonObject = supplementConfig.get(SUPPLEMENT_KEY);
                configBitsDTO.setCardLabel(jsonObject.getString("cardLabel"));
                configBitsDTO.setInitialPrice(new BigDecimal(jsonObject.getString("initialPrice")));
                configBitsDTO.setPrice(new BigDecimal(jsonObject.getString("price")));
            }
        }
        logger.info("ExclusiveForNewcomersImpl return false userPin={}",preDiagContext.getUserPin());
        return newUser;
    }
}
