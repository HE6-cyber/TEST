package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 查询新增疾病描述、修改电话预约、修改手机号剩余次数
 */
public class PageSupportQueryResidueTimesInit extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    /**
     * 可新增疾病描述资料次数
     */
    private static final Integer ADD_DISEASE_DESC_TIMES = 5;

    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        String businessGraySign = diagInfo.getInnerBusinessDataInfo().getBusinessGraySign();
        if(StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length()-2, businessGraySign.length()-1), "1")){
            //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
            return null;
        }
        DiagChangeNumParam diagChangeNumParam = JsonUtil.parseObject(JsonUtil.toJSONString(param), DiagChangeNumParam.class);
        diagChangeNumParam.setUserPin(param.get("userPin").toString());
        diagChangeNumParam.setDiagId(diagInfo.getPlatformDiagId());
        diagChangeNumParam.setType(DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT.getType());
        Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
        logger.info("PageSupportQueryResidueTimesInit script->residueTimesResult={}, time={}", residueTimesResult, System.currentTimeMillis());
        if (Objects.isNull(residueTimesResult) || residueTimesResult < 0) {
            return ADD_DISEASE_DESC_TIMES;
        }
        int residueTimes = ADD_DISEASE_DESC_TIMES - residueTimesResult;
        Map<String, Object> result = new HashMap<>();
        result.put("PageSupportQueryResidueTimesInit_residueTimes", residueTimes);
        return result;
    }
}
