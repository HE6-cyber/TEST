package com.jd.newnethp.diag.front.center.service.patient.healthfile.model;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.BusinessConstants;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.util.Date;

/**
 * 用药人校验工具方法
 *
 * @author liudehui1
 * @date 2019-05-08 10:34
 */
public class PatientVerifyUtil {

    /**
     * 日志工具
     */
    private static final Logger logger = LoggerFactory.getLogger(PatientVerifyUtil.class);

    /**
     * 患者出生日期 格式
     */
    private final static String DATE_FORMAT = "yyyy-MM-dd";
    /**
     * 患者信息校验
     * 名字、手机号、性别、出生日期 不能为空，出生日期必须为 yyyy-MM-dd且不能大于今天
     * 校验不通过直接抛出异常
     *
     * @param patientInfo 患者信息
     */
    public static void checkPatientInfo(IntHosPatientInfoDTO patientInfo) {
        //注意:健康档案返回的数据永远都不会为null,如果健康档案被删除了,则会返回一个{}这样的字符串
        if (patientInfo == null || BusinessConstants.PATIENT_SERVICE_NULL_CONTENT.equals(JsonUtil.toJSONString(patientInfo))) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_NULL);
        }
        if (patientInfo.getSex() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_SEX_NULL);
        }
        String birthday = patientInfo.getBirthday();
        if (birthday == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_AGE_NULL);
        }
        //生日是否合法
        if (!verify(birthday)) {
            logger.error("PatientVerifyUtil-->checkPatientInfo error birthday={}", birthday);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_BIRTHDAY_ERROR);
        }

        if (StringUtil.isBlank(patientInfo.getPatientName())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_NAME_NULL);
        }
        if (StringUtil.isBlank(patientInfo.getPhone())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_PHONE_NULL);
        }
    }

    /**
     * 校验生日；
     * 格式 yyyy-MM-dd
     * 必须大于今天
     *
     * @param birthday 患者生日
     * @return true；合法，  false；不合法
     */
    private static boolean verify(String birthday) {
        try {
            //出生日期
            Date birthdayDate = DateUtil.parseDate(birthday, DATE_FORMAT);

            //今天
            String nowDateStr = DateUtil.getDate(DateUtil.getDate());
            Date nowDate = DateUtil.parseDate(nowDateStr, DATE_FORMAT);

            //出生日期不能晚于今天
            if (nowDate.getTime() - birthdayDate.getTime() < 0) {
                logger.info("PatientVerifyUtil-->verify false |birthdayDate={}  nowDate={}", birthdayDate, nowDate);
                return false;
            }
        } catch (ParseException e) {
            logger.error("PatientVerifyUtil-->verify error false", e);
            return false;
        }
        return true;
    }

}
