package com.jd.newnethp.diag.front.center.script

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.b2c.base.export.domain.Result
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.doctor.center.export.core.dto.PropertyInfoDTO
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfAppIdEnum
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfSceneEnum
import com.jd.newnethp.diag.doctor.center.export.core.param.PropertyConfParam
import com.jd.newnethp.diag.doctor.center.export.core.service.NhdPropertyExport
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.enums.DiagAfterSkipUrlEnum
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineDoctorStatusEnum
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineOperateStatusEnum
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam
import org.apache.commons.lang.StringUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.math.RoundingMode

/**
 *
 *
 * 描述
 * author zhangkai317
 * @date 2023/3/22 14:53
 */
class FrontFassMedicalRecordWaitAudit extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass())

    @Autowired
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc

    @Autowired
    private DoctorSearchRpc doctorSearchRpc
    @Autowired
    private NhdPropertyExport nhdPropertyExport

    @Value('${ducc-env}')
    private String env

    /**
     * 工作日
     */
    private List<String> weekday = Lists.newArrayList("星期一","星期二","星期三","星期四","星期五")

    /**
     * 所有常见服务
     */
    private List<Integer> allButtonServiceGroupList = new ArrayList<>()
    /**
     * 常见服务分类 key：1-图文问诊，2-电话问诊，3-视频问诊，4-私人医生
     */
    private Map<Integer, Map<Integer, Object>> buttonServiceTypes = buildButtonServiceTypes()
    /**
     * 常见服务分类 key：1-图文问诊，2-电话问诊，3-视频问诊，4-私人医生
     */
    private Map<Integer, List<Integer>> buttonServices = buildButtonServices()

    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 运营驳回原因文案
     */
    private Map<String, String> examineOperateReasonMap = new HashMap<String, String>() {{
        put("患者信息（姓名、年龄、性别等）与资料上不符", "您提交的就诊资料与所选就诊人信息不符，请提供就诊本人病历/检查单或切换正确就诊人。")
        put("就诊医院、医生、科室等与所报到医生不符", "您提交的就诊资料与所报到医生信息不符，请提供在该医生处就诊的相关资料，比如病历、检查单等。")
        put("缺少患者信息（姓名）", "您所提交的资料缺少就诊人信息，请将就诊资料完整上传。")
        put("缺少就诊信息（医院、医生、科室）", "您所提交的资料缺少就诊医院门诊信息，请将就诊资料完整上传。")
        put("上传的非就诊资料", "您所上传的图片非有效资料，请提交本次线下就诊资料，比如病历、检查单等。")
        put("特殊情况发现同患者在同医生处报到多次", "您已加入该医生诊室，请通过诊室大厅找到医生后可与医生进行沟通。")
    }};

    /**
     * 医生驳回原因文案
     */
    private Map<String, String> examineDoctorReasonMap = new HashMap<String, String>() {{
        put("患者信息（姓名、年龄、性别等）与资料上不符", "您提交的就诊资料与所选就诊人信息不符，请提供就诊本人病历/检查单或切换正确就诊人。")
        put("就诊医院、医生、科室等与所报到医生不符", "您提交的就诊资料与所报到医生信息不符，请提供在该医生处就诊的相关资料，比如病历、检查单等。")
        put("缺少患者信息（姓名）", "您所提交的资料缺少就诊人信息，请将就诊资料完整上传。")
        put("缺少就诊信息（医院、医生、科室）", "您所提交的资料缺少就诊医院门诊信息，请将就诊资料完整上传。")
        put("上传的非就诊资料", "您所上传的图片非有效资料，请提交本次线下就诊资料，比如病历、检查单等。")
        put("特殊情况发现同患者在同医生处报到多次", "您已加入该医生诊室，请通过诊室大厅找到医生后可与医生进行沟通。")
    }};


    /**
     * @see
     *
     * {
     *     "chiefComplaint":{
     *     },
     *     "medicalRecordAuditCard":{
     *     },
     *     "needPlooing":1 // 是否轮询
     * }
     * @param binding
     * @return
     */
    @Override
    Object run(Binding binding) {
        String pin = binding.getVariable("pin") as String
        Long doctorId = binding.getVariable("doctorId") as Long
        String tenantType = binding.getVariable("tenantType") as String
        if(StringUtil.isBlank(pin)){
            throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN)
        }
        if(Objects.isNull(doctorId)){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID)
        }
        logger.info("FrontFassMedicalRecordWaitAudit-->run,pin:{},doctorId:{},tenantType:{}",pin,doctorId,tenantType)
        MedicalRecordInformationDTO medicalRecordInformation = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(pin, doctorId, tenantType)
        if(Objects.isNull(medicalRecordInformation)){
            throw BusinessException.asBusinessException(new RpcResultErrorCode("300001","您的账号下暂未提交资料，无法查看!"))
        }
        Map<String, Object> result = Maps.newHashMap()
        result.put("chiefComplaint",getChiefComplaintData(medicalRecordInformation))
        DoctorBaseInfoClientDTO doctorBaseInfo = getDoctorBaseInfo(doctorId,tenantType)
        if(Objects.isNull(doctorBaseInfo)){
            throw BusinessException.asBusinessException(new RpcResultErrorCode("200020","未查询到医生信息!"))
        }
        Map<String,Object> medicalRecordAuditCard
        if((Objects.equals(ExamineDoctorStatusEnum.Examine_Wait.code,medicalRecordInformation.getExamineDoctorStatus()) &&
                Objects.equals(ExamineOperateStatusEnum.Examine_Wait.code,medicalRecordInformation.getExamineOperateStatus())) || Objects.nonNull(medicalRecordInformation.getDiagId())){
            // 待审核调用
            medicalRecordAuditCard = getMedicalRecordWaitAuditData(medicalRecordInformation,doctorBaseInfo,tenantType,pin)
            result.put("needPolling",1)
        }else{
            // 驳回调用
            medicalRecordAuditCard = getMedicalRecordNoPassAuditData(doctorBaseInfo, medicalRecordInformation)
        }
        result.put("medicalRecordAuditCard",medicalRecordAuditCard)
        result.put("patientId",medicalRecordInformation.getPatientId())
        logger.info("FrontFassMedicalRecordWaitAudit->result:{}", JsonUtil.toJSONString(result))
        return result
    }

    private DoctorBaseInfoClientDTO getDoctorBaseInfo(Long doctorId,String tenantType){
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam()
        if(Objects.isNull(doctorId)){
            return null
        }
        doctorDetailClientParam.setDoctorId(Long.valueOf(String.valueOf(doctorId)))
        doctorDetailClientParam.setTenantId(StringUtil.isBlank(tenantType) ? "JD8888" : tenantType)
        return doctorSearchRpc.queryDoctorBaseInfo(doctorDetailClientParam)
    }

    /**
     * {
     *     "medicalRecordAuditCard":{
     *         "titleInfo":{
     *             "icon":"",
     *             "title":"申请信息",
     *             "watermark":"xxxxx"
     *         },
     *         "contents":[
     *             {
     *                 "text":"xxxx",
     *                 "styleType":1
     *             },
     *             {
     *                 "text":"xxxx"
     *             }
     *         ],
     *         "btnList":[
     *             {
     *                 "text":"xxx",
     *                 "operationType":2
     *             }
     *         ],
     *         "auditStatus":1
     *     }
     * }
     * @param medicalRecordInformationDTO
     * @return
     */
    private Map<String, Object> getMedicalRecordNoPassAuditData(DoctorBaseInfoClientDTO doctorBaseInfo, MedicalRecordInformationDTO medicalRecordInformation){
        Map<String, Object> medicalRecordWaitAudit = Maps.newHashMap()
        // 设置title信息
        Map<String, Object> titleInfo = Maps.newHashMap()
        titleInfo.put("icon","jfs/t1/194106/34/41718/2480/655dad49Fb602bd3a/2e8105335130b3a4.png")
        titleInfo.put("title","审核未通过")
        medicalRecordWaitAudit.put("titleInfo",titleInfo)

        // 内容设置
        List<Map<String,Object>> contents = Lists.newArrayList()
//        Map<String,Object> content = Maps.newHashMap()
//        content.put("text","您的资料未能通过申请，快去补充资料吧。")
//        content.put("styleType",1)
//        contents.add(content)
        Map<String,Object> conten2 = Maps.newHashMap()
        String content = null
        if(content == null && medicalRecordInformation != null && medicalRecordInformation.getExamineOperateReason() != null){
            content = examineOperateReasonMap.get(medicalRecordInformation.getExamineOperateReason())
            if(content == null){
                content = medicalRecordInformation.getExamineOperateReason()
            }
        }
        if(content == null && medicalRecordInformation != null && medicalRecordInformation.getExamineDoctorReason() != null){
            content = examineDoctorReasonMap.get(medicalRecordInformation.getExamineDoctorReason())
            if(content == null){
                content = medicalRecordInformation.getExamineDoctorReason()
            }
        }
        if(content == null){
            content = "您的就诊资料与病情信息不符，请修改后重新提交"
        }
        conten2.put("text",content)
        contents.add(conten2)
        medicalRecordWaitAudit.put("contents",contents)

        // 设置按钮信息
        List<Map<String,Object>> btnList = Lists.newArrayList()
        //设置补充资料按钮
        Map<String,Object> btn = Maps.newHashMap()
        btn.put("buttonCode",1)
        btn.put("text","补充就诊资料")
        btn.put("operationType",2)
        btnList.add(btn)
        medicalRecordWaitAudit.put("btnList",btnList)
        medicalRecordWaitAudit.put("auditStatus",1)
        medicalRecordWaitAudit.put("doctorHeadPic",doctorBaseInfo.getDoctorHeadPic())
        return medicalRecordWaitAudit
    }

    /**
     * {
     *     "medicalRecordAuditCard":{
     *         "titleInfo":{
     *             "icon":"",
     *             "title":"申请信息"
     *         },
     *         "contents":[
     *             {
     *                 "text":"xxxx"
     *             }
     *         ],
     *         "btnList":[
     *             {
     *                 "text":"xxx",
     *                 "operationType":1,
     *                 "jumpUrl":"医生主页"
     *             }
     *         ],
     *         "auditStatus":0
     *     }
     * }
     * @param medicalRecordInformationDTO
     * @return
     */
    private Map<String, Object> getMedicalRecordWaitAuditData(MedicalRecordInformationDTO medicalRecordInformation,DoctorBaseInfoClientDTO doctorBaseInfo,String tenantType,String pin){
        Map<String, Object> medicalRecordWaitAudit = Maps.newHashMap()
        // 设置title信息
        Map<String, Object> titleInfo = Maps.newHashMap()
        titleInfo.put("icon","jfs/t1/179747/3/39450/2653/655dacfaFd8aba659/795fc9a59bf71c14.png")
        String titleStr
        if( StringUtil.isBlank(medicalRecordInformation.getMedicalRecordInformationPics()) ){
            titleStr = "请尽快补充资料";
        }else{
            String week = DateUtil.getWeek()
            if( weekday.contains(week) ){
                //当前小时
                String hh = DateUtil.getDate("HH")
                if( Integer.valueOf(hh) >= 8 && Integer.valueOf(hh) <= 20 ){
                    titleStr = "资料已提交，平台审核预计2分钟"
                }else{
                    titleStr = "资料已提交，审核通过后可与医生沟通"
                }
            }else{
                //当前小时
                String hh = DateUtil.getDate("HH")
                if( Integer.valueOf(hh) >= 9 && Integer.valueOf(hh) <= 18 ){
                    titleStr = "资料已提交，平台审核预计60分钟"
                }else{
                    titleStr = "资料已提交，审核通过后可与医生沟通"
                }
            }
        }
        titleInfo.put("title",titleStr)
        medicalRecordWaitAudit.put("titleInfo",titleInfo)

        // 内容设置
        List<Map<String,Object>> contents = Lists.newArrayList()
        if(StringUtil.isBlank(medicalRecordInformation.getMedicalRecordInformationPics()) ){
            Map<String,Object> content = Maps.newHashMap()
            content.put("text","请尽快将本次就诊的病历、处方或检查报到上传，便于医生了解您的情况")
            contents.add(content)
        }else{
            Map<String,Object> content = Maps.newHashMap()
            content.put("text","审核通过后，可获得免费线上交流机会")
            contents.add(content)
            Map<String,Object> content1 = Maps.newHashMap()
            if("JD1000".equals(medicalRecordInformation.getTenantType())){
                content1.put("text","下次可通过微信公众号搜索【银发通】，与医生线上交流")
            }else{
                content1.put("text","下次可通过微信公众号搜索【京东健康诊后服务】，与医生线上交流")
            }
            contents.add(content1)
        }
        medicalRecordWaitAudit.put("contents",contents)

        // 设置按钮信息
        List<Map<String,Object>> btnList = Lists.newArrayList()

        //展示推荐服务
        Boolean showRecommendService = false
        //设置留言按钮(已提交图片)
        if("JD8888".equals(tenantType) && StringUtil.isNotBlank(medicalRecordInformation.getMedicalRecordInformationPics())){
            // 已提交留言
            if(StringUtil.isNotEmpty(medicalRecordInformation.getLeaveMessage())){
                Map<String,Object> btn = Maps.newHashMap()
                btn.put("buttonCode",3)
                btn.put("leaveMessage", medicalRecordInformation.getLeaveMessage())
                btn.put("text","查看留言")
                btnList.add(btn)
            }else{
                //未提交留言
                PropertyConfParam propertyConfParam = new PropertyConfParam()
                propertyConfParam.setPin(doctorBaseInfo.getPin())
                propertyConfParam.setKey("reportRigths")
                propertyConfParam.setAppId(PropertyConfAppIdEnum.NEW_APP_2.getCode().toString())
                propertyConfParam.setScene(PropertyConfSceneEnum.RIGHT_PACKAGE_SCENE.getCode())
                //获取追问包次数
                try {
                    Result<List<PropertyInfoDTO>> listResult = nhdPropertyExport.queryNhdProperties(propertyConfParam);
                    logger.info("FrontFassMedicalRecordWaitAudit->getMedicalRecordNoPassAuditData, result:{}", JsonUtil.toJSONString(listResult))
                    if(listResult != null && CollectionUtil.isNotEmpty(listResult.getData())){
                        for (PropertyInfoDTO datum : listResult.getData()) {
                            if ("reportRigths".equals(datum.getKey()) && StringUtils.isNotBlank(datum.getValue()) && StringUtils.isNumeric(datum.getValue())) {
                                Integer rights = Integer.valueOf(datum.getValue())
                                if(rights > 0){
                                    Map<String,Object> btn = Maps.newHashMap()
                                    btn.put("buttonCode",2)
                                    btn.put("text","给医生留言")
                                    btnList.add(btn)
                                }else{
                                    //没有留言次数
                                    showRecommendService = true
                                }
                                break
                            }
                        }
                    }else{
                        //没有追问包
                        showRecommendService = true
                    }
                }catch(Exception e){
                    logger.error("FrontFassMedicalRecordWaitAudit->getMedicalRecordNoPassAuditData, queryNhdProperties error", e)
                }
            }
        }else{
            Map<String,Object> btnUpdateMsg = Maps.newHashMap()
            String btnStr = StringUtil.isBlank(medicalRecordInformation.getMedicalRecordInformationPics())?"补充就诊资料":"补充就诊资料 或 医生留言"
            btnUpdateMsg.put("text",btnStr)
            btnUpdateMsg.put("operationType",2)
            btnList.add(btnUpdateMsg);
        }
        //推荐服务
        if(showRecommendService){
            // 查询服务
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setDocId(doctorBaseInfo.getDoctorId())
            clientParam.setServiceGroupList(allButtonServiceGroupList);
            clientParam.setSelectNotOpen(false)
            List<DoctorOpenServiceClientDTO> openServices = doctorSearchRpc.queryDoctorServiceByDocId(clientParam)
            if(CollectionUtil.isNotEmpty(openServices)){
                Map<String, DoctorOpenServiceClientDTO> serviceMap = new HashMap<>()
                for(DoctorOpenServiceClientDTO openServiceClientDTO : openServices){
                    if(openServiceClientDTO.getOnSellStatus() == 8){
                        serviceMap.put(openServiceClientDTO.getServiceGroupType(), openServiceClientDTO)
                    }
                }
                for(Integer type : Arrays.asList(1,2,3,4)){
                    List<Integer> groupList = buttonServices.get(type)
                    if(CollectionUtil.isNotEmpty(groupList)){
                        List<DoctorOpenServiceClientDTO> serviceList = new ArrayList<>()
                        for(Integer groupType : groupList){
                            DoctorOpenServiceClientDTO service = serviceMap.get(groupType)
                            if(service != null && service.getPrice() != null){
                                serviceList.add(service)
                            }
                        }
                        if(CollectionUtil.isEmpty(serviceList)){
                            continue
                        }
                        Collections.sort(serviceList, Comparator.comparing(DoctorOpenServiceClientDTO::getPrice));
                        DoctorOpenServiceClientDTO service = serviceList.get(0)
                        if(service != null){
                            Map<String, Object> urlParams  = buildUrlParams(doctorBaseInfo, service)
                            Map<String,Object> btn = Maps.newHashMap()
                            Map<String,Object> serviceType = buttonServiceTypes.get(type)
                            String text = serviceType.get("name")
                            BigDecimal downPrice = service.getPrice().setScale(0, RoundingMode.DOWN)
                            text = text + "￥" + downPrice + "起"
                            btn.put("buttonCode",5)
                            btn.put("text",text)
                            String url = serviceType.get("url")
                            btn.put("jumpUrl", com.jd.newnethp.diag.front.center.common.utils.StringReplaceUtil.format(url, urlParams))
                            btnList.add(btn)
                            medicalRecordWaitAudit.put("buttonRemark", "暂时没有追问次数，如需提问可购买以下服务")
                            break
                        }
                    }
                }
            }
        }
        //返回诊室大厅
        if("JD8888".equals(tenantType) && showReturnHallButton(pin)){
            Map<String,Object> btn = Maps.newHashMap()
            btn.put("buttonCode",4)
            btn.put("text","返回诊室")
            btn.put("jumpUrl","https://laputa.healthjd.com/consultation-hall-app/consultationHallModule/consultationHallPage?tenantType="+tenantType)
            btnList.add(btn)
        }

        medicalRecordWaitAudit.put("btnList",btnList)
        medicalRecordWaitAudit.put("auditStatus",0)
        medicalRecordWaitAudit.put("doctorHeadPic",doctorBaseInfo.getDoctorHeadPic())
        return medicalRecordWaitAudit
    }

    /**
     * 获取主诉信息
     * {
     *     "chiefComplaint":{
     *         "titleInfo":{
     *             "icon":"",
     *             "title":"申请信息"
     *         },
     *         "patientInfo":{
     *             "patientBaseInfo":{
     *                 "label":"xx",
     *                 "patientName":"",
     *                 "patientSexText":"男",
     *                 "patientBirthday":"1990-09-09"
     *             },
     *             "patientDiseaseInfo":{
     *                 "label":"症状",
     *                 "diseaseDesc":"我有病"
     *             },
     *             "pic":""
     *         },
     *         "nethpTipInfo":{
     *             "icon":"xxxx",
     *             "text":""
     *         }
     *     }
     * }
     * @return
     */
    private Map<String, Object> getChiefComplaintData(MedicalRecordInformationDTO medicalRecordInformationDTO) {
        Map<String, Object> chiefComplaint = Maps.newHashMap()
        // 设置title信息
        Map<String, Object> titleInfo = Maps.newHashMap()
        titleInfo.put("icon","jfs/t1/65898/10/26516/55117/646f595cFcb7f8a96/f3d133c61ee77db7.png")
        titleInfo.put("title","申请信息")
        chiefComplaint.put("titleInfo",titleInfo)


        Map<String, Object> patientInfo = Maps.newHashMap()
        // 设置主诉卡患者基本信息
        Map<String, Object> patientBaseInfo = Maps.newHashMap()
        patientBaseInfo.put("label","患者")
        patientBaseInfo.put("patientName",medicalRecordInformationDTO.getPatientName())
        String patientSexText = "未知"
        if(medicalRecordInformationDTO.getPatientSex()==1){
            patientSexText = "男"
        }else if(medicalRecordInformationDTO.getPatientSex()==2){
            patientSexText = "女"
        }
        patientBaseInfo.put("patientSexText",patientSexText)
        patientBaseInfo.put("patientBirthday",medicalRecordInformationDTO.patientBirthday)
        patientInfo.put("patientBaseInfo",patientBaseInfo)

        // 设置主诉卡患者疾病信息
        Map<String, Object> patientDiseaseInfo = Maps.newHashMap()
        patientDiseaseInfo.put("label","症状")
        patientDiseaseInfo.put("diseaseDesc",medicalRecordInformationDTO.getDiseaseName())
        patientInfo.put("patientDiseaseInfo",patientDiseaseInfo)

        // 设置图片信息
        patientInfo.put("pics",medicalRecordInformationDTO.getMedicalRecordInformationPics())
        chiefComplaint.put("patientInfo",patientInfo)

        Map<String, Object> nethpTipInfo = Maps.newHashMap()
        if("JD1000".equals(medicalRecordInformationDTO.getTenantType())){
            nethpTipInfo.put("icon","jfs/t1/94514/33/39575/883/65b9b391F6c4b6a91/cc51992b1e394248.png")
        }else{
            nethpTipInfo.put("icon","jfs/t1/141702/15/19526/3078/5fe1b3baE169478c4/5f8fa5754f42b720.png")
        }
        nethpTipInfo.put("text","互联网医院保证您的隐私，请放心问诊")
        // 设置底部tips
        chiefComplaint.put("nethpTipInfo",nethpTipInfo)
        return chiefComplaint

    }

    /**
     * prd: https://joyspace.jd.com/pages/1ts1wuoK9Z6XanuYKC8i
     * @return
     */
    private Map<Integer, Map<Integer, Object>> buildButtonServiceTypes() {
        Map<Integer, Map<Integer, Object>> map = new HashMap<>()
        Map<Integer, Object> image = new HashMap<>()
        image.put("name", "图文问诊")
        image.put("url", "https://m.healthjd.com/s/preInquiryNew?businessTypeId=0&doctorId={doctorId}&inquiryGuideScene=68&pageFrom=Codescanner&saveSession=true&sceneCode=basic&serviceTypeId=1&skuId={skuId}&sourceId=1")
        map.put(1, image)
        Map<Integer, Object> phone = new HashMap<>()
        phone.put("name", "电话问诊")
        phone.put("url", "https://m.healthjd.com/s/phoneInquiryNew?doctorId={doctorId}&pageFrom=Codescanner&experimentId=doctorDetail&grayscaleResultBool=true&label=&departName={departName}&departmentId={departmentId}&id={doctorId}&sourceId=1&skuId={skuId}&serviceTypeId=3&sceneCode=")
        map.put(2, phone)
        Map<Integer, Object> video = new HashMap<>()
        video.put("name", "视频问诊")
        video.put("url", "https://m.healthjd.com/s/videoInquiryNew?doctorId={doctorId}&pageFrom=Codescanner&experimentId=doctorDetail&grayscaleResultBool=true&label=&departName={departName}&departmentId={departmentId}&saveDoctorListClickHistory=true&id={doctorId}&sourceId=1&skuId={skuId}&serviceTypeId=2&sceneCode=")
        map.put(3, video)
        Map<Integer, Object> privateDoctor = new HashMap<>()
        privateDoctor.put("name", "私人医生")
        privateDoctor.put("url", "https://laputa.healthjd.com/private-doctor/privateDoctor/home?doctorId={doctorId}&pageFrom=Codescanner&experimentId=doctorDetail&grayscaleResultBool=true&label=&departName={departName}&departmentId={departmentId}&saveDoctorListClickHistory=true")
        map.put(4, privateDoctor)
        return map
    }
    /**
     * prd: https://joyspace.jd.com/pages/1ts1wuoK9Z6XanuYKC8i
     * @return
     */
    private Map<Integer, List<Integer>> buildButtonServices() {
        Map<Integer, List<Integer>> map = new HashMap<>()
        List<Integer> imageTextDiag = Arrays.asList(1)
        map.put(1, imageTextDiag)
        allButtonServiceGroupList.addAll(imageTextDiag)
        List<Integer> phoneDiag = Arrays.asList(3,3001)
        map.put(2, phoneDiag)
        allButtonServiceGroupList.addAll(phoneDiag)
        List<Integer> videoDiag = Arrays.asList(2,2007)
        map.put(3, videoDiag)
        allButtonServiceGroupList.addAll(videoDiag)
        List<Integer> privateDiag = Arrays.asList(1008,1095,1096,1097,1098,1105,1106,1107,1108)
        map.put(4, privateDiag)
        allButtonServiceGroupList.addAll(privateDiag)
        return map
    }

    private Map<String, Object> buildUrlParams(DoctorBaseInfoClientDTO doctorBaseInfo, DoctorOpenServiceClientDTO service) {
        Map<String, Object> map = new HashMap<>()
        map.put("doctorId", doctorBaseInfo.getDoctorId())
        map.put("departName", doctorBaseInfo.getDepartName())
        map.put("departmentId", doctorBaseInfo.getDepartId())
        map.put("skuId", service.getSkuId())
        return map
    }

    private Boolean showReturnHallButton(String userPin) {
        // 根据试金石替换为新地址
        try{
            PageABTestDTO pageABTestDTO = new PageABTestDTO()
            pageABTestDTO.setPageName(GrayscaleConstants.AFTER_DIAG_DOCTOR_LIST_AB)
            pageABTestDTO.setPin(userPin)
            pageABTestDTO.setBoolDefaultValue(false)
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO)
            logger.info("FrontFassMedicalRecordWaitAudit->showReturnButton routeAB pageTouchstoneResult:{}", JsonUtil.toJSONString(pageTouchstoneResult))
            if(pageTouchstoneResult != null){
                String ab = pageTouchstoneResult.getGrayscaleResultString();
                logger.info("FrontFassMedicalRecordWaitAudit->showReturnButton routeAB ab:{}", ab)
                //实验
                if ("B".equals(ab)) {
                    return true
                }
            }
        }catch (Exception e){
            logger.info("FrontFassMedicalRecordWaitAudit->showReturnButton routeAB error",e)
        }
        return false
    }

}