package com.jd.newnethp.diag.front.center.service.patient.base.impl.orderdetail;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.nethp.auditrx.export.enums.RxTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;

/**
 * 订单详情页问诊单相关信息
 * author zhangshaodi
 * @date 2022/12/29 10:30
 */
@Slf4j
@Service("orderDetailOrderInfo")
public class OrderDetailOrderInfoImpl implements OrderDetailServiceUnit {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private GrayscaleService grayscaleService;
    @Resource
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;
    @Autowired
    private UserPrivacyExportRpc userPrivacyExportRpc;
    /**
     * 处方单
     */
    @Autowired
    private RxCenterDoctorExportService rxExportService;
    @Resource
    private VegaService vegaService;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Override
    public void buildOrderDetailInfo(OrderDetailContextDTO orderDetailContextDTO) {
        log.info("OrderDetailOrderInfoImpl-->buildOrderDetailInfo inter,orderDetailContextDTO={}",JsonUtil.toJSONString(orderDetailContextDTO));
        try {
            MainOrderDetailDTO result = orderDetailContextDTO.getResult();
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            NethpDiagExtendsInfo nethpDiagExtendsInfo = orderDetailContextDTO.getNethpDiagExtendsInfo();
            OrderDetailParam orderDetailParam = orderDetailContextDTO.getOrderDetailParam();
            String userPin = orderDetailParam.getUserPin();

            result.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(nethpDiagInfo.getDiseaseDesc(),"convert2DTO_desc"));

            Boolean orderDetailSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_YH_SWITCH, false);
            if(orderDetailSwitch){
                setPatientNameAndRxId(result,nethpDiagExtendsInfo,userPin);
            }else{
                result.setRxId(queryRxIdFromDiagId(nethpDiagInfo.getPlatformDiagId()));
                result.setPatientName(convertPatientName(result, userPin));
            }
            orderDetailOrderInfoFass(nethpDiagExtendsInfo,nethpDiagInfo,result);
            log.info("OrderDetailOrderInfoImpl buildOrderDetailInfo result={}",JsonUtil.toJSONString(result));
        }catch (Exception e){
            log.error("OrderDetailOrderInfoImpl buildOrderDetailInfo error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILORDERINFOIMPL_BUILDORDERDETAILINFO_ERROR, String.format("OrderDetailOrderInfoImpl buildOrderDetailInfo error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
    }

    /**
     * 设置患者姓名和处方ID
     * result
     * @param nethpDiagExtendsInfo
     * @param userPin
     */
    private void setPatientNameAndRxId(MainOrderDetailDTO result,NethpDiagExtendsInfo nethpDiagExtendsInfo,String userPin){

        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        /**
         * 异步查处方ID
         */
        CompletableFuture<Long> completableFutureRxId = CompletableFuture.supplyAsync(() -> {
            try{
                LogSDKUtil.setTraceId(logId, traceId);
                Long rxId = queryRxIdFromDiagIdV2(nethpDiagExtendsInfo.getDiagId());
                return rxId;
            }catch (BusinessException e) {
                log.error("MainOrderServiceImpl--> setPatientNameAndRxId.businessError 执行异常",e);
            } catch (Throwable e){
                log.error("MainOrderServiceImpl--> setPatientNameAndRxId.error 执行异常",e);
            }finally {
                LogSDKUtil.setTraceIdNull();
            }
            return null;
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));

        /**
         * 异步查用户是否设置隐私
         */
        CompletableFuture<String> completableFuturePatientName = CompletableFuture.supplyAsync(() -> {
            try{
                LogSDKUtil.setTraceId(logId, traceId);
                return convertPatientName(result, userPin);
            }catch (BusinessException e) {
                log.error("MainOrderServiceImpl--> completableFuturePatientName.businessError 执行异常",e);
            } catch (Throwable e){
                log.error("MainOrderServiceImpl--> completableFuturePatientName.error 执行异常",e);
            }finally {
                LogSDKUtil.setTraceIdNull();
            }
            //和产品何星确认 默认掩码
            return MaskUtil.maskPrivacyName(result.getPatientName());
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));

        //依赖接口的超时时间
        Integer orderDetailTimeOut = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_TIME_OUT2, 0);
        Long rxId = null;
        try {
            long start = System.currentTimeMillis();
            log.info("MainOrderServiceImpl-->queryRxIdFromDiagId1 start={}",start);
            rxId = completableFutureRxId.get(orderDetailTimeOut,TimeUnit.MILLISECONDS);
        }catch (Exception e){
            log.error("OrderDetailOrderInfoImpl setRxId error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILORDERINFOIMPL_SET_XID_ERROR, String.format("OrderDetailOrderInfoImpl setRxId error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        result.setRxId(rxId);

        String patientName = null;
        try {
            patientName = completableFuturePatientName.get(orderDetailTimeOut,TimeUnit.MILLISECONDS);
        }catch (Exception e){
            log.error("OrderDetailOrderInfoImpl setPatientName error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILORDERINFOIMPL_SET_PATIENTNAME_ERROR, String.format("OrderDetailOrderInfoImpl setPatientName error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("OrderDetailOrderInfoImpl patientName={}",patientName);
        //和产品何星确认  默认掩码
        result.setPatientName(patientName);
    }


    /**
     * 订单详情页问诊单相关信息接Fass
     * @param nethpDiagExtendsInfo
     * @param nethpDiagInfo
     * @param result
     */
    private void orderDetailOrderInfoFass(NethpDiagExtendsInfo nethpDiagExtendsInfo, NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        Map param = new HashMap<String,Object>();
        param.put("nethpDiagExtendsInfo",nethpDiagExtendsInfo);
        param.put("nethpDiagInfo",nethpDiagInfo);
        param.put("result",result);
        vegaService.getData("orderDetailOrderInfoFass", param);
    }




    /**
     * 根据问诊单ID获取当前处方ID
     *
     * @param diagId  问诊单id
     * @return        处方单号
     */
    private Long queryRxIdFromDiagId(Long diagId) {
        log.info("[MainOrderServiceImpl-->queryRxIdFromDiagId]:传入参数{}", diagId);
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<RxInfoDTO>> rxInfoResult = rxExportService.findRxInfoListByDiagId(diagId, null);
            List<RxInfoDTO> infos = rxInfoResult.getData();
            if(CollectionUtil.isEmpty(infos)){
                return null;
            }
            for (RxInfoDTO rxInfoDTO : infos) {
                if(rxInfoDTO == null){
                    continue;
                }
                // 屏蔽长处方
                if(RxTypeEnum.LONG_RX.getType().equals(rxInfoDTO.getRxType())){
                    continue;
                }
                // 屏蔽状态不对的问诊单
                if(Integer.valueOf(5).equals(rxInfoDTO.getRxStatus()) || Integer.valueOf(7).equals(rxInfoDTO.getRxStatus())){
                    continue;
                }
                if(rxInfoDTO!=null){
                    return rxInfoDTO.getRxId();
                }
            }
        } catch (Exception e) {
            log.error("[MainOrderServiceImpl-->queryRxIdFromDiagId]{}", e);
        }
        return null;
    }

    private Long queryRxIdFromDiagIdV2(Long diagId) {
        log.info("MainOrderServiceImpl-->queryRxIdFromDiagId:传入参数 diagId={}", diagId);
        List<RxInfoDTO> rxInfoList = rxCenterDoctorExportServiceRpc.findRxInfoListByDiagId(diagId, null);
        if(CollectionUtil.isEmpty(rxInfoList)){
            return null;
        }
        log.info("RxCenterDoctorExportServiceRpcImpl-->findRxInfoListByDiagId rxInfoList={}", JsonUtil.toJSONString(rxInfoList));
        for (RxInfoDTO rxInfoDTO : rxInfoList) {
            if(rxInfoDTO == null){
                continue;
            }
            // 屏蔽长处方
            if(RxTypeEnum.LONG_RX.getType().equals(rxInfoDTO.getRxType())){
                continue;
            }
            // 屏蔽状态不对的问诊单
            if(Integer.valueOf(5).equals(rxInfoDTO.getRxStatus()) || Integer.valueOf(7).equals(rxInfoDTO.getRxStatus())){
                continue;
            }
            if(rxInfoDTO!=null){
                return rxInfoDTO.getRxId();
            }
        }
        return null;
    }
    /**
     * 根据患者隐私状态转换患者姓名
     *
     * @param result 主站订单详情信息
     * @param userPin 用户pin
     * @return 患者姓名
     */
    private String convertPatientName(MainOrderDetailDTO result, String userPin) {
        Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
        return res ? result.getPatientName() : MaskUtil.maskPrivacyName(result.getPatientName());
    }
}
