package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.newnethp.diag.front.center.service.messageframe.dto.MedicalWorkersDayBlessingRemindDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/14 21:28
 */
@Service
public class MedicalWorkersDayBlessingRemindInit implements MessageDataInit {
    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String format = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        String stringDate = simpleDateFormat.format(new Date());
        MedicalWorkersDayBlessingRemindDTO medicalWorkersDayBlessingRemindDTO = new MedicalWorkersDayBlessingRemindDTO();
        String userPin = sendMessageData.getParam().get("userPin")+"";
        medicalWorkersDayBlessingRemindDTO.setStringDate(stringDate);
        medicalWorkersDayBlessingRemindDTO.setUserPin(userPin);
        medicalWorkersDayBlessingRemindDTO.setTimeStamp(System.currentTimeMillis()+"");
        return medicalWorkersDayBlessingRemindDTO;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.MEDICAL_WORKERS_DAY_BLESSING_REMIND.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.MEDICAL_WORKERS_DAY_BLESSING_REMIND.getKey();
    }


    public static void main(String[] args) {
        String format = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        String format1 = simpleDateFormat.format(new Date());
        System.out.println(format1);

    }


}
