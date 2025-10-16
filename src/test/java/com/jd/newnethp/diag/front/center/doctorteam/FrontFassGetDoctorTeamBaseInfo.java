package com.jd.newnethp.diag.front.center.doctorteam;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.param.DoctorTeamListParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.user.front.jsf.export.dto.price.*;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: FrontFassGetDoctorTeamBaseInfo
 * @description: 查询专家团队详情
 * @author: guoyi11
 * @date: 2023/5/11
 **/
public class FrontFassGetDoctorTeamBaseInfo extends SingletonScript {

    /** logger*/
    private Logger logger = LogUtil.getLogger(getClass());

    /** service bean*/
    @Autowired
    private DoctorTeamService doctorTeamService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DuccUtil duccUtil;
    private DoctorBaseInfoClientDTO dto = null;

    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 服务说明
     * <职业类型，说明>
     */
    private static final Map<String, Map> serviceText = new HashMap<>();
    static {
        serviceText.put("default", JsonUtil.parseObject("{\"serviceText\":[{\"text\":\"团队成员具有丰富的医疗经验，根据您咨询的问题相应的团队成员会给予您专业建议；\"},{\"text\":\"本服务在医生接诊前可免责退款，医生接诊后如需退款，请联系客服，您可在48小时内与团队成员充分沟通；\"},{\"text\":\"团队成员利用业余时间接诊，若未及时回复，请您耐心等待\"}],\"serviceProcess\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/192532/3/37461/37491/64f7e6daF0f3a4f3f/93f554da303bca9d.png\",\"teamTitle\":\"团队成员\",\"teamDesc\":\"团队服务·专家把关\"}",Map.class));
        serviceText.put("1", JsonUtil.parseObject("{\"serviceText\":[{\"text\":\"团队成员具有丰富的医疗经验，根据您咨询的问题相应的团队成员会给予您专业建议；\"},{\"text\":\"本服务在医生接诊前可免责退款，医生接诊后如需退款，请联系客服，您可在48小时内与团队成员充分沟通；\"},{\"text\":\"团队成员利用业余时间接诊，若未及时回复，请您耐心等待\"}],\"serviceProcess\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/192532/3/37461/37491/64f7e6daF0f3a4f3f/93f554da303bca9d.png\",\"teamTitle\":\"团队成员\",\"teamDesc\":\"团队服务·专家把关\"}",Map.class));
        serviceText.put("6", JsonUtil.parseObject("{\"serviceText\":[{\"text\":\"团队成员具有丰富的咨询经验，根据您咨询的问题相应的团队成员会给予您专业建议；\"},{\"text\":\"本服务在团队成员接单前可免责退款，接单后如需退款，请联系客服，您可在48小时内与团队成员充分沟通；\"},{\"text\":\"团队成员利用业余时间服务，若未及时回复，请您耐心等待\"}],\"serviceProcess\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/192532/3/37461/37491/64f7e6daF0f3a4f3f/93f554da303bca9d.png\",\"teamTitle\":\"团队成员\",\"teamDesc\":\"团队服务·专家把关\"}",Map.class));
    }
    private static final Set<Long> TEAM_SKU_ID_SET_NOT_SHOW_USER = Sets.newHashSet(100162606930L,100162318144L,100160714412L,
            100160714368L,100125272903L,100125272851L,100149039646L,100148717786L,100108307713L,
            100119715660L,100119710944L,100119616170L,100094401991L,100123630712L,100193084684L,100152496973L,100192731274L,100189088336L,100189055100L,100189054998L,100147957029L,100184645916L,100146882249L,
            100200416782L,100157312889L,100200299108L,100154312397L,100195798724L,100189088336L,100189055100L,100189054998L,100148717786L,100125272851L,100125272903L,100160714368L,100160714412L,100162318144L,
            100162606930L,100193785498L,100155034887L,100204414128L,100204413962L,100202232136L,100200944170L,100200943990L,100152544995L,100193146496L,100189037404L,100149208355L,100187357580L,100148689775L,
            100187357474L,100187356528L,100187062462L,100187062432L,100148100943L,100136201853L,100168618716L,100168618642L,100168618330L,100130747091L,100160429308L,100124144073L,100150523374L,100150522830L,
            100124142083L,100150518428L,100150516388L,100115274681L,100137028514L,100115146873L,100115017501L,100130852404L,100130849052L,100094053491L,100105425992L,100102861824L,100091754551L
    );

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetDoctorTeamBaseInfo->request:{}", JsonUtil.toJSONString(binding));
        //校验参数
        Map<String, Object> result = new HashMap<>();
        Map param = binding.getVariables();
        if (Objects.nonNull(param.get("doctorId")) && Objects.equals(param.get("doctorId"), "undefined")) {
            logger.error("FrontFassGetDoctorTeamBaseInfo->doctorId异常！");
            return result;
        }
        String pin = (String) binding.getVariable("pin");
        String tenantId = (String) binding.getVariable("tenantId");
        Integer channel = (Integer) binding.getVariable("channel");
        DoctorTeamQueryParam queryParam = JsonUtil.parseObject(JsonUtil.toJSONString(param),DoctorTeamQueryParam.class);
        // 根据teamId 查询，如果空，直接返回参数错误
        if (queryParam.getTeamId() == null && queryParam.getDoctorId() == null){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorTeamPageDTO teamBaseInfo= null;
        if(queryParam.getTeamId() != null) {
            if (doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()) {
                teamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam);
            } else {
                teamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam, ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.DoctorTeamExportImpl.getDoctorTeamBaseInfo"));
            }
        } else {
            List<DoctorTeamPageDTO> doctorTeamPageList = null;
            if (doctorTeamService.getDoctorPageListLogicSwitch()) {
                NethpTeamListQueryParam nethpTeamListQueryParam = new NethpTeamListQueryParam();
                nethpTeamListQueryParam.setCreatOnly(true);
                nethpTeamListQueryParam.setHaveMember(true);
                nethpTeamListQueryParam.setDoctorId(queryParam.getDoctorId());
                //只查2，已接收的群成员
                Set<Integer> doctorStateList = queryParam.getDoctorStateList();
                if(CollectionUtil.isEmpty(queryParam.getDoctorStateList())){
                    doctorStateList = new HashSet<>();
                    doctorStateList.add(2);
                }
                nethpTeamListQueryParam.setDoctorStateList(doctorStateList);
                nethpTeamListQueryParam.setOnSellStatus(8);
                Pagination<DoctorTeamPageDTO> dp = doctorTeamService.getDoctorPageList(nethpTeamListQueryParam);
                if (Objects.nonNull(dp)) {
                    doctorTeamPageList = dp.getData();
                }
            } else {
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(queryParam.getDoctorId());
                NhpClientInfo nhpClientInfo = new NhpClientInfo();
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
                DoctorTeamListParam doctorTeamListParam = new DoctorTeamListParam();
                doctorTeamListParam.setCreatOnly(true);
                doctorTeamListParam.setHaveMember(true);
                doctorTeamListParam.setDoctorPin(doctorBaseInfoClientDTO.getPin());
                //只查2，已接收的群成员
                Set<Integer> doctorStateList = queryParam.getDoctorStateList();
                if(CollectionUtil.isEmpty(queryParam.getDoctorStateList())){
                    doctorStateList = new HashSet<>();
                    doctorStateList.add(2);
                }
                doctorTeamListParam.setDoctorStateList(doctorStateList);
                doctorTeamPageList = doctorTeamService.getDoctorTeamPageList(doctorTeamListParam);
            }
            if(CollectionUtil.isNotEmpty(doctorTeamPageList)){
                Integer teamTypeParam = queryParam.getTeamType();
                teamBaseInfo = doctorTeamPageList.stream().filter(item -> Objects.equals(item.getDoctorTeamDTO().getTeamType(), teamTypeParam)).findFirst().orElse(null);
            }
        }

        //补充医生信息
        buidDoctorInfo(teamBaseInfo,queryParam);
        buildServiceDesc(teamBaseInfo,queryParam,pin);
        // 根据20241223-专家团队详情接诊数据显示群内，医生反馈，要去掉团队接诊数
        if (Objects.nonNull(teamBaseInfo) && Objects.nonNull(teamBaseInfo.getDoctorTeamDTO()) && TEAM_SKU_ID_SET_NOT_SHOW_USER.contains(teamBaseInfo.getDoctorTeamDTO().getSkuId())) {
            teamBaseInfo.getDoctorTeamDTO().setTeamServiceUserNum(null);
        }

        // 进行实验，命中，则走到手价接口获取价格
        if (Objects.nonNull(teamBaseInfo)) {
            JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
            skuParam.setSkuId(String.valueOf(teamBaseInfo.getDoctorTeamDTO().getSkuId()));
            skuParam.setBusinessScene(14);
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(pin);
            if (StringUtils.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                result.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }
            if (StringUtils.isNotBlank(pin) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                // 只要不是base，就走到手价接口
                JdhFinalPriceParam finalPriceParam = new JdhFinalPriceParam();
                finalPriceParam.setUserPin(pin);
                finalPriceParam.setTenantId(StringUtils.isNotBlank(tenantId) ? tenantId : "JD8888");
                finalPriceParam.setFirstCalculate(true);
                finalPriceParam.setChannel(channel);
                finalPriceParam.setSkuParamList(Lists.newArrayList(skuParam));
                finalPriceParam.setCalculateType("order");
                logger.info("调用到手价接口,FrontFassGetDoctorTeamBaseInfo.run.195");
                Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = new HashMap<>();
                if (StringUtil.isNotBlank(pin)) {
                    try {
                        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(finalPriceParam);
                        feeMap = finalPriceResultDTO.getFeeMap();
                    } catch (Exception e) {
                        logger.error("FrontFassGetDoctorTeamBaseInfo->调用手价接口异常", e);
                    }
                }
                JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(teamBaseInfo.getDoctorTeamDTO().getSkuId()));
                teamBaseInfo.getDoctorTeamDTO().setSkuPrice(feeDetailDTO.getFinalPrice());
                teamBaseInfo.getDoctorTeamDTO().setLinePrice(feeDetailDTO.getSkuPrice());

                feeDetailDTO.getCanUseCouponList();
                feeDetailDTO.getCanNotUseCouponList();
                FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                couponResultDTO.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                couponResultDTO.setCanNotUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList()));

                List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                if (CollectionUtil.isNotEmpty(feeList)) {
                    for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                        if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                            // 当前有plus参与计算到手价
                            teamBaseInfo.getExtendInfo().put("showPlusIcon", true);
                        }
                        break;
                    }
                }

                teamBaseInfo.getExtendInfo().put("couponResultDTO", couponResultDTO);
                teamBaseInfo.getExtendInfo().put("finalPriceFlag", "jdhFinalPrice");
            }
        }

        logger.info("FrontFassGetDoctorTeamBaseInfo->teamBaseInfo:{}", JsonUtil.toJSONString(teamBaseInfo));
        result.put("code",BusinessErrorCode.SUCCESS.getCode());
        result.put("msg",BusinessErrorCode.SUCCESS.getDescription());
        result.put("date",teamBaseInfo);
        logger.info("FrontFassGetDoctorTeamBaseInfo->result:{}", JsonUtil.toJSONString(result));
        return result;
    }



    private void buildServiceDesc(DoctorTeamPageDTO teamBaseInfo, DoctorTeamQueryParam queryParam,String pin) {
        if (teamBaseInfo == null || queryParam == null || queryParam.getDoctorId() == null){
            return;
        }
        DoctorTeamDTO doctorTeamDTO = teamBaseInfo.getDoctorTeamDTO();
        List<DoctorTeamMemberDTO> doctorTeamMemberDTOList = teamBaseInfo.getDoctorTeamMemberDTOList();
        Map<String, Object> extendInfo = teamBaseInfo.getExtendInfo();
        Map map;
        if (dto == null || dto.getProfessionType() == null){
            map = serviceText.get("default");
        }else{
            map = serviceText.get(dto.getProfessionType().toString());
            if (MapUtils.isEmpty(map)){
                map = serviceText.get("default");
            }
        }
        if (CollectionUtil.isNotEmpty(doctorTeamMemberDTOList) && doctorTeamMemberDTOList.size()>1){
            extendInfo.put("teamSize","("+doctorTeamMemberDTOList.size()+")");
        }
        if (MapUtils.isNotEmpty(map)){
            extendInfo.putAll(map);
        }
        DoctorTeamMemberDTO creator = null;
        if(CollectionUtil.isNotEmpty(doctorTeamMemberDTOList)){
            creator = doctorTeamMemberDTOList.stream().filter(dto -> dto.getIsCreater() == 1).findFirst().orElse(null);
        }
        extendInfo.put("jumpUrl",
                "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=70&doctorId="+doctorTeamDTO.getCreateDoctorId()+
                "&leadingExpert="+(Objects.nonNull(creator) ? creator.getDoctorName() : "")+
                "&serviceTypeId=1" +
                "&skuId="+doctorTeamDTO.getSkuId() +
                "&sourceId=1" +
                "&teamId="+doctorTeamDTO.getTeamId()+
                "&teamName="+doctorTeamDTO.getTeamName());

    }

    /**
     * 补充医生信息
     * @param teamBaseInfo
     */
    private void buidDoctorInfo(DoctorTeamPageDTO teamBaseInfo,DoctorTeamQueryParam queryParam ) {
        //补充团队医生
        if (null == teamBaseInfo || CollectionUtil.isEmpty(teamBaseInfo.getDoctorTeamMemberDTOList())) {
            return;
        }

        logger.info("DoctorTeamExportImpl-补充团队医生信息");
//        String stringConfig = getTeamDoctorDetailConfig();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "team_doctor_detail_config");
        //查询团队医生信息
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(queryParam.getDoctorId());
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        dto = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
        if (null == dto) {
            return;
        }
        List<Long> doctors = teamBaseInfo.getDoctorTeamMemberDTOList().stream().map(DoctorTeamMemberDTO::getDoctorId).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctors,dto.getTenantId());
        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            return;
        }
        // 批量查询医院信息，获取医院简称
        Set<Long> hospitalIdSet = teamBaseInfo.getDoctorTeamMemberDTOList().stream().map(e -> e.getHospitalId()).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);

        // 医生集合
        final Map<Long, DoctorInfoClientDTO> doctorInfoClientDTOMap = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, each -> each, (value1, value2) -> value1));
        for (DoctorTeamMemberDTO temp: teamBaseInfo.getDoctorTeamMemberDTOList()
        ) {
            //获取当前医生信息
            DoctorInfoClientDTO doctorInfoClientDTO = doctorInfoClientDTOMap.get(temp.getDoctorId());
            if(null == doctorInfoClientDTO) {
                logger.warn("buidDoctorInfo-doctorInfoClientDTO is null, doctorId={}",temp.getDoctorId());
                continue;
            }
            // 设置医院简称中的第一个简称
            temp.setHospitalDescOne(hospitalDescOneMap.get(temp.getHospitalId()));
            //职称
            temp.setDoctorTitleId(doctorInfoClientDTO.getDocTitle());
            temp.setDoctorTitleName(doctorInfoClientDTO.getDocTitleName());
            //标签
            if(StringUtils.isBlank(stringConfig)) {
                return;
            }
            DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(stringConfig, DoctorDetailHeadConfig.class);
            logger.info("DoctorTeamExportImpl.doctorDetailHeadConfig val={}", JsonUtil.toJSONString(doctorDetailHeadConfig));
            setTags(doctorInfoClientDTO, temp,doctorDetailHeadConfig);
            //医院名称
            hospitalBaseInfoService.replaceHospital(Arrays.asList(temp),Arrays.asList("hospitalName", "hospitalDescOne"),
                    String.valueOf(temp.getHospitalId()),temp.getClass());
        }
        //按加入时间正序
        List<DoctorTeamMemberDTO> teamMemberDTOList = teamBaseInfo.getDoctorTeamMemberDTOList().stream().sorted(Comparator.comparing(DoctorTeamMemberDTO::getAcceptTime)).collect(Collectors.toList());
        teamBaseInfo.setDoctorTeamMemberDTOList(teamMemberDTOList);
    }

    /**
     * 设置标签
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setTags(DoctorInfoClientDTO doctorInfoClientDTO,DoctorTeamMemberDTO doctorTeamMemberDTO , DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getTag())) {
            logger.info(" team_doctor_detail__doctorTags->setTags, tagConfig is null");
            return;
        }
        List<DoctorTagDTO> doctorTagList = new ArrayList<>();
        Map<String, Object> tagParamMap = new HashMap<>();
        tagParamMap.put("doctor", doctorInfoClientDTO);
        for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getTag()) {
            boolean isShow = (Boolean) AviatorEvaluator.execute(doctorDetailTagConfig.getShowRuleNew(), tagParamMap, true);
            if (!isShow) {
                continue;
            }
            DoctorTagDTO doctorTag = new DoctorTagDTO();
            doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
            doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
            doctorTag.setTagType(doctorDetailTagConfig.getTagType());
            doctorTag.setTagSort(0);
            doctorTagList.add(doctorTag);
        }

        logger.info("team_doctor_detail_frame_doctorTags->setTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        doctorTeamMemberDTO.setDoctorTagList(doctorTagList);
    }


    private String getTeamDoctorDetailConfig() {
        return "{\n" +
                "  \"tag\": [\n" +
                "    {\n" +
                "      \"tagBackgroundUrl\": \"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\",\n" +
                "      \"tagContent\": \"三甲\",\n" +
                "      \"showRule\": \"compareString('${doctor.hospitalGrade}','3')\",\n" +
                "      \"showRuleNew\": \"strEq(doctor.hospitalGrade,'3')\",\n" +
                "      \"tagType\": 1\n" +
                "    },\n" +
                "    {\n" +
                "      \"tagBackgroundUrl\": \"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\n" +
                "      \"tagContent\": \"名医\",\n" +
                "      \"showRule\": \"compareString('${doctor.isFamous}','1')\",\n" +
                "      \"showRuleNew\": \"strEq(doctor.isFamous,'1')\",\n" +
                "      \"tagType\": 3\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("FrontFassGetDoctorTeamBaseInfo.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}
