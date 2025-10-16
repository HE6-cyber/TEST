package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 补充问诊单信息黑名单
 *
 */
@Service
public class DiagSupplyInfoInit implements MessageDataInit {
    private static final Logger log = LoggerFactory.getLogger(DiagSupplyInfoInit.class);

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Map diagSupplyInfo = new HashMap();
        try{
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());

            //场景值限制
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
            Integer businessScene = 0;
            if (innerBusinessData != null && innerBusinessData.getBusinessScene() != null) {
                businessScene = innerBusinessData.getBusinessScene();
            }
            JSONObject diagSupplyInfoInitDuccConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "diagSupplyInfoInit_businessSceneList", JSONObject.class, null);
            if (diagSupplyInfoInitDuccConfig != null){
                String businessSceneListStr = diagSupplyInfoInitDuccConfig.getString("businessSceneList");
                if (diagSupplyInfoInitDuccConfig != null && StringUtil.isNotBlank(businessSceneListStr)) {
                    String[] split = businessSceneListStr.split(",");
                    List<String> businessSceneList = Arrays.asList(split);
                    if (!businessSceneList.contains(String.valueOf(businessScene))) {
                        return diagSupplyInfo;
                    }
                }
            }

            //试金石
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName("imDiagCollectAndCard_ab");
            pageABTestDTO.setPin(diagInfo.getUserPin());
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            //true:表明走补充流程   false:走老流程
            if(!result.getGrayscaleResultBool()){
                return diagSupplyInfo;
            } else {
                JSONObject duccConfig = duccUtil.getObjectConfig(DuccResource.YUN_YING_CONFIG, "supplement_chief_complaint_doctor_blackList", JSONObject.class, null);
                String blackListStr = duccConfig.getString("blackList");
                if (duccConfig != null && StringUtil.isNotBlank(blackListStr)) {
                    String[] split = blackListStr.split(",");
                    List<String> blackList = Arrays.asList(split);
                    if (blackList.contains(diagInfo.getDoctorPin())) {
                        return diagSupplyInfo;
                    }
                }
            }

            JSONObject inferBody = new JSONObject();
            inferBody.put("patPin", diagInfo.getUserPin());
            inferBody.put("docPin", StringUtil.isNotBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin());
            inferBody.put("docId", diagInfo.getDoctorId());
            inferBody.put("firstDepartId", diagInfo.getFirstDepartmentCode());
            inferBody.put("secondDepartId", diagInfo.getSecondDepartmentCode());
            inferBody.put("mainSuit", diagInfo.getDiseaseDesc());
            inferBody.put("type", "target");
            JSONObject inferParam = new JSONObject();
            inferParam.put("chainName","questions.prune");
            inferParam.put("scene","medicalInfo");
            inferParam.put("body", inferBody);
            JSONObject inferResult = algorithmServiceRpc.inferByJsonStringT(inferParam.toJSONString());
            if(inferResult != null && CollectionUtil.isNotEmpty(inferResult.getJSONArray("questionIds"))){
                JSONArray questionIds = inferResult.getJSONArray("questionIds");
                if(questionIds.contains(0)){
                    diagSupplyInfo.put("content", "您是否有去线下医院就诊的经历？");
                } else if (questionIds.contains(1)) {
                    diagSupplyInfo.put("content", "请填写您的用药情况");
                }
            }
        } catch (Throwable t){
            log.error("DiagSupplyInfoInit -> initData error.", t);
        }
        return diagSupplyInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.DIAGSUPPLY_INFO.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.DIAGSUPPLY_INFO.getKey();
    }

}