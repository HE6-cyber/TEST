package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.in.diag.export.media.dto.CallRecordsDTO;
import com.jd.newnethp.media.diag.export.media.enums.SumMeetingStatusEnum;

import java.util.Arrays;

/**
 * 视频类 工具
 * https://cf.jd.com/pages/viewpage.action?pageId=517382826
 * @author liujiangshan1
 * @date 2022-04-12 10:35
 */
public class VideoUtil {

    /**
     * 开始状态 1, "会议中(已接通)")
     */
    public static Byte IN_MEETING=1;


    /**
     * 不在会议中(接听后挂断)
     */
    public static Byte NOT_IN_MEETING=0;
    /**
     * 繁忙(正在通话中)
     */
    public static Byte BUSY=4;

    /**
     * 拒绝(拒绝接听)
     */
    public static Byte REJECT=5;

    /**
     * 超时接听(超时未接通)
     */
    public static Byte TIMEOUT=6;





    /**
     * 视频 数据状态是正常，并且 通话正常结束(视频 是 双向呼叫，必须是 医生和患者都接通)
     * @return
     */
    public static boolean checkRecordNormal(CallRecordsDTO recordSumDTO){
        if(!checkRecordEnable(recordSumDTO)){
            return false;
        }
        if(IN_MEETING.equals(recordSumDTO.getPatientCallStartStatus()) && IN_MEETING.equals(recordSumDTO.getDoctorCallStartStatus())){
            return true;
        }
        return false;
    }

    /**
     * 获取通话时长,毫秒
     * @return
     */
    public static long getPatientCallTime(CallRecordsDTO recordSumDTO){
        if(recordSumDTO == null || recordSumDTO.getPatientCallStart() == null || recordSumDTO.getPatientCallEnd() == null){
            return 0;
        }
        return recordSumDTO.getPatientCallEnd().getTime()-recordSumDTO.getPatientCallStart().getTime();
    }

    public static long getDoctorCallTime(CallRecordsDTO recordSumDTO){
        if(recordSumDTO == null || recordSumDTO.getDoctorCallStart() == null || recordSumDTO.getDoctorCallEnd() == null){
            return 0;
        }
        return recordSumDTO.getDoctorCallEnd().getTime()-recordSumDTO.getDoctorCallStart().getTime();
    }


    /**
     * 数据记录是有效的
     * @param recordSumDTO
     * @return
     */
    public static boolean checkRecordEnable(CallRecordsDTO recordSumDTO){
        if(recordSumDTO == null){
            return false;
        }
        if(!Byte.valueOf((byte)1).equals(recordSumDTO.getStatus())){
            return false;
        }
        return true;
    }

    /**
     * 是否是 电话未接通。 null 返回的 正常接通
     * @return
     */
    public static AppBusinessErrorCode checkIsNotUp(CallRecordsDTO recordsDTO){
        if(recordsDTO == null){
            return null;
        }
        if(IN_MEETING.equals(recordsDTO.getPatientCallStartStatus()) && IN_MEETING.equals(recordsDTO.getDoctorCallStartStatus())){
            return null;
        }
        //如果是患者拒绝
        if(Arrays.asList(BUSY,REJECT,TIMEOUT).contains(recordsDTO.getPatientCallEndStatus())){
            return  AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT;
        }
        //如果是医生拒绝
        if(Arrays.asList(BUSY,REJECT,TIMEOUT).contains(recordsDTO.getDoctorCallEndStatus())){
            return  AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR;
        }
        return null;
    }

    /**
     * 判断是谁 挂断的电话
     * @return
     */
    public static AppBusinessErrorCode checkWhoHangDown(CallRecordsDTO recordsDTO){
        if(recordsDTO == null){
            return null;
        }
        if(!IN_MEETING.equals(recordsDTO.getPatientCallStartStatus()) || !IN_MEETING.equals(recordsDTO.getDoctorCallStartStatus())){
            return null;
        }
        //挂断，先判断 结束状态谁有0，都有0判断，挂断时间
        if(recordsDTO.getPatientCallEndStatus()!=null && recordsDTO.getDoctorCallEndStatus()!=null ){
            return recordsDTO.getDoctorCallEnd().before(recordsDTO.getPatientCallEnd())?AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR:AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT;
        }
        if(recordsDTO.getDoctorCallEndStatus() == null){
            return  AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT;
        }
        if(recordsDTO.getPatientCallEndStatus() == null){
            return  AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR;
        }
        return null;
    }
}
