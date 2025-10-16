package com.jd.newnethp.diag.front.center.service.diag.initdiag;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.NethpDiagToTradeUtil;
import com.jd.newnethp.diag.front.center.service.diag.ImInitDiagInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Classname ImInitDiagInfoByOrderIdServiceImpl
 * @Description 根据问诊单号初始化IM
 * @Date 2022/10/31 3:54 下午
 * @Created by xuheng
 */
@Service("imInitDiagInfoByOrderId")
public class ImInitDiagInfoByOrderIdServiceImpl implements ImInitDiagInfoService {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(ImInitDiagInfoByOrderIdServiceImpl.class);
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Resource
    private DuccUtil duccUtil;
    @Override
    public NethpDiagInfo getDiag(String userPin, String body) {
        if (StringUtil.isEmpty(userPin)){
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(body);
        Long orderId = jsonObject.containsKey("orderId") ? jsonObject.getLong("orderId") : null;
        NethpDiagInfo nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(orderId, userPin));
        Boolean isParent = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ENTER_IM_IMINITDIAGINFO_PARENTDIAG_CONF, nethpDiagInfo.getDiagType().toString());
        if (nethpDiagInfo != null && isParent){
            nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(nethpDiagInfo.getParentDiagid(), userPin));
        }
        return nethpDiagInfo;
    }
}
