package com.jd.newnethp.diag.front.center.service.patient.msgcenter.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.delayqueue.export.dto.DelayMessageDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.param.DiagInfoDTOParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.message.dto.DelayInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.DelayDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.ReceiveDelayService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.SmsMsgChannelDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Description:延迟队列相关
 *
 * @author 黄帅
 * @date 2021-01-15 17:25
 */
@Service
public class ReceiveDelayServiceImpl implements ReceiveDelayService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;

    /**
     * gateExport 延迟
     */
    @Autowired
    private DelayDiagExportRpc delayDiagExportRpc;

    /**
     * nethpDiagInfoExportService
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    /**
     * SubmitDiagExport Rpc
     */
    @Autowired
    private SubmitDiagExportRpc submitDiagExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    private static final String adress = "http://3.cn/Wg4A3S8";

    public static final String APP_NAME = "newnethp-diag-front-prient-freeze";
    @Value("${delay.system.diag.addNum.addNumAutoFreezeTopic}")
    public String topic;


    @Override
    public Boolean freezeChangeDelay(DelayInfoDTO delayInfoDTO) {
        Boolean result = false;
        SmsMsgChannelDTO smsMsgChannelDTO = new SmsMsgChannelDTO();
        DelayMessageDTO delayMessageDTO = new DelayMessageDTO();
        logger.info("ReceiveDelayServiceImpl freezeChangeDelay paramer{}",JsonUtil.toJSONString(delayInfoDTO));

        Result<DiagInfoDTO> diagInfo = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(delayInfoDTO.getDiagId(), delayInfoDTO.getUserPin());
        if(diagInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(diagInfo.getCode()) && diagInfo.getData() != null){
            DiagInfoDTO data = diagInfo.getData();
            logger.info("ReceiveDelayServiceImpl freezeChangeDelay businessstatus{}",data.getBusinessStatus());
            if(BusinessStatusUtil.getPatientStatusFressze(diagInfo.getData().getBusinessStatus())){
                try {
                    if (delayInfoDTO.getTimes() == 1) {
                        smsMsgChannelDTO.setTemplateId("8727");
                        // 发延迟12 60*60*11
                        getDelayMessage(delayInfoDTO, delayMessageDTO,2,60*60*11);
                        result = delayDiagExportRpc.push(delayMessageDTO);
                    } else if (delayInfoDTO.getTimes() == 2) {
                        smsMsgChannelDTO.setTemplateId("8727");
                        // 发延迟24 60*60*12
                        getDelayMessage(delayInfoDTO, delayMessageDTO,3,60*60*12);
                        result = delayDiagExportRpc.push(delayMessageDTO);
                    } else if (delayInfoDTO.getTimes() == 3) {
                        smsMsgChannelDTO.setTemplateId("8698");
                        // 取消问诊 发延迟48 60*60*24
                        getDelayMessage(delayInfoDTO, delayMessageDTO,4,60*60*24);
                        result = delayDiagExportRpc.push(delayMessageDTO);
                    } else if (delayInfoDTO.getTimes() == 4) {
                        smsMsgChannelDTO.setTemplateId("8697");

                    }
                    // 发短信
                    getSmsMsgChannelDTO(delayInfoDTO, smsMsgChannelDTO);
                    result = msgChannelExportRpc.sendSmsMsg(smsMsgChannelDTO);

                    // 发推送
                    return result;
                } catch (Throwable e) {
                    logger.error("ReceiveDelayServiceImpl,freezeChangeDelay,error,diagId={}",
                            delayInfoDTO.getDiagId(), e);
                    return result;
                }
            }
        }
        logger.info("ReceiveDelayServiceImpl,freezeChangeDelay no send sms");
        return result;
    }

    @Override
    public Boolean drugDiagSubmitOrderDelay(DrugDiagOrderParamDTO drugDiagOrderParamDTO) {
        DiagInfoDTOParam diagInfoDTOParam = new DiagInfoDTOParam();
        diagInfoDTOParam.setOrderId(drugDiagOrderParamDTO.getDrugOrderId());
        diagInfoDTOParam.setUserPin(drugDiagOrderParamDTO.getUserPin());
        diagInfoDTOParam.setBusinessScene(drugDiagOrderParamDTO.getBusinessScene());
        try{
            submitDiagExportRpc.submitDiag(diagInfoDTOParam);
            return true;
        }catch (BusinessException e){
            logger.info("ReceiveDelayServiceImpl-->drugDiagSubmitOrderDelay businessError! param:{}",JsonUtil.toJSONString(drugDiagOrderParamDTO),e);
            String errorCode = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_ORDER_EXCLUDE_ERROR_CODE,"");
            if(StringUtil.isNotBlank(errorCode)){
                List<String> codeList =JsonUtil.parseArray(errorCode,String.class);
                return codeList.contains(e.getErrorCode().getCode());
            }
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_DRUG_DIAG_ERROR);
        }catch (Throwable t){
            logger.info("ReceiveDelayServiceImpl-->drugDiagSubmitOrderDelay systemError! param:{}",JsonUtil.toJSONString(drugDiagOrderParamDTO),t);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    private void getDelayMessage(DelayInfoDTO delayInfoDTO, DelayMessageDTO delayMessageDTO,
                                 Integer times,Integer delay) {
        //私人医生的发送消息延迟
        String id = String.format("system_anding_regCod#%s#%s",
                delayInfoDTO.getDiagId(), delayInfoDTO.getUserPin());
        Map<String, Object> map = new HashMap<>();
        map.put("diagId", delayInfoDTO.getDiagId());
        map.put("userPin", delayInfoDTO.getUserPin());
        map.put("userPhone", delayInfoDTO.getUserPhone());
        map.put("times", times);
        String body = JsonUtil.toJSONString(map);
        delayMessageDTO.setDelay(delay);
        delayMessageDTO.setCreated(System.currentTimeMillis());
        delayMessageDTO.setTtr(10);
        delayMessageDTO.setAppName(APP_NAME);
        delayMessageDTO.setTopic(topic);
        delayMessageDTO.setId(id);
        delayMessageDTO.setBody(body);
    }

    /**
     * 获取短信参数
     *
     * @param delayInfoDTO
     * @return
     */
    private void getSmsMsgChannelDTO(DelayInfoDTO delayInfoDTO, SmsMsgChannelDTO smsMsgChannelDTO) {
        String msgId = UUID.randomUUID().toString();
        List<String> urls = Lists.newArrayList(adress);
        // 短信类型 1 药疹店 2 其他
        smsMsgChannelDTO.setType("2");
        smsMsgChannelDTO.setPhoneNo(delayInfoDTO.getUserPhone());
        // 消息唯一id (必传，可根据diagId、orderId、userPin等等信息拼接用以区分不同的信息)
        smsMsgChannelDTO.setMsgId(delayInfoDTO.getUserPin() + msgId);
        smsMsgChannelDTO.setData(urls);
    }
}
