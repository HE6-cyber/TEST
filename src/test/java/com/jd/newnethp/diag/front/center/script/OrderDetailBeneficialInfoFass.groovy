package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO
import com.jd.health.management.platform.employee.export.param.UserOwnerServicePackageParam
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.userBeneficial.UserBeneficialExportServiceRpc
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.ConcurrentHashMap

/**
 * 主站订单详情页-fass组件-订单权益信息
 * @author chenweixu3
 * @date 2023/5/6 3:24 PM
 */
class OrderDetailBeneficialInfoFass extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass())

    @Autowired
    private UserBeneficialExportServiceRpc userBeneficialExportServiceRpc
    @Autowired
    private RightsPackageService rightsPackageService
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc

    @Override
    Object run(Binding binding) {
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariable("param")
        if (MapUtils.isEmpty(param)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息param")
            return
        }
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) param.get("orderDetailContextDTO")
        if (Objects.isNull(orderDetailContextDTO)
                || Objects.isNull(orderDetailContextDTO.getNethpDiagInfo())
                || Objects.isNull(orderDetailContextDTO.getResult())
                || Objects.isNull(orderDetailContextDTO.getOrderDetailParam())
        ) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息orderDetailContextDTO")
            return
        }

        String userPin = orderDetailContextDTO.getOrderDetailParam().getUserPin()
        Long servicePackageRecordId = null
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo()
        NethpDiagExtendsInfo nethpDiagExtendsInfo = orderDetailContextDTO.getNethpDiagExtendsInfo()
        String businessDataStr = nethpDiagInfo.getBusinessData()
        if (Objects.nonNull(businessDataStr)) {
            JSONObject businessDataJson = JsonUtil.parseObject(businessDataStr)
            if (Objects.nonNull(businessDataJson) && Objects.nonNull(businessDataJson.getLong("beneficialPackageId"))) {
                servicePackageRecordId = businessDataJson.getLong("beneficialPackageId")
            }
        }
        if (StringUtil.isEmpty(userPin) || Objects.isNull(servicePackageRecordId)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 缺少查询用户服务包必要参数")
            return
        }

        UserOwnerServicePackageParam userOwnerServicePackageParam = new UserOwnerServicePackageParam()
        userOwnerServicePackageParam.setUserPin(userPin)
        userOwnerServicePackageParam.setServicePackageRecordId(servicePackageRecordId)
        UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = userBeneficialExportServiceRpc.queryUserServicePackageDetail(userOwnerServicePackageParam)
        if (Objects.isNull(userServicePackageAllFieldDTO)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 用户服务包查询为空")
            return
        }
        MainOrderDetailDTO result = orderDetailContextDTO.getResult()
        Map<String, Object> extendMap = result.getExtendMap()
        if (Objects.isNull(extendMap)) {
            extendMap = new ConcurrentHashMap<>()
            result.setExtendMap(extendMap)
        }
        buildBeneficialInfo(extendMap, nethpDiagInfo,nethpDiagExtendsInfo, userServicePackageAllFieldDTO)
    }

    /*
    beneficialInfo:{
        "beneficialCardInfo":{
            "beneficialName":"李小婉的私人医生",
            "beneficialItem":[
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                },
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                },
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                }
            ],
            "totalNum":"总次数",
            "remainingNum":"剩余总次数",
            "serviceEnd":"有效期至2023-12-31",
            "buttonList":[
                {
                    "buttonName":"",
                    "buttonUrl":""
                }
            ]
        },
        "beneficialDescription":{
            "title":"服务说明",
            "desc":["私人医生属于定制化服务，一旦开始非平台原因不能退款，敬请理解。","购买后每30天发放月度权益，若有效期内权益未使用将会到期失效。","医生来自线下实体医院，日常工作繁忙，我们会尽快提醒医生24h内给予您回复，请耐心等待。如紧急情况可联系京东客服协助处理。"]
        }
    }
     */
    private void buildBeneficialInfo(Map<String, Object> extendMap, NethpDiagInfo nethpDiagInfo,NethpDiagExtendsInfo nethpDiagExtendsInfo, UserServicePackageAllFieldDTO userServicePackageAllFieldDTO) {
        Map<String, Object> beneficialInfo = new HashMap<>()
        Map<String, Object> beneficialCardInfo = new HashMap<>()
        Map<String, Object> beneficialDescription = new HashMap<>()
        beneficialInfo.put("beneficialCardInfo", beneficialCardInfo)
        beneficialInfo.put("beneficialDescription", beneficialDescription)

        // 【权益卡片】
        // 服务包名称
        beneficialCardInfo.put("beneficialName", userServicePackageAllFieldDTO.getServicePackageName())
        // 服务包权益项
        List<Map<String, Object>> beneficialItemList = new ArrayList<>()
        // 真实权益
        List<UserRightItemAllFieldDTO> rightItemAllFieldDTOList = userServicePackageAllFieldDTO.getRightItems()
        if (CollectionUtil.isNotEmpty(rightItemAllFieldDTOList)) {
            for (UserRightItemAllFieldDTO item : rightItemAllFieldDTOList) {
                Map<String, Object> beneficialItem = new HashMap<>()
                beneficialItem.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png")
                beneficialItem.put("rightItemName", getItemName(item))
                beneficialItem.put("rightItemDescription", item.getRightItemDescription())
                beneficialItem.put("totalNum", item.getTotalNum())
                beneficialItem.put("remainingNum", item.getRemainingNum())
                beneficialItemList.add(beneficialItem)
            }
        }
        // 虚拟权益
        Map<String, Object> virtuallyBeneficialA = new HashMap<>()
        virtuallyBeneficialA.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png")
        virtuallyBeneficialA.put("rightItemName", "私人医生专属标识")
        InnerBusinessData info = nethpDiagInfo.getInnerBusinessDataInfo()
        if (info != null){
            Integer professionType =  info.getDocProfessionType()
            if (professionType != null && !Objects.equals(Integer.valueOf(1),professionType)){
                virtuallyBeneficialA.put("rightItemName", "会员服务专属标识")
            }
        }
        beneficialItemList.add(virtuallyBeneficialA)
        //阅读会员&&兼职 && 医生 展示此权益
        String businessData = nethpDiagInfo.getBusinessData()
        if (StringUtil.isNotBlank(businessData)){
            JSONObject businessDatajson = JsonUtil.parseObject(businessData);
            JSONObject orderTags = businessDatajson.get("orderTags");
            Map<String, Object> virtuallyBeneficialB = new HashMap<>()
            if (nethpDiagExtendsInfo != null
                    && Objects.equals(Integer.valueOf(1),nethpDiagExtendsInfo.getReceptionDocJobType())
                    && (info == null || info.getDocProfessionType() == null || Objects.equals(Integer.valueOf(1),info.getDocProfessionType()))
            ){
                virtuallyBeneficialB.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png");
                virtuallyBeneficialB.put("rightItemName", "线下面诊指导和帮助");
            }
            if (orderTags != null){
                String privateDoctorType = orderTags.getString("privateDoctorType");
                logger.info("privateDoctorType={}",privateDoctorType)
                if (!Objects.equals("monthlyMembership",privateDoctorType)){
                    virtuallyBeneficialB = new HashMap<>();
                }
            }
            if (MapUtils.isNotEmpty(virtuallyBeneficialB)){
                beneficialItemList.add(virtuallyBeneficialB);
            }
        }
        beneficialCardInfo.put("beneficialItemList", beneficialItemList)
        // 使用情况
        beneficialCardInfo.put("totalNum", userServicePackageAllFieldDTO.getTotalNum())
        beneficialCardInfo.put("remainingNum", userServicePackageAllFieldDTO.getRemainingNum())
        // 有效期
        Date serviceEndDate = userServicePackageAllFieldDTO.getServiceEnd()
        if (Objects.nonNull(serviceEndDate)) {
            String serviceEndStr = DateUtil.formatDate(serviceEndDate, "yyyy-MM-dd HH:mm:ss")
            beneficialCardInfo.put("serviceEnd", "有效期至" + serviceEndStr)
        }
        // 按钮-立即使用，当前会员在有效期内则展示
        MemberInfoDTO query = new MemberInfoDTO()
        query.setPatientPin(nethpDiagInfo.getUserPin())
        query.setDiagId(nethpDiagInfo.getPlatformDiagId())
        query.setMemberType(4)
        MemberInfoDTO memberInfoDTO = rightsPackageService.queryByPatientPinAndDiagIdAndType(query)
        if (Objects.nonNull(memberInfoDTO)) {
            Date now = new Date()
            if (now.after(memberInfoDTO.getMemberStartTime()) && now.before(memberInfoDTO.getMemberEndTime())) {
                // 查询会员上的pid是否被删除，被删除不展示使用按钮
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(memberInfoDTO.getPatientPin(), memberInfoDTO.getPatientId())
                if (Objects.nonNull(patientBaseInfoDTO)) {
                    List<Map<String, Object>> buttonList = new ArrayList<>()
                    beneficialCardInfo.put("buttonList", buttonList)
                    Map<String, Object> goToUseButton = new HashMap<>()
                    goToUseButton.put("buttonName", "立即使用")
                    goToUseButton.put("buttonUrl", "https://myhealth.jd.com/jkgl/servicelanding?servicePackageRecordId=" + userServicePackageAllFieldDTO.getRecordId())
                    buttonList.add(goToUseButton)
                }
            }
        }

        // 【服务介绍】
        beneficialDescription.put("title", "服务说明")
        String description = userServicePackageAllFieldDTO.getDescription()
        List<String> descriptionList = new ArrayList<>()
        if (StringUtil.isNotBlank(description)) {
            String[] descriptionArr = description.split(";")
            descriptionList.addAll(Arrays.asList(descriptionArr))
        }
        beneficialDescription.put("description", descriptionList)

        extendMap.put("beneficialInfo", beneficialInfo)
    }

    private  String getItemName(UserRightItemAllFieldDTO userRightItemAllFieldDTO) {
        logger.info("ksdhfkasfsdk={}",JsonUtil.toJSONString(userRightItemAllFieldDTO))
        if (Objects.isNull(userRightItemAllFieldDTO)) {
            return null
        }
        String itemNameString = null;
        StringBuilder itemName = new StringBuilder()

        itemName
                .append(userRightItemAllFieldDTO.getRightItemName())
                .append(" ")
        String extend = userRightItemAllFieldDTO.getExtend();
        if (StringUtil.isNotBlank(extend)) {
            JSONObject extendJson = JsonUtil.parseObject(extend);
            if (Objects.nonNull(extendJson)) {
                Integer periodNum = extendJson.getInteger("periodNum");
                String periodUnit = extendJson.getString("periodUnit");
                if (Objects.nonNull(periodNum) && StringUtil.isNotBlank(periodUnit)) {
                    itemName.append(Objects.equals(-1, userRightItemAllFieldDTO.getTotalNum()) ? "不限次 / " : userRightItemAllFieldDTO.getPeriodTotalNum() + "次 / ")
                            .append(periodNum).append(periodUnit);
                }else if (userRightItemAllFieldDTO.getPeriodTotalNum() == null && userRightItemAllFieldDTO.getRemainingNum() != null){
                    itemName.append(Objects.equals(-1, userRightItemAllFieldDTO.getTotalNum()) ? "不限次" : "共"+userRightItemAllFieldDTO.getRemainingNum() + "次")
                }
            }
        }
        if (StringUtil.isNotBlank(itemName)){
            itemNameString = itemName.toString();
        }
        return itemNameString;
    }

}