package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 查看复诊判断是否已标记
 *
 * @author zhaobaolin1
 * @date 2021-11-02 10:22 上午
 **/
@Service("pageSupportIsMarkRule")
public class PageSupportIsMarkRuleServiceImpl implements PageSupportComponentRule {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportIsMarkRuleServiceImpl.class);

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        JSONObject componentConfig = pageSupportContext.getPageSupportComponentConfig();
        JSONObject component = componentConfig.getJSONObject(componentId);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportIsMarkRuleServiceImpl->check,未获取到问诊单信息");
            return false;
        }
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setOperateType(component.getLong("operateType"));
        userOperateMarkDTO.setPin(String.format("%s_%s", pageSupportContext.getUserPin(), diagInfoDTO.getPlatformDiagId()));
        logger.info("PageSupportIsMarkRuleServiceImpl-->ismark--> userOperateMarkDTO:{}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean ismark = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
        logger.info("PageSupportIsMarkRuleServiceImpl-->ismark--> ismark:{}", ismark);
        return ismark;
    }
}
