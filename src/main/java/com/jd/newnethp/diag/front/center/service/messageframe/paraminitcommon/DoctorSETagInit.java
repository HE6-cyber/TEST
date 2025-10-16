package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 医生是否自营标签初始化
 *
 * @author niutieliang
 * @date 2022-05-09 10:34
 */
@Service
public class DoctorSETagInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorSETagInit.class);

    /**
     *{
     *     "6":{
     *         "10139":{
     *             "tagType":4,
     *             "tagContent":"自营医生",
     *             "tagUrl":"",
     *             "tagBackgroundUrl":""
     *         }
     *     }
     * }
     */
    private static final Long SECode = 10139L;
    private static final Integer SEKey = 6;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DoctorAutarkyTagInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }

            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(diagInfo.getDoctorId());
            doctorDetailClientParam.setTenantId(diagInfo.getTenantType());
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (doctorInfoDetailClientDTO!=null && doctorInfoDetailClientDTO.getDoctorTagDTOMap()!=null){
                List<DoctorTagClientDTO> doctorTagClientDTOS = doctorInfoDetailClientDTO.getDoctorTagDTOMap().get(SEKey);
                if (!CollectionUtils.isEmpty(doctorTagClientDTOS)){
                    for (DoctorTagClientDTO doctorTagClientDTO : doctorTagClientDTOS){
                        if (doctorTagClientDTO!=null && SECode.equals(doctorTagClientDTO.getDictionaryId())){
                            return Boolean.TRUE;
                        }
                    }
                }
            }
        }catch (Exception e) {
            logger.error("DoctorAutarkyTagInit#initData -> has error", e);
        }
        return Boolean.FALSE;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORSETAG_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORSETAG_OF_MESSAGE_DATA_INIT.getKey();
    }

}
