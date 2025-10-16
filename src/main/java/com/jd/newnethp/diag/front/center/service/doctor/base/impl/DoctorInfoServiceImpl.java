package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.fastjson.JSON;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.nethp.export.dto.DoctorAffiliationDTO;
import com.jd.nethp.export.dto.DoctorImgDTO;
import com.jd.nethp.export.dto.DoctorUpdateAuditDTO;
import com.jd.nethp.export.param.DoctorBaseInfoParam;
import com.jd.nethp.export.param.DoctorBindParam;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.SimpleGrayscaleDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DoctorAffiliationEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DiagTimeUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.doctor.dto.BindDataDTO;
import com.jd.newnethp.diag.front.center.export.doctor.dto.DepartmentDiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDescDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDutyInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDutyListDTO;
import com.jd.newnethp.diag.front.center.service.doctor.RegisterTypeEnum;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.doctor.domain.CurrentDayPeriodMapping;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPosterInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorStatusInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.YellowPagesDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.enums.DoctorTitleEnum;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.AfterDiagDoctorDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DepartDiseaseRelationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DiseaseExtendDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.AfterDiagDoctorParam;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DepartDiseaseRelationParam;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DoctorInfoServiceImpl implements DoctorInfoService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorBaseRpc doctorBaseRpc;

    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    /**
     * 问诊服务rpc
     */
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private JimRedisService jimRedisService;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Resource
    private PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;

    @Autowired
    private DepartmentRpc departmentRpc;

    @Override
    public boolean getDoctorIsHeartCenter(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return false;
        }
        com.jd.nethp.export.dto.DoctorInfoDTO doctorInfoDTO = doctorBaseRpc.getDoctorInfoByPin(doctorPin);
        if(doctorInfoDTO==null || CollectionUtil.isEmpty(doctorInfoDTO.getDoctorAffiliationList())){
            return false;
        }
        for(DoctorAffiliationDTO doctorAffiliationDTO : doctorInfoDTO.getDoctorAffiliationList()){
            if(doctorAffiliationDTO==null){
                continue;
            }
            if(DoctorAffiliationEnum.HEART_CENTER.getCode().equals(doctorAffiliationDTO.getAffiliation())){
                return true;
            }
        }
        return false;
    }

    /**
     * 根据pin获取医生审核信息
     *
     * @param doctorPin
     * @return
     */
    @Override
    public DoctorStatusInfoDTO getDoctorStatusInfo(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return null;
        }
        com.jd.nethp.export.dto.DoctorStatusInfoDTO infoDTO = doctorBaseRpc.queryDoctorStatusInfoByPin(doctorPin);
        if (infoDTO == null){
            return null;
        }

        DoctorStatusInfoDTO doctorStatusInfoDTO = new DoctorStatusInfoDTO();
        BeanUtil.copyProperties(infoDTO,doctorStatusInfoDTO);
        doctorStatusInfoDTO.setDoctorName(infoDTO.getName());

        return doctorStatusInfoDTO;
    }

    /**
     * 根据pin查询出医生信息
     *
     * @param doctorPin
     * @return
     */
    @Override
    public com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO getDoctorBaseInfo(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return null;
        }
        return doctorBaseRpc.getDoctorBaseInfo(doctorPin);
    }

    /**
     * 根据doctorpin获取医生信息用于义诊海报
     * @param doctorPin
     * @return
     */
    @AngelEyeInvoker(description = "获取医生信息")
    @Override
    public DoctorPosterInfoDTO getDoctorPosterInfo(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return null;
        }
        DoctorPosterInfoDTO doctorPosterInfoDTO = new DoctorPosterInfoDTO();
        DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByPin(doctorPin);
        if(doctorBaseDTO!=null){
            doctorPosterInfoDTO.setDocName(doctorBaseDTO.getDocName());
            doctorPosterInfoDTO.setDocHeadPic(doctorBaseDTO.getDocHeadPic());
            doctorPosterInfoDTO.setHospitalName(doctorBaseDTO.getHospitalName());
            String depName = doctorBaseDTO.getSecondDepartName();
            if(StringUtils.isBlank(depName)){
                depName = doctorBaseDTO.getDepartName();
            }
            doctorPosterInfoDTO.setDepartName(depName);
            Long docid = doctorBaseDTO.getDocId();

            JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.getDoctorInfoByPin.queryDoctorAndExtendsByDocId");
            try {
                DoctorIncludeExtendsInfoDTO doctorIncludeExtendsInfoDTO = doctorInfoForSearchExportServiceRpc.queryDoctorAndExtendsByDocId(docid,jsfClientInfo);
                doctorPosterInfoDTO.setAfterDiagQRCodeUrl(doctorIncludeExtendsInfoDTO.getAfterDiagQRCodeUrl());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        return doctorPosterInfoDTO;
    }

    /**
     * 获取医生绑定信息
     *
     * @param doctorPin
     * @return
     */
    @Override
    public BindDataDTO getDoctorBindInfo(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return null;
        }
        com.jd.nethp.export.dto.DoctorInfoDTO doctorInfoByPin = doctorBaseRpc.getDoctorInfoByPin(doctorPin);
        if (doctorInfoByPin != null && StringUtil.isNotEmpty(doctorInfoByPin.getPin())){
            //pin在平台存在数据且已绑定pin，不进行绑定
            return null;
        }
        String mobileByPin = nethpDiagInfoRpc.getMobileByPin(doctorPin);
        if (StringUtil.isEmpty(mobileByPin)){
            //手机号为空，无法进行绑定
            return null;
        }
        com.jd.nethp.export.dto.DoctorInfoDTO doctorInfoByPhone = doctorBaseRpc.getDoctorInfoByPhone(mobileByPin);
        if (doctorInfoByPhone == null || StringUtil.isNotEmpty(doctorInfoByPhone.getPin())){
            //待绑定数据为空 || 数据已绑定pin，无法进行绑定
            return null;
        }
        BindDataDTO bindDataDTO = new BindDataDTO();
        bindDataDTO.waitBind(doctorInfoByPhone);
        return bindDataDTO;
    }

    /**
     * 医生绑定信息 pin
     *
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean bindDoctorAccount(String doctorPin) {
        if (StringUtil.isEmpty(doctorPin)){
            return false;
        }
        String mobileByPin = nethpDiagInfoRpc.getMobileByPin(doctorPin);
        if (StringUtil.isEmpty(mobileByPin)){
            //手机号为空，无法进行绑定
            return false;
        }
        DoctorBindParam doctorBindParam = new DoctorBindParam();
        doctorBindParam.setPin(doctorPin);
        doctorBindParam.setPhone(mobileByPin);
        return doctorBaseRpc.bindDoctorAccount(doctorBindParam);
    }

    /**
     * 删除医生信息 pin
     * 该服务不是纯包接口，互医有自己的业务
     *
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean deleteWaitBindDoctor(String doctorPin) {
        BindDataDTO doctorBindInfo = getDoctorBindInfo(doctorPin);
        if (doctorBindInfo == null || !doctorBindInfo.checkWaitBind()){
            //无绑定信息 || !待绑定,不能进行删除
            return false;
        }
        String mobileByPin = nethpDiagInfoRpc.getMobileByPin(doctorPin);
        if (StringUtil.isEmpty(mobileByPin)){
            //手机号为空,无法进行删除
            return false;
        }
        return doctorBaseRpc.deleteDoctor(mobileByPin);
    }

    /**
     * 根据医生 id 获取医生的私域医院信息
     *
     * @param doctorId
     * @return
     */
    @Override
    public List<HospitalDTO> getDoctorHospitalPri(Long doctorId) {
        if (doctorId == null){
            return null;
        }
        return doctorBaseRpc.getDoctorHospitalPri(doctorId);
    }

    /**
     * 查询医生下某一时间段中除去diagType类型订单之外的接诊的订单数量
     * @param receptionDoctorPin
     * @param diagType 排除的订单类型-追问包
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public Long queryOrderNumOfDoctor(String receptionDoctorPin, Integer diagType, Date startTime, Date endTime) {
        return doctorBaseRpc.queryOrderNumOfDoctor(receptionDoctorPin, diagType, startTime, endTime);
    }

    /**
     * 查询医生身份证正反图片信息
     *
     * @param pin 医生pin,登录即可查询
     * @return
     */
    @Override
    public List<DoctorImgDTO> getDoctorIdCardImgInfo(String pin) {
        return doctorBaseRpc.getDoctorIdCardImgInfo(pin);
    }

    /**
     * 修改医生基本信息的方法
     * 本方法适用于需要审核的医生信息修改，支持：头像、职称、医院、科室
     * @param doctorBaseInfoParam
     * @return
     */
    @Override
    public Boolean updateInfoByPinWithAudit(DoctorBaseInfoParam doctorBaseInfoParam) {
        return doctorBaseRpc.updateInfoByPinWithAudit(doctorBaseInfoParam);
    }

    /**
     * 查询医生所有未通过审核的数据（包括待审核数据和驳回数据）
     * @param pin
     * @return
     */
    @Override
    public List<DoctorUpdateAuditDTO> getDoctorUpdateAuditUnpassInfo(String pin) {
        return doctorBaseRpc.getDoctorUpdateAuditUnpassInfo(pin);
    }

    /**
     * 查询医生某项个人信息是否处于待审状态
     * @param pin
     * @param modifiedItem
     * @return
     */
    @Override
    public Boolean getDoctorUpdateAuditWaitInfo(String pin, Integer modifiedItem) {
        return doctorBaseRpc.getDoctorUpdateAuditWaitInfo(pin, modifiedItem);
    }

    /**
     * 查询黄页医生详情
     * @param yellowPagesDoctorQueryParam
     * @return
     */
    @Override
    public YellowPagesDoctorInfoDTO queryYellowPagesDoctorDetail(YellowPagesDoctorQueryParam yellowPagesDoctorQueryParam, String userPin) {
        JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.getDoctorInfoByPin.queryDoctorAndExtendsByDocId");
        YellowPagesDoctorInfoDTO yellowPagesDoctorInfo = new YellowPagesDoctorInfoDTO();
        YellowPagesDoctorDTO  yellowPagesDoctor = doctorInfoForSearchExportServiceRpc.queryYellowPagesDoctorDetail(yellowPagesDoctorQueryParam, jsfClientInfo);
        if (yellowPagesDoctor == null) {
            return yellowPagesDoctorInfo;
        }
        //对象转换
        BeanUtil.copyProperties(yellowPagesDoctor, yellowPagesDoctorInfo);
        //设置是否职业医生
        yellowPagesDoctorInfo.setDoctorProfession(
                DoctorDetailConstant.DOCTOR_PROFESSION.equals(yellowPagesDoctorInfo.getProfessionType()));
        //医生职称转换
        yellowPagesDoctorInfo.setTeacherTitle(DoctorTitleEnum.fromTitleId(yellowPagesDoctor.getDocTitle()));
        //聚合转换医生出诊日、出诊地点信息 todo:优化页面完成切量后废弃
        groupDoctorPeriod(yellowPagesDoctor, yellowPagesDoctorInfo);
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.YELLOW_PAGE_DOCTOR_DETAIL_CONFIG, "");
        Map<String, Object> configMap = new HashMap<>();
        if (StringUtil.isNotBlank(stringConfig)) {
            configMap = JsonUtil.parseObject(stringConfig, Map.class);
        }
        //设置医生擅长
        setYellowPageDoctorDesc(configMap, yellowPagesDoctorInfo);
        //设置排班（新）
        setDoctorDutyList(yellowPagesDoctor, yellowPagesDoctorInfo);
        //设置邀请医生开通服务状态
        setServiceInviteStatus(yellowPagesDoctorInfo, userPin);
        return yellowPagesDoctorInfo;
    }

    /**
     * 获取黄页医生值班列表
     * @param queryParam
     * @return
     */
    @Override
    public YellowPagesDoctorDutyListDTO getDutyList(YellowPagesDoctorQueryParam queryParam) {
        JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.DoctorInfoServiceImpl.getDutyList");
        YellowPagesDoctorDutyListDTO dutyListDTO = new YellowPagesDoctorDutyListDTO();
        YellowPagesDoctorDTO  yellowPagesDoctor = doctorInfoForSearchExportServiceRpc.queryYellowPagesDoctorDetail(queryParam, jsfClientInfo);
        if(yellowPagesDoctor==null){
            return dutyListDTO;
        }
        List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriodDTOS = yellowPagesDoctor.getYellowPagesDoctorPeriodDTOS();
        if(CollectionUtil.isEmpty(yellowPagesDoctorPeriodDTOS)){
            return dutyListDTO;
        }
        dutyListDTO.setCurrentDayPeriodDesc(CurrentDayPeriodMapping.getCurrentDayPeriodList());
        dutyListDTO.setWeekDesc(CurrentDayPeriodMapping.getWeekDescList());

        //遍历排班信息，如果出诊地点或者问诊日字段为空，移除该数据
        yellowPagesDoctorPeriodDTOS.removeIf(doctorPeriod -> StringUtils.isBlank(doctorPeriod.getDiagAddress()) || doctorPeriod.getDiagDay() == null);
        if(CollectionUtil.isEmpty(yellowPagesDoctorPeriodDTOS)){
            return dutyListDTO;
        }
        //对象转换
        convert2YellowPagesDoctorDutyListDTO(yellowPagesDoctorPeriodDTOS,dutyListDTO);
        return dutyListDTO;
    }

    /**
     * 对象转换成YellowPagesDoctorDutyListDTO
     * @param yellowPagesDoctorPeriodDTOS
     * @param dutyListDTO
     */
    private void convert2YellowPagesDoctorDutyListDTO(List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriodDTOS,YellowPagesDoctorDutyListDTO dutyListDTO){
        Map<String,YellowPagesDoctorDutyInfoDTO> dutyMap=new HashMap<>();
        for (YellowPagesDoctorPeriodDTO period : yellowPagesDoctorPeriodDTOS) {
            Integer registerType = period.getRegisterType();
            YellowPagesDoctorDutyInfoDTO dutyInfoDTO=new YellowPagesDoctorDutyInfoDTO();
            dutyInfoDTO.setDiagPrice(period.getRegisterPrice());
            dutyInfoDTO.setDiagAddress(period.getDiagAddress());
            dutyInfoDTO.setRegisterType(registerType);
            if(registerType!=null) {
                dutyInfoDTO.setRegisterName(RegisterTypeEnum.getDescByType(registerType));
            }
            dutyInfoDTO.setType(period.getDiagDay()+"-"+period.getDiagTimeSlot());
            if(!dutyMap.containsKey(dutyInfoDTO.getType())){
                dutyMap.put(dutyInfoDTO.getType(),dutyInfoDTO);
            }
        }
        if(!CollectionUtils.isEmpty(dutyMap)) {
            dutyListDTO.setDutyList(dutyMap);
        }
    }

    /**
     * 根据条件查询问诊记录
     * 注意：只用作于展示最近医生问诊的活跃记录使用，只查询10条
     * @param param
     * @return
     */
    @Override
    public Pagination<NethpDiagVO> queryDiagInfoList(DiagESQueryExportParam param) {
        Pagination<NethpDiagVO> pagination;
        logger.info("DoctorInfoServiceImpl->queryDiagInfoList->param={}", JsonUtil.toJSONString(param));
        boolean grayscaleSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.TRADE_QUERY_DIAG_LIST_SWITCH, param.getUserPin(),true);
        if (grayscaleSwitch) {
            pagination = queryTradeDiagList(param);
        } else {
            pagination = doctorBaseRpc.queryDiagInfoList(param);
        }
        return pagination;

    }

    /**
     * 查询交易接口获取问诊单列表
     *
     * @param param 查询参数
     * @return 问诊单列表
     */
    private Pagination<NethpDiagVO> queryTradeDiagList(DiagESQueryExportParam param) {

        Pagination<NethpDiagVO> nethpDiagPagination = new Pagination<>();

        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setDoctorId(param.getDoctorId());
        queryEsListParam.setMinActivityTime(param.getMinActivityTime());
        queryEsListParam.setPageIndex(1);
        queryEsListParam.setPageSize(10);
        Pagination<QueryDiagListDTO> diagListResult = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);

        if (Objects.nonNull(diagListResult) && Objects.nonNull(diagListResult.getData())) {
            List<NethpDiagVO> nethpDiags = Lists.newArrayListWithCapacity(diagListResult.getData().size());
            diagListResult.getData().forEach(diag -> {
                NethpDiagVO nethpDiag = new NethpDiagVO();
                nethpDiag.setOrderTime(diag.getOrderTime());
                nethpDiag.setDiagnoseStartTime(Objects.nonNull(diag.getDiagnoseStartTime()) ? DateUtil.formatDate(diag.getDiagnoseStartTime(), "yyyy-MM-dd HH:mm:ss") : "");
                nethpDiag.setPatientName(diag.getPatientName());
                nethpDiags.add(nethpDiag);
            });
            nethpDiagPagination.setData(nethpDiags);
        }

        logger.info("DoctorInfoServiceImpl->queryTradeDiagList->nethpDiagPagination={}", JsonUtil.toJSONString(nethpDiagPagination));
        return nethpDiagPagination;
    }

    /**
     * 聚合医生出诊日、出诊地点信息
     */
    private void groupDoctorPeriod(YellowPagesDoctorDTO  yellowPagesDoctor, YellowPagesDoctorInfoDTO yellowPagesDoctorInfo) {
        //获取医生排班信息集合
        List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriods = yellowPagesDoctor.getYellowPagesDoctorPeriodDTOS();
        //如果医生排班信息集合不为空，则进行聚合转换操作
        if (CollectionUtil.isNotEmpty(yellowPagesDoctorPeriods)) {
            //遍历排班信息，如果出诊地点或者问诊日字段为空，移除该数据
            Iterator<YellowPagesDoctorPeriodDTO> it = yellowPagesDoctorPeriods.iterator();
            while (it.hasNext()) {
                YellowPagesDoctorPeriodDTO doctorPeriod = it.next();
                if (StringUtils.isBlank(doctorPeriod.getDiagAddress()) || doctorPeriod.getDiagDay() == null) {
                    it.remove();
                }
            }
            Map<String, List<String>> doctorPeriodMap = new HashMap<>();
            //使用“出诊地点”属性，对集合进行聚合
            Map<String, List<YellowPagesDoctorPeriodDTO>> doctorPeriodAddMap = yellowPagesDoctorPeriods
                    .stream().collect(Collectors.groupingBy(YellowPagesDoctorPeriodDTO::getDiagAddress));
            logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> doctorPeriodAddMap={}", JsonUtil.toJSONString(doctorPeriodAddMap));
            //遍历聚合完成的map
            for(String key : doctorPeriodAddMap.keySet()) {
                List<YellowPagesDoctorPeriodDTO> doctorPeriodsDay = new ArrayList<>();
                List<YellowPagesDoctorPeriodDTO> doctorPeriods = doctorPeriodAddMap.get(key);
                //使用“问诊日”属性，对当前出诊地点数据集合进行聚合
                Map<Integer, List<YellowPagesDoctorPeriodDTO>> doctorPeriodDayMap = doctorPeriods
                        .stream().collect(Collectors.groupingBy(YellowPagesDoctorPeriodDTO::getDiagDay));
                logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> doctorPeriodDayMap={}", JsonUtil.toJSONString(doctorPeriodDayMap));
                //遍历聚合完成的map
                for (Integer dayKey : doctorPeriodDayMap.keySet()) {
                    //如果当前“出诊地点”按照时间聚合完成的结果为3，则证明当天整天都在该地点出诊，将出诊地点为key，问诊日为value 存入出诊地点时间map中；
                    // 否则将数据存入另一个集合中，下一次遍历使用
                    if (doctorPeriodDayMap.get(dayKey).size() == 3) {
                        String diagTimeString = DiagTimeUtil.getDiagTimeValue(dayKey.toString());
                        if (doctorPeriodMap.get(key) == null) {
                            List<String> diagTimes = new ArrayList<>();
                            diagTimes.add(diagTimeString);
                            doctorPeriodMap.put(key, diagTimes);
                        } else {
                            doctorPeriodMap.get(key).add(diagTimeString);
                        }
                        logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> key={}， diagTimes={}", key, JsonUtil.toJSONString(diagTimeString));
                    } else {
                        doctorPeriodsDay.addAll(doctorPeriodDayMap.get(dayKey));
                    }
                }
                logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> doctorPeriodMap1={}", JsonUtil.toJSONString(doctorPeriodMap));
                logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> doctorPeriodsDay={}", JsonUtil.toJSONString(doctorPeriodsDay));
                //遍历未存入出诊地点时间map中的数据，将出诊地点为key，问诊日加问诊时段为value 存入出诊地点时间map中
                for (YellowPagesDoctorPeriodDTO yellowPagesDoctorPeriod : doctorPeriodsDay) {
                    String diagTime = yellowPagesDoctorPeriod.getDiagDay() + "." + yellowPagesDoctorPeriod.getDiagTimeSlot();
                    //转换问诊时间格式为对应中文
                    String diagTimeString = DiagTimeUtil.getDiagTimeValue(diagTime);
                    if (doctorPeriodMap.get(key) == null) {
                        List<String> diagTimes = new ArrayList<>();
                        diagTimes.add(diagTimeString);
                        doctorPeriodMap.put(key, diagTimes);
                    } else {
                        doctorPeriodMap.get(key).add(diagTimeString);
                    }
                }
            }
            logger.info("DoctorInfoServiceImpl.groupDoctorPeriod -> doctorPeriodMap2={}", JsonUtil.toJSONString(doctorPeriodMap));
            yellowPagesDoctorInfo.setDiagAddressTimeMap(doctorPeriodMap);
        }
    }

    /**
     * 根据科室id查询疾病标签id列表
     * @param departmentId
     * @return
     */
    @Override
    public List<DepartmentDiseaseLabelDTO> queryDiseaseLabelByDepartmentId(String departmentId, String diseaseTenantLine, String tenantType) {
        List<DepartmentDiseaseLabelDTO> diseaseLabelDTOList=new ArrayList<>();
        try {
            logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDepartmentId,departmentId={}, diseaseTenantLine={}", departmentId, diseaseTenantLine);
            Integer labelNums = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DISEASE_LABEL_NUMBERS, 9);
            logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDepartmentId,查询获取的显示标签数量为={}", labelNums);
            //修改获取方式为查询主数据接口
            List<TenantDepartDiseaseDTO> diseaseList = doctorBaseRpc.queryDiseaseLabelList(departmentId, diseaseTenantLine, tenantType);

            if(CollectionUtil.isNotEmpty(diseaseList)){

                // 查询疾病风险
                List<Long> diseaseHighRisk = Lists.newArrayListWithCapacity(diseaseList.size());
                List<Long> diseaseIds = diseaseList.stream().map(TenantDepartDiseaseDTO::getDiseaseId).collect(Collectors.toList());
                TenantDepartDiseaseQueryParam queryParam = new TenantDepartDiseaseQueryParam();
                if(VenderIdEnum.WEICAI.getTenantType().equals(tenantType)){
                    queryParam.setTenantCode(VenderIdEnum.WEICAI.getTenantType());
                    queryParam.setTenantLineId(FrontConstant.WEICAI_DISEASE_TENANT_LINE_ID);
                }else{
                    queryParam.setTenantCode("JD8888");
                    queryParam.setTenantLineId(FrontConstant.COMMON_DISEASE_TENANT_LINE_ID);
                }
                queryParam.setDiseaseIds(Sets.newHashSet(diseaseIds));
                queryParam.setRiskLevel("high");
                List<TenantDepartDiseaseClientDTO> tenantDepartDiseases = departmentRpc.queryTenantLineDepartDiseaseByDiseaseParam(queryParam);
                if (CollectionUtil.isNotEmpty(tenantDepartDiseases)) {
                    // 返回的疾病为高风险疾病
                    diseaseHighRisk = tenantDepartDiseases.stream().map(TenantDepartDiseaseClientDTO::getDiseaseId).collect(Collectors.toList());
                }
                logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDepartmentId->diseaseHighRisk={}", JsonUtil.toJSONString(diseaseHighRisk));

                List<Long> finalDiseaseHighRisk = diseaseHighRisk;
                diseaseLabelDTOList = diseaseList.stream().sorted(Comparator.comparing(TenantDepartDiseaseDTO::getSort)).limit(labelNums).map(disease -> {
                    DepartmentDiseaseLabelDTO departmentDiseaseLabelDTO = new DepartmentDiseaseLabelDTO();
                    departmentDiseaseLabelDTO.setDiseaseTagId(disease.getDiseaseId());
                    departmentDiseaseLabelDTO.setDiseaseTagName(disease.getDiseaseName());
                    departmentDiseaseLabelDTO.setHighRisk(finalDiseaseHighRisk.contains(disease.getDiseaseId()));
                    return departmentDiseaseLabelDTO;
                }).collect(Collectors.toList());

            }

        }catch (Exception e){
            logger.info("获取标签异常.....",e);
        }
        return diseaseLabelDTOList;
    }

    @Override
    public List<DepartmentDiseaseLabelDTO> diseaseLabelByDepartmentIdRecord(String departmentId, String diseaseTenantLine) {
        List<DepartmentDiseaseLabelDTO> diseaseLabelDTOList=new ArrayList<>();
        try {
            Integer labelNums = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DISEASE_LABEL_NUMBERS, Integer.valueOf(9));
            logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDepartmentId,查询获取的显示标签数量为={}", labelNums);

            // 查询高风险科室
            DepartTagQueryParam departTagQueryParam = new DepartTagQueryParam();
            departTagQueryParam.setTagCode("high");
            departTagQueryParam.setTagType("riskLevel");
            departTagQueryParam.setTenantCode("JD8888");
            List<TenantLineDepartTagDTO> departTags = patientDiagRecordInfoCommandExportServiceRpc.queryTenantLineDepartTagList(departTagQueryParam);
            List<Long> departIds = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(departTags)) {
                departIds = departTags.stream().map(TenantLineDepartTagDTO::getBaseDepartId).collect(Collectors.toList());
            }
            if(CollectionUtil.isEmpty(departIds) || !departIds.contains(departmentId)){
                departIds.add(Long.valueOf(departmentId));
            }
            //修改获取方式为查询主数据接口
            List<TenantDepartDiseaseDTO> diseaseList = doctorBaseRpc.queryTenantLineDepartDiseaseByParam(diseaseTenantLine, departIds);
            if(CollectionUtil.isNotEmpty(diseaseList)){
                diseaseLabelDTOList = diseaseList.stream().sorted(Comparator.comparing(TenantDepartDiseaseDTO::getSort)).limit(labelNums).map(disease -> {
                    DepartmentDiseaseLabelDTO departmentDiseaseLabelDTO = new DepartmentDiseaseLabelDTO();
                    departmentDiseaseLabelDTO.setDiseaseTagId(disease.getDiseaseId());
                    departmentDiseaseLabelDTO.setDiseaseTagName(disease.getDiseaseName());
                    return departmentDiseaseLabelDTO;
                }).collect(Collectors.toList());
            }
        } catch (Exception e) {
            logger.error("DoctorInfoServiceImpl->diseaseLabelByDepartmentIdRecord,error", e);
        }
        return diseaseLabelDTOList;
    }

    @Override
    public List<DepartmentDiseaseLabelDTO> queryDiseaseLabelByDoctorIdAndDepartmentId(Long doctorId, String departmentId, String tenantType) {
        logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDoctorIdAndDepartmentId,, doctorId={},departmentId={}",doctorId, departmentId);
        Integer labelNums = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DISEASE_LABEL_NUMBERS, 9);
        logger.info("DoctorInfoServiceImpl.queryDiseaseLabelByDoctorIdAndDepartmentId,查询获取的显示标签数量为={}", labelNums);

        //优先从诊后服务医生查询疾病信息
        //其次从医生对应的科室查询疾病信息
        //
        List<DepartmentDiseaseLabelDTO> diseaseLabelDTOList= Lists.newArrayList();

        if( Objects.nonNull(doctorId) ){
            AfterDiagDoctorParam afterDiagDoctorParam = new AfterDiagDoctorParam();
            afterDiagDoctorParam.setDoctorId(doctorId);
            AfterDiagDoctorDTO afterDiagDoctorDTO = doctorBaseRpc.queryAfterDiagDoctorInfoByDoctorId(afterDiagDoctorParam);
            if( Objects.nonNull(afterDiagDoctorDTO) && CollectionUtil.isNotEmpty(afterDiagDoctorDTO.getDiseaseList()) ){
                diseaseLabelDTOList = afterDiagDoctorDTO.getDiseaseList().stream().sorted(Comparator.comparing(DiseaseExtendDTO::getSort)).limit(labelNums).map(disease -> {
                    DepartmentDiseaseLabelDTO departmentDiseaseLabelDTO = new DepartmentDiseaseLabelDTO();
                    departmentDiseaseLabelDTO.setDiseaseTagId(disease.getDiseaseId());
                    departmentDiseaseLabelDTO.setDiseaseTagName(disease.getDiseaseAliasName());
                    //departmentDiseaseLabelDTO.setHighRisk(finalDiseaseHighRisk.contains(disease.getDiseaseId()));
                    return departmentDiseaseLabelDTO;
                }).collect(Collectors.toList());
                logger.info("DoctorInfoServiceImpl.命中医生设置的疾病信息，diseaseLabelDTOList={}", JsonUtil.toJSONString(diseaseLabelDTOList));
                return diseaseLabelDTOList;
            }
        }

        DepartDiseaseRelationParam departDiseaseRelationParam = new DepartDiseaseRelationParam();
        departDiseaseRelationParam.setSecondDepartmentCode(Long.parseLong(departmentId));
        departDiseaseRelationParam.setTenantType(tenantType);
        DepartDiseaseRelationDTO departDiseaseRelationDTO = doctorBaseRpc.queryDepartDiseaseRelationForDetail(departDiseaseRelationParam);
        if( Objects.nonNull(departDiseaseRelationDTO) && CollectionUtil.isNotEmpty(departDiseaseRelationDTO.getDiseaseList())){
            diseaseLabelDTOList = departDiseaseRelationDTO.getDiseaseList().stream().sorted(Comparator.comparing(DiseaseExtendDTO::getSort)).limit(labelNums).map(disease -> {
                DepartmentDiseaseLabelDTO departmentDiseaseLabelDTO = new DepartmentDiseaseLabelDTO();
                departmentDiseaseLabelDTO.setDiseaseTagId(disease.getDiseaseId());
                departmentDiseaseLabelDTO.setDiseaseTagName(disease.getDiseaseAliasName());
                //departmentDiseaseLabelDTO.setHighRisk(finalDiseaseHighRisk.contains(disease.getDiseaseId()));
                return departmentDiseaseLabelDTO;
            }).collect(Collectors.toList());
            logger.info("DoctorInfoServiceImpl.命中科室设置的疾病信息，diseaseLabelDTOList={}", JsonUtil.toJSONString(diseaseLabelDTOList));
            return diseaseLabelDTOList;
        }

        logger.info("DoctorInfoServiceImpl.未命中医生或者科室设置的疾病信息，diseaseLabelDTOList={}", JsonUtil.toJSONString(diseaseLabelDTOList));
        return diseaseLabelDTOList;
    }

    /**
     * 设置黄页医生描述信息
     * @param configMap 配置信息
     * @param yellowPagesDoctorInfo 返回黄页医生对象
     */
    private void setYellowPageDoctorDesc(Map<String, Object> configMap, YellowPagesDoctorInfoDTO yellowPagesDoctorInfo) {
        try {
            List<Map<String, Object>> doctorDescConfig = (List<Map<String, Object>>) configMap.get(DoctorDetailConstant.DOCTOR_DESC_CONFIG_KEY);
            logger.info("DoctorInfoServiceImpl --> setYellowPageDoctorDesc, doctorDescConfig: {}", doctorDescConfig);
            if (CollectionUtil.isEmpty(doctorDescConfig)) {
                return;
            }
            String doctorDescConfigString = JsonUtil.toJSONString(doctorDescConfig);
            //构建替换配置信息中的变量的对象
            Map<String, Object> variateParam = new HashMap<>(8);
            variateParam.put(DoctorDetailConstant.YELLOW_PAGE_PEFER_CONFIG_KEY, yellowPagesDoctorInfo.getDocGoodat());
            variateParam.put(DoctorDetailConstant.YELLOW_PAGE_DESCRIPTION_CONFIG_KEY, yellowPagesDoctorInfo.getDocIntro().replaceAll("\"" , "'"));
            String variateParamString = JsonUtil.toJSONString(variateParam);

            //替换配置中的变量
            String replaceResult = ParseParamterUtil.findParamAndReplace(doctorDescConfigString, variateParamString);
            logger.info("DoctorInfoServiceImpl --> setYellowPageDoctorDesc, replaceResult: {}", replaceResult);
            List<YellowPagesDoctorDescDTO> yellowPagesDoctorDescs = JsonUtil.parseArray(replaceResult, YellowPagesDoctorDescDTO.class);
            yellowPagesDoctorInfo.setYellowPagesDoctorDescDTOS(yellowPagesDoctorDescs);
        } catch (Exception e) {
            logger.error("DoctorInfoServiceImpl --> setYellowPageDoctorDesc, error:{}", e.getMessage());
        }
    }

    /**
     * 设置黄页医生排班信息
     * @param yellowPagesDoctor 主数据返回黄页医生对象
     * @param yellowPagesDoctorInfo 返回黄页医生对象
     */
    private void setDoctorDutyList(YellowPagesDoctorDTO  yellowPagesDoctor, YellowPagesDoctorInfoDTO yellowPagesDoctorInfo) {
        List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriodDTOS = yellowPagesDoctor.getYellowPagesDoctorPeriodDTOS();
        YellowPagesDoctorDutyListDTO dutyListDTO = new YellowPagesDoctorDutyListDTO();
        if(CollectionUtil.isEmpty(yellowPagesDoctorPeriodDTOS)){
            return;
        }
        dutyListDTO.setCurrentDayPeriodDesc(CurrentDayPeriodMapping.getCurrentDayPeriodList());
        dutyListDTO.setWeekDesc(CurrentDayPeriodMapping.getWeekDescList());

        //遍历排班信息，如果出诊地点或者问诊日字段为空，移除该数据
        yellowPagesDoctorPeriodDTOS.removeIf(doctorPeriod -> StringUtils.isBlank(doctorPeriod.getDiagAddress()) || doctorPeriod.getDiagDay() == null);
        if(CollectionUtil.isEmpty(yellowPagesDoctorPeriodDTOS)){
            return;
        }
        //对象转换
        convert2YellowPagesDoctorDutyListDTO(yellowPagesDoctorPeriodDTOS,dutyListDTO);
        yellowPagesDoctorInfo.setYellowPagesDoctorDutyListDTO(dutyListDTO);
    }

    /**
     * 设置邀请医生开通服务状态
     * @param yellowPagesDoctorInfo 返回黄页医生对象
     * @param userPin 用户pin
     */
    private void setServiceInviteStatus(YellowPagesDoctorInfoDTO yellowPagesDoctorInfo, String userPin) {
        if (StringUtil.hasBlank(userPin)) {
            yellowPagesDoctorInfo.setServiceInviteStatus(true);
        }
        //根据key获取邀请数据
        String inviteData = jimRedisService.get(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + userPin + yellowPagesDoctorInfo.getYellowpagesDocId());
        //根据缓存中数据是否为空，设置邀请状态
        if (StringUtil.hasBlank(inviteData)) {
            yellowPagesDoctorInfo.setServiceInviteStatus(false);
        } else {
            yellowPagesDoctorInfo.setServiceInviteStatus(true);
        }
        logger.info("DoctorInfoServiceImpl-->setServiceInviteStatus, pin:{}, doctorId:{}, inviteStatus:{}", userPin,
                yellowPagesDoctorInfo.getYellowpagesDocId(), yellowPagesDoctorInfo.getServiceInviteStatus());
    }
}
