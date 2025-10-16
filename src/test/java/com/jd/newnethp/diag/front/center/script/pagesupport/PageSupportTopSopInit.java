package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.JdhNhdDiagSopJsfClientRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 顶部辅诊托管状态信息
 * 每次刷新进入问诊，需要获取托管状态，以及当前是否在等待医生回复过程中 -只有297在用
 * 医生端挂起功能，对应 患者端 托管状态，只有297场景值有
 * @author ：zhangna12
 * @date ：2024/3/20 4:37 下午
 */
public class PageSupportTopSopInit extends SingletonScript {
    private static final Logger log = LoggerFactory.getLogger(PageSupportTopSopInit.class);

    @Resource
    private JdhNhdDiagSopJsfClientRpc jdhNhdDiagSopJsfClientRpc;

    @Override
    public Object run(Binding binding) {
        JSONObject map = new JSONObject();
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
        DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        Boolean autoMode = jdhNhdDiagSopJsfClientRpc.isAutoMode(diagInfoDTO.getPlatformDiagId(), diagInfoDTO.getTenantType());
        Integer hostingStatus = autoMode == null ? 0 : autoMode ? 1 : 0;
        map.put("hostingStatus", hostingStatus);

        Boolean toBeReply = jdhNhdDiagSopJsfClientRpc.isToBeReply(diagInfoDTO.getPlatformDiagId(), diagInfoDTO.getTenantType());
        Integer hostingAnsweringStatus = toBeReply == null ? 0 : toBeReply ? 1 : 0;
        map.put("hostingAnsweringStatus", hostingAnsweringStatus);
        return map;

    }
}
