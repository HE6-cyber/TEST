package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.enums.AddNumDiagStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.enums.HasRxEnum
import com.jd.newnethp.diag.front.center.common.enums.JmiBusinessOrderStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.RxStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification
import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil
import com.jd.newnethp.diag.front.center.export.dto.diagorder.FamilyServiceCardInnerData
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData
import com.jd.newnethp.diag.front.center.export.dto.diagorder.OriginDetail
import com.jd.newnethp.diag.front.center.export.dto.diagorder.PaymentInfo
import com.jd.newnethp.diag.front.center.export.dto.diagorder.PriceInfo
import com.jd.newnethp.diag.front.center.export.dto.diagorder.ServiceFeeDetail
import com.jd.newnethp.diag.front.center.export.dto.diagorder.ServiceFeeItemDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PictureInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PriceDTO
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager
import com.jd.newnethp.trade.center.export.core.dto.PicInfoDTO
import com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.util.DateUtils
import org.apache.commons.lang3.time.DateFormatUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ShowContentKeyEnum

import java.math.RoundingMode
import java.text.SimpleDateFormat;

/**
 * 主站订单详情页 订单信息
 * author zhangshaodi
 * @date 2023/3/23 18:32
 */
class OrderDetailOrderInfoFass extends SingletonScript{
    private Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 千人千价处理额外费用的场景
     */
    private static final List<Integer> paymentSceneList = Lists.newArrayList(67,114,115,127,648,649,463,650)

    /**
     * 诊中电话场景
     */
    private static final List<Integer> diagInDiagPhone = Lists.newArrayList(648,649)

    // 定向忽略
    private static final List<Integer> ignorePlateFee = Lists.newArrayList(67,127)

    @Override
    Object run(Binding binding) {

        logger.info("OrderDetailOrderInfoFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("OrderDetailOrderInfoFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;

        Object diagExtendsInfo = param.get("nethpDiagExtendsInfo");
        if(Objects.isNull(diagExtendsInfo)){
            logger.error("OrderDetailOrderInfoFass diagExtendsInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        NethpDiagExtendsInfo nethpDiagExtendsInfo = (NethpDiagExtendsInfo)diagExtendsInfo;

        Object diagInfo = param.get("nethpDiagInfo");
        if(Objects.isNull(diagInfo)){
            logger.error("OrderDetailOrderInfoFass diagInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        NethpDiagInfo nethpDiagInfo = (NethpDiagInfo)diagInfo;

        Object mainOrderDetailDTO = param.get("result");
        if(Objects.isNull(mainOrderDetailDTO)){
            logger.error("OrderDetailOrderInfoFass mainOrderDetailDTO is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        MainOrderDetailDTO result = (MainOrderDetailDTO)mainOrderDetailDTO;
        //订单详情页 主诉
        result.setDiseaseDesc(StringUtil.isEmpty(nethpDiagInfo.getDiseaseDesc())?"待补充":nethpDiagInfo.getDiseaseDesc());
        result.setDiagId(nethpDiagInfo.getPlatformDiagId());
        result.setDiagnoseStatus(convertDiagnoseStatus(nethpDiagInfo));
        result.setOriginDiagnoseStatus(nethpDiagInfo.getDiagnoseStatus());
        result.setAddNumDiagnoseStatus(convertAddNumDiagnoseStatus(nethpDiagInfo));
        result.setOrderTime(nethpDiagInfo.getOrderTime() != null ? DateFormatUtils.format(nethpDiagInfo.getOrderTime(), "yyyy-MM-dd HH:mm:ss") : null);
        result.setAppointmentTime(nethpDiagInfo.getAppointmentTime() != null ? DateFormatUtils.format(nethpDiagInfo.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss") : null);

        result.setPayTime(nethpDiagInfo.getPayTime() != null ? DateFormatUtils.format(nethpDiagInfo.getPayTime(), "yyyy-MM-dd HH:mm:ss") : null);
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        //订单详情页 预约时间配置
        Map<String,String> map = new HashMap<>();
        map.put("30029","医生将尽快拨打");
        map.containsKey(nethpDiagInfo.getDiagType().toString())
        if (map.containsKey(nethpDiagInfo.getDiagType().toString())){
            result.setAppointmentTime(map.get(nethpDiagInfo.getDiagType().toString()));
        }
        // 优惠券价格
        result.setCoupon(Objects.isNull(nethpDiagExtendsInfo.getCouponSum()) ? new BigDecimal("0.00") : nethpDiagExtendsInfo.getCouponSum());
        // 原价
        result.setRealPaySum(nethpDiagInfo.getOrderDueSum());
        // 最终支付价格
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            result.setOrderSum(innerBusinessData.getPrice());
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice());
            // 支付扣减金额是否大于0
            if(BigDecimal.ZERO.compareTo(subtract)<0){
                result.setFinanceDiscountPrice(subtract);
            }
        }

        //价格展示处理
        result.setPriceList(managePrice(nethpDiagInfo,nethpDiagExtendsInfo));
        result.setDiseasePic(nethpDiagExtendsInfo.getDiseasePic());
        result.setHasDiagRecord(hasDiagRecord(nethpDiagInfo));
        result.setAgeString(nethpDiagInfo.getPatientBirthday() != null && nethpDiagInfo.getCreated() != null ? DateUtils.birthdayToAge(nethpDiagInfo.getPatientBirthday(),nethpDiagInfo.getCreated()) : null);
        result.setInterestedCard(isInterestedCard(nethpDiagInfo.getInnerBusinessData()) ? true : null);
        convertFamilyCardInfo(nethpDiagInfo, result);
        result.setRxType(convertRxType(nethpDiagInfo));
        result.setTreatmentLocation(convertTreatmentLocation(nethpDiagInfo));
        result.setShowType(convertShowType(nethpDiagInfo));
        result.setPicInfos(convertPicInfos(nethpDiagExtendsInfo));
        convertTaskGroupId(nethpDiagInfo,result);
        result.setDiagnoseEndCode(nethpDiagInfo.getDiagnoseEndCode());
        result.setDiagType(nethpDiagInfo.getDiagType());
        //门诊大厅优化新增场景值
        result.setBusinessScene(Objects.isNull(innerBusinessData) ?  null : innerBusinessData.getBusinessScene());
        //电话掩码
        result.setAppointmentPhone(MaskUtil.maskMobile(result.getAppointmentPhone()));
        //主诉拆分
        setDiseaseDescExtend(nethpDiagInfo,result);
        // 标记处理
        convertInImFlag(nethpDiagInfo,result);
        // 预约加号 医院院区信息
        buildCampusDetail(nethpDiagInfo, result);

        if(Objects.equals(nethpDiagInfo.getDiagType(),30000) || Objects.equals(nethpDiagInfo.getDiagType(),30029)){
            result.getExtendMap().put("showEntryInquiryBtn",false)
            if(!Objects.equals(nethpDiagInfo.getPayStatus(),81)){
                result.getExtendMap().put("showEntryInquiryBtn",true)
            }
            // 定向诊中电话 649
            if(Objects.equals(innerBusinessData.getBusinessScene(),648)){
                if(Objects.nonNull(innerBusinessData.getBusinessParentDiagId())){
                    result.getExtendMap().put("inDiagPhoneJumpImUrl","https://im.healthjd.com/im/?diagId="+innerBusinessData.getBusinessParentDiagId())
                }
            }
            if(Objects.equals(innerBusinessData.getBusinessScene(),649)){
                // 待接诊
                if(Objects.equals(result.getDiagnoseStatus(),JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus())){
                    if(Objects.nonNull(innerBusinessData.getBusinessParentDiagId())){
                        result.getExtendMap().put("inDiagPhoneJumpImUrl","https://m.healthjd.com/s/quickinquirybeforeaccept?diagId="+innerBusinessData.getBusinessParentDiagId())
                    }
                }else{
                    if(Objects.nonNull(innerBusinessData.getBusinessParentDiagId())){
                        result.getExtendMap().put("inDiagPhoneJumpImUrl","https://im.healthjd.com/im/?diagId="+innerBusinessData.getBusinessParentDiagId())
                    }
                }
                if(!CancelStatusEnum.DEFAULT.getCancelStatus().equals(nethpDiagInfo.getCancelStatus()) && Objects.isNull(nethpDiagInfo.getReceptionDoctorId())){
                    result.getExtendMap().put("showEntryInquiryBtn",false)
                }
            }

        }
        if (Objects.equals(innerBusinessData.getBusinessScene(),650)){
            List<PriceInfo> priceInfoList = innerBusinessData.getPaymentInfo().getOriginDetail().getPriceInfoList();
            PriceInfo master = priceInfoList.stream().filter(item->{return "1".equals(item.getMasterSku())}).findFirst().orElse(null)
            if(Objects.isNull(master)){
                result.setAppointmentTime("医生将尽快拨打")
                result.setAppointmentPhone(null)
            }else{
                if(Objects.equals(master.getBusinessScene(),115)|| Objects.equals(master.getBusinessScene(),114)){
                    result.setAppointmentTime("医生将尽快拨打")
                    result.setAppointmentPhone(null)
                }else {
                    result.setAppointmentTime("医生将尽快拨打")
                }
            }
        }
        if(Objects.equals(innerBusinessData.getBusinessScene(),649)){
            if(Objects.isNull(nethpDiagInfo.getReceptionDoctorId())){
                result.setAppointmentTime("医生将尽快拨打")
                result.setAppointmentPhone(null)
            }
        }
        try{
            // 问诊中、问诊完成  协和等医院 设置diseaseDesc 展示【协和患者ID】+【病情描述】
            boolean inDiag = Objects.equals(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus(), nethpDiagInfo.getDiagnoseStatus()) && !Objects.equals(CancelStatusEnum.CANCELED.getCancelStatus(),nethpDiagInfo.getCancelStatus());
            boolean finishDiagDiag = Objects.equals(DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus() ,nethpDiagInfo.getDiagnoseStatus());
            String xieheHospitalIdList = "15010071604,15710708402,15010074430,15010075293,15010072104";
            String zhongLiuHospitalIdList = "15010074430";
            String jiNianHospitalIdList = "15010075293";
            String fuNvHospitalIdList = "15010072104";
            //String xieheHospitalIdList = "15010072104";// ToDo 记得删除
            if (StringUtil.isBlank(nethpDiagInfo.getBusinessData())) {
                return;
            }
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            logger.info("OrderDetailOrderInfoFass-jsonObject:{}", JSONObject.toJSONString(jsonObject));
            if (jsonObject.containsKey("hospitalId") ){
                Long hospitalId = jsonObject.getLong("hospitalId");
                if((inDiag || finishDiagDiag) && xieheHospitalIdList.contains(hospitalId.toString())){
                    String hospitalName = StringUtil.isNotBlank(jsonObject.getString("hospitalName"))?jsonObject.getString("hospitalName"):"";
                    String patientTitleDesc = "患者ID：";
                    if(zhongLiuHospitalIdList.contains(hospitalId.toString())){
                        patientTitleDesc="登记号：";
                    }else if(jiNianHospitalIdList.contains(hospitalId.toString())){
                        patientTitleDesc="诊疗卡号：";
                    }else if(fuNvHospitalIdList.contains(hospitalId.toString())){
                        patientTitleDesc="诊疗卡号：";
                    }
                    String hospitalPatientId = null!=jsonObject.getString("hospitalPatientId")?patientTitleDesc+jsonObject.getString("hospitalPatientId"):"";
                    if(StringUtil.isNotBlank(hospitalName) && StringUtil.isNotBlank(hospitalPatientId) ){
                        result.setDiseaseDesc("【"+hospitalName+hospitalPatientId+"】"+result.getDiseaseDesc())
                    }
                    // 设置加号详情页的协和等医院温馨提示信息
                    this.warmInfoXieHeContent(result)
                    logger.info("OrderDetailOrderInfoFass-result:{}", JSONObject.toJSONString(result));
                }else{
                    // 设置加号里详情页的温馨提示信息
                    this.warmInfoNormalContent(result)
                }
            }
        } catch (Exception e) {
            logger.error("OrderDetailOrderInfoFass setDiseaseDesc error", e);
        }
        return null
    }

    /**
     * 设置加号详情页的正常温馨提示信息
     */
    private void warmInfoNormalContent(MainOrderDetailDTO result) {
        def extendMap = result.getExtendMap()
        String appointTime = result.getAppointmentTime();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timeStr="";
        try {
            Date date = formatter.parse(appointTime);
            // 创建一个Calendar实例
            Calendar calendar = Calendar.getInstance();
            // 使用Date更新Calendar实例
            calendar.setTime(date);
            // 获取小时
            int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
            if(hour<12){
                timeStr = "上午 ";
            }else if(hour>=12 && hour<=18){
                timeStr = "下午 ";
            }else{
                timeStr = "晚上 ";
            }
            timeStr = timeStr+hour+":00";
        } catch (Exception e) {
            e.printStackTrace();
        }

        extendMap.warmInfoContent =  ["1. 请务必于就诊 <span style=\"color: #0c0d0d; font-weight: 700;\">当日"+timeStr+" 前携带身份证件及检查资料</span> 到院找医生，迟到可能导致加号不成功。",
                                      "2. 该号源为医生加班号源，医生需接诊完门诊患者后方可为您诊疗，等待时间较长，敬请理解。",
                                      "3. 号源有限，若不能按时就诊，请您及时取消，否则将永久限制该功能，请把机会留给更需要的病友。"];
    }

    /**
     * 设置加号详情页的“协和医院”等医院温馨提示信息
     */
    private void warmInfoXieHeContent(MainOrderDetailDTO result) {
        def extendMap = result.getExtendMap()
        extendMap.warmInfoContent =   [
                "1. 请在收到医院官方挂号成功短信后再前往医院，如您还未收到医院挂号成功短信，请勿前往医院。若就诊前一天仍未收到加号成功短信，可联系客服。",
                "2. 请务必于就诊当日按医院要求时间，携带身份证件及检查资料到院找医生，迟到可能导致无法面诊。",
                "3. 号源有限，若不能按时就诊，请您及时取消，否则将永久限制该功能，请把机会留给更需要的病友。"
        ];
    }

    /**
     * 预约加号 医院院区信息
     * @param nethpDiagInfo
     * @param result
     */
    private void buildCampusDetail(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        try {
            if (StringUtil.isBlank(nethpDiagInfo.getBusinessData())) {
                return;
            }
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            if (jsonObject.containsKey("campusLocation")){
                result.setCampusLocation(jsonObject.getString("campusLocation"));
            }
            if (jsonObject.containsKey("hospitalName")){
                result.setOutCallHospitalName(jsonObject.getString("hospitalName"));
            }
            if (jsonObject.containsKey("campusName")){
                result.setCampusName(jsonObject.getString("campusName"));
            }
            if (jsonObject.containsKey("hospitalAddress")){
                result.setHospitalAddress(jsonObject.getString("hospitalAddress"));
            }
        } catch (Exception e) {
            logger.error("OrderDetailOrderInfoFass buildCampusDetail error", e);
        }
    }


    /**
     * 状态转化
     *
     * @param diagInfo  问诊单信息
     * @return          状态枚举
     */
    private Integer convertDiagnoseStatus(NethpDiagInfo diagInfo) {
        Integer cancelStatus = diagInfo.getCancelStatus();
        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        Integer payStatus = diagInfo.getPayStatus();
        Integer serviceType = diagInfo.getServiceType();
        //待接诊（普通图文）
        boolean isWaited = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)
                && JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus().equals(diagnoseStatus);
        if (isWaited) {
            return JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        }
        //待接诊（电话/视频）
        boolean condition = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                && (JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus().equals(diagnoseStatus)
                || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus))
                && (ServiceTypeEnum.VIDEO.getId().equals(serviceType)
                ||  ServiceTypeEnum.PHONE.getId().equals(serviceType)
                || com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(diagInfo.getDiagType()));
        if (condition) {
            return JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        }

        //问诊中
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus )
                && JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus().equals(diagnoseStatus)
        ) {
            return JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus();
        }
        //已完成
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                &&CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                &&JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus().equals(diagnoseStatus)
        ) {
            return JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus();
        }
        //已取消
        boolean isCanceled = PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||  CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isCanceled) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }

        if (PayStatusEnum.REFUND.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus))) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }
        //退款中
        boolean isRefunding = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isRefunding) {
            return JmiBusinessOrderStatusEnum.AFTER_SALE_AND_CANCELED.getStatus();
        }
        //待付款
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            return JmiBusinessOrderStatusEnum.WAIT_PAY.getStatus();
        }
        return diagInfo.getDiagnoseStatus();
    }
    /**
     *          1    已经预约  等待医生接单        cancelStatus为0并且dbdiagnoseStatus为1
     * 			2	预约成功  请及时就诊         cancelStatus为0并且dbdiagnoseStatus为2
     * 			3	预约关闭  医生拒绝           cancelStatus为42并且cancelCode为12
     * 			4	预约关闭  医生取消（停诊）    cancelStatus为42并且cancelCode为13
     * 			5	预约关闭  医生超时未结单      cancelStatus为42并且cancelCode为12并且cancelReasonCode为25
     * 			6	预约已经取消			      cancelStatus为42并且cancelCode为11
     * 			7	就诊已经完成                 cancelStatus为0并且dbdiagnoseStatus为11
     * @param diagInfo
     * @return
     *
     *
     */
    private Integer convertAddNumDiagnoseStatus(NethpDiagInfo diagInfo) {
        Integer diagType = diagInfo.getDiagType();
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)){
            Integer cancelStatus = diagInfo.getCancelStatus();
            Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
            Integer cancelCode = diagInfo.getCancelCode();
            Integer cancelReasonCode = diagInfo.getCancelReasonCode();
            //非取消
            if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)){
                if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
                }else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
                }else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.SUCCESS_END.getCode();
                }
                //取消
            }else {
                if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
                }else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                    if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                        return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                    }
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
                }
            }
        }

        return  0;
    }

    private List<PriceDTO> managePrice(NethpDiagInfo nethpDiagInfo, NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        List<PriceDTO> priceList = new ArrayList<>();
        if(paymentSceneList.contains(innerBusinessData.getBusinessScene())){
            paymentPrice(innerBusinessData.getPaymentInfo(),priceList,innerBusinessData.getBusinessScene())
        }
        //订单金额=订单原价
        if (nethpDiagInfo != null){
            PriceDTO dto = new PriceDTO("订单金额","","￥",nethpDiagInfo.getOrderDueSum().setScale(2,BigDecimal.ROUND_HALF_UP), "dingDanJinE");
            priceList.add(dto);
        }
        //问诊优惠=优惠券抵扣金额
        String couponDetail = nethpDiagExtendsInfo.getCouponDetail();
        if (StringUtil.isNotEmpty(couponDetail)){
            List<SimpleRxCouponDto> simpleRxCouponDtos = JsonUtil.parseArray(couponDetail, SimpleRxCouponDto.class);
            if (CollectionUtil.isNotEmpty(simpleRxCouponDtos)){
                for (SimpleRxCouponDto simpleRxCouponDto : simpleRxCouponDtos) {
                    String couponName = simpleRxCouponDto.getCouponName();
                    couponName = couponName != null ? couponName : "优惠减免";
                    PriceDTO dto = new PriceDTO(couponName,"-","￥",simpleRxCouponDto.getDiscount().setScale(2,BigDecimal.ROUND_HALF_UP), "youHuiJianMian");
                    priceList.add(dto);
                }
            }
        }
        //支付优惠=券后价-实付金额
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice()).setScale(2,BigDecimal.ROUND_HALF_UP);
            // 支付扣减金额是否大于0
            if(BigDecimal.ZERO.compareTo(subtract)<0){
                PriceDTO dto = new PriceDTO("支付优惠","-","￥",subtract, "zhiFuYouHui");
                priceList.add(dto);
            }
        }


        // 夜间加费文案
        String additionalPricesCopywrite = "";
        String businessData = nethpDiagInfo.getBusinessData();
        com.alibaba.fastjson.JSONObject innerObject = JsonUtil.parseObject(businessData);
        JSONArray additionalPricesInfoArray = innerObject.getJSONArray("additionalPricesInfo");
        if (CollectionUtil.isNotEmpty(additionalPricesInfoArray)) {
            for(int i=0; i < additionalPricesInfoArray.size(); i++) {
                com.alibaba.fastjson.JSONObject additionalPricesInfo = additionalPricesInfoArray.getJSONObject(i);
                // 判断加费类型是夜间加费
                if (Objects.equals("night", additionalPricesInfo.getString("type"))) {
                    additionalPricesCopywrite = new StringBuilder("(含夜间服务费")
                            .append(new BigDecimal(additionalPricesInfo.getString("price")).setScale(2, RoundingMode.HALF_UP))
                            .append("元)").toString();
                    // 停止循环，处理下一单
                    break;
                }
            }
        }

        //应付款=结算金额
        if (com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.WAIT_PAY.getPayStatus().equals(nethpDiagInfo.getPayStatus())){
            BigDecimal orderDueSum = nethpDiagInfo.getOrderSum().setScale(2,BigDecimal.ROUND_HALF_UP);
            if (StringUtil.isBlank(additionalPricesCopywrite)) {
                PriceDTO dto = new PriceDTO("应付款","","￥",orderDueSum, "yingFuKuan");
                priceList.add(dto);
            } else {
                PriceDTO dto = new PriceDTO("应付款" + additionalPricesCopywrite, "", "￥", orderDueSum, "yingFuKuan");
                priceList.add(dto);
            }
        }else {
            //实付款
            BigDecimal orderSum = nethpDiagInfo.getOrderSum().setScale(2,BigDecimal.ROUND_HALF_UP);
            if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
                orderSum = innerBusinessData.getPrice().setScale(2,BigDecimal.ROUND_HALF_UP);
            }
            if (StringUtil.isBlank(additionalPricesCopywrite)) {
                PriceDTO dto = new PriceDTO("实付款","","￥",orderSum, "shiFuKuan");
                priceList.add(dto);
            } else {
                PriceDTO dto = new PriceDTO("实付款" + additionalPricesCopywrite,"","￥",orderSum,"shiFuKuan");
                priceList.add(dto);
            }
        }
        return priceList;
    }

    private void paymentPrice(PaymentInfo paymentInfo,List<PriceDTO> priceList,Integer businessScene){
        if(Objects.isNull(paymentInfo)){
            return
        }
        setOriginDetail(paymentInfo.getOriginDetail(),paymentInfo.getServiceFeeDetail(),priceList,businessScene)
        setServiceFeeDetail(paymentInfo.getOriginDetail(),paymentInfo.getServiceFeeDetail(),priceList,businessScene)
    }

    /**
     * 设置原始价格
     * @param originDetail
     * @param priceList
     */
    private void setOriginDetail(OriginDetail originDetail,ServiceFeeDetail serviceFeeDetail,List<PriceDTO> priceList,Integer businessScene){
        if(Objects.isNull(originDetail)){
            return
        }
        List<PriceInfo> priceInfoList = originDetail.getPriceInfoList()
        if(CollectionUtil.isEmpty(priceInfoList)){
            return
        }
        ServiceFeeItemDTO platPrice = getPlatPrice(serviceFeeDetail)
        for(PriceInfo priceInfo : priceInfoList){
            // 诊疗费
            if(Objects.equals(priceInfo.getMasterSku(),"1")){
                PriceDTO priceDTO = new PriceDTO("诊疗费","","￥",priceInfo.getPrice(),"zhenLiaoFei")
                priceList.add(priceDTO)
                // 本单定向和子单定向
                if((ignorePlateFee.contains(businessScene) || ignorePlateFee.contains(priceInfo.getBusinessScene())) && Objects.nonNull(platPrice)){
                    priceDTO.setSum(priceDTO.getSum().add(platPrice.getServiceFee()))
                }
            }else if(diagInDiagPhone.contains(priceInfo.getBusinessScene())){
                PriceDTO priceDTO = new PriceDTO("诊中电话","","￥",priceInfo.getPrice(),"zhenZhongDianHua")
                priceList.add(priceDTO)
            }

        }
    }

    /**
     * 设置平台价
     * @param serviceFeeDetail
     * @param priceList
     */
    private void setServiceFeeDetail(OriginDetail originDetail,ServiceFeeDetail serviceFeeDetail,List<PriceDTO> priceList,Integer businessScene){
        PriceInfo master = getMasterPriceInfo(originDetail)
        Boolean show650PlatPrice = false
        if(Objects.nonNull(master)){
            if(!ignorePlateFee.contains(master.getBusinessScene())){
                show650PlatPrice = true
            }
        }
        ServiceFeeItemDTO platPrice = getPlatPrice(serviceFeeDetail)
        if(Objects.isNull(platPrice)){
            return
        }
        if(!ignorePlateFee.contains(businessScene) && Objects.equals(platPrice.getServiceFeeType(),10001)){
            // 650主单特殊处理一下
            if(Objects.equals(650,businessScene)){
                if(show650PlatPrice){
                    PriceDTO priceDTO = new PriceDTO("平台服务费","","￥",platPrice.getServiceFee(),"pingTaiFuWuFei")
                    priceList.add(priceDTO)
                }
            }else{
                PriceDTO priceDTO = new PriceDTO("平台服务费","","￥",platPrice.getServiceFee(),"pingTaiFuWuFei")
                priceList.add(priceDTO)
            }
        }

    }

    private ServiceFeeItemDTO getPlatPrice(ServiceFeeDetail serviceFeeDetail){
        if(Objects.isNull(serviceFeeDetail)){
            return null
        }
        List<ServiceFeeItemDTO> serviceFeeItemDTOList = serviceFeeDetail.getServiceFeeItemList()
        if(CollectionUtil.isEmpty(serviceFeeItemDTOList)){
            return null
        }
        return serviceFeeItemDTOList.stream().filter(item-> Objects.equals(10001,item.getServiceFeeType())).findFirst().orElse(null)

    }

    private PriceInfo getMasterPriceInfo(OriginDetail originDetail){
        if(Objects.isNull(originDetail)){
            return null
        }
        List<PriceInfo> priceInfoList = originDetail.getPriceInfoList()
        if(CollectionUtil.isEmpty(priceInfoList)){
            return null
        }
        PriceInfo master = priceInfoList.stream().filter(item-> "1".equals(item.getMasterSku())).findFirst().orElse(null)
        return master
    }
    /**
     * 是否有问诊记录
     *
     * @param diagInfo  问诊单
     * @return          是否有问诊记录
     */
    private boolean hasDiagRecord(NethpDiagInfo diagInfo) {
        Integer payStatus = diagInfo.getPayStatus();
        Integer serviceType = diagInfo.getServiceType();
        Integer businessType = diagInfo.getBusinessType();
        Integer cancelStatus = diagInfo.getCancelStatus();
        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        Integer businessScene = Objects.isNull(diagInfo.getInnerBusinessDataInfo()) ? null : diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        boolean condition = BusinessTypeEnum.FAST_DIAG.getType().equals(businessType)
                && (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)))
                && diagnoseStatus == JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        //快速提问已取消未接单
        if (condition) {
            return false;
        }
        //电话问诊
        if (ServiceTypeEnum.PHONE.getId().equals(serviceType)) {
            return false;
        }
        //便捷复诊场景list
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        Boolean containBusinessScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST,String.valueOf(businessScene))
        if(containBusinessScene){
            // 取消状态是已取消或者取消中且问诊单状态不是进行中和已完成的,屏蔽进入问诊
            if((CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||
                    CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus))
                    && !(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus) ||
                    DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus))){
                return false;
            }
        }
        //待支付
        //已取消未支付
        return !PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus);
    }
    private boolean isInterestedCard(String innerBusinessData){
        if(StringUtil.isBlank(innerBusinessData)){
            return false;
        }
        InnerBusinessData businessData = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class);
        FamilyServiceCardInnerData familyServiceCardInnerData = businessData.getFamilyServiceCardInnerData();
        if(familyServiceCardInnerData == null){
            return false;
        }
        return familyServiceCardInnerData.getOpenRx() != null
                || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getDepartments())
                || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getDoctorTitles()) || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getHospitalGrades());
    }
    /**
     * 针对于使用家庭服务卡下的极速问诊的问诊单，返回关联问诊单类型和权益名称
     *
     * @param nethpDiagInfo 问诊单信息
     */
    private void convertFamilyCardInfo(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        if (!StringUtil.hasBlank(nethpDiagInfo.getInnerBusinessData())) {
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
            if(innerBusinessData.getFamilyServiceCardInnerData() != null){
                result.setRelationDiagtype(DiagTypeEnum.FAMILY_CARD.getId());
                result.setBeneficialName(innerBusinessData.getFamilyServiceCardInnerData().getBeneficialName());
            }
        }
    }

    /**
     * 开方类型信息转换
     * 默认是普通处方，hasRx=2表示长处方，hasRx=3表示用药建议
     *
     * @param nethpDiagInfo 问诊单信息
     * @return 开方类型
     */
    private Integer convertRxType(NethpDiagInfo nethpDiagInfo) {
        Integer rxType = 0;
        //判断长处方
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(nethpDiagInfo.getBusinessIdentification()))) {
            if (HasRxEnum.YES_NOT_HAS_STANDARD_RX.getStatus().equals(AnalysisBusinessIdentification.getHasRxIndexNum(nethpDiagInfo.getBusinessIdentification()))) {
                rxType=1;
            }
        }
        //判断用药建议
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(nethpDiagInfo.getBusinessIdentification()))) {
            if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(AnalysisBusinessIdentification.getHasRxIndexNum(nethpDiagInfo.getBusinessIdentification()))) {
                rxType=2;
            }
        }
        return rxType;
    }

    /**
     * 转换就诊地址
     *
     * @param nethpDiagInfo 问诊单详情
     * @return 就诊地址
     */
    private String convertTreatmentLocation(NethpDiagInfo nethpDiagInfo) {
        JSONObject jsonObject = JSONObject.parseObject(nethpDiagInfo.getBusinessData());
        if (jsonObject == null){
            return "";
        }
        String hospitalName = jsonObject.getString("hospitalName") ;
        String treatmentLocation = jsonObject.getString("treatmentLocation");
        // 如果门诊加号的问诊类型，直接返回医院地址 不拼医院名称
        if(DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(nethpDiagInfo.getDiagType())){
            return treatmentLocation;
        }
        hospitalName = hospitalName == null ? "" : hospitalName;
        treatmentLocation = treatmentLocation == null ? "" : treatmentLocation;
        return hospitalName + treatmentLocation;
    }
    /**
     * 转换展示方式
     * 1：正常，2：商品推荐问诊
     * @param nethpDiagInfo 问诊单信息
     * @return 展示方式
     */
    private Integer convertShowType(NethpDiagInfo nethpDiagInfo) {
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = nethpDiagInfo.getInnerBusinessDataInfo();
        if(Objects.isNull(innerBusinessData)){
            return MainOrderDetailDTO.SHOW_TYPE_DEFAULT;
        }

        //ducc获取配置 49,50,52,53,54,137,138,280,297
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        Boolean sceneHave = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.MAIN_ORDER_CONVERT_SHOW_TYPE_SCENE_LIST, innerBusinessData.getBusinessScene() + "");
        return sceneHave ? MainOrderDetailDTO.SHOW_TYPE_RECOMMENDED : MainOrderDetailDTO.SHOW_TYPE_DEFAULT;
    }
    /**
     * 大图信息转换
     *
     * @param nethpDiagExtendsInfo 问诊单扩展信息
     * @return 大图信息
     */
    private List<PictureInfo> convertPicInfos(NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        if(nethpDiagExtendsInfo != null && nethpDiagExtendsInfo.getPicInfos() != null){
            List<PictureInfo> pictureInfos = new ArrayList<>();
            for (PicInfoDTO picInfoDTO : nethpDiagExtendsInfo.getPicInfos()) {
                PictureInfo pictureInfo = bulidPictureInfo(picInfoDTO);
                if(pictureInfo != null){
                    pictureInfos.add(pictureInfo);
                }
            }
            return pictureInfos;
        }
        return null;
    }
    private static PictureInfo bulidPictureInfo(PicInfoDTO picInfoDTO) {
        PictureInfo pictureInfo = new PictureInfo();
        pictureInfo.setOriginalImgKey(picInfoDTO.getPicKey());
        if (picInfoDTO.getOriginalPicInfoDTO() != null) {
            pictureInfo.setOriginalImgUrl(picInfoDTO.getOriginalPicInfoDTO().getOriginalUrl());
            pictureInfo.setOriginalImgHeight(picInfoDTO.getOriginalPicInfoDTO().getPicHigh());
            pictureInfo.setOriginalImgWidth(picInfoDTO.getOriginalPicInfoDTO().getPicWide());
        }
        if (picInfoDTO.getSmallPicInfoDTO() != null) {
            pictureInfo.setCompressImgHeight(picInfoDTO.getSmallPicInfoDTO().getPicHigh());
            pictureInfo.setCompressImgWidth(picInfoDTO.getSmallPicInfoDTO().getPicWide());
            pictureInfo.setCompressImgUrl(picInfoDTO.getSmallPicInfoDTO().getOriginalUrl());
            pictureInfo.setCompressImgShortUrl(picInfoDTO.getSmallPicInfoDTO().getCompressUrl());
        }
        return pictureInfo;
    }

    /**
     * 随访计划-健康指导任务ID
     * @param nethpDiagInfo
     * @param result
     */
    private void convertTaskGroupId(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result){
        if (StringUtil.isNotBlank(nethpDiagInfo.getBusinessData()) && DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(nethpDiagInfo.getDiagType())) {
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            result.setTaskGroupId(jsonObject.getLong("taskGroupId"));
        }
    }

    private void setDiseaseDescExtend(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result){

        logger.info("MainOrderDetailServiceImpl setDiseaseDescExtend");

        ListDuccConfigManager listDuccConfigManager = SpringContextHolder.getBean("listDuccConfigManager");
        List<JSONObject> showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.ORDER_DETAIL.getPageSource(), Objects.nonNull(result.getBusinessScene()) ? result.getBusinessScene() + "" : null);
        logger.info("MainOrderDetailServiceImpl showContentConfByBusinessScene={}",JsonUtil.toJSONString(showContentConfByBusinessScene));
        if (CollectionUtil.isEmpty(showContentConfByBusinessScene)) {
            logger.warn("MainOrderDetailServiceImpl#setDiseaseDescExtend -> showContentConfByBusinessScene is null, diagId={}", result.getDiagId());
            return;
        }

        JSONObject paramJsonObj = new JSONObject();
        paramJsonObj.put("businessData", JsonUtil.parseObject(nethpDiagInfo.getBusinessData()));

        List<Map<String,Object>> diseaseDescExtend = new ArrayList<>();
        for (JSONObject object :showContentConfByBusinessScene) {
            Map<String,Object> map = new HashMap<>();
            String key = object.getString("key");
            String value = ContentReplaceUtil.getReplaceCompletedContent(object.getString("value"), paramJsonObj.toJSONString());

            if(StringUtil.isBlank(key) || StringUtil.isBlank(value)){
                logger.info("MainOrderDetailServiceImpl old diag diagId={}",nethpDiagInfo.getPlatformDiagId());
                return ;
            }

            map.put("key", key);
            map.put("value", value);
            diseaseDescExtend.add(map)
        }
        result.setDiseaseDescExtend(diseaseDescExtend);
    }
    /**
     * 标记操作
     * @param nethpDiagInfo
     * @param result
     */
    private void convertInImFlag(NethpDiagInfo nethpDiagInfo,MainOrderDetailDTO result) {
        Integer cancelStatus = nethpDiagInfo.getCancelStatus();
        Integer diagnoseStatus = nethpDiagInfo.getDiagnoseStatus();
        Integer businessScene = Objects.isNull(nethpDiagInfo.getInnerBusinessDataInfo()) ? null : nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene();

        //便捷复诊场景list
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        Boolean containBusinessScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST,String.valueOf(businessScene))
        if(containBusinessScene){
            // 未取消,且是待接诊状态不能进入问诊要提示
            if(!(CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||
                    CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus))
                    && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
                result.setInImFlag(2);
                result.setInImToast("您和医生还在沟通中，便捷复诊将在问诊结束后生效");
            }
        }
    }
}
