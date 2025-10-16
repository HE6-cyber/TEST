package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.BusinessModeEnum
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendDoctorServiceDTO
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendServiceDTO
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.util.stream.Collectors

/**
 * 从检验单进入im，在im页推荐医生服务，这些服务直接提单不去提单页
 *
 * @author zhangyafeng1
 * @date 2024-04-07 21:20
 */
public class FrontFassReportImRecommendDoctorServiceScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassReportImRecommendDoctorServiceScript.class);
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private ActivityService activityService;
    /**
     * 环境
     */
    @Value('${ducc-env}')
    private String env;

    @Override
    public Object run(Binding binding) {
        Long doctorId = (Long) binding.getVariable("doctorId");
        String userPin = (String) binding.getVariable("pin");
        Integer source = (Integer) binding.getVariable("source");
        String diagReportType = (String) binding.getVariable("diagReportType");
        List<Integer> businessTypeList = (List<Integer>) binding.getVariable("businessTypeList");

        ImRecommendDoctorServiceDTO imRecommendDoctorService = (ImRecommendDoctorServiceDTO) binding.getVariable("imRecommendDoctorService");

        DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
        clientParam.setDoctorId(doctorId);
        clientParam.setDoctorPin(userPin);
        clientParam.setSource(source);
        clientParam.setBusinessTypeList(businessTypeList);
        //clientParam.setTenantId(getTenderId());
        clientParam.setBusinessMode(BusinessModeEnum.PUBLIC_DOMAIN.getCode());
        clientParam.setStatus(-1);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(clientParam);
        logger.info("FrontFassReportImRecommendDoctorServiceScript->run->doctorInfoDetailClientDTO:{}", JsonUtil.toJSONString(doctorInfoDetailClientDTO));
        if (Objects.nonNull(doctorInfoDetailClientDTO) && CollectionUtil.isNotEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())) {
//        if (Objects.nonNull(result) && Objects.nonNull(result.getData()) && CollectionUtil.isNotEmpty(result.getData().getDoctorServiceInfoClientDTO())) {
            List<Long> doctorIds = new ArrayList<>();
            doctorIds.add(doctorId);
            //获取医生对应的活动信息
            Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);
            List<DoctorServiceInfoClientDTO> serviceList = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();

            List<ImRecommendServiceDTO> collect = serviceList.stream().filter(item -> {
                // 定向图文或限次图文
                Boolean driectService = Objects.equals(Integer.valueOf(8), item.getOnSellStatus()) && Objects.equals(Integer.valueOf(1), item.getServiceTypeId())
                        && Objects.equals(Integer.valueOf(0), item.getBusinessTypeId()) && (Objects.equals("basic", item.getSceneCode()) || Objects.equals("examineMinutely", item.getSceneCode()));
                return driectService;
            }).map(e -> {
                return convertTo(doctorInfoDetailClientDTO, e, activityMap);
            }).collect(Collectors.toList());
            // 加一条非定向的服务
            ImRecommendServiceDTO fastService = buildFastService(diagReportType)
            if (Objects.nonNull(fastService)) {
                collect.add(fastService);
            }
            logger.info("FrontFassReportImRecommendDoctorServiceScript->run->collect2:{}", JsonUtil.toJSONString(collect));
            // 处理最外层的文案
            imRecommendDoctorService.setImRecommendServices(collect);

        }

        return imRecommendDoctorService;
    }

    /**
     * 转换悐
     * @param doctorDto
     * @param service
     * @param activityMap
     * @return
     */
    private ImRecommendServiceDTO convertTo(DoctorInfoDetailClientDTO doctorDto, DoctorServiceInfoClientDTO service, Map<String, ActivitySkuDTO> activityMap) {
        if (Objects.isNull(service)) {
            return null;
        }

        ImRecommendServiceDTO dto = new ImRecommendServiceDTO();
        dto.setSourceId(1);

        ActivitySkuDTO activitySkuDTO = activityMap.get(service.getDoctorId() + "-" + service.getSkuId());
        if (freeClinic(activitySkuDTO, service.getJdPrice())) {
            service.setCurrentPrice(activitySkuDTO.getActivityPrice());
            logger.info("FrontFassReportImRecommendDoctorServiceScript->convertTo->currprice1", activitySkuDTO.getActivityPrice());
        } else {
            service.setCurrentPrice(service.getJdPrice());
            logger.info("FrontFassReportImRecommendDoctorServiceScript->convertTo->currprice1", service.getJdPrice());
        }
        dto.setServiceTypeId(service.getServiceTypeId());
        dto.setBusinessTypeId(service.getBusinessTypeId());
        dto.setMainSceneCode(service.getSceneCode());
        dto.setSceneCode(service.getSceneCode());
        dto.setServiceGroupId(service.getServiceGroupId());
        dto.setJdPrice(service.getJdPrice().setScale(2,BigDecimal.ROUND_HALF_UP).toString());
        String currentPrice = Objects.isNull(service.getCurrentPrice()) ? "0.00" : service.getCurrentPrice().setScale(2,BigDecimal.ROUND_HALF_UP).toString();
        dto.setCurrentPrice(currentPrice);
        dto.setSkuId(service.getSkuId());
        dto.setButtonText("去解读");

        DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(service.getServiceTypeId(), service.getBusinessTypeId());
        if(diagTypeEnum == null){
        }
        dto.setDiagTypeName(diagTypeEnum.getAlias());

        if (Objects.equals("examineMinutely", service.getSceneCode())) {
            dto.setSkuIcon("https://img11.360buyimg.com/imagetools/jfs/t1/174675/6/34312/2737/6406d8cdF5d771121/aa239db06b0b80b5.png");
            dto.setDiagTime("48小时");
            dto.setBjfzFlag(1);
            dto.setSessionRound(3);
            dto.setLabelList(get10ExamineMinutelyLabelList(service, activityMap));
            dto.setSecondaryTitle("简单解读，最多追问3轮次");
            dto.setServiceTypeName("便捷复诊");
            dto.setBusinessScene(128);
        } else if (Objects.equals("basic", service.getSceneCode())) {
            dto.setSkuIcon("https://img10.360buyimg.com/imagetools/jfs/t1/199410/26/31949/2647/6406d8ceF54417f9c/23732e65122ef9dd.png");
            Integer serviceLength = service.getServiceLength();
            if(Objects.isNull(serviceLength) || serviceLength < 300){
                dto.setDiagTime("48小时");
            } else {
                dto.setDiagTime(TimeUtil.minuteToHour(serviceLength));
            }
            dto.setLabelList(get10BasicLabelList(service, activityMap));
            dto.setSecondaryTitle("深度咨询，48小时不限次沟通");
            dto.setServiceTypeName("图文问诊");
            dto.setBusinessScene(67);
        }
        // 定向的服务提单时需要校验用户和医生有进行中的问诊单
        dto.setNeedCheckExistsOrder(true);
        return dto;
    }

    /**
     * 构造一条极速问诊服务
     * @return
     */
    private ImRecommendServiceDTO buildFastService(String diagReportType) {
        ImRecommendServiceDTO dto = new ImRecommendServiceDTO();
        dto.setServiceTypeName("极速问诊");
        dto.setSecondaryTitle("极速不用等，找其他在线医生解读报告");
        dto.setSkuIcon("https://img11.360buyimg.com/imagetools/jfs/t1/83810/11/19830/2649/6406d8cdF8ca8c418/26800c0420d52099.png");
        dto.setFrontServiceCode("customFastDiag");
        dto.setButtonText("去解读");

        if (Objects.equals("10001", diagReportType)) {
            if (Objects.equals(FrontConstant.PRODUCTION_ENV, env)) {
                dto.setSkuId(100108411496L);
            } else {
                dto.setSkuId(100108411490L);
            }
        } else if (Objects.equals("10005", diagReportType)) {
            if (Objects.equals(FrontConstant.PRODUCTION_ENV, env)) {
                dto.setSkuId(100073452289L);
            } else {
                dto.setSkuId(100073420897L);
            }
        }


        // rpc查询价格
        DoctorServiceQueryClientParam param = new DoctorServiceQueryClientParam();
        param.setSkuId(dto.getSkuId());
        DoctorServiceInfoClientDTO service = doctorSearchRpc.queryDoctorServiceBySkuId(param);
        if (!Objects.equals(service.getOnSellStatus(), Integer.valueOf(8))) {
            // 服务未上架，返回空
            return null;
        }
        String currentPrice = Objects.nonNull(service) && Objects.isNull(service.getJdPrice()) ? "0.00" : service.getJdPrice().setScale(2,BigDecimal.ROUND_HALF_UP).toString();
        dto.setCurrentPrice(currentPrice);
        dto.setJdPrice(currentPrice);
        dto.setDiagTime("30分钟");
//        dto.setServiceTypeId(1);
//        dto.setBusinessTypeId(3);
//        dto.setSceneCode("basic");
        if (Objects.equals("10001", diagReportType)) {
            dto.setBusinessScene(605);
        } else if (Objects.equals("10005", diagReportType)) {
            dto.setBusinessScene(688);
        }
        // 定向的服务提单时不需要校验用户和医生有进行中的问诊单
        dto.setNeedCheckExistsOrder(false);
        return dto;
    }

    /**
     * 获取便捷复诊服务的labelList
     * @param service
     * @param activityMap
     * @return
     */
    private List<Map> get10ExamineMinutelyLabelList(DoctorServiceInfoClientDTO service, Map<String, ActivitySkuDTO> activityMap) {
        ActivitySkuDTO activitySkuDTO = activityMap.get(service.getDoctorId() + "-" + service.getSkuId());
        Map map = new HashMap();
        map.put("labelCode", "visitExclusive");
        map.put("labelText", "复诊专享");
        List<Map> labelList = new ArrayList<>();
        labelList.add(map);

        if (!freeClinic(activitySkuDTO, service.getJdPrice())) {
            return labelList;
        } else {
            Map map2 = new HashMap();
            map2.put("labelCode", "freeClinic");
            map2.put("labelText", "义诊");
            labelList.add(map);
            return labelList;
        }

    }

    /**
     * 获取普通极速图文服务的labelList
     * @param service
     * @param activityMap
     * @return
     */
    private List<Map> get10BasicLabelList(DoctorServiceInfoClientDTO service, Map<String, ActivitySkuDTO> activityMap) {
        ActivitySkuDTO activitySkuDTO = activityMap.get(service.getDoctorId() + "-" + service.getSkuId());
        if (!freeClinic(activitySkuDTO, service.getJdPrice())) {
            return Collections.emptyList();
        } else {
            Map map = new HashMap();
            map.put("labelCode", "freeClinic");
            map.put("labelText", "义诊");
            List<Map> labelList = new ArrayList<>();
            labelList.add(map);
            return labelList;
        }
    }

    /**
     * 判断义诊活动是否应该被使用
     * @param activitySkuDTO
     * @param jdPrice
     * @return
     */
    private boolean freeClinic(ActivitySkuDTO activitySkuDTO, BigDecimal jdPrice) {
        // 义诊价格小于京东价 && 义诊剩余次数大于0
        boolean b = Objects.nonNull(activitySkuDTO) && Objects.isNull(activitySkuDTO.getActivityPrice())
                && activitySkuDTO.getActivityPrice().compareTo(jdPrice) < 0
                && Objects.nonNull(activitySkuDTO.getRemainingNum()) && activitySkuDTO.getRemainingNum() > 0;
        //
//        boolean c = Objects.nonNull(activitySkuDTO.getRemainingNum()) || activitySkuDTO.getRemainingNum() > 0;
        return b;
    }

    /**
     * 处理服务列表外层的文案
     * @param imRecommendDoctorService
     */
    private void buildOuterText(ImRecommendDoctorServiceDTO imRecommendDoctorService) {
        imRecommendDoctorService.getExtendMap().put("title", "报告解读服务推荐");
//        imRecommendDoctorService.getExtendMap().put("subTitle", "您可直接购买以下服务和医生进行报告解读");
    }
}
