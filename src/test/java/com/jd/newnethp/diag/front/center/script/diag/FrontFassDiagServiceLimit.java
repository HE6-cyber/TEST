package com.jd.newnethp.diag.front.center.script.diag;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.ProbePackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.JmiDiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc;
import com.jd.newnethp.in.diag.export.probepackage.dto.ProbePackageDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitExistDiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.PatientDiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagServiceLimitParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URLEncoder;
import java.util.*;

/**
 * @author xuheng
 * @Classname FrontFassDiagServiceLimit
 * @Description 接口文档 https://joyspace.jd.com/pages/UDE2NDe9mAaIHKMJNQJO
 * @Date 2025/3/17 11:09
 */
public class FrontFassDiagServiceLimit extends SingletonScript {
    @Autowired
    private SubmitDiagLimitManagerExportRpc submitDiagLimitManagerExportRpc;
    @Autowired
    private ProbePackageExportRpc probePackageExportRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private JmiDiagInfoQueryExportRpc jmiDiagInfoQueryExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("DiagServiceLimitFass,run->binding={}", JsonUtil.toJSONString(binding));
        String pin = null;
        String tenantType = null;
        Long skuId = null;
        if (binding.hasVariable("pin") && binding.hasVariable("skuId") && binding.hasVariable("tenantType")) {
            pin = (String) binding.getVariable("pin");
            tenantType = (String) binding.getVariable("tenantType");
            skuId = (Long) binding.getVariable("skuId");
        }
        if (StringUtil.isBlank(pin) || skuId == null || skuId < 1) {
//            BusinessException businessException = BusinessException.asBusinessException(BusinessErrorCode.SUCCESS);
//            throw  businessException;
            return null;
        }
        SubmitDiagServiceLimitParam param = buildSubmitDiagServiceLimitParam(pin,skuId,tenantType);
        List<SubmitExistDiagInfoDTO> submitExistDiagInfoDTOS = submitDiagLimitManagerExportRpc.queryServiceDiagLimit(param);
        return bulidResult(submitExistDiagInfoDTOS);
    }

    /**
     * {
     *   type: 'stop', //  inDiag 是否结束进行中问诊单 ； waitPay // 有待支付
     *   title: '您和医生有进行中的服务',
     *   subTitle: '您和该医生的服务正在进行中：',
     *   service: {
     *     serviceName: '便捷复诊',
     *     endTime: '8小时后(11.08 12:34)结束',
     *     serviceUnit: '48h/3次沟通',取当前订单的时长和次数，依赖订单卜明辉，telephoneServiceLength通话时长、replyLimitNumbers总次数、diagLimitTimes问诊时长、serviceEnd私人医生结束时间,mediaStatus=2电话视频已拨打
     *     remainTimesFix: '剩余',
     *     remainTimes: '5次',
     *   },
     *   btnList: [
     *     { text: '继续使用，去查看交流记录', style: 'primary', type: 'link', jumpUrl: '' },
     *     {
     *       text: '结束当前服务，重新下单',
     *       style: 'default',
     *       type: 'confirmAgain',
     *       btnList: '同btnList',
     *     },
     *   ], // type: 'link'、' confirmAgain'、'callAPI'、'close'
     *   tips: '服务提前结束不退款哦，请谨慎操作', // 底部提示文案
     *   errTips: '服务提前结束不退款哦，请谨慎操作',
     * }
     */
    private Map bulidResult(List<SubmitExistDiagInfoDTO> submitExistDiagInfoDTOS) {
        Map result = null;
        if (CollectionUtil.isEmpty(submitExistDiagInfoDTOS)){
            return result;
//            BusinessException businessException = BusinessException.asBusinessException(BusinessErrorCode.SUCCESS);
//            throw  businessException;
        }
        //UNPAID(1,"待付款"),
        //    UN_REPLY(2, "待接诊"),
        //    REPLIED(3, "问诊中"),
        //    FINISHED(4, "已完成"),
        //    CANCELED(5,"已取消"),
        //过滤出待付款订单
        SubmitExistDiagInfoDTO waitPayDiag = submitExistDiagInfoDTOS.stream()
                .filter(dto -> PatientDiagStatusEnum.UNPAID.getStatus().equals(dto.getPatientDiagStatus()))
                .findFirst().orElse(null);
        //过滤出待接诊||进行中订单
        SubmitExistDiagInfoDTO inDiag = submitExistDiagInfoDTOS.stream()
                .filter(dto -> PatientDiagStatusEnum.UN_REPLY.getStatus().equals(dto.getPatientDiagStatus()) || PatientDiagStatusEnum.REPLIED.getStatus().equals(dto.getPatientDiagStatus()))
                .findFirst().orElse(null);
        if (waitPayDiag != null) {
            result = bulidWaitPayResult(waitPayDiag);
        }else if (inDiag != null){
            result = bulidInDiagResult(inDiag);
        }
        return result;
    }

    private Map bulidInDiagResult(SubmitExistDiagInfoDTO inDiag) {
        ServiceTypeEnum serviceTypeEnum = getServiceTypeEnum(inDiag.getDiagType() + "_" + inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene());

        String endTime = calculateEndTime(inDiag);

        String serviceUnit = buldServiceUnit(serviceTypeEnum,inDiag);

        String remainTimesFix = buldRemainTimesFix(serviceTypeEnum,inDiag);

        String remainTimes = buldRemainTimes(serviceTypeEnum,inDiag);

        String jumpUrl = "https://im.healthjd.com/im/?diagId="+inDiag.getDiagId()+"&hy_entry=HistoryInquiries_Card";
//        String s = "{\"type\":\"inDiag\",\"title\":\"您和医生有进行中的服务\",\"subtitle\":\"您和该医生的服务正在进行中：\",\"service\":{\"serviceName\":\""+serviceTypeEnum.getName()+"\",\"endTime\":\""+endTime+"\",\"serviceUnit\":\""+serviceUnit+"\",\"remainTimes\":\""+remainTimes+"\"},\"btnList\":[{\"text\":\"继续使用，去查看交流记录\",\"style\":\"primary\",\"type\":\"link\",\"jumpUrl\":\""+jumpUrl+"\"},{\"text\":\"结束当前服务，重新下单\",\"style\":\"default\",\"type\":\"confirmAgain\",\"btnList\":[{\"text\":\"确认结束，重新下单\",\"style\":\"primary\",\"type\":\"callApi\"},{\"text\":\"暂不结束\",\"style\":\"default\",\"type\":\"close\"}]}],\"tips\":\"服务提前结束不退款哦，请谨慎操作\",\"errTips\":\"服务提前结束不退款哦，请谨慎操作\"}";
        String s = "{\"type\":\"inDiag\",\"title\":\"您和医生有进行中的服务\",\"subtitle\":\"您和该医生的服务正在进行中：\",\"tips\":\"服务提前结束不退款哦，请谨慎操作\",\"errTips\":\"服务提前结束不退款哦，请谨慎操作\"}";
        String serviceStr = "{\"serviceName\":\""+serviceTypeEnum.getName()+"\",\"endTime\":\""+endTime+"\",\"serviceUnit\":\""+serviceUnit+"\",\"remainTimes\":\""+remainTimes+"\",\"remainTimesFix\":\""+remainTimesFix+"\"}";
        String btnStr = "[{\"text\":\"继续使用，去查看交流记录\",\"style\":\"primary\",\"type\":\"link\",\"jumpUrl\":\""+jumpUrl+"\"},{\"text\":\"结束当前服务，重新下单\",\"style\":\"default\",\"type\":\"confirmAgain\",\"btnList\":[{\"text\":\"确认结束\",\"style\":\"primary\",\"type\":\"callApi\",\"orderId\":"+inDiag.getDiagInfoDTO().getOrderId()+"},{\"text\":\"暂不结束\",\"style\":\"default\",\"type\":\"close\"}]}]";
        if (PatientDiagStatusEnum.UN_REPLY.getStatus().equals(inDiag.getPatientDiagStatus())){
            s = "{\"type\":\"inDiag\",\"title\":\"您和医生有进行中的服务\",\"subtitle\":\"您和该医生的服务正在进行中：\"}";
            serviceStr = "{\"serviceName\":\""+serviceTypeEnum.getName()+"\",\"endTime\":\""+endTime+"\",\"serviceUnit\":\""+serviceUnit+"\",\"remainTimes\":\""+remainTimes+"\",\"remainTimesFix\":\""+remainTimesFix+"\"}";
            btnStr = "[{\"text\":\"继续使用，去查看交流记录\",\"style\":\"primary\",\"type\":\"link\",\"jumpUrl\":\""+jumpUrl+"\"}]";
        }
        Map map = JsonUtil.parseObject(s, Map.class);
        Map service = JsonUtil.parseObject(serviceStr, Map.class);
        List<Map> btn = JsonUtil.parseArray(btnStr, Map.class);
        map.put("service",service);
        map.put("btnList",btn);
        return map;
    }

    private String calculateEndTime(SubmitExistDiagInfoDTO inDiag) {
        String endTime = "待接诊";
        if (PatientDiagStatusEnum.REPLIED.getStatus().equals(inDiag.getPatientDiagStatus())){
            endTime= "问诊中";
            Integer diagLimitTimes = inDiag.getDiagInfoDTO().getDiagLimitTimes();
            Date diagnoseStartTime = inDiag.getDiagInfoDTO().getDiagnoseStartTime();
            if (diagLimitTimes != null && diagnoseStartTime != null) {
                Date endDate = DateUtil.addMinutes(diagnoseStartTime, diagLimitTimes);
                long currentTimeMillis = System.currentTimeMillis();
                long l = endDate.getTime() - currentTimeMillis;
                if (l>24*3600*1000){
                    long hour = l / 3600 / 1000;
                    if (hour % 24 == 0) {
                        long d = hour / 24;
                        endTime = "剩余"+d+"天";
                    }else {
                        long d = hour / 24;
                        long h = hour % 24;
                        endTime = "剩余"+d+"天"+h+"小时";
                    }
                }else if (l>3600*1000){
                    long minute = l / 60 / 1000;
                    if (minute%60 == 0) {
                        long h = minute / 60;
                        endTime = "剩余"+ h + "小时";
                    } else {
                        long h = minute / 60;
                        long m = minute % 60;
                        endTime = "剩余" + h + "小时" + m + "分钟";
                    }
                }else if (l>60*1000){
                    long minute = l / 60 / 1000;
                    endTime = "剩余"+minute+"分钟";
                }else if (l>0){
                    endTime = "剩余1分钟";
                }
                if (l>0){
                    endTime = endTime + "("+DateUtil.formatDate(endDate, "MM.dd")+" "+DateUtil.formatDate(endDate, "HH:mm")+")结束";
                }
            }
        }
        return endTime;
    }

    private String buldRemainTimesFix(ServiceTypeEnum serviceTypeEnum, SubmitExistDiagInfoDTO inDiag) {
        String remainTimesFix = "";
        if (!PatientDiagStatusEnum.REPLIED.getStatus().equals(inDiag.getPatientDiagStatus())){
            return remainTimesFix;
        }
        if (Integer.valueOf(1).equals(serviceTypeEnum.getLimit())){
            remainTimesFix = "剩余";
        }
        if (Integer.valueOf(2).equals(serviceTypeEnum.getLimit())){
            remainTimesFix = "剩余";
        }
        return remainTimesFix;
    }

    private String buldRemainTimes(ServiceTypeEnum serviceTypeEnum, SubmitExistDiagInfoDTO inDiag) {
        String remainTimes = "";
        if (!PatientDiagStatusEnum.REPLIED.getStatus().equals(inDiag.getPatientDiagStatus())){
            return remainTimes;
        }

        if (Integer.valueOf(1).equals(serviceTypeEnum.getLimit())){
            remainTimes = "不限次";
        }
        if (Integer.valueOf(2).equals(serviceTypeEnum.getLimit())){
            String sid = StringUtil.isNotBlank(inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getGid()) ? inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getGid() : inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getSid();
            Pagination<ProbePackageDTO> probePackageDTOPagination = probePackageExportRpc.queryProbePackagePage(sid, inDiag.getDiagInfoDTO().getTenantType());
            int sum = 0;
            if (probePackageDTOPagination != null && CollectionUtil.isNotEmpty(probePackageDTOPagination.getData())){
                for (ProbePackageDTO datum : probePackageDTOPagination.getData()) {
                    if (datum != null && Integer.valueOf(1).equals(datum.getPackageType())){
                        sum = sum + datum.getRights();
                    }
                }
            }
            remainTimes = sum+"次";
        }
        if (Integer.valueOf(3).equals(serviceTypeEnum.getLimit())){
            Integer mediaStatus = (Integer) inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getMediaFlag().get("mediaStatus");
            if (mediaStatus != null){
                remainTimes = mediaStatus == 2 ? "已通话":"待通话";
            }
        }
        return remainTimes;
    }

    private String buldServiceUnit(ServiceTypeEnum serviceTypeEnum, SubmitExistDiagInfoDTO inDiag) {
        String serviceUnit = "";
        if (serviceTypeEnum.getUnit().equals(1)){
            serviceUnit = "48h/3次沟通";
        }
        if (serviceTypeEnum.getUnit().equals(2)){
            serviceUnit = "48h/不限次沟通";
        }
        if (serviceTypeEnum.getUnit().equals(6)){
            serviceUnit = "15分钟";
        }
        if (serviceTypeEnum.getUnit().equals(3)){
            int sum = 0;
            Integer replyLimitNumbers = inDiag.getDiagInfoDTO().getReplyLimitNumbers();
            if (replyLimitNumbers != null){
                 sum = replyLimitNumbers;
            }
            if (PatientDiagStatusEnum.REPLIED.getStatus().equals(inDiag.getPatientDiagStatus())){
                sum = 0;
                String sid = StringUtil.isNotBlank(inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getGid()) ? inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getGid() : inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getSid();
                Pagination<ProbePackageDTO> probePackageDTOPagination = probePackageExportRpc.queryProbePackagePage(sid, inDiag.getDiagInfoDTO().getTenantType());
                if (probePackageDTOPagination != null && CollectionUtil.isNotEmpty(probePackageDTOPagination.getData())){
                    for (ProbePackageDTO datum : probePackageDTOPagination.getData()) {
                        if (datum != null && Integer.valueOf(1).equals(datum.getPackageType())){
                            sum = sum + datum.getOriginRights();
                        }
                    }
                }
            }
            serviceUnit = "48h/"+sum+"次沟通";
        }
        if (serviceTypeEnum.getUnit().equals(4)){
            String sid = StringUtil.isNotBlank(inDiag.getDiagInfoDTO().getGid()) ? inDiag.getDiagInfoDTO().getGid() : inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getSid();
            Pagination<ProbePackageDTO> probePackageDTOPagination = probePackageExportRpc.queryProbePackagePage(sid, inDiag.getDiagInfoDTO().getTenantType());
            int sum = 0;
            if (probePackageDTOPagination != null && CollectionUtil.isNotEmpty(probePackageDTOPagination.getData())){
                for (ProbePackageDTO datum : probePackageDTOPagination.getData()) {
                    if (datum != null && Integer.valueOf(1).equals(datum.getPackageType())){
                        sum = sum + datum.getOriginRights();
                    }
                }
            }
            Integer diagLimitTimes = inDiag.getDiagInfoDTO().getDiagLimitTimes();
            int i = diagLimitTimes / 60;
            serviceUnit = i +"h/"+sum+"次沟通";
        }
        if (serviceTypeEnum.getUnit().equals(5)){
            Integer diagLimitTimes = inDiag.getDiagInfoDTO().getDiagLimitTimes();
            int i = diagLimitTimes / 60;
            serviceUnit = i +"h/不限次沟通";
        }
        if (serviceTypeEnum.getUnit().equals(7)){
            Integer telephoneServiceLength = inDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getTelephoneServiceLength();
            if (telephoneServiceLength != null){
                int i = telephoneServiceLength / 60;
                serviceUnit = i+"分钟";
            }
        }
        if (serviceTypeEnum.getUnit().equals(8)){
            Integer diagLimitTimes = inDiag.getDiagInfoDTO().getDiagLimitTimes();
            if (diagLimitTimes != null){
                int i = diagLimitTimes / 1440;
                serviceUnit = i+"天/不限次沟通";
            }
            String businessData = inDiag.getDiagInfoDTO().getBusinessData();
            if (StringUtil.isNotBlank(businessData)){
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject.containsKey("showValidityPeriodDay")){
                    Integer showValidityPeriodDay = (Integer) jsonObject.get("showValidityPeriodDay");
                    serviceUnit = showValidityPeriodDay+"天/不限次沟通";
                }
            }
        }


        return serviceUnit;
    }

    private Map bulidWaitPayResult(SubmitExistDiagInfoDTO waitPayDiag) {
        Integer businessScene = waitPayDiag.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene();
        String jumpUrl = jmiDiagInfoQueryExportRpc.queryOrderDetailUrl(waitPayDiag.getDiagInfoDTO().getOrderId(),"");
        String switchSceneConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_SWITCH_SCENE_LIST, "{}");
        Map<String, Set<Integer>> switchSceneConfig = JsonUtil.parseObject(switchSceneConfigStr, new TypeReference<Map<String, Set<Integer>>>() {});
        if(switchSceneConfig.get("baseScene").contains(businessScene) || businessScene > 690){
            if(switchSceneConfig.get("finalScene").contains(businessScene) || switchSceneConfig.get("finalProvider").contains(getProvider(waitPayDiag.getDiagInfoDTO())) || switchSceneConfig.get("orderType").contains(waitPayDiag.getDiagInfoDTO().getOrderType()) || businessScene > 690){
                if(jumpUrl.contains("normalOrderDetail")){
                    jumpUrl = jumpUrl.replace("normalOrderDetail","nethpOrder");
                }else if(jumpUrl.contains("familyOrderDetail")){
                    jumpUrl = jumpUrl.replace("familyOrderDetail","nethpOrder");
                }
            }else if(switchSceneConfig.get("doingScene").contains(businessScene)){
                PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
                pageUserABTestDTO.setPageName("orderDetailUserAB");
                pageUserABTestDTO.setBoolDefaultValue(false);
                pageUserABTestDTO.setExperimenter(waitPayDiag.getUserPin());
                PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
                if(userResult.getGrayscaleResultBool()){
                    String uriParam = null;
                    try{
                        uriParam = URLEncoder.encode(userResult.getBuriedStr(),"UTF-8");
                    }catch (Exception e){
                        logger.info("PageSupportOrderDetailUrlServiceImpl->uriParam error",e);
                    }
                    if(jumpUrl.contains("normalOrderDetail")){
                        jumpUrl = jumpUrl.replace("normalOrderDetail","nethpOrder") +(StringUtil.isBlank(uriParam) ? "" : "&orderDetailAbResult="+uriParam);
                    }else if(jumpUrl.contains("familyOrderDetail")){
                        jumpUrl = jumpUrl.replace("familyOrderDetail","nethpOrder")+ (StringUtil.isBlank(uriParam) ? "" : "&orderDetailAbResult="+uriParam);
                    }
                }
            }
        }
        ServiceTypeEnum serviceTypeEnum = getServiceTypeEnum(waitPayDiag.getDiagType() + "_" + businessScene);
        String s = "{\"type\":\"waitPay\",\"subtitle\":\"您当前有未支付的"+serviceTypeEnum.getName()+"，确认要继续支付吗？\",\"btnList\":[{\"text\":\"我知道了\",\"style\":\"default\",\"type\":\"close\"},{\"text\":\"继续支付\",\"style\":\"primary\",\"type\":\"link\",\"jumpUrl\":\""+jumpUrl+"\"}]}";
        Map map = JsonUtil.parseObject(s, Map.class);
        return map;
    }

    private Integer getProvider(DiagInfoDTO diagInfoDTO){
        String businessData = diagInfoDTO.getBusinessData();
        if(StringUtil.isBlank(businessData)){
            return null;
        }
        JSONObject bus = JsonUtil.parseObject(businessData);
        List<Integer> providerList = bus.getObject("rightProvider",new TypeReference<List<Integer>>(){});
        if(CollectionUtil.isEmpty(providerList)){
            return null;
        }
        return providerList.get(0);
    }

    private SubmitDiagServiceLimitParam buildSubmitDiagServiceLimitParam(String pin, Long skuId, String tenantType) {
        SubmitDiagServiceLimitParam param = new SubmitDiagServiceLimitParam();
        param.setUserPin(pin);
        param.setSkuId(skuId);
        param.setTenantType(tenantType);
        return param;
    }

    ServiceTypeEnum getServiceTypeEnum(String code){
        for (ServiceTypeEnum value : ServiceTypeEnum.values()) {
            String[] split = value.getCode().split(",");
            if (Arrays.asList(split).contains(code)){
                return value;
            }
        }
        String[] s = code.split("_");
        code = s[0];
        for (ServiceTypeEnum value : ServiceTypeEnum.values()) {
            String[] split = value.getCode().split(",");
            if (Arrays.asList(split).contains(code)){
                return value;
            }
        }
        return ServiceTypeEnum.SERVICE_8;
    }

}

enum ServiceTypeEnum {
    SERVICE_1("10000_294,10000_388", "开药门诊",1,2)
    ,SERVICE_2("10000,10037,10000_65,10000_67,10000_318,10000_359,10000_408,10000_413,10000_497,10000_509,10000_526,10037_812", "图文问诊",2,1)
    ,SERVICE_4("10013,10013_14", "专家团队",2,1)
    ,SERVICE_5("30000,30000_68,30000_319,30000_409,30000_498,30000_506", "电话问诊",7,3)
    ,SERVICE_6("20000,20000_69,20000_320,20000_369,20000_499,20000_528", "视频问诊",7,3)
    ,SERVICE_7("10001,10001_533,10001_86,10001_361,10001_285,10001_386,10001_387", "诊后报到",3,1)
    ,SERVICE_9("10000_128", "便捷复诊",3,2)
    ,SERVICE_10("10008,10030", "私人医生",8,1)
    ,SERVICE_11("10000_127,10037_813", "图文问诊",3,2)
    ,SERVICE_8("00000", "医生服务",999,999)
    ;

    /**
     * 服务码
     */
    private String code;

    /**
     * 服务名
     */
    private String name;
    /**
     * 服务单位 1=48h/3次沟通，2=48h/不限次沟通，3=48h/n次沟通,4=n h/n次沟通,5=n h/不限次沟通,6=15分钟，7=n分钟，8=n天/不限次（私人医生专用），999=不展示
     */
    private Integer unit;
    /**
     * 服务限制，1=剩余不限次，2=剩余n次，3=是否已通话,999=不展示
     */
    private Integer limit;

    /**
     * @param code
     * @param name
     */
    ServiceTypeEnum(String code, String name,Integer unit,Integer limit) {
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.limit = limit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getUnit() {
        return unit;
    }

    public void setUnit(Integer unit) {
        this.unit = unit;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }
}
