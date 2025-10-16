package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FormattedPhone;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.media.diag.export.media.enums.SumMeetingStatusEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 电话问诊记录 诊中，提供了两套，这套暂时不用
 * @author liujiangshan1
 * @date 2022-04-11 10:44
 */
public class PhoneV2Util {


    /**
     * 电话记录 数据状态是正常，并且 通话正常结束
     * @return
     */
    public static boolean checkRecordNormal(MeetingCallRecordSumDTO recordSumDTO){
        if(!checkRecordEnable(recordSumDTO)){
            return false;
        }
        if(!SumMeetingStatusEnum.OUT_MEETING.equals(SumMeetingStatusEnum.parse(recordSumDTO.getMeetingStatus()))){
            return false;
        }
        return true;
    }


    /**
     * 数据记录是有效的
     * @param recordSumDTO
     * @return
     */
    public static boolean checkRecordEnable(MeetingCallRecordSumDTO recordSumDTO){
        if(recordSumDTO == null){
            return false;
        }
        if(!Byte.valueOf((byte)1).equals(recordSumDTO.getStatus())){
            return false;
        }
        return true;
    }

    /**
     * 记录是拨打未接通的
     * @param recordSumDTO
     * @return
     */
    public static boolean checkRecordNotUp(MeetingCallRecordSumDTO recordSumDTO){
        if(!checkRecordEnable(recordSumDTO)){
            return false;
        }
        return SumMeetingStatusEnum.ERROR_MEETING.equals(SumMeetingStatusEnum.parse(recordSumDTO.getMeetingStatus()));
    }

    public static List<FormattedPhone> formattedHospitalPhone(String phone){
        if (StringUtil.isEmpty(phone)){
            return null;
        }
        Pattern pattern = Pattern.compile("(\\d{3,4}-)?\\d{3,8}(-\\d+)?");
        String[] strList = phone.split("[,;，；]");
        List<FormattedPhone> formattedPhoneList = new ArrayList<>();
        for (String str : strList) {
            FormattedPhone formattedPhone = new FormattedPhone();
            formattedPhone.setStr(str);
            Matcher matcher = pattern.matcher(str);
            formattedPhone.setTel(matcher.find() ? matcher.group() : str);
            formattedPhoneList.add(formattedPhone);
        }
        return formattedPhoneList ;
    }

    public static List<FormattedPhone> formattedHospitalPhoneV2(String phone){
        if (StringUtil.isEmpty(phone)){
            return null;
        }
        List<FormattedPhone> formattedPhoneList = new ArrayList<>();
        if (is400800PhoneNumber(phone) || isValidPhoneNumber(phone)){
            FormattedPhone formattedPhone = new FormattedPhone();
            formattedPhone.setStr(phone);
            formattedPhone.setTel(phone);
            formattedPhoneList.add(formattedPhone);
        }else {
            Pattern pattern = Pattern.compile("(\\d{3,4}-)?\\d{3,8}(-\\d+)?");
            String[] strList = phone.split("[,;，；]");
            for (String str : strList) {
                FormattedPhone formattedPhone = new FormattedPhone();
                formattedPhone.setStr(str);
                Matcher matcher = pattern.matcher(str);
                formattedPhone.setTel(matcher.find() ? matcher.group() : str);
                formattedPhoneList.add(formattedPhone);
            }
        }
        return formattedPhoneList ;
    }
    static boolean isValidPhoneNumber(String phoneNumber) {
        if (StringUtil.isBlank(phoneNumber)){
            return false;
        }
        Pattern pattern = Pattern.compile("^1[3-9]\\d{9}$");
        return pattern.matcher(phoneNumber).matches();
    }
    static boolean is400800PhoneNumber(String phoneNumber) {
        if (StringUtil.isBlank(phoneNumber)){
            return false;
        }
        String regex = "^(400|800)\\d{7}$";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(phoneNumber);
        return matcher.matches();
    }
}
