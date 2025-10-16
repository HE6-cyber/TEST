package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PriceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.math.NumberUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author lijingyi30
 * @date 2023-07-06 10:36
 * 主站订单详情页拓展信息 订单详情
 */
public class FrontFassDiagInfoInMain extends SingletonScript {

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private GrayscaleService grayscaleService ;
    @Override
    public Object run(Binding binding){
        logger.info("FrontFassDiagInfoInMain -> run");
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariable("param");
        if (MapUtils.isEmpty(param)) {
            logger.info("FrontFassDiagInfoInMain#run -> 组件缺少上下文信息param");
            return null;
        }
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) param.get("orderDetailContextDTO");
        if (Objects.isNull(orderDetailContextDTO)
                || Objects.isNull(orderDetailContextDTO.getNethpDiagInfo())
                || Objects.isNull(orderDetailContextDTO.getResult())
                || Objects.isNull(orderDetailContextDTO.getOrderDetailParam())
        ) {
            logger.info("FrontFassDiagInfoInMain#run -> 组件缺少上下文信息orderDetailContextDTO");
            return null;
        }
        //问诊类型、订单编号、下单时间、实付款
        HashMap<String,Object> orderInfo = new HashMap<>();
        orderInfo.put("diagType",orderDetailContextDTO.getNethpDiagInfo().getDiagType());
        orderInfo.put("orderId",orderDetailContextDTO.getNethpDiagInfo().getOrderId());
        orderInfo.put("orderTime",orderDetailContextDTO.getNethpDiagInfo().getOrderTime());
        List<PriceDTO> priceDTOS = cardOrderManagePrice(orderDetailContextDTO.getNethpDiagInfo(),orderDetailContextDTO.getNethpDiagExtendsInfo());
        orderInfo.put("priceDTOS",priceDTOS);
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        Map<String, Object> resultExtendMap = result.getExtendMap();
        if (resultExtendMap == null){
            resultExtendMap = new HashMap<>();
            result.setExtendMap(resultExtendMap);
        }
        resultExtendMap.put("orderInfo",orderInfo);

        Boolean assignTeamOrderFlag = assignTeamOrderFlag(orderDetailContextDTO.getNethpDiagInfo());
        resultExtendMap.put("assignTeamOrderFlag", assignTeamOrderFlag);

        //处理订单sku状态和医生上下架状态
        dealOrderDetailDoctorStatus(orderDetailContextDTO);

        //下用于控制复诊调整链接试金石参数
        dealAbResult(orderDetailContextDTO);
        return null;
    }

    private void dealAbResult(OrderDetailContextDTO orderDetailContextDTO) {
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        if (Objects.isNull(result)){
            return;
        }
        OrderDetailParam orderDetailParam = orderDetailContextDTO.getOrderDetailParam();
        PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
        pageUserABTestDTO.setPageName("orderDetailReviewButtonAB");
        pageUserABTestDTO.setBoolDefaultValue(false);
        pageUserABTestDTO.setExperimenter(orderDetailParam.getUserPin());
        PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
        Map<String, Object> extendMap = result.getExtendMap();
        extendMap.put("reviewButtonResult",userResult);
        logger.info("FrontFassDiagInfoInMain#dealAbResult,处理订单详情页面-试金石,extendMap={}",JsonUtil.toJSONString(extendMap));
    }

    /**
     * 处理订单详情页面医生和sku状态
     * @param contextDTO
     */
    private void dealOrderDetailDoctorStatus(OrderDetailContextDTO contextDTO){
        try {
            NethpDiagInfo diagInfo = contextDTO.getNethpDiagInfo();
            if (Objects.isNull(diagInfo)){
                return;
            }
            MainOrderDetailDTO result = contextDTO.getResult();
            Map<String, Object> extendMap = result.getExtendMap();

            Long skuId = diagInfo.getReceptionSkuId() != null ? diagInfo.getReceptionSkuId() : diagInfo.getSkuId();
            DoctorDetailClientParam doctorServiceQueryClientParam = new DoctorDetailClientParam();
            doctorServiceQueryClientParam.setDoctorId(diagInfo.getReceptionDoctorId() != null? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
            doctorServiceQueryClientParam.setTenantId(diagInfo.getTenantType());

            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorServiceQueryClientParam);
            //如果医生注销  不存在等情况
            if (doctorInfoDetailClientDTO == null ||  Objects.equals(doctorInfoDetailClientDTO.getStatus(), NumberUtils.INTEGER_ZERO)){
                //下发sku下架的标
                extendMap.put("skuSellStatus", false);
                //下发医生注销的标
                extendMap.put("doctorStatus", false);
                logger.info("FrontFassDiagInfoInMain#dealOrderDetailDoctorStatus,服务下架或者医生已注销,extendMap={}",JsonUtil.toJSONString(extendMap));
                return;
            }
            List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
            Optional<DoctorServiceInfoClientDTO> first = doctorServiceInfoClientDTO.stream().filter(e -> Objects.equals(e.getSkuId(), skuId)).findFirst();

            if (first.isPresent()) {
                DoctorServiceInfoClientDTO serviceInfoClientDTO = first.get();
                //上架状态（8上架 1 从未上架 2 自主下架 4系统下架 -1已删除）
                Integer onSellStatus = serviceInfoClientDTO.getOnSellStatus();
                //下发医生上架和sku上架的标
                extendMap.put("skuSellStatus", DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(onSellStatus));
                extendMap.put("doctorStatus", true);
            }else {
                extendMap.put("skuSellStatus",false);
                extendMap.put("doctorStatus", true);
            }
            logger.info("FrontFassDiagInfoInMain#dealOrderDetailDoctorStatus,处理订单详情页面-医生状态和sku状态服务,extendMap={}",JsonUtil.toJSONString(extendMap));
        }catch (Exception e){
            logger.error("FrontFassDiagInfoInMain#dealOrderDetailDoctorStatus,处理订单详情页面异常-医生状态和sku状态服务异常",e);
        }
    }

    private List<PriceDTO> cardOrderManagePrice(NethpDiagInfo nethpDiagInfo, NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        List<PriceDTO> priceList = new ArrayList<>();
        //订单金额=订单原价
        if (nethpDiagInfo != null){
            PriceDTO dto = new PriceDTO("订单金额","","￥",nethpDiagInfo.getOrderDueSum(),"dingDanJinE");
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
                    PriceDTO dto = new PriceDTO(couponName,"-","￥",simpleRxCouponDto.getDiscount(), "youHuiJianMian");
                    priceList.add(dto);
                }
            }
        }
        //支付优惠=券后价-实付金额
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice());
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
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(nethpDiagInfo.getPayStatus())){
            BigDecimal orderDueSum = nethpDiagInfo.getOrderSum();
            if (StringUtil.isBlank(additionalPricesCopywrite)) {
                PriceDTO dto = new PriceDTO("应付款","","￥",orderDueSum, "yingFuKuan");
                priceList.add(dto);
            } else {
                PriceDTO dto = new PriceDTO("应付款" + additionalPricesCopywrite,"","￥",orderDueSum, "yingFuKuan");
                priceList.add(dto);
            }
        }else {
            //实付款
            BigDecimal orderSum = nethpDiagInfo.getOrderSum();
            if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
                orderSum = innerBusinessData.getPrice();
            }
            if (StringUtil.isBlank(additionalPricesCopywrite)) {
                PriceDTO dto = new PriceDTO("实付款","","￥",orderSum, "shiFuKuan");
                priceList.add(dto);
            } else {
                PriceDTO dto = new PriceDTO("实付款" + additionalPricesCopywrite,"","￥",orderSum, "shiFuKuan");
                priceList.add(dto);
            }
        }
        return priceList;
    }

    /**
     * 需要医生分派的团队单标识，前端根据这个标识跳一个特殊的待接诊页
     * @param nethpDiagInfo
     * @return
     */
    private Boolean assignTeamOrderFlag(NethpDiagInfo nethpDiagInfo) {
        if (Objects.nonNull(nethpDiagInfo.getInnerBusinessDataInfo())) {
            Integer businessScene = nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene();
            // 团队单
            if (Objects.equals(Integer.valueOf(14), businessScene)) {
                String businessData = nethpDiagInfo.getBusinessData();
                if (StringUtil.isNotBlank(businessData)) {
                    JSONObject businessDataJson = JSONObject.parseObject(businessData);
                    if (businessDataJson.containsKey("orderTags")) {
                        JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
                        // 根据明辉的逻辑，判断值为1
                        if (Objects.equals(orderTagsJson.get("multipleTeams"), "1")) {
                            // 是需要医生分派的问诊单，返回特殊的待接诊页链接
                            return true;
                        }
                    }
                }
                return false;
            }
        }
        return false;
    }
}
