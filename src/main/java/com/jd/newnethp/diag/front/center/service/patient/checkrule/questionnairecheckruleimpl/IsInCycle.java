package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

/**
 * 是否在周期内
 * author zhangshaodi
 *
 * @date 2022/6/23 20:11
 */
@Service("isInCycle")
public class IsInCycle implements QuestionnaireCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Override
    public Boolean runCheckRule(String userPin, QuestionnaireDTO questionnaireDTO) {
        try {
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            //26 nps标记用户下的问诊单  如果查不到，说明用户还没下过对应的问诊单，不弹窗
            userOperateMarkDTO.setOperateType(26L);
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            UserOperateMarkDTO userOperateMarkDTOReturn = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
            if(userOperateMarkDTOReturn == null){
                logger.info("IsInCycle userOperateMarkDTOReturn is null return false");
                return false;
            }

            Integer cycleShowStart = questionnaireDTO.getCycleShowStart();
            Integer cycleShowLength = questionnaireDTO.getCycleShowLength();
            List<String> testPinList = questionnaireDTO.getTestPinList();
            logger.info("IsInCycle testPinList={},isContain={}",testPinList,testPinList.contains(userPin));

            if(CollectionUtil.isNotEmpty(testPinList) && testPinList.contains(userPin)){
                cycleShowStart = questionnaireDTO.getCycleShowStartTest();
                cycleShowLength = questionnaireDTO.getCycleShowLengthTest();
            }
            logger.info("IsInCycle cycleShowStart={},cycleShowLength={}",cycleShowStart,cycleShowLength);
            Date startDate = TimeUtil.addMinute(userOperateMarkDTOReturn.getModified(),cycleShowStart);
            Date endDate =TimeUtil.addMinute(userOperateMarkDTOReturn.getModified(),cycleShowStart+cycleShowLength);
            Boolean timeBetweenAppointTime = TimeUtil.isTimeBetweenAppointTime(new Date(), startDate, endDate);
            logger.info("IsInCycle timeBetweenAppointTime={}",timeBetweenAppointTime);

            questionnaireDTO.setDiagId(userOperateMarkDTOReturn.getDiagId());
            return timeBetweenAppointTime;
        }catch (Exception e){
            logger.error("IsInCycle exception", e);
        }
        return false;
    }

    public static void main(String[] args) throws ParseException {
        Date format = new Date(1712132310000l);
        Date startDate = TimeUtil.addMinute(format,0);
        Date endDate = TimeUtil.addMinute(format,9999009);
        System.out.println(startDate+"---"+endDate);
        System.out.println(60000*9999009);
        System.out.println(Integer.MAX_VALUE);
        System.out.println(DateUtil.formatDate(startDate, "yyyy-MM-dd HH:mm:ss")+"---"+DateUtil.formatDate(endDate, "yyyy-MM-dd HH:mm:ss"));
        Boolean timeBetweenAppointTime = TimeUtil.isTimeBetweenAppointTime(new Date(), startDate, endDate);
        System.out.println(timeBetweenAppointTime);
    }
}
