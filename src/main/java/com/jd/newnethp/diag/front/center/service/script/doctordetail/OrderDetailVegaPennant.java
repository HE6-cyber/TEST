package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.NumberTransformChineseUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.pennant.dto.PennantInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorInfoSearchExportClientRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.pennant.domain.PennantExtInfo;
import com.jd.newnethp.diag.front.center.service.rpc.gift.DonationRecordExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.gift.GiftExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorDiagParam;
import com.jd.newnethp.trade.center.identify.export.service.DoctorExport;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.gift.export.dto.DonationRecordDto;
import com.jdh.gift.export.dto.GiftDto;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 医生主页展示医生获得的锦旗
 * @author lijingyi30
 * @date 2023-07-14 15:53
 * 医生主页展示医生获得的锦旗
 */
public class OrderDetailVegaPennant extends SingletonScript {
    @Autowired
    private DoctorInfoSearchExportClientRpcImpl doctorInfoSearchExportClientRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private DoctorExport doctorExport;
    private final static Integer fictitiousType = 16;//虚拟医生类型
    private final static Integer pennantOrderType = 4;//锦旗订单查询类型
    private final static Integer orderPageSize = 5;//查询锦旗订单分页大小
    private final static List<Integer> pennantType = Arrays.asList(4107,4108,4109);//查询锦旗订单分页大小

    private final static String key = "Vega:FrontFassPennant_PennantServiceListV1";
    private List<DoctorServiceInfoClientDTO> doctorServiceList;

    @Autowired
    private DonationRecordExportRpc donationRecordExportRpc;
    @Autowired
    private GiftExportRpc giftExportRpc;

    @Override
    public Object run(Binding binding){
        logger.info("FrontFassPennant.run");
        Map<String,Object> pennant = new HashMap<>();
        if(!binding.hasVariable("originalDoctorDetail")){
            return null;
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
        logger.info("FrontFassPennant.run,doctorDetail={}",doctorDetail);
        Map<String, Object> pennantold = newPennant(doctorDetail);
        if (MapUtils.isEmpty(pennantold)){
            return null;
        }

//        try {
//            Map<String, Object> pennantnew = newPennant(doctorDetail);
//            pennantold = pennantnew;
//        } catch (Exception e) {
//            logger.error("eeeeeeeee",e);
//        }
        pennant.put("pennantInfoDTO",pennantold.get("pennantInfoDTO"));
        pennant.put("text",pennantold.get("text"));
        pennant.put("pennantNumStr", pennantold.get("pennantNumStr"));
        logger.info("FrontFassPennant.run,pennant={}",JsonUtil.toJSONString(pennant));
        return pennant;
    }

    private Map<String, Object> newPennant(DoctorInfoDetailClientDTO doctorDetail) {
        Map<String,Object> pennant = new HashMap<>();
        String doctorPin = doctorDetail.getDoctorPin();
        String tenantId = doctorDetail.getTenantId();
        if(StringUtil.isAnyBlank(doctorPin,tenantId)){
            return pennant;
        }
        if (!TenantTypeEnum.JD_JD.getCode().equals(tenantId)){
            return pennant;
        }
        Pagination<DonationRecordDto> donationRecordDtoPagination = donationRecordExportRpc.pagedByDoneePinGiftTypes(doctorPin, Arrays.asList(1,2,3,4,5,1002,1003,1004,1005,1006), Arrays.asList(1,2),1, 5);
        if (donationRecordDtoPagination == null || CollectionUtil.isEmpty(donationRecordDtoPagination.getData())){
            return pennant;
        }
        int totalCount = donationRecordDtoPagination.getTotalCount();
        Long pennantNum = Long.valueOf(totalCount);
        String pennantNumStr = NumberTransformChineseUtil.int2chineseNumW(pennantNum);
        Integer professionType = 1;
        if(CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList()) && doctorDetail.getProfessionInfoList().get(0) != null) {
            professionType = doctorDetail.getProfessionInfoList().get(0).getProfessionType();
        }
        String text = "共收到"+pennantNum+"面患者赠送锦旗";
        if (!Integer.valueOf(1).equals(professionType)){
            text = "共收到"+pennantNum+"面用户赠送锦旗";
        }
        if(pennantNum > 5){
            text = "…" + text;
        }
        if (StringUtil.isNotBlank(pennantNumStr)){
            pennantNumStr = pennantNumStr.replace("万", "<span>万</span>");
        }
        Pagination<GiftDto> giftDtoPagination = giftExportRpc.pageByGiftType(Arrays.asList(1,2,3,4,5,1002,1003,1004,1005,1006), 1, 20);
        List<PennantInfoDTO> pennantInfoDTOList = null;
        if (giftDtoPagination != null && CollectionUtil.isNotEmpty(giftDtoPagination.getData())){
            Map<Long, GiftDto> giftMap = giftDtoPagination.getData().stream().collect(Collectors.toMap(GiftDto::getGiftId, giftDto -> giftDto));
            pennantInfoDTOList = donationRecordDtoPagination.getData().stream().filter(v->{
                GiftDto giftDto = giftMap.get(v.getGiftId());
                if (giftDto == null){
                    return false;
                }
                String extendInfo = giftDto.getExtendInfo();
                if (StringUtil.isBlank(extendInfo)){
                    return false;
                }
                JSONObject jsonObject = JsonUtil.parseObject(extendInfo);
                if (jsonObject.containsKey("giftImg")){
                    return true;
                }
                return false;
            }).map(v -> {
                GiftDto giftDto = giftMap.get(v.getGiftId());
                String extendInfo = giftDto.getExtendInfo();
                JSONObject jsonObject = JsonUtil.parseObject(extendInfo);
                PennantInfoDTO dto = new PennantInfoDTO();
                dto.setPennantLogo("https://jkimg11.360buyimg.com/imagetools/"+jsonObject.getString("giftImg"));
                dto.setPennantImg("https://jkimg11.360buyimg.com/imagetools/"+jsonObject.getString("giftBigImg"));
                return dto;
            }).collect(Collectors.toList());
        }
        pennant.put("pennantInfoDTO",pennantInfoDTOList);
        pennant.put("text",text);
        pennant.put("pennantNumStr", StringUtil.isBlank(pennantNumStr) ? "-" : pennantNumStr);
        return pennant;
    }

    private Map<String, Object> old(DoctorInfoDetailClientDTO doctorDetail) {
        Map<String,Object> pennant = new HashMap<>();
        Long doctorId = doctorDetail.getDoctorId();
        String tenantId = doctorDetail.getTenantId();
        if(doctorId == null){
            return pennant;
        }
        logger.info("FrontFassPennant.run,doctorId={}",doctorId);
        HashMap<String,Object> pennantOrderMap = pennantOrderSearch(doctorId,tenantId);
        if(Objects.isNull(pennantOrderMap)){
            return pennant;
        }
        logger.info("FrontFassPennant.run,pennantOrderMap={}",JsonUtil.toJSONString(pennantOrderMap));
        List<DiagInfoDTO> diagInfoDTOList = (List<DiagInfoDTO>) pennantOrderMap.get("diagList");
        logger.info("FrontFassPennant.run,diagInfoDTOList={}",JsonUtil.toJSONString(diagInfoDTOList));
        List<Long> skuIds = new ArrayList<>();
        logger.info("FrontFassPennant.run,diagInfoDTOList={}",diagInfoDTOList);
        for (DiagInfoDTO dto:diagInfoDTOList){
            if (Objects.nonNull(dto) && Objects.nonNull(dto.getSkuId())) {
                skuIds.add(dto.getSkuId());
            }
        }
        logger.info("FrontFassPennant.run,skuIds={}",skuIds);
        List<PennantInfoDTO> pennantInfoDTOList = pennantQuery(skuIds,tenantId);
        if(CollectionUtil.isEmpty(pennantInfoDTOList)){
            return pennant;
        }
        Long pennantNum = (Long) pennantOrderMap.get("count");
        String pennantNumStr = NumberTransformChineseUtil.int2chineseNumW(pennantNum);
        String text = "共收到"+pennantNum+"面患者赠送锦旗";
        if(pennantNum > 5){
            text = "…" + text;
        }
        if (StringUtil.isNotBlank(pennantNumStr)){
            pennantNumStr = pennantNumStr.replace("万", "<span>万</span>");
        }
        pennant.put("pennantInfoDTO",pennantInfoDTOList);
        pennant.put("text",text);
        pennant.put("pennantNumStr", StringUtil.isBlank(pennantNumStr) ? "-" : pennantNumStr);

        return pennant;
    }

    //查找skuId对应的锦旗信息
    private List<PennantInfoDTO> pennantQuery(List<Long> skuIds,String tenantId){
        try {

            List<DoctorServiceInfoClientDTO> doctorServiceList= getPennantSkuList(tenantId);
            List<PennantInfoDTO> pennantInfoDTOList = new ArrayList<>();
            logger.info("FrontFassPennant.run,else,skuIds={}",JsonUtil.toJSONString(skuIds));
            Map<Long,DoctorServiceInfoClientDTO> pennantServiceMap = new HashMap<>();
            for (DoctorServiceInfoClientDTO service : doctorServiceList) {
                logger.info("FrontFassPennant.run,else,service.getSkuId()={}",JsonUtil.toJSONString(service.getSkuId()));
                pennantServiceMap.put(service.getSkuId(),service);
            }
            for(Long skuId:skuIds){
                //过滤锦旗服务
                if(!pennantServiceMap.containsKey(skuId)){
                    continue;
                }
                PennantInfoDTO pennantInfoDTO = new PennantInfoDTO();
                if(Objects.isNull(pennantServiceMap.get(skuId))||Objects.isNull(pennantServiceMap.get(skuId).getExtAttr())){
                    continue;
                }
                PennantExtInfo pennantExtInfo = JsonUtil.parseObject(pennantServiceMap.get(skuId).getExtAttr(), PennantExtInfo.class);
                if(Objects.isNull(pennantExtInfo.getPennantLogo())||Objects.isNull(pennantExtInfo.getPennantImg())){
                    continue;
                }
                if(!pennantExtInfo.getPennantImg().contains("https://")){
                    pennantExtInfo.setPennantImg("https://jkimg11.360buyimg.com/imagetools/"+pennantExtInfo.getPennantImg());
                }
                if(!pennantExtInfo.getPennantLogo().contains("https://")){
                    pennantExtInfo.setPennantLogo("https://jkimg11.360buyimg.com/imagetools/"+pennantExtInfo.getPennantLogo());
                }
                BeanUtil.copyProperties(pennantExtInfo, pennantInfoDTO);
                pennantInfoDTOList.add(pennantInfoDTO);
            }
            return pennantInfoDTOList;
        }catch (Exception e){
            logger.error("FrontFassPennant.run -> skuId查租户失败！");
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                    String.format("查找锦旗业务异常, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        return null;
    }

    private List<DoctorServiceInfoClientDTO> getPennantSkuList(String tenantId) {
        logger.info("FrontFassPennant.run,getPennantSkuList");
        List<DoctorServiceInfoClientDTO> doctorServiceList = new ArrayList<>();
        if(jimRedisService.exsits(key+tenantId)){
            doctorServiceList = JsonUtil.parseArray(jimRedisService.get(key+tenantId),DoctorServiceInfoClientDTO.class);
            logger.info("FrontFassPennant.run,getPennantSkuList={}",JsonUtil.toJSONString(doctorServiceList));
        }else {
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO= doctorInfoSearchExportClientRpc.queryFictitiousDoctor(fictitiousType,tenantId);
            doctorServiceList = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
            logger.info("FrontFassPennant.run,else,getPennantSkuList={}",JsonUtil.toJSONString(doctorServiceList));
            jimRedisService.setEx(key+tenantId, JsonUtil.toJSONString(doctorServiceList), 1, TimeUnit.HOURS);
        }
        return doctorServiceList;
    }

    //查找锦旗订单
    private HashMap<String,Object> pennantOrderSearch(Long doctorId, String tenantId){
        QueryDoctorDiagParam queryDoctorDiagParam = new QueryDoctorDiagParam();
        queryDoctorDiagParam.setDoctorId(doctorId);
        queryDoctorDiagParam.setType(pennantOrderType);
        HashMap<String,Object> extraParams = new HashMap<>();
        List<DoctorServiceInfoClientDTO> pennantSkuList = getPennantSkuList(tenantId);
        List<Long> collect = pennantSkuList.stream().filter(s -> pennantType.contains(s.getServiceGroupId())).map(DoctorServiceInfoClientDTO::getSkuId).collect(Collectors.toList());

        extraParams.put("limitCount",orderPageSize);
        extraParams.put("skuIdList",collect);
        queryDoctorDiagParam.setExtraParams(extraParams);
        HashMap<String,Object> pennantOrderMap = new HashMap<>();
        try {
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList, queryDoctorDiagParam={}", JSON.toJSONString(queryDoctorDiagParam));
            JsfResult<List<Map<String, Object>>> result = doctorExport.queryDiagInfoList(queryDoctorDiagParam, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList -> result={}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData()) && Objects.nonNull(result.getData().get(0))) {
                Map<String, Object> data = result.getData().get(0);
                Integer count = (Integer) data.get("count");
                List<DiagInfoDTO> diagList = JsonUtil.parseArray(JsonUtil.toJSONString(data.get("diagInfoList")), DiagInfoDTO.class);
                diagList.sort(Comparator.comparing(DiagInfoDTO::getOrderTime).reversed());
                pennantOrderMap.put("diagList",diagList);
                pennantOrderMap.put("count",count);
                return pennantOrderMap;
            }
        } catch (Exception e) {
            logger.error("DoctorExportRpcImpl -> queryDiagInfoList error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_DOCTOR_EXPORT_QUERY_DIAG_INFO_LIST, String.format("获取医生问诊单信息异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


}
