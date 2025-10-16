package com.jd.newnethp.diag.front.center.service.diag.initdiag;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.NethpDiagToTradeUtil;
import com.jd.newnethp.diag.front.center.service.diag.ImInitDiagInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Classname ImInitDiagInfoByBeneficialIdService
 * @Description 根据权益id初始化IM
 * @Date 2022/10/31 10:35 上午
 * @Created by xuheng
 */
@Service("imInitDiagInfoByBeneficialId")
public class ImInitDiagInfoByBeneficialIdServiceImpl implements ImInitDiagInfoService {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(ImInitDiagInfoByBeneficialIdServiceImpl.class);

    @Resource
    private RightItemDiagInfoExportServiceRpc rightItemDiagInfoExportServiceRpc;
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

        Long beneficialId = jsonObject.containsKey("beneficialId") ? jsonObject.getLong("beneficialId") : null;

        DiagInfoDTO diagInfoDTO = rightItemDiagInfoExportServiceRpc.queryLastDiagInfoByBeneficialId(userPin, beneficialId);
        if (diagInfoDTO == null || diagInfoDTO.getDiagOrderId() == null){
            return null;
        }
        NethpDiagInfo nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagInfoDTO.getDiagOrderId(), userPin));
        Boolean isParent = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ENTER_IM_IMINITDIAGINFO_PARENTDIAG_CONF, nethpDiagInfo.getDiagType().toString());
        if (nethpDiagInfo != null && isParent){
            nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(nethpDiagInfo.getParentDiagid(), userPin));
        }
        return nethpDiagInfo;
    }
}
