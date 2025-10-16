package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.message.frame.util.ParseParamterUtil
import org.apache.commons.lang.StringUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.util.function.Function
import java.util.stream.Collectors

/**
 * 医生列表展示服务入口
 * @author yaohongwei
 * @DATA 2023年5月10日 17:52:33
 */
public class DoctorListVegaServiceShowForScreenAIHealth extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value('${ducc-env}')
    private String env;
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {

        // 返回数据结构 Map<医生id字符串类型，Map<属性名，属性值>>
        Map<String, Map<String, Object>> result = new HashMap<>();

        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListVegaServiceShowForScreenAIHealth script doctorListItemDtos = {}", JsonUtil.toJSONString(doctorListItemDtos));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return result;
        }

        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListVegaServiceShowForScreenAIHealth script doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }

        List<DoctorDetailInfoDTO> doctorDetailsDTOS = null;
        if (Objects.nonNull(doctorListSearchSuppor)) {
            if (Objects.nonNull(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS))) {
                doctorDetailsDTOS = (List<DoctorDetailInfoDTO>) doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS);
                logger.info(" DoctorListVegaServiceShowForScreenAIHealth script doctorDetailsDTOS = {}", JsonUtil.toJSONString(doctorDetailsDTOS));
            }
        }

        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (Objects.nonNull(binding.getVariable("doctorInfoMap"))) {
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorListVegaServiceShowForScreenAIHealth script doctorInfoMap = {}", JsonUtil.toJSONString(doctorInfoMap));
        }

        if (CollectionUtil.isEmpty(doctorDetailsDTOS) && Objects.isNull(doctorInfoMap)) {
            return result;
        }
        // 医生列表基础信息 Map<医生id, 医生信息>
        if (Objects.isNull(doctorInfoMap)) {
            doctorInfoMap =  doctorDetailsDTOS.stream().collect(Collectors.toMap(DoctorDetailInfoDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            logger.info("DoctorListVegaServiceShowForScreenAIHealth.doctorInfoDto doctorInfoDto:{}", JsonUtil.toJSONString(doctorInfoDto));

            //新集合,放置过滤后的数据
            List<DoctorServiceInfo> filterServiceInfo = new ArrayList<>();
            if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
                continue;
            }
            // 过滤上下架，兼容老的搜索医生和新的搜索医生，老的搜索医生上架字段值为1
            List<DoctorServiceInfo> onsellList;
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(doctorListSearchSuppor.getPin(), DoctorListConfigConstants.SEARCH_AB, null, null);
            if (pageTouchstoneResult.getGrayscaleResultBool()) {
                onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 8).collect(Collectors.toList());
            } else {
                onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 1).collect(Collectors.toList());
            }
            // 过滤基础图文服和基础图文轮次服是否同时存在,如果count==2,就是2个都存在
            List<DoctorServiceInfo> imgTextServiceFilter = onsellList.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());
            if (imgTextServiceFilter.size() > 1) {
                // 如果count == 2 ,就过滤出基础图文轮次服数据
                List<DoctorServiceInfo> sessionRoundService = imgTextServiceFilter.stream()
                        .filter(doctorServiceInfo -> doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 && Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(sessionRoundService)) {
                    DoctorServiceInfo doctorServiceInfo = sessionRoundService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                    doctorServiceInfo.setServiceTypeName("图文");
                    String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "img");
                    if (StringUtils.isBlank(jumpUrl)) {
                        jumpUrl = "https://m.healthjd.com/s/preInquiry?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                    }
                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(imgTextServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = imgTextServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                doctorServiceInfo.setServiceTypeName("图文");
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "img");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/preInquiry?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }
                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShowForScreenAIHealth.filterServiceInfo 图文服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));


            List<DoctorServiceInfo> phoneServiceFilter = onsellList.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 3 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "customTime") || Objects.equals(doctorServiceInfo.getSceneCode(), "basic")))).collect(Collectors.toList());
            if (phoneServiceFilter.size() > 1) {
                // 获取价格最低的电话服务
                List<DoctorServiceInfo> lowPriceService = phoneServiceFilter.stream().sorted(Comparator.comparing(DoctorServiceInfo::getJdPrice)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(lowPriceService)) {
                    DoctorServiceInfo doctorServiceInfo = lowPriceService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"");
                    doctorServiceInfo.setServiceTypeName("电话");
                    //卫材
                    if("JD1000".equals(getTenantId(doctorListSearchSuppor))) {
                        doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                    }
                    String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "phone");
                    if (StringUtils.isBlank(jumpUrl)) {
                        jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                    }

                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(phoneServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = phoneServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"");
                doctorServiceInfo.setServiceTypeName("电话");
                //卫材
                if("JD1000".equals(getTenantId(doctorListSearchSuppor))) {
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                }
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "phone");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }

                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShowForScreenAIHealth.filterServiceInfo 电话服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            //视频服务
            List<DoctorServiceInfo> videoBasicService = onsellList.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 2 && doctorServiceInfo.getBusinessType() == 0
                            && Objects.equals(doctorServiceInfo.getSceneCode(), "basic"))).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(videoBasicService)) {
                DoctorServiceInfo doctorServiceInfo = videoBasicService.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"");
                doctorServiceInfo.setServiceTypeName("视频");
                //卫材
                if("JD1000".equals(getTenantId(doctorListSearchSuppor))) {
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                }
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "video");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/videoInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }

                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShowForScreenAIHealth.filterServiceInfo 视频服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            if (CollectionUtil.isNotEmpty(filterServiceInfo)) {
                Map<String, Object> map = new HashMap<>();
                map.put("showServiceInfo", filterServiceInfo.size() > 1 ? filterServiceInfo.subList(0, 1) : filterServiceInfo);
                logger.info("DoctorListVegaServiceShowForScreenAIHealth.filterServiceInfo doctorId:{}, map:{}",doctorListItemDto.getDoctorId(), JsonUtil.toJSONString(map));

                result.put(doctorListItemDto.getDoctorId().toString(), map);
            }

        }
        logger.info("DoctorListVegaServiceShowForScreenAIHealth.result result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 获取租户
     * @param doctorListSearchSuppor
     * @return
     */
    private String getTenantId (DoctorListSearchSupportDTO doctorListSearchSuppor) {
        // 医生信息
        if (Objects.isNull(doctorListSearchSuppor)) {
            return null;
        }
        QueryDoctorListParam doctorListParamDTO =  doctorListSearchSuppor.getQueryDoctorListParam();
        if (Objects.isNull(doctorListParamDTO)) {
            return null;
        }

        //租户
        String tenantId = doctorListParamDTO.getTenantId();
        if(StringUtils.isNotBlank(tenantId) && tenantId.contains(",")) {
            //公域租户支持私域医生查询
            tenantId = "JD8888";
        }
        if (StringUtils.isBlank(tenantId)) {
            //默认用公域跳转链接
            tenantId = "JD8888";
        }
        return tenantId;
    }

    private String getUrlByTenantId(String tenantId,DoctorDetailInfoDTO doctorInfoDto,DoctorServiceInfo doctorServiceInfo,
                                    String type) {
        String linkUrlConfig = getLinkUrlConfig();
        JSONObject jsonObject = JSONObject.parseObject(linkUrlConfig);
        JSONObject allUrl = jsonObject.getJSONObject(tenantId+"_"+env);
        if (null == allUrl) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前租户的配置，tenantId={}",tenantId);
            return null;
        }
        String url =  allUrl.getString(type);
        logger.info("getUrlByTenantId- url={}",url);
        if (StringUtils.isBlank(url)) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前环境的配置，tenantId={}，type={}",tenantId,type);
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("skuId",doctorServiceInfo.getSkuId());
        map.put("doctorId",doctorInfoDto.getDoctorId());
        map.put("serviceTypeId",doctorServiceInfo.getServiceTypeId());
        map.put("businessType",doctorServiceInfo.getBusinessType());
        map.put("doctorPin",doctorInfoDto.getDoctorPin());
        map.put("secondDepartmentId",doctorInfoDto.getSecondDepartId());
        map.put("doctorName",doctorInfoDto.getDoctorName());

        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(map));
        url = url.replaceAll("\"", "");
        logger.info("DoctorListVegaCommon-getLinkUrl-url={}",url);
        return url;

    }

    private String getLinkUrlConfig() {
        /***
         * grovvy 中doctorId=\${doctorId}
         */

        return "{\n" +
                "    \"JD8888_yfb\":{\n" +
                "        \"img\":\"https://m.healthjd.com/s/preInquiry?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\",\n" +
                "        \"phone\":\"https://m.healthjd.com/s/phoneInquiryNew?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\",\n" +
                "        \"video\":\"https://m.healthjd.com/s/videoInquiryNew?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\"\n" +
                "    },\n" +
                "    \"JD1000_yfb\":{\n" +
                "        \"img\":\"https://hospital-yf.healthjd.com/smk/inquiry/im?doctorId=\${doctorId}&businessType=\${businessType}&serviceType=\${serviceTypeId}&doctorPin=\${doctorPin}&skuId=\${skuId}&secondDepartmentId=\${secondDepartId}&name=\${doctorName}\",\n" +
                "        \"phone\":\"https://hospital-yf.healthjd.com/smk/referral/phoneinquiry?doctorId=\${doctorId}&skuId=\${skuId}\",\n" +
                "        \"video\":\"https://hospital-yf.healthjd.com/smk/referral/videoinquiry?doctorId=\${doctorId}&skuId=\${skuId}\"\n" +
                "    },\n" +
                "    \"JD8888_production\":{\n" +
                "        \"img\":\"https://m.healthjd.com/s/preInquiry?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\",\n" +
                "        \"phone\":\"https://m.healthjd.com/s/phoneInquiryNew?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\",\n" +
                "        \"video\":\"https://m.healthjd.com/s/videoInquiryNew?id=\${doctorId}&sourceId=1&skuId=\${skuId}&serviceTypeId=\${serviceTypeId}\"\n" +
                "    },\n" +
                "    \"JD1000_production\":{\n" +
                "        \"img\":\"https://hospital.healthjd.com/smk/inquiry/im?doctorId=\${doctorId}&businessType=\${businessType}&serviceType=\${serviceTypeId}&doctorPin=\${doctorPin}&skuId=\${skuId}&secondDepartmentId=\${secondDepartId}&name=\${doctorName}\",\n" +
                "        \"phone\":\"https://hospital.healthjd.com/smk/referral/phoneinquiry?doctorId=\${doctorId}&skuId=\${skuId}\",\n" +
                "        \"video\":\"https://hospital.healthjd.com/smk/referral/videoinquiry?doctorId=\${doctorId}&skuId=\${skuId}\"\n" +
                "    }\n" +
                "}";

    }

}
