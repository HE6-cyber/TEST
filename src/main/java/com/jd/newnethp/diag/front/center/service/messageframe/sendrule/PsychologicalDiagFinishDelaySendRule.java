package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.psychological.PsyCaseRecordExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListForDoctorPlatDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListForDoctorPlatParam;
import com.jdh.nethp.doctor.diag.client.psycaserecord.dto.DoctorWorkInfo;
import com.jdh.nethp.doctor.diag.client.psycaserecord.param.PsyCaseRecordParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
* @ClassName : PsychologicalDiagFinishDelaySendRule
* @Description :  用户召回消息发送规则
* @Author : anyongcong
* @Date: 2022/7/6 15:27
*/
@Component("psychologicalDiagFinishDelaySendRule")
public class PsychologicalDiagFinishDelaySendRule extends AbstractSendMsgRule {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private PsyCaseRecordExportRpc psyCaseRecordExportRpc;

    @Override
    public Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("PsychologicalDiagFinishDelaySendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
        DiagQueryParam param = new DiagQueryParam();
        param.setDiagId(diagId);
        DiagInfoTransferDTO nethpDiagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        logger.debug("DiagReplyFastDiagMsgSendRule#executing -> 上下文获取 nethpDiagInfo={}", JsonUtil.toJSONString(nethpDiagInfo));
        if (null == nethpDiagInfo) {
            logger.error("DiagReplyFastDiagMsgSendRule#executing -> 上下文中不存在问诊单信息，DiagReplyFastDiagMsgSendRule校验不通过，不发送此规则消息");
            return false;
        }
        List<DoctorWorkInfo> recommendDoctorInfoList = null;
        try {
            PsyCaseRecordParam psyCaseRecordParam = new PsyCaseRecordParam();
            psyCaseRecordParam.setDiagId(diagId);
            psyCaseRecordParam.setTenantType(nethpDiagInfo.getTenantType());
            recommendDoctorInfoList = psyCaseRecordExportRpc.getRecommendDoctorInfo(psyCaseRecordParam);
        }catch (Exception e){
            logger.error("PsychologicalDiagFinishDelaySendRule-->executing 获取推荐咨询师服务失败", e);
        }
        //查询问诊单完成x日之后（x暂时配置为7）用户PIN没有购买咨询师和推荐咨询师的任何服务（问诊类型：10000/10008/10013/10030/20000/30000；问诊状态：已完成、待接诊、问诊中）
        QueryEsListForDoctorPlatParam queryEsListParam = new QueryEsListForDoctorPlatParam();
        queryEsListParam.setPageSize(20);
        queryEsListParam.setPageIndex(1);
        queryEsListParam.setUserPin(nethpDiagInfo.getUserPin());
        queryEsListParam.setMaxCreated(new Date());
        queryEsListParam.setMinCreated(nethpDiagInfo.getDiagnoseEndTime());
        List<String> doctorPinList = new ArrayList<>();
        Set<String> doctorPinSet = new HashSet<>();
        doctorPinSet.add(nethpDiagInfo.getReceptionDoctorPin());
        if (CollectionUtil.isNotEmpty(recommendDoctorInfoList)){
            for (DoctorWorkInfo doctorWorkInfo : recommendDoctorInfoList) {
                doctorPinSet.add(doctorWorkInfo.getDoctorPin());
            }
        }
        doctorPinList.addAll(doctorPinSet);
        queryEsListParam.setDoctorPins(doctorPinList);
        List<Integer> diagTypeList = new ArrayList<>();
        diagTypeList.add(DiagTypeEnum.IMAGE_TEXT_COMMON.getId());
        diagTypeList.add(DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId());
        diagTypeList.add(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId());
        diagTypeList.add(DiagTypeEnum.NEW_PRIVATE_DOCTO.getId());
        diagTypeList.add(DiagTypeEnum.VIDEO.getId());
        diagTypeList.add(DiagTypeEnum.PHONE.getId());
        queryEsListParam.setDiagTypeList(diagTypeList);
        // 问诊状态：已完成、待接诊、问诊中
        queryEsListParam.setDiagnoseStatus(Arrays.asList(1, 2, 17));
        queryEsListParam.setPayStatus(Arrays.asList(82));
        queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40));
        List<String> tenantTypeList = new ArrayList<>();
        tenantTypeList.add(nethpDiagInfo.getTenantType());
        queryEsListParam.setTenantType(tenantTypeList);

        Pagination<QueryDiagListForDoctorPlatDTO> pagination = diagInfoQueryExportRpc.queryNethpDiagInfoListForDoctorPlat(queryEsListParam);
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())){
            return false;
        }
        return true;
    }

}