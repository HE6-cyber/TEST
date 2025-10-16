package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.OfflineMedicalBusinessTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.OfflineMedicalStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.service.impl.ShortUrlServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.OfflineMedicalQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalCheckDiseaseDTO;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryListParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * diagReplyAddAntSwitch初始化
 *
 * @author chenweixu3
 * @date 2021-04-27 20:27
 */
@Service
public class OfflineMedicalRecordsInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(OfflineMedicalRecordsInit.class);


    @Resource
    private OfflineMedicalQueryExportRpc offlineMedicalQueryExportRpc;

    @Resource
    private ShortUrlServiceImpl shortUrlServiceImpl;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private NethpDiagInfoRpc nethpDiagInfoRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> sendMessageDataParam = sendMessageData.getParam();
            // 6.22 复诊资料优化 需求 https://cf.jd.com/pages/viewpage.action?pageId=940731006
            // 2-优化驳回短信 在此初始化参数中，通过userPin向主站获取手机号，并添加到此初始化上下文中
            String userPhone = null;
            if (Objects.nonNull(sendMessageDataParam.get("userPin")) && StringUtils.isNotBlank(sendMessageDataParam.get("userPin") + "")) {
                userPhone = nethpDiagInfoRpc.getMobileByPin(sendMessageDataParam.get("userPin") + "");
            }
            if(sendMessageDataParam.get("recordsId") != null){
                OfflineMedicalRecordsDTO offlineMedicalRecordsDTO = offlineMedicalQueryExportRpc.queryById(Long.valueOf(sendMessageDataParam.get("recordsId").toString()));
                return buildDiseaseDesc(offlineMedicalRecordsDTO, userPhone);
            }
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            OfflineMedicalQueryListParam param = new OfflineMedicalQueryListParam();
            param.setPatientId(diagInfo.getPatientId());
            param.setUserPin(diagInfo.getUserPin());
            List<Integer> businessTypeList = new ArrayList<>();
            if(DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagInfo.getDiagType())){
                businessTypeList.add(OfflineMedicalBusinessTypeEnum.POST_DIAGNOSIS_REPORT.getType());
            } else {
                String types = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.OFFLINE_MEDICAL_RECORDS_SEND_MSG_TYPE, "[2,3,4,5]");
                businessTypeList = JsonUtil.parseArray(types, Integer.class);
            }
            param.setBusinessTypeList(businessTypeList);
            List<OfflineMedicalRecordsDTO> data = offlineMedicalQueryExportRpc.queryOfflineMedicalRecordsList(param);
            OfflineMedicalRecordsDTO offlineMedicalRecordsDTO = getOfflineMedicalRecordsDTO(data);
            return buildDiseaseDesc(offlineMedicalRecordsDTO, userPhone);
        } catch (DataInitException de) {
            logger.error("OfflineMedicalRecordsInit->initData,error", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("OfflineMedicalRecordsInit->initData,error", e);
        }
        return null;
    }

    /**
     * 筛选出优先级最高的记录
     * 如果有一个审核通过就表明审核通过，
     * 优先级： 审核通过>审核失败>待补充>待审核
     * 因为这里控制的是IM也点击申请开药
     * 当有一个通过的就推送让医生开具处方的文案
     * 当有审核失败的就推送让用户修改就诊记录卡片
     * 当是诊后待补充状态就推送补充卡片
     * 待审核和审核中一个逻辑
     * @return
     */
    private OfflineMedicalRecordsDTO getOfflineMedicalRecordsDTO(List<OfflineMedicalRecordsDTO> data){
        if(CollectionUtil.isEmpty(data)){
            return null;
        }
        List<OfflineMedicalRecordsDTO> auditPass = data.stream().filter(item -> item.getBusinessStatus().equals(OfflineMedicalStatusEnum.AUDIT_PASS)).collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(auditPass)){
            OfflineMedicalRecordsDTO offlineMedicalRecordsDTO = auditPass.get(0);
            return offlineMedicalRecordsDTO;
        }
        List<OfflineMedicalRecordsDTO> auditFailed = data.stream().filter(item -> item.getBusinessStatus().equals(OfflineMedicalStatusEnum.AUDIT_FAILED)).collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(auditFailed)){
            OfflineMedicalRecordsDTO offlineMedicalRecordsDTO = auditFailed.get(0);
            return offlineMedicalRecordsDTO;
        }
        List<OfflineMedicalRecordsDTO> waitSupplement = data.stream().filter(item -> item.getBusinessStatus().equals(OfflineMedicalStatusEnum.WAIT_SUPPLEMENT)).collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(waitSupplement)){
            OfflineMedicalRecordsDTO offlineMedicalRecordsDTO = waitSupplement.get(0);
            return offlineMedicalRecordsDTO;
        }
        return data.get(0);
    }

    /**
     * 拼接卡片描述
     */
    private JSONObject buildDiseaseDesc(OfflineMedicalRecordsDTO offlineMedicalRecordsDTO, String userPhone){
        if(offlineMedicalRecordsDTO == null){
            return null;
        }
        JSONObject offJson = JsonUtil.parseObject(JsonUtil.toJSONString(offlineMedicalRecordsDTO));
        StringBuffer desc = new StringBuffer();
        if(offlineMedicalRecordsDTO.getDiagnosisTime() != null){
            String diagnosisTime = DateUtil.formatDate(offlineMedicalRecordsDTO.getDiagnosisTime(), "yyyy年MM月dd日");
            desc.append(diagnosisTime);
        }
        if(StringUtil.isNotBlank(offlineMedicalRecordsDTO.getPatientHospital())){
            desc.append("于").append(offlineMedicalRecordsDTO.getPatientHospital());
        }
        if(CollectionUtil.isNotEmpty(offlineMedicalRecordsDTO.getPatientDiseaseList())){
            desc.append("线下确诊为");
            for (OfflineMedicalCheckDiseaseDTO offlineMedicalCheckDiseaseDTO : offlineMedicalRecordsDTO.getPatientDiseaseList()) {
                if(offlineMedicalCheckDiseaseDTO.getMark()) {
                    desc.append(offlineMedicalCheckDiseaseDTO.getDiseaseName()).append("、");
                }
            }
            desc.deleteCharAt(desc.length()-1);
        }
        if(StringUtil.isNotBlank(offlineMedicalRecordsDTO.getPatientDiagnosisDrugName())){
            desc.append(",");
            desc.append("服用过").append(offlineMedicalRecordsDTO.getPatientDiagnosisDrugName());
        }
        offJson.put("offlineDesc", desc.toString());
        if(StringUtil.isNotBlank(offlineMedicalRecordsDTO.getMedicalPic())){
            StringBuffer medicalPicFullLink = new StringBuffer();
            String[] medicalPicS = offlineMedicalRecordsDTO.getMedicalPic().split(",");
            for (String medicalPic : medicalPicS) {
                medicalPicFullLink.append("https://img30.360buyimg.com/yiyaoapp/"  + medicalPic + ",");
            }
            medicalPicFullLink.deleteCharAt(medicalPicFullLink.length()-1);
            offJson.put("medicalPicFullLink", medicalPicFullLink.toString());
        }
        String h5_url  = null;
        if(OfflineMedicalBusinessTypeEnum.POST_DIAGNOSIS_REPORT.getType().equals(offlineMedicalRecordsDTO.getBusinessType())){
            h5_url = "https://m.healthjd.com/s/SubsequentInquiry?recordsId=" + offlineMedicalRecordsDTO.getRecordsId();
        } else {
            h5_url = "https://m.healthjd.com/s/Psychiatry/SeekMedical?recordsId=" + offlineMedicalRecordsDTO.getRecordsId();
        }
        String encode = null;
        if(h5_url != null){
            try {
                encode = URLEncoder.encode(h5_url, StandardCharsets.UTF_8.name());
                logger.info("OfflineMedicalRecordsInit->buildDiseaseDesc,encode={}", encode);
            } catch (Exception e) {
                logger.error("OfflineMedicalRecordsInit->buildDiseaseDesc,error", e);
            }
        }
        if(encode != null){
            String url = "https://m.healthjd.com/health_forward?path=/pages/login/wv-common/wv-common?h5_url=" + encode;
            String shortUrl = shortUrlServiceImpl.getShortUrl(url);
            offJson.put("shortUrl", shortUrl);
        }
        // 6.22 复诊资料优化 需求 https://cf.jd.com/pages/viewpage.action?pageId=940731006
        // 2-优化驳回短信 在此初始化参数中，通过userPin向主站获取手机号，并添加到此初始化上下文中
        if (StringUtils.isNotBlank(userPhone)) {
            offJson.put("userPhone", userPhone);
        }
        return offJson;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.OFFLINE_MEDICAL_RECORDS_STATUS.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.OFFLINE_MEDICAL_RECORDS_STATUS.getKey();
    }

}