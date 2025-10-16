package com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/12 12:51
 */
@Component("whetherParticipates")
public class WhetherParticipatesImpl implements ActivityCheckRuleService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Override
    public Boolean checkRule(String userPin, ActivityDTO activityDTO, ActivityItemDTO activityItemDTO) {

        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setOperateType(36L);
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        logger.info("whetherParticipatesImpl userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean result = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
        logger.info("whetherParticipatesImpl result={}", result);
        return !result;
    }
}
