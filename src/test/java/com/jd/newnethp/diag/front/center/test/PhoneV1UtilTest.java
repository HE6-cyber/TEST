package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.utils.PhoneV1Util;
import com.jd.newnethp.in.diag.export.media.dto.CallRecordsDTO;
import org.junit.Test;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-05-03 09:48
 */
public class PhoneV1UtilTest {

    @Test
    public void testCheckWhoHangDown(){
        String data="{\n" +
                "\t\"app\": \"jd.doctor\",\n" +
                "\t\"callDoctorTime\": \"2022-04-29 20:53:14\",\n" +
                "\t\"callEnd\": \"2022-04-29 21:08:25\",\n" +
                "\t\"callPatientTime\": \"2022-04-29 20:53:14\",\n" +
                "\t\"callStart\": \"2022-04-29 20:53:14\",\n" +
                "\t\"created\": \"2022-04-29 20:53:14\",\n" +
                "\t\"diagId\": 217931484210422,\n" +
                "\t\"doctorCallEnd\": \"2022-04-29 20:54:04\",\n" +
                "\t\"doctorCallEndStatus\": 0,\n" +
                "\t\"doctorCallStart\": \"2022-04-29 20:53:28\",\n" +
                "\t\"doctorCallStartStatus\": 9,\n" +
                "\t\"doctorPin\": \"jd_7bcff2f106055\",\n" +
                "\t\"hasRecording\": 1,\n" +
                "\t\"id\": 147362,\n" +
                "\t\"modified\": \"2022-04-29 21:08:25\",\n" +
                "\t\"operatorPin\": \"jd_7bcff2f106055\",\n" +
                "\t\"operatorRole\": 3,\n" +
                "\t\"patientCallEnd\": \"2022-04-29 20:53:29\",\n" +
                "\t\"patientCallEndStatus\": 0,\n" +
                "\t\"patientCallStart\": \"2022-04-29 20:53:24\",\n" +
                "\t\"patientCallStartStatus\": 9,\n" +
                "\t\"sid\": 318034,\n" +
                "\t\"status\": 1,\n" +
                "\t\"userPin\": \"墨而不默\"\n" +
                "}";
        CallRecordsDTO dataObj= JsonUtil.parseObject(data,CallRecordsDTO.class);
        AppBusinessErrorCode errorCode=PhoneV1Util.checkWhoHangDown(dataObj);
        System.out.println(errorCode);
    }
}
