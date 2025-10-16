package com.jd.newnethp.diag.front.center.service.script.submitordercard;

import com.alibaba.fastjson.JSONObject;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.CardServiceDescDTO;
import com.jd.newnethp.diag.front.center.common.domain.CardServiceDescDetailDTO;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuAndCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * @className: SubmitOrderCardDoctorDetailScript
 * @description: 预问诊服务卡片
 * @author: guoyi11
 * @date: 2023/10/16
 **/
public class FrontFassSubmitOrderCardDoctorDetailScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Resource
    private DoctorDetailAsyncService doctorDetailAsyncService;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        logger.info("SubmitOrderCardDoctorDetailScript->run->binding={}", JSONObject.toJSONString(binding));
        //check
        if (null == binding || null == binding.getVariable("scene") || null == binding.getVariable("tenantType") ||
            null == binding.getVariable("skuId") || null == binding.getVariable("doctorId") ) {
            logger.info("SubmitOrderCardDoctorDetailScript->run param error");
            return null;
        }
        Map<String,Object> retmap = new HashMap<>();

        Long skuId = Long.valueOf((String)binding.getVariable("skuId"));
        String tenantType = (String) binding.getVariable("tenantType");
        Long doctorId =  Long.valueOf((String)binding.getVariable("doctorId"));
        String scene = (String) binding.getVariable("scene");
        String pin = (String) binding.getVariable("pin");
        //反参
        SkuAndCouponResultDTO skuAndCouponResultDTO = new SkuAndCouponResultDTO();
        String skuAndCouponResultDTOStr = (String)binding.getVariable("skuAndCouponResultDTO");
        if (StringUtil.isNotBlank(skuAndCouponResultDTOStr)) {
            skuAndCouponResultDTO = JSONObject.parseObject(skuAndCouponResultDTOStr, SkuAndCouponResultDTO.class);
        }
        //场景和科室 ——》详细服务说明
        Map<String, Object> cardExtendInfo = skuAndCouponResultDTO.getCardExtendInfo();
        if (null == cardExtendInfo) {
            cardExtendInfo = new HashMap<>();
        }

        //试金石，封装A，B 组， pin
//        PageTouchstoneResult pageTouchstoneResult  = grayscaleResult(pin,cardExtendInfo);
//        if (pageTouchstoneResult == null || pageTouchstoneResult.getGrayscaleResultInt() == 0) {
//            retmap.put("skuAndCouponResultDTO",skuAndCouponResultDTO);
//            retmap.put("businessTouchstoneResult", pageTouchstoneResult);
//            return retmap;
//        }
//        Integer ab = pageTouchstoneResult.getGrayscaleResultInt();

        //查询医生信息
        QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setDoctorId(doctorId);
        queryDoctorDetailParam.setPin(pin);
        queryDoctorDetailParam.setTenantId(tenantType);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = getDoctorInfoDetailClientDTO(queryDoctorDetailParam);
        //实验
//        if (ab == 1 || ab == 3) {
//            //服务信息
//            setCardServiceDesc(cardExtendInfo,scene,doctorInfoDetailClientDTO,"A");
//            //医生信息
//            DoctorDetailConfigDTO doctorDetailConfigDTO = getDoctorDetailData(queryDoctorDetailParam,doctorInfoDetailClientDTO);
//            cardExtendInfo.put("doctorDetailConfigDTO", doctorDetailConfigDTO);
//            cardExtendInfo.put("testAB", "A");
//        }else if(ab == 2 || ab == 4) {
            //服务信息
            setCardServiceDesc(cardExtendInfo,scene,doctorInfoDetailClientDTO,"B");
//            cardExtendInfo.put("testAB", "B");
//        }else {
//            cardExtendInfo.put("testAB", "base");
//        }
        logger.info("SubmitOrderCardDoctorDetailScript->run ->result={}",JSONObject.toJSONString(skuAndCouponResultDTO));
        retmap.put("cardExtendInfo",cardExtendInfo);
//        retmap.put("businessTouchstoneResult", pageTouchstoneResult);
        return retmap;
    }

    private PageTouchstoneResult grayscaleResult(String pin,Map<String, Object> cardExtendInfo) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(GrayscaleConstants.PRE_DIAG_COLLECT_AND_CARD_AB);
        pageABTestDTO.setPin(pin);
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
        if (null == pageTouchstoneResult) {
            return null;
        }
        logger.info("SubmitOrderCardDoctorDetailScript->grayscaleResult={}",JSONObject.toJSONString(pageTouchstoneResult));
        cardExtendInfo.put("pageTouchstoneResult", pageTouchstoneResult);
        return pageTouchstoneResult;
    }

    /**
     * 服务详情描述
     * @param cardExtendInfo
     * @param scene
     */
    public void setCardServiceDesc(Map<String, Object> cardExtendInfo,String scene,DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, String type) {
        logger.info("SubmitOrderCardDoctorDetailScript-setCardServiceDesc type={}", type);
//        CardServiceDescDTO cardServiceDescConfig = duccUtil.getObjectConfig(DuccResource.YUN_YING_CONFIG,
//                DuccConstant.PRE_DIAG_CARD_SERVICE_DETAIL_CONFIG+"_"+type, CardServiceDescDTO.class,null);
        CardServiceDescDTO cardServiceDescConfig = getConfigByType(type) == null? null :JsonUtil.parseObject(getConfigByType(type),
                CardServiceDescDTO.class);

        if (null == cardServiceDescConfig) {
            return;
        }
        logger.info("SubmitOrderCardDoctorDetailScript-setCardServiceDesc-cardServiceDescConfig={}",
                JSONObject.toJSONString(cardServiceDescConfig));

        Map<String, Object> cardServiceDescMap = new HashMap<>();

        List<CardServiceDescDetailDTO> detail = cardServiceDescConfig.getDetail();
        if (CollectionUtil.isEmpty(detail)) {
            return;
        }
        CardServiceDescDetailDTO resultConfig = null;
        for (CardServiceDescDetailDTO detailConfig: detail
             ) {
            if (!scene.equals(String.valueOf(detailConfig.getScene()))) {
                continue;
            }
            if ((CollectionUtil.isNotEmpty(detailConfig.getIncludeDepart()) &&
                    detailConfig.getIncludeDepart().contains(String.valueOf(doctorInfoDetailClientDTO.getSecondDepartId()))) ||
                    (CollectionUtil.isNotEmpty(detailConfig.getExcludeDepart()) &&
                            !detailConfig.getExcludeDepart().contains(String.valueOf(doctorInfoDetailClientDTO.getSecondDepartId()))) || (
                    CollectionUtil.isNotEmpty(detailConfig.getIncludeDepart()) && detailConfig.getIncludeDepart().contains("all"))
                    ) {
                resultConfig = detailConfig;
                break;
            }
        }
        if (null == resultConfig) {
            //默认配置
            CardServiceDescDetailDTO detailConfig = detail.stream().filter(e -> -999999 == e.getScene()).findFirst().orElse(null);
            if(null == detailConfig) {
                return;
            }
            resultConfig = detailConfig;
        }
        cardServiceDescMap.put("title", cardServiceDescConfig.getTitle());
        cardServiceDescMap.put("text",resultConfig.getText());
        cardServiceDescMap.put("url",resultConfig.getUrl());
        cardServiceDescMap.put("icon","https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png");
        cardServiceDescMap.put("desc",resultConfig.getDesc());
        logger.info("SubmitOrderCardDoctorDetailScript-setCardServiceDesc-cardServiceDescMap={}", JSONObject.toJSONString(cardServiceDescMap));
        cardExtendInfo.put("cardServiceDesc",cardServiceDescMap);
    }

    /**
     * 查询医生
     * @param queryDoctorDetailParam
     * @return
     */
    private DoctorInfoDetailClientDTO getDoctorInfoDetailClientDTO (QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        return doctorInfoDetailClientDTO;
    }

    /**
     * 获取医生信息
     * @return
     */
    public DoctorDetailConfigDTO getDoctorDetailData(QueryDoctorDetailParam queryDoctorDetailParam, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO) {
        /**
         * 1、读取ducc配置
         * 2、遍历ducc配置模块，异步调用各个模块并组装数据
         * 3、调用其它服务
         */
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            return doctorDetailResponse;
        }
        DoctorDetailModuleDTO doctorDetailConfigModule = initModule(queryDoctorDetailParam, doctorInfoDetailClientDTO);
        if(CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())){
            logger.error("SubmitOrderCardDoctorDetailScript-医生详情模块配置信息有误!doctorDetailConfigModule val={}", JSON.toJSONString(doctorDetailConfigModule));
            return doctorDetailResponse;
        }
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        logger.info("SubmitOrderCardDoctorDetailScript->getDoctorDetailData->moduleList={}", JSON.toJSONString(moduleList));
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        for (Future<Boolean> future : futures) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("SubmitOrderCardDoctorDetailScript -> getDoctorDetailData --> future.get", e);
            }
        }
        logger.info("SubmitOrderCardDoctorDetailScript->getDoctorDetailData->before->doctorDetailResponse={}", JsonUtil.toJSONString(doctorDetailResponse));

        // 填充数据后数据处理组件
        return doctorDetailResponse;
    }

    /**
     * 查询参数转换
     *
     * @param queryDoctorDetailParam 前端查询入参
     * @return 主数据接口查询入参
     */
    private DoctorDetailClientParam covertParam(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        BeanUtil.copyProperties(queryDoctorDetailParam, doctorDetailClientParam);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        if (StringUtil.isEmpty(queryDoctorDetailParam.getTenantId())) {
            doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        }
        return doctorDetailClientParam;
    }

    /**
     * 初始化组件，支持租户化
     * @param queryDoctorDetailParam
     * @param doctorInfoDetailClientDTO
     * @return
     */
    private DoctorDetailModuleDTO initModule(QueryDoctorDetailParam queryDoctorDetailParam,DoctorInfoDetailClientDTO doctorInfoDetailClientDTO) {
        DoctorDetailModuleDTO moduleDTO = initModule(DuccConstant.PRE_DIAG_CARD_DOCTOR_DETAIL_CONFIG);
        //多租户, 默认使用公域配置
        List<String> tenantIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_INTERFACE_SUPPORT_TENANT_TYPE_LIST, String.class);
        if (StringUtil.isNotBlank(doctorInfoDetailClientDTO.getTenantId()) && tenantIds.contains(doctorInfoDetailClientDTO.getTenantId())) {
            DoctorDetailModuleDTO temp = initModule(DuccConstant.PRE_DIAG_CARD_DOCTOR_DETAIL_CONFIG + "_" + doctorInfoDetailClientDTO.getTenantId());
            if (null != temp.getDoctorModuleList()) {
                logger.info("SubmitOrderCardDoctorDetailScript-initModule-key={}, value={}", DuccConstant.PRE_DIAG_CARD_DOCTOR_DETAIL_CONFIG + "_" + doctorInfoDetailClientDTO.getTenantId(), temp);
                moduleDTO = temp;
            }
        }
        //医生主页多场景模式
        if (StringUtil.isNotBlank(queryDoctorDetailParam.getDoctorDetailScence())) {
            String s = DuccConstant.PRE_DIAG_CARD_DOCTOR_DETAIL_CONFIG + "_" + doctorInfoDetailClientDTO.getTenantId() + "_" + queryDoctorDetailParam.getDoctorDetailScence();
            DoctorDetailModuleDTO temp = initModule(s);
            if (null != temp.getDoctorModuleList()) {
                logger.info("SubmitOrderCardDoctorDetailScript-initModule-key={}, value={}", s, temp);
                moduleDTO = temp;
            }
        }
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    /**
     * 根据配置获取组件模块
     *
     * @param configKey ducc配置key
     * @return
     */
    private DoctorDetailModuleDTO initModule(String configKey) {
        DoctorDetailModuleDTO moduleDTO = new DoctorDetailModuleDTO();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, configKey, "");
        logger.info("SubmitOrderCardDoctorDetailScript.initModule|stringConfig val={}", stringConfig);
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                logger.info("SubmitOrderCardDoctorDetailScript.initModule|configMap val={}", JsonUtil.toJSONString(configMap));
                moduleDTO.setDoctorDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.DETAIL_SERVICE_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        logger.error("SubmitOrderCardDoctorDetailScript，floor值为空，出现异常需要处理");
                        logger.info("SubmitOrderCardDoctorDetailScript，floorConfig val={}", JSON.toJSONString(floorConfig));
                    }
                    moduleDTO.setDoctorModuleList(floorConfig);
                    if (Objects.nonNull(configMap.get(DuccConstant.AFTER_BUILD))) {
                        List<String> afterComponentConfig = (List<String>) configMap.get(DuccConstant.AFTER_BUILD);
                        moduleDTO.setDoctorAfterComponentList(afterComponentConfig);
                    }
                }
            } catch (Exception ex) {
                logger.error("SubmitOrderCardDoctorDetailScript，initModule error", ex);
            }
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            moduleDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        logger.info("SubmitOrderCardDoctorDetailScript->initModule->moduleDTO={}", JsonUtil.toJSONString(moduleDTO));
        return moduleDTO;
    }


    /**
     * 获取服务信息配置
     * @param type
     * @return
     */
    private String getConfigByType (String type) {
//        if ("A".equals(type)) {
//            return "{\"title\":\"A组\",\"detail\":[{\"scene\":-999999,\"includeDepart\":[],\"excludeDepart\":[],\"text\":[\"请提交详细的病情信息和检查资料\"],\"url\":\"\",\"desc\":\"默认\"},{\"scene\":65,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12080015?source=proxy\",\"desc\":\"65-义诊图文精神科\"},{\"scene\":65,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问5次/10次\"],\"url\":\"https://cont.jd.com/content/12080015?source=proxy\",\"desc\":\"65-义诊图文非精神科\"},{\"scene\":67,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-精神科\"},{\"scene\":67,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内不限次追问\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-非精神科\"},{\"scene\":127,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-精神科\"},{\"scene\":127,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问5次\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-非精神科\"},{\"scene\":128,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079738?source=proxy\",\"desc\":\"128-便捷复诊-精神科\"},{\"scene\":128,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问3次\"],\"url\":\"https://cont.jd.com/content/12079738?source=proxy\",\"desc\":\"128-便捷复诊-非精神科\"},{\"scene\":318,\"includeDepart\":[\"all\"],\"excludeDepart\":[],\"text\":[\"48小时/30分钟内不限次沟通\"],\"url\":\"https://cont.jd.com/content/12080014?source=proxy\",\"desc\":\"318-非医定向图文-非精神科\"}]}";
//        }else if ("B".equals(type)) {
        return "{\"title\":\"B组\",\"detail\":[{\"scene\":-999999,\"includeDepart\":[],\"excludeDepart\":[],\"text\":[\"请提交详细的病情信息和检查资料\",\"医生休息时间会尽快回复，请耐心等待医生接诊\"],\"url\":\"\",\"desc\":\"默认\"},{\"scene\":65,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内追问5次/10次\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12080015?source=proxy\",\"desc\":\"65-义诊图文精神科\"},{\"scene\":65,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问5次/10次\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12080015?source=proxy\",\"desc\":\"65-义诊图文非精神科\"},{\"scene\":67,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内不限次追问\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-精神科\"},{\"scene\":67,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内不限次追问\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-非精神科\"},{\"scene\":812,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内不限次追问\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-精神科\"},{\"scene\":812,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内不限次追问\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12079736?source=proxy\",\"desc\":\"67-医生活动图文问诊-非精神科\"},{\"scene\":127,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问5次\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-精神科\"},{\"scene\":127,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内追问5次\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-非精神科\"},{\"scene\":813,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问5次\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-精神科\"},{\"scene\":813,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内追问5次\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079737?source=proxy\",\"desc\":\"127-限次图文5回合-非精神科\"},{\"scene\":128,\"includeDepart\":[\"7300087\"],\"excludeDepart\":[],\"text\":[\"医生接诊后，您可在48小时内追问3次\",\"精神科开药需提供本人线下就诊资料\"],\"url\":\"https://cont.jd.com/content/12079738?source=proxy\",\"desc\":\"128-便捷复诊-精神科\"},{\"scene\":128,\"includeDepart\":[],\"excludeDepart\":[\"7300087\"],\"text\":[\"医生接诊后，您可在48小时内追问3次\",\"请提交详细的病情信息和检查资料\"],\"url\":\"https://cont.jd.com/content/12079738?source=proxy\",\"desc\":\"128-便捷复诊-非精神科\"},{\"scene\":318,\"includeDepart\":[\"all\"],\"excludeDepart\":[],\"text\":[\"48小时/30分钟内不限次沟通\",\"请详细描述您遇到的问题或困扰\"],\"url\":\"https://cont.jd.com/content/12080014?source=proxy\",\"desc\":\"318-非医定向图文\"}]}";
//        }else {
//            return null;
//        }
    }
}
