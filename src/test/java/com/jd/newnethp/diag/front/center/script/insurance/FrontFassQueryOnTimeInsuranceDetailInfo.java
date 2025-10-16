package com.jd.newnethp.diag.front.center.script.insurance;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.service.insurance.InsuranceExportService;
import com.jd.medicine.inventory.export.service.insurance.dto.ClaimPrevCalcRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.ClaimPrevCalcResponse;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InsuranceData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 查询准时保详细信息脚本
 * @Author liuxiaoye9
 * @Date 2024/11/21
 * @Description:
 * @Version 1.0
 */
public class FrontFassQueryOnTimeInsuranceDetailInfo extends SingletonScript {

    /**
     * 获取问诊单信息
     */
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    /**
     * 准时保查询服务
     */
    @Resource
    private InsuranceExportService insuranceExportService;

    /**
     * 医生信息
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 查询准时保详细信息
     * @param
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,入参param={}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject(binding.getVariables());
        Long diagId = jsonObject.getLong("diagId");
        if(Objects.isNull(diagId)){
            return null;
        }
        String userPin = (String) binding.getVariable("pin");
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        try {

            logger.info("QueryOnTimeInsuranceDetailInfo-->queryDiagInfoByDiagId,diagId={}", diagId);
            DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(null, diagId);
            if (Objects.isNull(diagInfoDTO) || Objects.isNull(diagInfoDTO.getInnerBusinessData())) {
                logger.info("QueryOnTimeInsuranceDetailInfo queryDiagInfoByDiagId 不满足处理逻辑，diagInfo={}", JsonUtil.toJSONString(diagInfoDTO));
                RpcResultErrorCode tost = new RpcResultErrorCode("200010","查询问诊单信息接口异常");
                throw new BusinessException(tost);
            }
            // 1.顶部文案
            result.put("title","问诊准时保");
            result.put("subtitle1","保障医生准时接诊");

            // 2.医生信息
            // 查询医生详情
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(diagInfoDTO.getDoctorId());
            doctorDetailClientParam.setTenantId(diagInfoDTO.getTenantType());
            doctorDetailClientParam.setStatus(-1);
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            if(0==doctorBaseInfoClientDTO.getStatus()){
                result.put("doctorBottomInfo","该医生已注销");
            }else{
                result.put("doctorHeadPic",doctorBaseInfoClientDTO.getDoctorHeadPic());
                result.put("doctorName",doctorBaseInfoClientDTO.getDocName());
                result.put("docTitle",doctorBaseInfoClientDTO.getDoctorTitleName());
                result.put("departmentName",doctorBaseInfoClientDTO.getSecondDepartName());
                DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromCode(diagInfoDTO.getDiagType());
                if(null!=diagTypeEnum){
                    result.put("diagTypeName",diagTypeEnum.getName());
                }
            }

            // 保障订单号
            String policyFlowId = null;
            // 获取准时保信息赔付比例图
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            if(CollectionUtil.isNotEmpty(innerBusinessData.getInsuranceDataList())){
                for (InsuranceData insuranceData : innerBusinessData.getInsuranceDataList()){
                    // 判断是否是准时保
                    if("timelyShield".equals(insuranceData.getPolicyTypeId())){
                        // 获取交易流水号
                        policyFlowId = insuranceData.getPolicyFlowId();
                    }
                }
            }
            if(Objects.isNull(policyFlowId)){
                RpcResultErrorCode tost = new RpcResultErrorCode("200010","问诊单上没获取到交易流水号");
                throw new BusinessException(tost);
            }
            // 获取加号计划是否可约检查结果
            ClaimPrevCalcRequest param = new ClaimPrevCalcRequest();
            param.setUserPin(userPin);
            param.setDiagId(diagId);
            param.setPolicyFlowId(policyFlowId);
            logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,param={}", JsonUtil.toJSONString(param));
            JsfResult<ClaimPrevCalcResponse> plusCheckDTOResult = insuranceExportService.claimPrevCalc(param);
            logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,plusCheckDTOResult={}", JsonUtil.toJSONString(plusCheckDTOResult));
            if(plusCheckDTOResult != null && plusCheckDTOResult.getData() != null ){
                ClaimPrevCalcResponse claimPrevCalcResponse = plusCheckDTOResult.getData();
                // 3.赔付比例图和当前进度&状态
                List<Map<String,Object>> mapList = new ArrayList<>();

                result.put("policyStatus",claimPrevCalcResponse.getPolicyStatus());
                String policyStatusDesc="";
                switch (claimPrevCalcResponse.getPolicyStatus()){
                    case 0:
                    case 3:
                        policyStatusDesc="未生效";
                        break;
                    case 1:
                        policyStatusDesc="保障中";
                        break;
                    case 2:
                        policyStatusDesc="已完成";
                        break;
                }
                result.put("policyStatusDesc",policyStatusDesc);
                result.put("currentClaimLevel",claimPrevCalcResponse.getCurrentClaimLevel());
                result.put("maxClaimLevel",claimPrevCalcResponse.getMaxClaimLevel());

                String maxAmountRmb="";
                BigDecimal tempAmount= BigDecimal.valueOf(0);
                // 假设ClaimRuleDetail对象中有一个属性为amount，表示金额
                BigDecimal minAmount = null;
                Map<Integer, Integer> delayMap = new HashMap<>();
                Map<Integer, BigDecimal> jingDouMap = new HashMap<>();
                List<ClaimPrevCalcResponse.ClaimRuleDetail> claimRuleDetails = claimPrevCalcResponse.getClaimRuleDetails();
                if(CollectionUtil.isNotEmpty(claimRuleDetails)){
                    List<Map<String, Object>> claimRuleDetailsList = new ArrayList<>();
                    for (ClaimPrevCalcResponse.ClaimRuleDetail claimRuleDetail : claimRuleDetails){
                        Map<String, Object> resultDetail = new HashMap<>();
                        if(null!=claimRuleDetail.getLevel() && null!=claimRuleDetail.getExt()){
                            Map<String, Object> ext = claimRuleDetail.getExt();
                            int delay = (int) ext.get("delaySeconds");
                            String formattedTime = convertDelayTime(delay);
                            delayMap.put(claimRuleDetail.getLevel(),delay);
                            jingDouMap.put(claimRuleDetail.getLevel(),claimRuleDetail.getAmount());
                            resultDetail.put("level","超过"+formattedTime+"接诊");
                        }

                        BigDecimal amount = claimRuleDetail.getAmount();
                        if(null!=amount){
                            BigDecimal divisor = new BigDecimal("100");
                            // 进行除法运算
                            BigDecimal amountRmb = amount.divide(divisor, 2, BigDecimal.ROUND_HALF_UP);
                            resultDetail.put("amount",claimRuleDetail.getAmount()+"京豆");

                            resultDetail.put("amountRmb","(价值"+convertToIntegerIfEndsWithZero(amountRmb)+"元)");
                            if(amount.compareTo(tempAmount)>0){
                                maxAmountRmb=claimRuleDetail.getAmount()+"京豆"+"(价值"+convertToIntegerIfEndsWithZero(amountRmb)+"元)";
                                tempAmount=amount;
                            }
                            if (minAmount == null || amount.compareTo(minAmount) < 0) {
                                minAmount = amount;
                            }
                        }
                        claimRuleDetailsList.add(resultDetail);
                    }
                    // 5.详细赔付说明
                    result.put("claimRuleDetails",claimRuleDetailsList);
                }

                result.put("subtitle2","超时最高可获赔"+maxAmountRmb);
                // 获取下单时间
                Date orderTime = diagInfoDTO.getOrderTime();
                logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,orderTime={}", orderTime);
                // 将java.util.Date对象转换为LocalTime对象
                LocalTime time = orderTime.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
                logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,time={}", time);
                // 定义时间格式
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
                // 遍历几种梯度
                for (int i=0;i<=claimPrevCalcResponse.getMaxClaimLevel();i++){
                    Map<String,Object> objectMap = new HashMap<>();
                    if(null!=claimPrevCalcResponse.getCurrentClaimLevel()){
                        if(i==0){
                            // 格式化输出小时和分钟
                            String formattedTime = time.format(formatter);
                            objectMap.put("currentClaimLevelDesc",formattedTime+"下单");
                        }else{
                            // 格式化输出小时和分钟
                            int delay = delayMap.get(i);
                            LocalTime temp = time.plusSeconds(delay);
                            String formattedTime1 = temp.format(formatter);
                            String formattedTime = convertDelayTime(delay);
                            objectMap.put("currentClaimLevelDesc",formattedTime1+"接诊");
                            objectMap.put("levelTimeLimit",">"+formattedTime+"接诊");
                            objectMap.put("amount",jingDouMap.get(i));
                        }
                        // 获取当前等级
                        if(i==claimPrevCalcResponse.getCurrentClaimLevel()){
                            if(i==0){
                                int minKey = findMinKey(delayMap);
                                String formattedTime = convertDelayTime(delayMap.get(minKey));
                                if(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())
                                        || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                                    result.put("currentClaimLevelStatusDesc","您的订单在"+formattedTime+"内已取消问诊，暂不满足赔付标准，准时保保障结束。");
                                }else if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
                                    BigDecimal divisor = new BigDecimal("100");
                                    // 进行除法运算
                                    BigDecimal amountRmb = minAmount.divide(divisor, 2, BigDecimal.ROUND_HALF_UP);
                                    result.put("currentClaimLevelStatusDesc","已通知医生接诊，超"+formattedTime+"接诊可获得价值"+convertToIntegerIfEndsWithZero(amountRmb)+"元的京豆");
                                }else{
                                    result.put("currentClaimLevelStatusDesc","医生已在"+formattedTime+"内接诊，准时保服务结束");
                                }
                            }else{
                                BigDecimal divisor = new BigDecimal("100");
                                // 进行除法运算
                                BigDecimal amountRmb = jingDouMap.get(i).divide(divisor, 2, BigDecimal.ROUND_HALF_UP);
                                result.put("currentClaimLevelStatusDesc","已获得价值"+convertToIntegerIfEndsWithZero(amountRmb)+"元的京豆，订单结束后发放，感谢您的耐心等待。");
                                if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
                                    result.put("currentClaimLevelStatusDesc","已获得价值"+convertToIntegerIfEndsWithZero(amountRmb)+"元的京豆，将在48h内发放至您的京东账户。");
                                }
                            }
                        }
                        mapList.add(i,objectMap);
                    }
                }
                result.put("ratioInfoList",mapList);
            }

            // 4.保障内容
            // 保障订单号
            result.put("guaranteeOrderId",diagInfoDTO.getOrderId());
            // 保障时效
            result.put("guaranteeTime","支付完成至订单结束");
            // 服务提供方
            result.put("serviceProvider","平台赠送");

            logger.info("QueryOnTimeInsuranceDetailInfo-->claimPrevCalc,result={}", JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("QueryOnTimeInsuranceDetailInfo->claimPrevCalc exception error ",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询准时保详细信息接口异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        RpcResultErrorCode tost = new RpcResultErrorCode("200010","查询准时保详细信息接口异常");
        throw new BusinessException(tost);
    }

    public static BigDecimal convertToIntegerIfEndsWithZero(BigDecimal number) {
        BigDecimal remainder = number.remainder(BigDecimal.ONE);
        if (remainder.multiply(new BigDecimal(100)).remainder(new BigDecimal(100)).compareTo(BigDecimal.ZERO) == 0) {
            return number.setScale(0);
        }
        return number;
    }

    public static int findMinKey(Map<Integer, Integer> map) {
        int minKey = Integer.MAX_VALUE;
        for (int key : map.keySet()) {
            if (key < minKey) {
                minKey = key;
            }
        }
        return minKey;
    }

    public static String convertDelayTime(Integer seconds) {
        // 计算小时数
        int hours = seconds / 3600;
        // 计算剩余的分钟数
        int minutes = (seconds % 3600) / 60;
        String formattedTime="";
        if (minutes == 0) {
            formattedTime = hours + "小时";
        } else {
            if(hours==0){
                formattedTime = minutes + "分钟";
            }else{
                formattedTime = hours + "小时" + minutes + "分钟";
            }
        }
        return formattedTime;
    }

}
