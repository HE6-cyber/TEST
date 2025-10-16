package com.jd.newnethp.diag.front.center.script.schedule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.gw.plus.PlusScheduleDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import org.springframework.beans.factory.annotation.Autowired;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.CommonBeanUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.export.dto.ReservationAddSchedulePlanDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.*;

/**
 * 新的查询医生排班计划的接口服务
 * @Author liuxiaoye9
 * @Date 2024/07/20
 * @Description:
 * @Version 1.0
 */
public class QueryOutpatientReservationAddSchedulePlan extends SingletonScript {

    /**
     * 医生信息服务
     */
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 排班计划服务
     */
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    /**
     * 医院信息查询
     */
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    /**
     * 医生信息
     */
    @Resource
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    /**
     * 预约服务业务类型Id
     */
    public static final Integer RESERVE_BUSINESS_TYPE_ID = 1102;

    /**
     * 预约服务Token
     */
    public static final String RESERVE_TOKEN = "ab321d";

    @Autowired
    private EnvUtil envUtil;

    /**
     * 新的 根据医生id和skuId查询加号排班信息
     * @param
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryOutpatientReservationAddSchedulePlan-->getSchedulePlanListByOrgId,入参param={}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject(binding.getVariables());
        String doctorId = jsonObject.getString("doctorId");
        String skuId = jsonObject.getString("skuId");
        String xieheHospitalIdList = "15010071604,15710708402,15010074430,15010075293,15010072104";
        //String xieheHospitalIdList = "15010071604";// ToDo 记得删除
        // 返参
        Map<String, Object> mapResult = new HashMap<>();
        try {
            DoctorAllInfo doctorBySkuId = doctorBaseInfoService.getDoctorBySkuId(Long.valueOf(skuId));
            // 返回结果
            List<ReservationAddSchedulePlanDTO> reservationAddSchedulePlanDTOList = new ArrayList<>();
            if (DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorBySkuId.getDoctorSKUDTO().getOnSellStatus())){
                ClientInfo  clientInfo = getClientInfo();
                // 查询排班新接口
                Result<List<PlusScheduleDTO>> plusScheduleDTOList = schedulePlanExportService.getSchedulePlanListByDoctorId(doctorId, skuId, clientInfo);
                logger.info("QueryOutpatientReservationAddSchedulePlan-->getSchedulePlanListByDoctorId,plusScheduleDTOList={}", JsonUtil.toJSONString(plusScheduleDTOList));
                if(plusScheduleDTOList != null && plusScheduleDTOList.getData() != null ){
                    List<PlusScheduleDTO> dataList = plusScheduleDTOList.getData();
                    if (Objects.nonNull(dataList) && CollectionUtil.isNotEmpty(dataList)){
                        // 将医院按照排班日期升序排序
                        Comparator<PlusScheduleDTO> comparator = Comparator.comparing(PlusScheduleDTO::getTimeStart);
                        dataList.sort(comparator);
                        Map<Long,ReservationAddSchedulePlanDTO> mapNew = new HashMap<>();
                        // 遍历排班计划 组装返回给前端的排班数据结构
                        for(PlusScheduleDTO plusScheduleDTO : dataList){
                            hospitalBaseInfoService.replaceHospital(Arrays.asList(plusScheduleDTO),Arrays.asList("hospitalName"),String.valueOf(plusScheduleDTO.getHospitalId()),plusScheduleDTO.getClass());
                            logger.info("QueryOutpatientReservationAddSchedulePlan-->getSchedulePlanListByDoctorId,schedulePlanDTO={}", JsonUtil.toJSONString(plusScheduleDTO));
                            // 复制bean
                            com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO plusScheduleDTO1 = CommonBeanUtil.copyBeanProperties(com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO.class, plusScheduleDTO);
                            if(null == plusScheduleDTO1.getScheduleDay() || null==plusScheduleDTO1.getTimeStart()){
                                continue;
                            }
                            Date date = new Date();
                            // 设置出诊时间 如 2024-06-01 周一 上午 1天后
                            reservationAddScheduleTimeShow(plusScheduleDTO1,date);
                            // 判断按钮的状态和文案 “协和”等医院：【T、T+1】不可预约    非“协和”等医院：【T】
                            judgeButtonStatusAndDesc(date,plusScheduleDTO1,plusScheduleDTO,xieheHospitalIdList);
                            // 设置挂号费的显示
                            if(null != plusScheduleDTO1.getPlusPrice()){
                                DecimalFormat format = new DecimalFormat("0.####");
                                String formattedValue = format.format(plusScheduleDTO1.getPlusPrice());
                                plusScheduleDTO1.setAddSchedulePrice(formattedValue+"元（到院支付挂号费）");
                            }else{
                                plusScheduleDTO1.setAddSchedulePrice("挂号费以医院收费为准");
                            }
                            // 设置号源类型描述
                            if(plusScheduleDTO1.getRegisterType()!=null){
                                if(plusScheduleDTO1.getRegisterType()==1){
                                    plusScheduleDTO1.setRegisterDesc("普通门诊");
                                }else if(plusScheduleDTO1.getRegisterType()==2){
                                    plusScheduleDTO1.setRegisterDesc("专家门诊");
                                }else if(plusScheduleDTO1.getRegisterType()==3){
                                    plusScheduleDTO1.setRegisterDesc("特需门诊");
                                }
                            }
                            long days = FrontDateUtil.getBetweenDayInLocalDate(new Date(),plusScheduleDTO.getScheduleDay());
                            // 近14天的
                            if(days>14){
                                continue;
                            }
                            // 将相同医院的排班计划放到一个map中
                            if(mapNew.containsKey(plusScheduleDTO.getHospitalId())){
                                ReservationAddSchedulePlanDTO reservationAddSchedulePlanDTO = mapNew.get(plusScheduleDTO.getHospitalId());
                                List<com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO> plusScheduleDTOListTemp =reservationAddSchedulePlanDTO.getPlusScheduleDTOList();
                                plusScheduleDTOListTemp.add(plusScheduleDTO1);
                                reservationAddSchedulePlanDTO.setPlusScheduleDTOList(plusScheduleDTOListTemp);
                                // 单医院最多展示4个加号信息，超过则支持展开查看更多，同时展示“被隐藏的出诊时间内 最近一次正常可约的时间，如  6月7日有号
                                if(reservationAddSchedulePlanDTO.getPlusScheduleDTOList().size()>4 && reservationAddSchedulePlanDTO.getNextEffectiveTime() ==null){
                                    if(plusScheduleDTO1.getButtonStatus()==1){
                                        // 创建一个Calendar实例
                                        Calendar calendar = Calendar.getInstance();
                                        // 使用Date更新Calendar实例
                                        calendar.setTime(plusScheduleDTO1.getScheduleDay());
                                        // 获取月
                                        int month = calendar.get(Calendar.MONTH)+1;
                                        // 获取日
                                        int day = calendar.get(Calendar.DAY_OF_MONTH);
                                        reservationAddSchedulePlanDTO.setNextEffectiveTime(month+"月"+day+"日有号");
                                    }
                                }
                                mapNew.put(plusScheduleDTO.getHospitalId(),reservationAddSchedulePlanDTO);
                            }else{
                                ReservationAddSchedulePlanDTO reservationAddSchedulePlanDTO = new ReservationAddSchedulePlanDTO();
                                reservationAddSchedulePlanDTO.setCampusName(plusScheduleDTO.getCampusName());
                                reservationAddSchedulePlanDTO.setHospitalName(plusScheduleDTO.getHospitalName());
                                Map<String,Object> objectMap = new HashMap<>();
                                objectMap.put("recentDaySchedulePlanShow","近14天的加号信息");
                                // 设置是否公立
                                if(plusScheduleDTO.getIsState()==1){
                                    objectMap.put("isPublicShow","公立医院");
                                }
                                // 设置医院级别
                                objectMap.put("hospitalGradeName",plusScheduleDTO.getHospitalGradeName());
                                reservationAddSchedulePlanDTO.setExtendsData(objectMap);
                                List<com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO> plusScheduleDTOListTemp = new ArrayList<>();
                                plusScheduleDTOListTemp.add(plusScheduleDTO1);
                                reservationAddSchedulePlanDTO.setPlusScheduleDTOList(plusScheduleDTOListTemp);
                                mapNew.put(plusScheduleDTO.getHospitalId(),reservationAddSchedulePlanDTO);
                            }
                        }
                        // 放到list中
                        reservationAddSchedulePlanDTOList.addAll(mapNew.values());
                    }
                }
                logger.info("QueryOutpatientReservationAddSchedulePlan-->getSchedulePlanListByDoctorId,reservationAddSchedulePlanDTOList={}", JsonUtil.toJSONString(reservationAddSchedulePlanDTOList));
                // 设置排班信息放到结果集中
                mapResult.put("reservationAddSchedulePlanDTOList",reservationAddSchedulePlanDTOList);
                // 设置门诊加号tips提示到结果集中
                buildTipsInfo(mapResult);
                // 设置门诊加号医生信息到结果集中
                buildDoctorDetailInfo(doctorId,mapResult);
                // 门诊加号挽留弹窗弹出倒计时
                mapResult.put("plusCountdown", 15);
                logger.info("QueryOutpatientReservationAddSchedulePlan-->getSchedulePlanListByDoctorId,mapResult={}", JsonUtil.toJSONString(mapResult));
                return mapResult;
            }
        }catch (Exception e){
            logger.error("QueryOutpatientReservationAddSchedulePlan->getSchedulePlanListByOrgId exception error queryParam={}",JsonUtil.toJSONString(jsonObject),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询新门诊加号排班列表异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        RpcResultErrorCode tost = new RpcResultErrorCode("200010","该医生加号服务暂不可用");
        throw new BusinessException(tost);
    }

    /**
     * @function 构建医生详细信息并将其放入结果映射中
     * @param doctorId 医生的ID字符串
     * @param mapResult 存储医生详细信息的映射
     * @returns [无返回值]
     */
    private void buildDoctorDetailInfo(String doctorId, Map<String, Object> mapResult) {
        DoctorDetailClientParam param = new DoctorDetailClientParam();
        param.setDoctorId(Long.parseLong(doctorId));
        param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(param);
        logger.info("QueryOutpatientReservationAddSchedulePlan#buildDoctorCardInfo -> doctorInfoDetailClientDTO={}", JSONObject.toJSONString(doctorInfoDetailClientDTO));
        DoctorDetailDTO doctorDetail = new DoctorDetailDTO();
        if (doctorInfoDetailClientDTO != null ) {
            BeanUtil.copyProperties(doctorInfoDetailClientDTO, doctorDetail);
            doctorDetail.setName(doctorInfoDetailClientDTO.getDoctorName());
            doctorDetail.setTeacherTitle(doctorInfoDetailClientDTO.getDoctorTitleName());
            doctorDetail.setDisplayDepartName(doctorInfoDetailClientDTO.getOfflineDepartName());
            if (doctorDetail.getDisplayDepartName()== null) {
                doctorDetail.setDisplayDepartName(doctorInfoDetailClientDTO.getSecondDepartName());
            }
        }
        if(envUtil.isYfb()){
            // serviceFilter=门诊加号 后面现在拼接的是转码之后的 预发前缀是：https://laputa-yf.healthjd.com
            doctorDetail.setAvatarJumpUrl("https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId="+doctorId+"&serviceFilter=%E9%97%A8%E8%AF%8A%E5%8A%A0%E5%8F%B7");
        }else{
            doctorDetail.setAvatarJumpUrl("https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+doctorId+"&serviceFilter=%E9%97%A8%E8%AF%8A%E5%8A%A0%E5%8F%B7");
        }
        mapResult.put("doctorDetail",doctorDetail);
    }

    /**
     * @function 构建门诊加号相关提示信息并将其放入结果映射中
     * @param mapResult 用于存储门诊加号文本信息的映射
     * @returns [无返回值]
     */
    private void buildTipsInfo(Map<String, Object> mapResult) {
        String menzhenjiahao_text_JD8888 = "{\n" +
                "  \"topTips\": [\"门诊加号为医生个人行为，平台商不会收取您任何费用；\", \"仅免加号预约费，挂号费以医院收费为准。\"],\n" +
                "  \"header\": \"您可预约7天内医生的门诊加号\",\n" +
                "  \"serviceProcess\": [\n" +
                "    {\n" +
                "      \"text\": \"01.提交申请\",\n" +
                "      \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/226198/10/13269/7131/65e02e99Ffff6fbe7/bd3d3758e0cdd766.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"text\": \"02.完善信息\",\n" +
                "      \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/165490/12/42557/7149/65e02e98F5c7db2b0/8b7e8006e1a5a077.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"text\": \"03.医生确认\",\n" +
                "      \"img\": \"https://img12.360buyimg.com/imagetools/jfs/t1/249491/28/4906/7020/65e02e98F353789e5/76988974363a92f5.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"text\": \"04.线下就医\",\n" +
                "      \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/103795/36/48246/5914/65e02e99Fac33e371/816913a4a30906c3.png\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"serviceTips\": [\n" +
                "    \"门诊加号是指医生在正常门诊之后加班接诊的号源，候诊时间较长。\",\n" +
                "    \"加号机会由医生提供，前期未与医院预约系统联网，所以预约成功后(医生审核通过)须准时到达医院找医生领取加号名额，按照医生指引就诊。\",\n" +
                "    \"此凭证仅供预约患者本人在指定时间使用，过期或非患者本人就诊均无效并将记录为您违约。若您预约成功后违约，将限制6个月不可再向该医生预约加号。\"\n" +
                "	 \"您知晓并接受突发情况会导致医生门诊时间、出诊地点、门诊类型（普通、专家或特需）、挂号费用的改变，具体请以医院信息为准。\"\n" +
                "  ],\n" +
                "  \"popupData\": {\n" +
                "    \"popupTitle\": \"请确认加号要求\",\n" +
                "    \"doctorTextTop\": \"申请加号前\",\n" +
                "    \"doctorTextBottom\": \"请仔细阅读我的加班门诊申请条件\",\n" +
                "    \"bottomInfoText\": \"若因加号要求不符合被医生拒绝，请不要再次预约；加号机会由医生提供，医院工作人员并不知晓。\",\n" +
                "    \"confirmBtnText\": \"确认符合\",\n" +
                "    \"cancelBtnText\": \"不符合\"\n" +
                "  },\n" +
                "  \"emptyData\": {\n" +
                "    \"emptyImgUrl\": \"https://img12.360buyimg.com/imagetools/jfs/t1/235476/6/19815/22005/667a96c6F4626dd41/cc366b4e03822ad8.png\",\n" +
                "    \"text\": \"该医生加号服务暂不可用\",\n" +
                "    \"btnText\": \"查看医生更多服务\"\n" +
                "  }\n" +
                "}";
        mapResult.put("serviceDescriptionText",JSONObject.parseObject(menzhenjiahao_text_JD8888));
    }

    /**
     * @function 根据日期和医院ID判断按钮的状态和描述，并进行相应的设置
     * @param date 当前日期
     * @param plusScheduleDTO1 需要设置按钮状态和描述的排班信息对象
     * @param plusScheduleDTO 用于获取医院ID的排班信息对象
     * @param xieheHospitalIdList 协和医院ID列表，用于判断是否为协和医院
     * @returns [无返回值]
     */
    private void judgeButtonStatusAndDesc(Date date, com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO plusScheduleDTO1, PlusScheduleDTO plusScheduleDTO,String xieheHospitalIdList) {
        long diffStartDays = FrontDateUtil.getBetweenDayInLocalDate(date, plusScheduleDTO1.getTimeStart());
        if(xieheHospitalIdList.contains(plusScheduleDTO.getHospitalId().toString())){
            if(diffStartDays<=1){
                if(plusScheduleDTO1.getOpenStatus()==2){
                    // 优先判断是否已停诊 按钮文案“已停诊”
                    plusScheduleDTO1.setButtonDesc("已停诊");
                    plusScheduleDTO1.setButtonStatus(3);
                }else{
                    // 出诊时间-预约已截止：不可点击，按钮文案“已截止”
                    plusScheduleDTO1.setButtonDesc("已截止");
                    plusScheduleDTO1.setButtonStatus(0);
                }
            }else{
                judgeNotArrivedEndReservationButton(plusScheduleDTO1);
            }
        }else{
            if(diffStartDays<=0){
                if(plusScheduleDTO1.getOpenStatus()==2){
                    // 优先判断是否已停诊 按钮文案“已停诊”
                    plusScheduleDTO1.setButtonDesc("已停诊");
                    plusScheduleDTO1.setButtonStatus(3);
                }else{
                    // 出诊时间-预约已截止：不可点击，按钮文案“已截止”
                    plusScheduleDTO1.setButtonDesc("已截止");
                    plusScheduleDTO1.setButtonStatus(0);
                }
            }else{
                judgeNotArrivedEndReservationButton(plusScheduleDTO1);
            }
        }
    }

    /**
     * 设置加号列表里的出诊时间
     */
    private void reservationAddScheduleTimeShow(com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO plusScheduleDTO1,Date date) {
        // 判断出诊时间距离自然日当天时间（0天=今天；1天=明天；超过1天=*天后）
        Date scheduleDay = plusScheduleDTO1.getScheduleDay();
        long diffDays = FrontDateUtil.getBetweenDayInLocalDate(date, scheduleDay);
        if(diffDays==0){
            plusScheduleDTO1.setDistanceAppointmentsDay("今天");
        }else if(diffDays==1){
            plusScheduleDTO1.setDistanceAppointmentsDay("明天");
        }else{
            plusScheduleDTO1.setDistanceAppointmentsDay(diffDays + "天后");
        }
        plusScheduleDTO1.setScheduleDayDesc(FrontDateUtil.getStringFromDate(plusScheduleDTO1.getScheduleDay()));
    }


    /**
     * @function 根据加号排班信息判断并设置预约按钮的状态与文案
     * @param plusScheduleDTO1 加号排班信息对象
     * @returns [无返回值]
     */
    private void judgeNotArrivedEndReservationButton(com.jd.newnethp.diag.front.center.export.dto.PlusScheduleDTO plusScheduleDTO1) {
        // 出诊时间-预约未截止 加号名额=0：不可点击，按钮文案“已约满” 加号已停诊：不可点击，按钮文案“已停诊” 加号正常：支持点击，按钮文案“免费预约”
        if(plusScheduleDTO1.getRemainingAmount()==0){
            // 不可点击，按钮文案“已约满”
            plusScheduleDTO1.setButtonDesc("已约满");
            plusScheduleDTO1.setButtonStatus(2);
        }else if(plusScheduleDTO1.getOpenStatus()==2){
            // 不可点击，按钮文案“已停诊”
            plusScheduleDTO1.setButtonDesc("已停诊");
            plusScheduleDTO1.setButtonStatus(3);
        }else if(plusScheduleDTO1.getOpenStatus()==1){
            // 不可点击，按钮文案“免费预约”
            plusScheduleDTO1.setButtonDesc("免费预约");
            plusScheduleDTO1.setButtonStatus(1);
        }
    }

    /**
     * 创建用户参数
     *
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(RESERVE_BUSINESS_TYPE_ID);
        clientInfo.setToken(RESERVE_TOKEN);
        return clientInfo;
    }
}
