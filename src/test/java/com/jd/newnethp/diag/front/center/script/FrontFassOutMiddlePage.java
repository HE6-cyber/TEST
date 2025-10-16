package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.bk.common.util.security.MD5Util;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.health.management.platform.employee.export.param.terse.ReceiveParam;
import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.health.management.platform.employee.export.service.UserServicePackageStandardExportService;
import com.jd.healthy.amos.patient.service.export.diag.domain.dto.ExternalConnectorDTO;
import com.jd.healthy.amos.patient.service.export.game.domain.dto.BaseParamDTO;
import com.jd.healthy.amos.patient.service.export.game.domain.dto.PatientGameDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.GwSecureTransportUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.rpc.ares.BeneficialExportOutRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.bositengGame.ExternalConnectorServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.Key;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * @Classname FrontFassOutMiddlePage
 * @Description 镁信、英大无感登录中间页
 * 处理镁信自动建档、镁信跳博斯腾游戏
 * https://m.healthjd.com/s/mxMiddlePage?action=playGame1&fromChannel=meixin1
 * https://outm.healthjd.com/s/mxMiddlePage?action=playGame1&fromChannel=meixin1
 * @Date 2024/3/11 4:10 下午
 * @Created by xuheng
 */
public class FrontFassOutMiddlePage extends SingletonScript {
    @Value('${ducc-env}')
    private String env;
    @Resource
    private PatientHealthFileService patientHealthFileService;
    @Resource
    private ExternalConnectorServiceExportRpc externalConnectorServiceExportRpc;
    @Resource
    private BeneficialExportOutRpc beneficialExportOutRpc;
    @Resource
    private UserServicePackageExportService userServicePackageExportService;
    @Autowired
    private UserServicePackageStandardExportService userServicePackageStandardExportService;
    @Resource
    private RightItemDiagInfoExportServiceRpc rightItemDiagInfoExportServiceRpc;
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Resource
    private JimRedisService jimRedisService;


    private static Map<String, String> appKey_map = new HashMap();

    static {
        appKey_map.put("yfb", "uXuXeBLC5MVAHhNW3qVce1RMtIuPviZ2ene5mn6SA1T8HO5XNhx4Js2humISgG4r");
        appKey_map.put("production", "RReS1MAb65uYLFpyd87ntVt6QtAFikNzybGoIwE6eiudhcaOFWCk98yo85LqCvEX");
    }

    private static Map<String, String> url_map = new HashMap();

    static {
        url_map.put("yfb", "https://cps.aiverse.cn/web-test/pages/product-factory/product-factory?");
        url_map.put("production", "https://cps.aiverse.cn/bst-ld/pages/product-factory/product-factory?");
    }

    private static Map<String, String> fromChannel_map = new HashMap();

    static {
        fromChannel_map.put("jd", "jingdong");//京东
        fromChannel_map.put("jdjk", "jingdongjiankang");//京东健康
        fromChannel_map.put("meixin", "meixin");//镁信
        fromChannel_map.put("yft", "yinfatong");//银发通
        fromChannel_map.put("jywx", "jywx");//京颐卫享
    }

    /**
     * 存储宠医不同渠道对应的私钥信息，用于解密
     */
    private static Map<String, String> PET_FROMCHANNEL_ENCRYPTKEY_MAP = new HashMap();
    static {
        //MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDXLSFjek9xvsqiNW4R25Xcj+b6u3YRwvbtBpZp7VdE49MDGbF5iOg0Q7/iUgMJOaeAnZADEeJLPe373YdSNz0N/BqG6nJTfc91MvxCSnH9tq6Jso3iNsSZcTAZ26PJIQ/5utXpekW+Lu4te0GObtsAWA0BK/+tDe8vIzxUMDcX8QIDAQAB
        PET_FROMCHANNEL_ENCRYPTKEY_MAP.put("changQiShengWu_yfb", "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBANctIWN6T3G+yqI1bhHbldyP5vq7dhHC9u0GlmntV0Tj0wMZsXmI6DRDv+JSAwk5p4CdkAMR4ks97fvdh1I3PQ38GobqclN9z3Uy/EJKcf22romyjeI2xJlxMBnbo8khD/m61el6Rb4u7i17QY5u2wBYDQEr/60N7y8jPFQwNxfxAgMBAAECgYB4RembyQoO8i4hbOwRX0Ps/SKGk7HzS57p7fy1SMy23QFdgkcJP9VLIXNn9Z9s0KUn5upQTPbIR912IuU4t1eQKymA+qxHyd66yOhjmA/vFdnkDrdutR0TWxkopbh7L05Djxu6ggW07Lt4/AXXHk454aUYS/x2+Oa669S1fjQ+gQJBAO5WtpE+XI4QfgYsV5zGRuPD5fKe8iLmWioHYL2sPmBRF5NTORcQrArbEeSse9n8wwS2KbRmzcBvy9xqsd+ciMUCQQDnHwaa+CBgdzQsLM2oyDuelJW2deqRIVUxRInwZQCbcf2fjHYl0cljajo6n3MMeP1sndSbvGihNQEV2Lmbno09AkBuhemdivSysHUweambOtsuze45R3nzsyyGpus2qcQ3OAOdvw8PYhzV3+b5Sv8YBD2PVsYaMT4iifVYXmXj0xwdAkEAxM+m0FB7QapAw11jxFa+bkwZMUc4eF3qLgovbIaV/ckUMMlr0sjStdW/wCwHzJc7N0MvyW6nqp94TSJA7EQYAQJBALpJ7JlLdxKmVJQH6OlzXgX3ccPKjlk0eomgSdPgZaSF7yDwEEsrYTT5dCGaf0r8QRDxmS/zco59+BzbjWQDQlY=");
        PET_FROMCHANNEL_ENCRYPTKEY_MAP.put("changQiShengWu_production", "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBANctIWN6T3G+yqI1bhHbldyP5vq7dhHC9u0GlmntV0Tj0wMZsXmI6DRDv+JSAwk5p4CdkAMR4ks97fvdh1I3PQ38GobqclN9z3Uy/EJKcf22romyjeI2xJlxMBnbo8khD/m61el6Rb4u7i17QY5u2wBYDQEr/60N7y8jPFQwNxfxAgMBAAECgYB4RembyQoO8i4hbOwRX0Ps/SKGk7HzS57p7fy1SMy23QFdgkcJP9VLIXNn9Z9s0KUn5upQTPbIR912IuU4t1eQKymA+qxHyd66yOhjmA/vFdnkDrdutR0TWxkopbh7L05Djxu6ggW07Lt4/AXXHk454aUYS/x2+Oa669S1fjQ+gQJBAO5WtpE+XI4QfgYsV5zGRuPD5fKe8iLmWioHYL2sPmBRF5NTORcQrArbEeSse9n8wwS2KbRmzcBvy9xqsd+ciMUCQQDnHwaa+CBgdzQsLM2oyDuelJW2deqRIVUxRInwZQCbcf2fjHYl0cljajo6n3MMeP1sndSbvGihNQEV2Lmbno09AkBuhemdivSysHUweambOtsuze45R3nzsyyGpus2qcQ3OAOdvw8PYhzV3+b5Sv8YBD2PVsYaMT4iifVYXmXj0xwdAkEAxM+m0FB7QapAw11jxFa+bkwZMUc4eF3qLgovbIaV/ckUMMlr0sjStdW/wCwHzJc7N0MvyW6nqp94TSJA7EQYAQJBALpJ7JlLdxKmVJQH6OlzXgX3ccPKjlk0eomgSdPgZaSF7yDwEEsrYTT5dCGaf0r8QRDxmS/zco59+BzbjWQDQlY=");
    }

    /**
     * 存储宠医不同渠道对应的服务包配置ID的映射关系
     */
    private static Map<String, Long> PET_FROMCHANNEL_SERVICEPACKAGECONFIGID_MAP = new HashMap();
    static {
        PET_FROMCHANNEL_SERVICEPACKAGECONFIGID_MAP.put("changQiShengWu_yfb", 174108728360961L);
        PET_FROMCHANNEL_SERVICEPACKAGECONFIGID_MAP.put("changQiShengWu_production", 175063345659947L);
    }

    private static String ENCODE_RULES_KEY = "JDH_AMOS_PATIENT";
    private static String ENCODE_RULES_KEY_yixuejie = "e928bed365d511ef";
    /**
     * 会话列表
     */
    static InvokeMeta patientImPageGatewayExportJsf = new InvokeMeta();
    static {
        patientImPageGatewayExportJsf.setAlias("yanfa03_online");
        patientImPageGatewayExportJsf.setTimeout(500);
        patientImPageGatewayExportJsf.setToken("12345666");
        patientImPageGatewayExportJsf.setInterfaceId("com.jd.newnethp.in.diag.export.impage.PatientImPageGatewayExport");
    }
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassOutMiddlePage.run={}", JsonUtil.toJSONString(binding));
        String pin = null;
        if (binding.hasVariable("pin")) {
            pin = (String) binding.getVariable("pin");
        }
        if (StringUtil.isEmpty(pin)) {
            throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
        }
        String url = null;
        if (binding.hasVariable("url")) {
            url = (String) binding.getVariable("url");
        }
        Map<String, Object> result = Maps.newHashMap();


        Map<String, String> paramsForUrl = HttpUtil.getParamsForUrl(url);
        logger.info("FrontFassOutMiddlePage.run,paramsForUrl={}", JsonUtil.toJSONString(paramsForUrl));
        if (!paramsForUrl.containsKey("action")) {
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "服务繁忙，请重试！";
                }
            };

            throw BusinessException.asBusinessException(errorCode);
        }
//        if ("playGame".equals(paramsForUrl.get("action"))) {
//            //跳博斯腾游戏
//            result = playBstGame(pin, paramsForUrl);
//        }
//        if ("autoCreatePatient".equals(paramsForUrl.get("action"))) {
//            //自动建档跳预问诊
//            result = autoCreatePatientToDiag(pin, paramsForUrl);
//
//        }
//        if ("yixuejie".equals(paramsForUrl.get("action"))) {
//            //自动建档跳预问诊
//            result = goYixuejie(pin);
//
//        }
//        if ("petDiag".equals(paramsForUrl.get("action"))) {
//            //问诊
//            result = goPetDiag(pin,paramsForUrl);
//
//        }
        switch (String.valueOf(paramsForUrl.get("action"))) {
            case "playGame":
                //跳博斯腾游戏
                result = playBstGame(pin, paramsForUrl);
                break;
            case "autoCreatePatient":
                //自动建档跳预问诊
                result = autoCreatePatientToDiag(pin, paramsForUrl);
                break;
            case "yixuejie":
                //自动建档跳预问诊
                result = goYixuejie(pin);
                break;
            case "petDiag":
                //宠医问诊
                result = goPetDiag(pin,paramsForUrl);
                break;
            case "jiami":
                //数据加密
                result = jiemi(pin,paramsForUrl);;
                break;
            case "zyyQRcode":
                //中医院活动及包装二维码
                result = goZYYUrl(pin,(com.jd.newnethp.vega.actuator.jsf.JsfActuator) binding.getVariable("vega-actuator-jsf"));
                break;
            default:
                break;
        }
        return result;
    }

    /**
     * 根据pin获取跳转URL
     *
     * @param pin      用户的pin码
     * @param actuator
     * @return 包含跳转URL的Map对象
     */
    private Map<String, Object> goZYYUrl(String pin, JsfActuator actuator) {
        String url = "https://pro.m.jd.com/mall/active/3fsgFJPUDBhUpQKRGuPwEUcurx7n/index.html?babelChannel=ttt235&hy_entry=zzy_baocai";
        String[] paramTypeArr = new String[]{"java.util.Map"};
        Map param = new HashMap();
        param.put("pin",pin);
        Object[] paramArr = new Object[]{param};

        try {
            Object invokeReslut = actuator.invoke(patientImPageGatewayExportJsf,"sessionList", paramTypeArr, paramArr);
            logger.info("FrontFassOutMiddlePage.goZYYUrl,invokeReslut={}", JsonUtil.toJSONString(invokeReslut));
            JSONObject resultJson = JsonUtil.parseObject(JsonUtil.toJSONString(invokeReslut));
            List<Long> diagIds = new ArrayList<>();
            if (Objects.equals(resultJson.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && resultJson.containsKey("data")){
                List<SessionInfo> data = JsonUtil.parseArray(resultJson.getString("data"), SessionInfo.class);
                List<SessionInfo> top10 = data.stream().limit(10).collect(Collectors.toList());
                diagIds = top10.stream()
                        .map(session -> {
                            if (session.getExtData() == null){
                                return null;
                            }
                            String diagIdStr = session.getExtData().getDiagId();
                            try {
                                return Long.valueOf(diagIdStr);
                            } catch (NumberFormatException e) {
                                // 可选：日志输出
                                logger.error("FrontFassOutMiddlePage.goZYYUrl,diagIdStr={},e={}", diagIdStr, e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
            }
            if (CollectionUtil.isNotEmpty(diagIds)){
                List<Map<String, Object>> maps = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
                List<Map<String, Object>> diagOK = null;
                if (CollectionUtils.isNotEmpty(maps)) {
                    diagOK = maps.stream().filter(item -> Objects.nonNull(item)
                            && Arrays.asList(13).contains((Integer) item.get("receptionFirstDepartmentCode" +
                            ""))
                    ).collect(Collectors.toList());
                }
                if (CollectionUtil.isNotEmpty(diagOK)){
                    url = "https://m.healthjd.com/s/my/inquiry?hy_entry=zzylb_baocai";
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassOutMiddlePage.goZYYUrl,e=", e);
        }
        Map<String, Object> result = Maps.newHashMap();
        result.put("skipUrl", url);
        return result;
    }

    /**
     * 解密并生成跳转链接。
     * @param pin 用户标识
     * @param paramsForUrl 请求参数
     * @return 包含跳转链接的 Map 对象
     */
    private Map<String, Object> jiemi(String pin, Map<String, String> paramsForUrl) {
        if (!env.equals("yfb") && !Arrays.asList("jd_42d3de6914536").contains(pin)){
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "生产禁用，联系xuheng21";
                }
            };
            throw BusinessException.asBusinessException(errorCode);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("channelOrderId", paramsForUrl.containsKey("channelOrderId")?paramsForUrl.get("channelOrderId"):UUID.randomUUID());
        jsonObject.put("channelUserId", paramsForUrl.containsKey("channelUserId")?paramsForUrl.get("channelUserId"):UUID.randomUUID());
        jsonObject.put("channel", paramsForUrl.containsKey("channel")?paramsForUrl.get("channel"):"changQiShengWu");
        jsonObject.put("expiry", System.currentTimeMillis());
        byte[] encrypted = new byte[0];
        try {
            encrypted = RsaUtil.encryptByPublicKey(JsonUtil.toJSONString(jsonObject).getBytes(), "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDXLSFjek9xvsqiNW4R25Xcj+b6u3YRwvbtBpZp7VdE49MDGbF5iOg0Q7/iUgMJOaeAnZADEeJLPe373YdSNz0N/BqG6nJTfc91MvxCSnH9tq6Jso3iNsSZcTAZ26PJIQ/5utXpekW+Lu4te0GObtsAWA0BK/+tDe8vIzxUMDcX8QIDAQAB");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String s = EncodeUtil.encodeBase64(encrypted);
        String encode = URLEncoder.encode(s);
        String s1 = "https://m.healthjd.com/s/mxMiddlePage?action=petDiag&fromChannel=changQiShengWu&channelInfo=" + encode;
        logger.info("FrontFassOutMiddlePage.run,jiemi={}", s1);
        Map<String, Object> result = Maps.newHashMap();
        result.put("skipUrl", s1);
        return result;
    }

    /**
     * 根据pin和paramsForUrl获取宠去问诊url
     * @param pin 用户标识
     * @param paramsForUrl 请求参数
     * @return 宠物诊断信息
     */
    private Map<String, Object> goPetDiag(String pin, Map<String, String> paramsForUrl) {
//        if (!env.equals("yfb") && !Arrays.asList("jd_42d3de6914536","jd_71016da8d4de3","hyonline606","309164368").contains(pin)){
//            ErrorCode errorCode = new ErrorCode() {
//                @Override
//                public String getCode() {
//                    return "9999";
//                }
//
//                @Override
//                public String getDescription() {
//                    return "生产验证中，"+pin+"禁用，联系xuheng21";
//                }
//            };
//            throw BusinessException.asBusinessException(errorCode);
//        }
        Map<String, Object> result = Maps.newHashMap();
        String channelInfo = paramsForUrl.get("channelInfo");
        String fromChannel = paramsForUrl.get("fromChannel");
        String channelInfoStr = null;
        if (StringUtil.isNotBlank(channelInfo)) {
            try {
                String decode = URLDecoder.decode(channelInfo);
                byte[] decData = RsaUtil.decryptByPrivateKey(EncodeUtil.decodeBase64(decode), PET_FROMCHANNEL_ENCRYPTKEY_MAP.get(fromChannel+"_"+env));
                channelInfoStr = new String(decData, UTF_8);
            } catch (Exception e) {
                logger.error("FrontFassOutMiddlePage.goPetDiag.run,error", e);
            }
        }
        logger.info("FrontFassOutMiddlePage.goPetDiag.run,channelInfoStr={}", channelInfoStr);
        if (StringUtil.isBlank(channelInfoStr)) {
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "加密信息错误，请返回重试";
                }
            };
            throw BusinessException.asBusinessException(errorCode);
        }
        JSONObject jsonObject = JsonUtil.parseObject(channelInfoStr);
        String channelOrderId = jsonObject.getString("channelOrderId");
        String channelUserId = jsonObject.getString("channelUserId");
        String channel = jsonObject.getString("channel");
        Long expiry = jsonObject.getLong("expiry");
        long time = DateUtil.addMinutes(new Date(), -5).getTime();
        if (expiry == null || time > expiry){
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "加密信息过期，请返回重试";
                }
            };
            throw BusinessException.asBusinessException(errorCode);
        }
        DiagInfoDTO diagInfoDTO = null;
        Long servicePackageId = null;
        if (fromChannel.equals(channel)
                && PET_FROMCHANNEL_ENCRYPTKEY_MAP.containsKey(fromChannel+"_"+env)
                && PET_FROMCHANNEL_SERVICEPACKAGECONFIGID_MAP.containsKey(fromChannel+"_"+env)) {
            try {
                //pin+报告id有进行中订单

                Long servicePackageConfigId = PET_FROMCHANNEL_SERVICEPACKAGECONFIGID_MAP.get(fromChannel + "_" + env);
                //pin+报告id检查权益  畅启服务包
                ReceiveParam param = new ReceiveParam();
                param.setUserPin(pin);
                param.setBusinessFlag(8);//与配置服务包关联
                param.setProvider(404);//站外-宠医问诊
                param.setServicePackageConfigId(servicePackageConfigId);
                Map outParamMap = new HashMap<>();
                outParamMap.put("channelOrderId", channelOrderId);
                outParamMap.put("channelUserId", channelUserId);
                outParamMap.put("channel", channel);

                param.setExtMap(outParamMap);

                JsfResult<List<UserServicePackageStandardDTO>> listJsfResult = userServicePackageExportService.queryServicePackageByConfigId(pin, Arrays.asList(servicePackageConfigId));
                List<UserServicePackageStandardDTO> data = listJsfResult.getData();
                for (UserServicePackageStandardDTO datum : data) {
                    if (!Integer.valueOf(1).equals(datum.getYn())){
                        continue;
                    }
                    String extendsInfo = datum.getExtendsInfo();
                    JSONObject jsonObject1 = JsonUtil.parseObject(extendsInfo);
                    if (!jsonObject1.containsKey("outParamMap")){
                        continue;
                    }
                    JSONObject outParamMap1 = jsonObject1.getObject("outParamMap", JSONObject.class);
                    String datum_channel = outParamMap1.getString("channel");
                    String datum_channelOrderId = outParamMap1.getString("channelOrderId");
                    if (channel.equals(datum_channel) && channelOrderId.equals(datum_channelOrderId)){
                        Long recordId = datum.getRecordId();
                        JsfResult<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOJsfResult = userServicePackageExportService.queryServicePackageByRecordId(pin, recordId);
                        if (Integer.valueOf(1).equals(datum.getIsUseStatus()) && Integer.valueOf(1).equals(datum.getStatus())){
                            //可使用
                            servicePackageId= userServicePackageAllFieldDTOJsfResult.getData().getRecordId();
                        }
                        if (Integer.valueOf(2).equals(datum.getIsUseStatus())){
                            //已使用
                            Long businessRightItemId1 = userServicePackageAllFieldDTOJsfResult.getData().getRightItems().get(0).getBusinessUserRightItemId();
                            com.jd.health.management.platform.employee.export.dto.DiagInfoDTO diagInfoDTO1 = rightItemDiagInfoExportServiceRpc.queryLastDiagInfoByBeneficialId(pin, businessRightItemId1);
                            if (diagInfoDTO1 != null && pin.equals(diagInfoDTO1.getUserPin()) && !Integer.valueOf(2).equals(diagInfoDTO1.getDiagStatus())){
                                Long diagId = diagInfoDTO1.getDiagOrderId();
                                diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(pin, diagId);
                            }
                        }
                        if (servicePackageId != null || diagInfoDTO != null){
                            break;
                        }
                    }
                }
                //同渠道同一外部订单id，在 1 天内发一次服务包
                String key = "petDiag_channel_" + channel + "_channelOrderId_" + channelOrderId;
                String value = jimRedisService.get(key);
                if (servicePackageId == null && diagInfoDTO == null && StringUtil.isBlank(value)){
                    JsfResult<UserServicePackageDTO> userServicePackageDTOJsfResult = userServicePackageStandardExportService.standardReceive(param);
                    servicePackageId = userServicePackageDTOJsfResult.getData().getRecordId();
                    jimRedisService.setEx(key, "1", 1, TimeUnit.DAYS);;
                }
            } catch (Exception e) {
                logger.error("FrontFassOutMiddlePage.goPetDiag.run,error", e);
            }
        }
        if (servicePackageId != null) {
            result.put("skipUrl", "https://laputa.jd.com/PetPreconsult/pages/index/index?sourceId=1&pageSource=" + fromChannel + "&servicePackageId=" + servicePackageId + "&channelOrderId=" + channelOrderId+"&channelUserId=" + channelUserId);
            if ("yfb".equals(env)){
                result.put("skipUrl", "https://laputa-yf.jd.com/PetPreconsult/pages/index/index?sourceId=1&pageSource=" + fromChannel + "&servicePackageId=" + servicePackageId + "&channelOrderId=" + channelOrderId+"&channelUserId=" + channelUserId);
            }
        } else if (diagInfoDTO != null) {
            //待接诊页https://hospital.healthjd.com/pethospital/inquiry/waitpage?diagId=229556707353472&orderId=318393721108&pageSource=changQiShengWu
            result.put("skipUrl", "https://hospital.healthjd.com/pethospital/inquiry/waitpage?diagId=" + diagInfoDTO.getPlatformDiagId() + "&orderId=" + diagInfoDTO.getOrderId());
            if ("yfb".equals(env)){
                result.put("skipUrl", "https://hospital-beta01.healthjd.com/pethospital/inquiry/waitpage?diagId=" + diagInfoDTO.getPlatformDiagId() + "&orderId=" + diagInfoDTO.getOrderId());
            }
        } else {
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "信息有误，请重新进入。";
                }
            };
            throw BusinessException.asBusinessException(errorCode);
        }
        return result;
    }

    /**
     * 将用户pin加密并生成跳转到医学界的链接。
     * @param pin 用户的pin码。
     * @return 包含跳转链接的Map对象。
     */
    private Map<String, Object> goYixuejie(String pin) {
        // 创建一个新的Map对象来存储结果
        Map<String, Object> result = new HashMap<>();
        String openId = URLEncoder.encode(AESEncode(pin, ENCODE_RULES_KEY_yixuejie));
        if (StringUtil.isBlank(openId)){
            // 加密失败，则抛出业务异常
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "抱歉，请稍后重试。";
                }
            };
            throw BusinessException.asBusinessException(errorCode);
        }
        String url = "https://merch.yishengzhan.cn/jklb/#/?openId=" + openId + "&source=yft";
        result.put("skipUrl", url);
        logger.info("goYixuejie={}",url);
        return result;
    }


    /**
     * 自动创建患者信息并跳转至诊断页面
     * @param pin 用户的PIN码
     * @param paramsForUrl 请求参数，包含患者信息和来源渠道
     * @return 包含跳转URL的结果信息
     */
    private Map<String, Object> autoCreatePatientToDiag(String pin, Map<String, String> paramsForUrl) {
        Map<String, Object> result = Maps.newHashMap();
        String patientInfo = paramsForUrl.get("patientInfo");
        String fromChannel = paramsForUrl.get("fromChannel");
        String s = null;
        if (StringUtil.isNotBlank(patientInfo)) {
            try {
                String decode = URLDecoder.decode(patientInfo);
                s = aesDecrypt(decode, ENCRYPTKEY_MAP.get(env), IV_MAP.get(env));
            } catch (Exception e) {
                // 处理解密失败的情况
            }
        }
        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(s)) {
            jsonObject = JsonUtil.parseObject(s);
        }
        String outOrderId = jsonObject.getString("orderId");
        String outRightId = jsonObject.getString("rightId");
        boolean toDiag = true;
        if (fromChannel_map.containsKey(fromChannel)) {
            try {
                // 自动建档
                patientInfoDetailDTO.setUserPin(pin);
                patientInfoDetailDTO.setPatientName(jsonObject.getString("patientName"));
                patientInfoDetailDTO.setBirthday(jsonObject.getString("birthday"));
                patientInfoDetailDTO.setSex(jsonObject.getInteger("sex"));
                patientInfoDetailDTO.setPhoneCountryCode("86");
                patientInfoDetailDTO.setPhone(GwSecureTransportUtil.encryptWithRandom(jsonObject.getString("phone"), 6, "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCfLe9G0rOZUZ12GbStvam3Be4EwtkMipKTuhKqYKkEQcH8ic3gjQTyO02IOXbYAhH2ZoCb/9TcphzjUDC5clxLmj1ZMhDjKmSah/zkNnVV0R3rDCI8G/NHxHILEMbjh55W3jOn6jOTT14X0EkSt7Cw9XJ7o1VfxCeRtd0ya7++CQIDAQAB"));
                patientInfoDetailDTO.setIdCardType(jsonObject.getInteger("idCardType"));
                patientInfoDetailDTO.setIdCardNum(GwSecureTransportUtil.encryptWithRandom(jsonObject.getString("idCard"), 6, "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCfLe9G0rOZUZ12GbStvam3Be4EwtkMipKTuhKqYKkEQcH8ic3gjQTyO02IOXbYAhH2ZoCb/9TcphzjUDC5clxLmj1ZMhDjKmSah/zkNnVV0R3rDCI8G/NHxHILEMbjh55W3jOn6jOTT14X0EkSt7Cw9XJ7o1VfxCeRtd0ya7++CQIDAQAB"));
                PatientInfoDetailDTO newPatient = patientHealthFileService.upOrInsertPatientInfoV2(pin, patientInfoDetailDTO);
                if (newPatient == null || newPatient.getPatientId() == null || newPatient.getPatientId() < 0) {
                    toDiag = false;
                }
            } catch (Exception e) {
                logger.error("FrontFassOutMiddlePage.autoCreatePatientToDiag.run,error", e);
                toDiag = false;
            }
        }

        if (!StringUtil.isAnyBlank(outOrderId, outRightId) && toDiag) {
            result.put("skipUrl", "https://outm.healthjd.com/s/preInquiryNew?inquiryGuideScene=76&outOrderId=" + outOrderId + "&outRightId=" + outRightId + "&outChannel=" + fromChannel);
        } else {
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "患者信息有误，请重新进入。";
                }
            };

            throw BusinessException.asBusinessException(errorCode);
        }
        return result;
    }

    /**
     * 进行BST游戏
     *
     * @param pin          游戏PIN
     * @param paramsForUrl URL参数
     * @return 游戏结果
     * @throws BusinessException 游戏次数已耗尽时抛出业务异常
     */
    private Map<String, Object> playBstGame(String pin, Map<String, String> paramsForUrl) {
        // 创建一个新的Map对象来存储结果
        Map<String, Object> result = new HashMap<>();
        // 从URL参数中获取渠道信息和患者信息
        String fromChannel = paramsForUrl.get("fromChannel");
        String patientInfo = paramsForUrl.get("patientInfo");
        String decryptedPatientInfo = null;
        // 如果患者信息不为空，则解密患者信息
        if (StringUtil.isNotBlank(patientInfo)) {
            try {
                String decode = URLDecoder.decode(patientInfo);
                decryptedPatientInfo = aesDecrypt(decode, ENCRYPTKEY_MAP.get(env), IV_MAP.get(env));
            } catch (Exception e) {
                // 处理解密失败的情况
            }
        }
        // 解析JSON对象
        JSONObject jsonObject = StringUtil.isNotBlank(decryptedPatientInfo) ? JsonUtil.parseObject(decryptedPatientInfo) : new JSONObject();

        // 从JSON对象中获取外部订单号和权益ID
        String outOrderId = jsonObject.getString("orderId");
        String outRightId = jsonObject.getString("rightId");
        // 构建BositengGameDTO对象
        BositengGameDTO bst = buildBositengGameDTO(pin, fromChannel);
        // 初始化canPlay变量
        boolean canPlay = true;
        // 如果渠道是"meixin"，则进行用户校验
        if ("meixin".equals(fromChannel)) {
            //权益冻结用户是否可以玩游戏   @大张凯
            //{
            //			"orderNo": "内部订单号",
            //			"outOrderNo": "外部订单号",
            //			"equityCode": "权益编码",
            //			"equityOrg": "机构编码minxin_inquiry/minxin_game"
            //		}
            // 构建校验参数并进行校验
            Map<String, Object> param = new HashMap<>();
            param.put("orderNo", bst.getOrderNo());
            param.put("outOrderNo", outOrderId);
            param.put("equityCode", outRightId);
            param.put("equityOrg", fromChannel);
            Boolean query = beneficialExportOutRpc.query(param);
            canPlay = BooleanUtils.isTrue(query);
            if (!canPlay){
                // 如果无法玩游戏，则抛出业务异常
                ErrorCode errorCode = new ErrorCode() {
                    @Override
                    public String getCode() {
                        return "9999";
                    }

                    @Override
                    public String getDescription() {
                        return "抱歉，您的脑健康筛查权益次数已用完，如有问题请咨询保险客服~";
                    }
                };

                throw BusinessException.asBusinessException(errorCode);
            }
//            canPlay = true;
        }
        //// 如果可以玩游戏，则开始游戏
        if (canPlay) {
            Boolean isGameStarted = bstGameStart(bst, outOrderId, outRightId);
            canPlay = BooleanUtils.isTrue(isGameStarted);
        }
        //如果渠道不为空且在渠道映射中存在，并且可以玩游戏，则生成跳转URL
        if (StringUtil.isNotBlank(fromChannel) && StringUtil.isNotBlank(fromChannel_map.get(fromChannel)) && canPlay) {
            String uri = "clientId=" + bst.getClientId() + "&productCode=" + bst.getProductCode() + "&userId=" + bst.getUserId() + "&orderNo=" + bst.getOrderNo() + "&sign=" + bst.getSign() + "&timestamp=" + bst.getTimestamp() + "&fromChannel=" + bst.getFromChannel();
            result.put("skipUrl", url_map.get(env) + uri);
        } else {
            // 如果无法玩游戏，则抛出业务异常
            ErrorCode errorCode = new ErrorCode() {
                @Override
                public String getCode() {
                    return "9999";
                }

                @Override
                public String getDescription() {
                    return "游戏次数已耗尽";
                }
            };

            throw BusinessException.asBusinessException(errorCode);
        }
        return result;
    }

    /**
     * 构建Bositeng游戏DTO
     *
     * @param pin         用户pin
     * @param fromChannel 来源渠道
     * @return Bositeng游戏DTO
     * @throws Exception 异常
     */
    private BositengGameDTO buildBositengGameDTO(String pin, String fromChannel) {
        BositengGameDTO bst = new BositengGameDTO();
        bst.setClientId("yft");
        bst.setProductCode("G3");
        bst.setUserId(AESEncode(pin, ENCODE_RULES_KEY));
        bst.setOrderNo(System.currentTimeMillis() + "");
        bst.setTimestamp(System.nanoTime() + "");
        bst.setTenantId("C6CEN2NP");
        bst.setFromChannel(fromChannel_map.get(fromChannel));
        bst.setAppKey(appKey_map.get(env));
        StringBuilder stringBuilder = new StringBuilder(bst.getClientId());
        stringBuilder.append(bst.getAppKey()).append(bst.getProductCode())
                .append(bst.getUserId())
                .append(bst.getOrderNo())
                .append(bst.getTimestamp());
        String source = stringBuilder.toString();
        String sign = MD5Util.md5Hex(source);
        bst.setSign(sign);
        return bst;
    }

    /**
     * 开始Bositeng游戏
     *
     * @param bst        Bositeng游戏DTO
     * @param outOrderId 外部订单ID
     * @param outRightId 外部权益ID
     * @return 成功 or 失败
     */
    private Boolean bstGameStart(BositengGameDTO bst, String outOrderId, String outRightId) {
        if (bst == null) {
            return false;
        }
        /**
         *{
         *     "clientId": "bst",
         *     "data": {
         *         "apiName": "notifyG3End",
         *         "orderNo": "1710726803134",
         *         "gender": "0",
         *         "testNo": "6107c2c890314d74b1949478f76d34a9",
         *         "level": "D",
         *         "advice": "您的综合认知能力较之于同龄人而言显著偏低，需要保持警惕了。<br/><br/>记忆力在整体认知水平中尤为重要，平时多注意训练自己的远近事件回忆、细节回忆、发散联想等。不要抱有“想不起来就算了”这样的想法，尽可能通过各种方法让自己回想起那些嘴边要讲却又忘记的话，想提起却又叫不出来的名字，想做却又一下子忘记要做的事。平时您也需要适当增强有氧运动改善身体机能，多练习手指操以进一步促进大脑血液流量，多注重大脑的“日常运动”与“刻意训练”，促进大脑的活力。您可通过专业的认知训练实现有针对性的认知能力激活与提升。<br/><br/>认知能力水平是大脑健康的重要指标。不恰当的作息习惯、生活习惯、或不得当的用脑习惯，都会影响认知能力，不予以重视和改善，就会加速认知衰退，逐渐影响生活。",
         *         "testStartDate": "2024-03-18 09:58:41",
         *         "userNo": "jd_42d3de6914536",
         *         "channel": "yft",
         *         "reportUrl": "https://cps.bestcovered.com/bst-ld/packages/train/pages/assess-report/assess-report?userId=1767773382239129600&isH5=1&hiddenButton=0&channel=yft&summaryId=6107c2c890314d74b1949478f76d34a9&fromChannel=",
         *         "score": "20.00",
         *         "educationLevel": "无教育",
         *         "fromChannel": "",
         *         "age": "12",
         *         "testFinishDate": "2024-03-18 09:59:26"
         *     },
         *     "sign": "be25f026330032b9521579b6e0a317e8",
         *     "timestamp": 1710727167085
         * }
         */
        PatientGameDTO patientGameDTO = new PatientGameDTO();
        patientGameDTO.setUserNo(bst.getUserId());
        patientGameDTO.setOrderNo(bst.getOrderNo());
        patientGameDTO.setOutOrderId(outOrderId);
        patientGameDTO.setBenefitsOrderId(outRightId);

        BaseParamDTO baseParamDTO = new BaseParamDTO();
        baseParamDTO.setClientId(FrontConstant.JDOS_APP_NAME_UMP);
        baseParamDTO.setTimestamp(bst.getTimestamp());
        baseParamDTO.setTenantId(bst.getTenantId());
        baseParamDTO.setFromChannel(bst.getFromChannel());
        baseParamDTO.setData(patientGameDTO);

        ExternalConnectorDTO dto = new ExternalConnectorDTO();
        dto.setFunctionId("BOSITENG_GAME_SAVE_START");
        dto.setTenantId(bst.getTenantId());
        dto.setTraceId(MDC.get(SystemConstant.RX_LOGID));
        dto.setBody(JsonUtil.toJSONString(baseParamDTO));

        Boolean aBoolean = externalConnectorServiceExportRpc.externalConnectorApi(dto);
        return aBoolean;
    }

    class BositengGameDTO {
        /**
         * 接入方渠道代码yft
         */
        private String clientId;

        /**
         * 产品代码：TRAIN_14，SCS
         *
         * @return
         */
        private String productCode;

        /**
         * 用户唯一性标识
         *
         * @return
         */
        private String userId;

        /**
         * 订单唯一性标识
         *
         * @return
         */
        private String orderNo;

        /**
         * 签名
         *
         * @return
         */
        private String sign;
        /**
         * 当前时间的时间戳
         */
        private String timestamp;

        /**
         * 租户ID
         */
        private String tenantId;
        /**
         * 渠道
         */
        private String fromChannel;
        /**
         * appkey
         */
        private String appKey;

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getProductCode() {
            return productCode;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public String getSign() {
            return sign;
        }

        public void setSign(String sign) {
            this.sign = sign;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getTenantId() {
            return tenantId;
        }

        public void setTenantId(String tenantId) {
            this.tenantId = tenantId;
        }

        public String getFromChannel() {
            return fromChannel;
        }

        public void setFromChannel(String fromChannel) {
            this.fromChannel = fromChannel;
        }

        public String getAppKey() {
            return appKey;
        }

        public void setAppKey(String appKey) {
            this.appKey = appKey;
        }
    }

//========================================== E企康数据解密 =================================================================================
    /**
     * 加密/解密算法 / 工作模式 / 填充方式
     * Java 6支持PKCS5Padding填充方式
     * Bouncy Castle支持PKCS7Padding填充方式
     */
    public static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    /**
     * 密钥算法
     */
    private static final String KEY_ALGORITHM = "AES";
    /**
     * 秘钥KEY
     */
    private static Map<String, String> ENCRYPTKEY_MAP = new HashMap();

    static {
        ENCRYPTKEY_MAP.put("yfb", "MTUyMDg3NDg2MjY3NzUzSg==");
        ENCRYPTKEY_MAP.put("production", "MTUyMDk3NTA4NTU2ODA5Sg==");
    }

    /**
     * 初始向量IV
     */
    private static Map<String, String> IV_MAP = new HashMap();

    static {
        IV_MAP.put("yfb", "NTIwODc0ODYyNjc3NTNKRA==");
        IV_MAP.put("production", "NTIwOTc1MDg1NTY4MDlKRA==");
    }

    /**
     * E企康数据解密规则
     * AES/CBC/PKCS5Padding解密
     *
     * @return 解密后字符串
     */
    public static String aesDecrypt(String content, String encryptKey, String iv) {
        try {
            final Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            byte[] encryptKeyBytes = Base64.getDecoder().decode(encryptKey);
            byte[] ivBytes = Base64.getDecoder().decode(iv);
            final Key secretKeySpec = new SecretKeySpec(encryptKeyBytes, KEY_ALGORITHM);
            final IvParameterSpec ivParamSpec = new IvParameterSpec(ivBytes);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParamSpec);
            final byte[] result = cipher.doFinal(Base64.getDecoder().decode(content));
            return new String(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * AES/CBC/PKCS5Padding加密
     *
     * @param content 待加密内容
     * @return 加密后字符串-BASE64
     */
    public static String aesEncrypt(final String content, String encryptKey, String iv) {
        try {
            final Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            byte[] encryptKeyBytes = Base64.getDecoder().decode(encryptKey);
            byte[] ivBytes = Base64.getDecoder().decode(iv);

            final Key secretKeySpec = new SecretKeySpec(encryptKeyBytes, KEY_ALGORITHM);
            final IvParameterSpec ivParamSpec = new IvParameterSpec(ivBytes);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParamSpec);
            final byte[] result = cipher.doFinal(content.getBytes(UTF_8));
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 卫材游戏的userId加密规则
     * 对输入内容进行AES加密
     *
     * @param content     待加密的内容
     * @param encodeRules 加密规则，必须为16位
     * @return 经AES加密后的字符串
     */
    public String AESEncode(String content, String encodeRules) {
        try {
            if (StringUtil.isBlank(content)) {
                logger.info("AESUtil->AESEncode->content is null");
                return null;
            }
            // 判断Key是否为16位
            if (encodeRules.length() != 16) {
                logger.info("AESUtil->AESEncode->Key长度不是16位");
                return null;
            }
            byte[] raw = encodeRules.getBytes("utf-8");
            //5.根据字节数组生成AES密钥
            SecretKey key = new SecretKeySpec(raw, "AES");
            //6.根据指定算法AES自成密码器
            Cipher cipher = Cipher.getInstance("AES");
            //7.初始化密码器，第一个参数为加密(Encrypt_mode)或者解密解密(Decrypt_mode)操作，第二个参数为使用的KEY
            cipher.init(Cipher.ENCRYPT_MODE, key);
            //8.获取加密内容的字节数组(这里要设置为utf-8)不然内容中如果有中文和英文混合中文就会解密为乱码
            byte[] byteEncode = content.getBytes("utf-8");
            //9.根据密码器的初始化方式--加密：将数据加密
            byte[] byte_AES = cipher.doFinal(byteEncode);
            //10.将加密后的数据转换为字符串
            //这里用Base64Encoder中会找不到包
            //解决办法：
            //在项目的Build path中先移除JRE System Library，再添加库JRE System Library，重新编译后就一切正常了。
            //String AESEncode = new BASE64Encoder().encode(byte_AES);
            //11.将字符串返回
            return new org.apache.commons.codec.binary.Base64().encodeToString(byte_AES);
        } catch (Exception e) {
            logger.error("SensitiveUtil AESEncode error: ", e);
        }
        //如果有错就返加nulll
        return null;
    }

    static class SessionInfo {
        private String professionTypeName;
        private String patientName;
        private String bizType;
        private String doctorTitle;
        private boolean atMe;
        private String timeShow;
        private long lastMsgTimestamp;
        private String hospitalName;
        private String lastMsgPrefix;
        private String jumpUrl;
        private String sid;
        private String rowId;
        private String docName;
        private ExtData extData;
        private boolean noDisturb;
        private List<String> sessionPics;
        private boolean online;
        private int unreadNum;
        private String lastMsg;
        private String secondDepartName;

        public String getProfessionTypeName() {
            return professionTypeName;
        }

        public void setProfessionTypeName(String professionTypeName) {
            this.professionTypeName = professionTypeName;
        }

        public String getPatientName() {
            return patientName;
        }

        public void setPatientName(String patientName) {
            this.patientName = patientName;
        }

        public String getBizType() {
            return bizType;
        }

        public void setBizType(String bizType) {
            this.bizType = bizType;
        }

        public String getDoctorTitle() {
            return doctorTitle;
        }

        public void setDoctorTitle(String doctorTitle) {
            this.doctorTitle = doctorTitle;
        }

        public boolean isAtMe() {
            return atMe;
        }

        public void setAtMe(boolean atMe) {
            this.atMe = atMe;
        }

        public String getTimeShow() {
            return timeShow;
        }

        public void setTimeShow(String timeShow) {
            this.timeShow = timeShow;
        }

        public long getLastMsgTimestamp() {
            return lastMsgTimestamp;
        }

        public void setLastMsgTimestamp(long lastMsgTimestamp) {
            this.lastMsgTimestamp = lastMsgTimestamp;
        }

        public String getHospitalName() {
            return hospitalName;
        }

        public void setHospitalName(String hospitalName) {
            this.hospitalName = hospitalName;
        }

        public String getLastMsgPrefix() {
            return lastMsgPrefix;
        }

        public void setLastMsgPrefix(String lastMsgPrefix) {
            this.lastMsgPrefix = lastMsgPrefix;
        }

        public String getJumpUrl() {
            return jumpUrl;
        }

        public void setJumpUrl(String jumpUrl) {
            this.jumpUrl = jumpUrl;
        }

        public String getSid() {
            return sid;
        }

        public void setSid(String sid) {
            this.sid = sid;
        }

        public String getRowId() {
            return rowId;
        }

        public void setRowId(String rowId) {
            this.rowId = rowId;
        }

        public String getDocName() {
            return docName;
        }

        public void setDocName(String docName) {
            this.docName = docName;
        }

        public ExtData getExtData() {
            return extData;
        }

        public void setExtData(ExtData extData) {
            this.extData = extData;
        }

        public boolean isNoDisturb() {
            return noDisturb;
        }

        public void setNoDisturb(boolean noDisturb) {
            this.noDisturb = noDisturb;
        }

        public List<String> getSessionPics() {
            return sessionPics;
        }

        public void setSessionPics(List<String> sessionPics) {
            this.sessionPics = sessionPics;
        }

        public boolean isOnline() {
            return online;
        }

        public void setOnline(boolean online) {
            this.online = online;
        }

        public int getUnreadNum() {
            return unreadNum;
        }

        public void setUnreadNum(int unreadNum) {
            this.unreadNum = unreadNum;
        }

        public String getLastMsg() {
            return lastMsg;
        }

        public void setLastMsg(String lastMsg) {
            this.lastMsg = lastMsg;
        }

        public String getSecondDepartName() {
            return secondDepartName;
        }

        public void setSecondDepartName(String secondDepartName) {
            this.secondDepartName = secondDepartName;
        }

        static class ExtData {
            private String busType;
            private String sid;
            private String diagId;

            public String getBusType() {
                return busType;
            }

            public void setBusType(String busType) {
                this.busType = busType;
            }

            public String getSid() {
                return sid;
            }

            public void setSid(String sid) {
                this.sid = sid;
            }

            public String getDiagId() {
                return diagId;
            }

            public void setDiagId(String diagId) {
                this.diagId = diagId;
            }
        }
    }
}
