package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.LvtongBeneficialDTO;
import com.jd.medicine.settlement.purse.export.yizhuang.HappyYiZhuangExportService;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.HappyYiZhuangExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HappyYiZhuangExportRpcImpl implements HappyYiZhuangExportRpc {

    /** logger */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**导入rpc依赖 */
    @Autowired
    private HappyYiZhuangExportService yiZhuangExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl.HappyYiZhuangExportRpcImpl.syncLvtongTimes", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean syncLvtongTimes(LvtongBeneficialDTO beneficialDTO) {
        logger.info("HappyYiZhuangExportRpcImpl-->decrHappyYiZhuangLvtongOutpatientDepatment before rcp call| LvtongBeneficialDTO={}",JsonUtil.toJSONString(beneficialDTO));
        // 初始默认返回值
        Boolean result =false;
        // 直接远程rpc调用外部服务实现
        JsfResult<Boolean> booleanJsfResult = yiZhuangExportService.decrHappyYiZhuangLvtongOutpatientDepatment(beneficialDTO);
        logger.info("HappyYiZhuangExportRpcImpl-->syncLvtongTimes after rcp call| booleanJsfResult={}", booleanJsfResult);
        if (booleanJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(booleanJsfResult.getCode()) && booleanJsfResult.getData() != null){
            result = booleanJsfResult.getData();
        }
        return result;
    }
}
