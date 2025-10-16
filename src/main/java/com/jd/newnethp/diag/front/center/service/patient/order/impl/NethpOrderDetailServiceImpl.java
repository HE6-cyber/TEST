package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ImDiagDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ImDiagExtendDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.order.NethpOrderDetailService;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagExtendsInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 互医订单信息  订单详情
 *
 * @author dihuaide
 * @date 2019-04-11 10:53
 */
@Service
public class NethpOrderDetailServiceImpl implements NethpOrderDetailService {
    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;



    @Autowired
    private GrayscaleService grayscaleService;
    /**
     * 互医订单详情
     * @param orderId 订单号
     * @param userPin 用户pin
     * @return
     */
    @Override
    public ImDiagDetailDTO queryImDiagDetail(Long orderId,Long diagId, String userPin) {
        logger.info("NethpOrderDetailServiceImpl-->queryImDiagDetail]:orderId:{},diagId:{},userPin:{}", orderId,diagId, userPin);
        DiagDetailDTO nethpDiagDetail = null;
        if(diagId != null){
            nethpDiagDetail = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagId,userPin);
        }else if(orderId != null){
            nethpDiagDetail = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId,userPin);
        }
        //增加userPin和orderId 一致性判断
        if(nethpDiagDetail == null || nethpDiagDetail.getDiagInfoDTO() == null || StringUtil.isEmpty(userPin) || !userPin.equalsIgnoreCase(nethpDiagDetail.getDiagInfoDTO().getUserPin())){
            return null;
        }
        logger.info("NethpOrderDetailServiceImpl-->queryImDiagDetail]:orderId:{},diagId:{},nethpDiagDetail:{}", orderId,diagId, JsonUtil.toJSONString(nethpDiagDetail));
        ImDiagDetailDTO imDiagDetailDTO = buildImDiagDetailDTO(nethpDiagDetail);
        logger.info("NethpOrderDetailServiceImpl-->queryImDiagDetail]:orderId:{},diagId:{},imDiagDetailDTO:{}", orderId,diagId, JsonUtil.toJSONString(imDiagDetailDTO));
        return imDiagDetailDTO;
    }

    @Override
    public int pollingQueryOrderStatusByOrderId(Long orderId, String pin) {
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.POLLINGQUERYORDERSTATUSBYORDERID_SWITCH, pin,true);
        DiagInfoDTO diagInfo = null;
        if(flag){
            try {
                diagInfo = diagDetailInfoRpc.queryDiagInfoByOrderId(pin, orderId);
            } catch (Throwable e) {
                logger.error("NethpOrderDetailServiceImpl->pollingQueryOrderStatusByOrderId,查询异常");
            }
        } else {
            diagInfo = diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(orderId, pin);
        }

        //判断订单和用户校验一致，不在rpc方法改动。还对外提供了非网关export
        if(diagInfo == null || StringUtil.isEmpty(diagInfo.getUserPin()) || !diagInfo.getUserPin().equals(pin)){
            return 0;
        }
        //判断如果订单已取消，则返回取消状态
        if(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())){
            return DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus();
        }
        return diagInfo.getDiagnoseStatus();
    }

    /**
     * 构建 ImDiagDetailDTO
     * @param nethpDiagDetail
     * @return
     */
    private ImDiagDetailDTO buildImDiagDetailDTO(DiagDetailDTO nethpDiagDetail){
        if(nethpDiagDetail == null || nethpDiagDetail.getDiagInfoDTO() == null){
            return null;
        }
        DiagInfoDTO nethpDiagInfo = nethpDiagDetail.getDiagInfoDTO();
        DiagExtendsInfoDTO nethpDiagExtendsInfo = nethpDiagDetail.getDiagExtendsInfoDTO();
        ImDiagDetailDTO imDiagDetailDTO = new ImDiagDetailDTO();
        InnerBusinessData innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo();
        String businessData = nethpDiagInfo.getBusinessData();
        if(Objects.equals(innerBusinessDataInfo.getBusinessScene(),650)){
            JSONObject bus = JsonUtil.parseObject(businessData);
            List<JSONObject> skuInfos = bus.getObject("skuInfos",new TypeReference<List<JSONObject>>(){});
            for(JSONObject skuInfo : skuInfos){
                if(Objects.equals(skuInfo.getString("masterSku"),"1")){
                    imDiagDetailDTO.setDiagId(skuInfo.getLong("diagId"));
                }
            }
        } else if(Objects.equals(innerBusinessDataInfo.getBusinessScene(),14)) {
            if (StringUtil.isNotBlank(businessData)) {
                JSONObject businessDataJson = JSONObject.parseObject(businessData);
                if (businessDataJson.containsKey("orderTags")) {
                    JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
                    // 根据明辉的逻辑，判断值为1
                    if (Objects.equals(orderTagsJson.get("multipleTeams"), "1")) {
                        // 是需要医生分派的问诊单，返回特殊的待接诊页链接
                        imDiagDetailDTO.setAssignTeamOrderFlag(true);
                    }
                }
            }
        }else{
            imDiagDetailDTO.setDiagId(nethpDiagInfo.getPlatformDiagId());
        }
        imDiagDetailDTO.setOrderId(nethpDiagInfo.getOrderId());
        imDiagDetailDTO.setPatientName(nethpDiagInfo.getPatientName());
        imDiagDetailDTO.setPatientSex(nethpDiagInfo.getPatientSex());
        imDiagDetailDTO.setPatientAge(DateUtils.birthdayToAgeInteger(nethpDiagInfo.getPatientBirthday(), nethpDiagInfo.getOrderTime()));
        imDiagDetailDTO.setServiceType(nethpDiagInfo.getServiceType());
        imDiagDetailDTO.setBusinessType(nethpDiagInfo.getBusinessType());
        imDiagDetailDTO.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(nethpDiagInfo.getDiseaseDesc(),"buildImDiagDetailDTO_desc"));
        imDiagDetailDTO.setDiseasePic(nethpDiagExtendsInfo.getDiseasePic());
        imDiagDetailDTO.setTreatmentMessage(nethpDiagInfo.getTreatmentMessage());
        imDiagDetailDTO.setAgeString(DateUtils.birthdayToAge(nethpDiagInfo.getPatientBirthday(), nethpDiagInfo.getOrderTime()));
        imDiagDetailDTO.setTenantType(nethpDiagInfo.getTenantType());
        imDiagDetailDTO.setBusinessScene(nethpDiagDetail.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene());
        imDiagDetailDTO.setSceneFlag(this.getSceneFlag(nethpDiagInfo));
        imDiagDetailDTO.setParentDiagId(nethpDiagInfo.getParentDiagid());
        imDiagDetailDTO.setPatientId(nethpDiagInfo.getPatientId());
        Integer diagnoseStatus;
        if(CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(nethpDiagInfo.getCancelStatus())
                || CancelStatusEnum.CANCELED.getCancelStatus().equals(nethpDiagInfo.getCancelStatus())){
            diagnoseStatus = 11;
        } else {
            diagnoseStatus = nethpDiagInfo.getDiagnoseStatus();
        }
        imDiagDetailDTO.setDiagnoseStatus(diagnoseStatus);

        ImDiagExtendDTO imDiagExtendDTO = new ImDiagExtendDTO();
        imDiagExtendDTO.setPatientHeight(nethpDiagExtendsInfo.getPatientHeight());
        imDiagExtendDTO.setPatientWeight(nethpDiagExtendsInfo.getPatientWeight());
        imDiagExtendDTO.setPatientRelation(nethpDiagExtendsInfo.getPatientRelation());
        // 1、过敏史 = 用户对“食物过敏、药物过敏、接触物过敏”选的或填的逗号分隔
        String allergyAll = "";

        // 拓展信息中没有患者信息，则走老逻辑（新增逻辑：合并过敏药品和过敏食物赋值到 allergyAll）
        if(StringUtil.isBlank(nethpDiagExtendsInfo.getPatientData())) {
            if(!StringUtil.isBlank(nethpDiagExtendsInfo.getFoodAllergy())) {
                allergyAll += nethpDiagExtendsInfo.getFoodAllergy();
            }
            if(!StringUtil.isBlank(nethpDiagExtendsInfo.getDrugAllergy())) {
                allergyAll += (allergyAll.length() > 0 ? "，" : "") + nethpDiagExtendsInfo.getDrugAllergy();
            }
            imDiagExtendDTO.setAllergyAll(allergyAll);
        }
        // 拓展信息中有患者信息，直接转换
        IntHosPatientInfoDTO patientInfoSnapshot = JsonUtil.parseObject(nethpDiagExtendsInfo.getPatientData(), IntHosPatientInfoDTO.class);
        if(patientInfoSnapshot == null){
            patientInfoSnapshot=new IntHosPatientInfoDTO();
        }
        // 过敏药品
        String drugAllergyAll = "";
        // 2、家族史 = 用户选的或填的逗号分隔
        String familyIllHistoryAll = "";
        // 3、既往史 = “疾病、手术/外伤”取用户选的或填的逗号分隔展示、“是否有过输血治疗“项用户选有的话显示“有过输血治疗” 展示
        String ownIllHistoryAll = "";
        // 4、个人史 = 吸烟、喝酒合并二级选项展示，示例“吸烟 每日3-5次”；不良生活习惯取用户选的或填的逗号分隔展示
        String habitAll = "";
        // 食物过敏
        String foodAllergyAll = "";

        // 食物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergyFoodContent())) {
            foodAllergyAll += patientInfoSnapshot.getAllergyFoodContent();
            allergyAll += patientInfoSnapshot.getAllergyFoodContent();
        }
        // 食物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergyFoodOther())) {
            foodAllergyAll += (foodAllergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergyFoodOther();
            allergyAll += (allergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergyFoodOther();
        }
        // 药物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergySkuContent())) {
            drugAllergyAll += patientInfoSnapshot.getAllergySkuContent();
            allergyAll += (allergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergySkuContent();
        }
        // 药物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergySkuOther())) {
            drugAllergyAll += (drugAllergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergySkuOther();
            allergyAll += (allergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergySkuOther();
        }
        // 接触物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergyContactContent())) {
            allergyAll += (allergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergyContactContent();
        }
        // 接触物过敏
        if (StringUtil.isNotBlank(patientInfoSnapshot.getAllergyContactOther())) {
            allergyAll += (allergyAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getAllergyContactOther();
        }
        // 家族史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getFamilyIllHistoryContent())) {
            familyIllHistoryAll += patientInfoSnapshot.getFamilyIllHistoryContent();
        }
        // 家族史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getFamilyIllHistoryOther())) {
            familyIllHistoryAll += (familyIllHistoryAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getFamilyIllHistoryOther();
        }
        // 既往史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getOwnIllHistoryContent())) {
            ownIllHistoryAll += patientInfoSnapshot.getOwnIllHistoryContent();
        }
        // 既往史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getOwnIllHistoryOther())) {
            ownIllHistoryAll += (ownIllHistoryAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getOwnIllHistoryOther();
        }
        // 手术
        if(StringUtil.isNoneBlank(patientInfoSnapshot.getSurgeryHistoryContent())) {
            ownIllHistoryAll += (ownIllHistoryAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getSurgeryHistoryContent();
        }
        // 手术
        if(StringUtil.isNoneBlank(patientInfoSnapshot.getSurgeryHistoryOther())) {
            ownIllHistoryAll += (ownIllHistoryAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getSurgeryHistoryOther();
        }
        // 输血治疗：1-无 2-有
        if(patientInfoSnapshot.getBloodTransfusionTherapy() != null && patientInfoSnapshot.getBloodTransfusionTherapy() == 2) {
            ownIllHistoryAll += (ownIllHistoryAll.length() > 0 ? "，" : "") + "有过输血治疗";
        }

        // 吸烟
        if(StringUtil.isNoneBlank(patientInfoSnapshot.getSmokeHabitContent())) {
            habitAll += (habitAll.length() > 0 ? "，" : "") + "吸烟 " + patientInfoSnapshot.getSmokeHabitContent();
        }
        // 喝酒
        if(StringUtil.isNoneBlank(patientInfoSnapshot.getDrinkingHabitContent())) {
            habitAll += (habitAll.length() > 0 ? "，" : "") + "饮酒 " + patientInfoSnapshot.getDrinkingHabitContent();
        }
        // 个人史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getHabitContent())) {
            habitAll += (habitAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getHabitContent();
        }
        // 个人史
        if (StringUtil.isNotBlank(patientInfoSnapshot.getHabitOther())) {
            habitAll += (habitAll.length() > 0 ? "，" : "") + patientInfoSnapshot.getHabitOther();
        }

        imDiagExtendDTO.setAllergyAll(allergyAll);
        imDiagExtendDTO.setDrugAllergy(drugAllergyAll);
        imDiagExtendDTO.setFamilyIllHistory(familyIllHistoryAll);
        imDiagExtendDTO.setFoodAllergy(foodAllergyAll);
        imDiagExtendDTO.setHabit(habitAll);
        imDiagExtendDTO.setOwnIllHistory(ownIllHistoryAll);
        imDiagDetailDTO.setDiagOrderExtends(imDiagExtendDTO);

        return imDiagDetailDTO;
    }

    /**
     * 获取场景标记
     * @param nethpDiagInfo
     * @return
     */
    private Integer getSceneFlag(DiagInfoDTO nethpDiagInfo){
        Integer sceneFlag = 1;
        InnerBusinessData innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo();
        if(Objects.isNull(innerBusinessDataInfo)){
            return sceneFlag;
        }
        if(Objects.isNull(innerBusinessDataInfo.getBusinessScene())){
            return sceneFlag;
        }
        Boolean havaScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST, String.valueOf(innerBusinessDataInfo.getBusinessScene()));
        if(havaScene){
            // 待接诊未取消跳转A单
            if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(nethpDiagInfo.getDiagnoseStatus()) && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(nethpDiagInfo.getCancelStatus()) &&
                    !CancelStatusEnum.CANCELED.getCancelStatus().equals(nethpDiagInfo.getCancelStatus())){
                sceneFlag = 2;
            }
        }
        return sceneFlag;
    }

}
