package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 是否已答卷
 * author zhangshaodi
 *
 * @date 2022/6/23 20:14
 */
@Service("isCompletedQuestionnaire")
public class IsCompletedQuestionnaire implements QuestionnaireCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Override
    public Boolean runCheckRule(String userPin, QuestionnaireDTO questionnaireDTO) {

        try {
            //26 nps标记用户下的问诊单  如果查不到，说明用户还没下过对应的问诊单，不弹窗
            UserOperateMarkDTO userOperateMarkDTOMark = getuserOperateMarkDTO(userPin, 26L);
            if(userOperateMarkDTOMark == null){
                return false;
            }

            //28 nps标记用户答问卷  如果查不到，说明用户还没打问卷，可能需要弹窗
            UserOperateMarkDTO userOperateMarkDTOCompleted = getuserOperateMarkDTO(userPin, 28L);
            if(userOperateMarkDTOCompleted == null){
                return true;
            }
            if(userOperateMarkDTOMark.getModified().before(userOperateMarkDTOCompleted.getModified())){
                return false;
            }else {
                return true;
            }
        }catch (Exception e){
            logger.error("IsCompletedQuestionnaire exception", e);
        }
        return false;
    }

    public UserOperateMarkDTO getuserOperateMarkDTO(String userPin,Long operateType){
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        UserOperateMarkDTO userOperateMarkDTOReturn = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        return userOperateMarkDTOReturn;
    }

}
