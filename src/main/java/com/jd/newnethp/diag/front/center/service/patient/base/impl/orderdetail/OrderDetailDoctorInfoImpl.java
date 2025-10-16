package com.jd.newnethp.diag.front.center.service.patient.base.impl.orderdetail;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.OriginDetail;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 订单详情页医生信息
 * author zhangshaodi
 * @date 2022/12/29 10:23
 */
@Slf4j
@Service("orderDetailDoctorInfo")
public class OrderDetailDoctorInfoImpl implements OrderDetailServiceUnit {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired(required = false)
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;

    @Override
    public void buildOrderDetailInfo(OrderDetailContextDTO orderDetailContextDTO) {
        log.info("OrderDetailDoctorInfoImpl-->buildOrderDetailInfo inter orderDetailContextDTO={}",JsonUtil.toJSONString(orderDetailContextDTO));
        try {
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            MainOrderDetailDTO result = orderDetailContextDTO.getResult();
            // 查询医生详情
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(nethpDiagInfo.getDoctorId());
            doctorDetailClientParam.setTenantId(nethpDiagInfo.getTenantType());
            doctorDetailClientParam.setStatus(-1);
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            result.setDoctorId(nethpDiagInfo.getReceptionDoctorId() != null ? nethpDiagInfo.getReceptionDoctorId() : nethpDiagInfo.getDoctorId());
            result.setDoctorPin(nethpDiagInfo.getReceptionDoctorPin() != null ? nethpDiagInfo.getReceptionDoctorPin() : nethpDiagInfo.getDoctorPin());
            result.setDoctorSkuId(nethpDiagInfo.getSkuId());
            result.setDoctorName(convertDoctorName(nethpDiagInfo,doctorBaseInfoClientDTO));
            // 主站订单列表展示的图标是通过skuId获取的，原详情页内的医生头像也是根据skuId获取的。
            // 私人医生需求，让改成详情页通过医生id获取医生头像，加了开关，当前是关上的，如果需要就打开
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.MAIN_ORDER_DETAIL_DOCTOR_INFO_SWITCH, false)
                    && Objects.nonNull(doctorBaseInfoClientDTO)
                    && StringUtil.isNotBlank(doctorBaseInfoClientDTO.getDoctorHeadPic())
                    && StringUtil.isNotBlank(doctorBaseInfoClientDTO.getDoctorTitleName())
            ) {
                result.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
                result.setDocTitle(doctorBaseInfoClientDTO.getDoctorTitleName());
            } else {
                // 获取医生职称和头像信息
                buildDoctorTitleAndHeadPic(nethpDiagInfo, result);
            }
            result.setDepartmentName(departmentName(nethpDiagInfo));
            result.setHospitalName(nethpDiagInfo.getReceptionHospitalName() != null ? nethpDiagInfo.getReceptionHospitalName() : nethpDiagInfo.getHospitalName());
            if (Objects.nonNull(doctorBaseInfoClientDTO)) {
                result.setHospitalId(doctorBaseInfoClientDTO.getHospitalId());
                result.setProfessionType(doctorBaseInfoClientDTO.getProfessionType());
                result.setProfessionTypeName(doctorBaseInfoClientDTO.getProfessionTypeName());
                result.setStatus(doctorBaseInfoClientDTO.getStatus());
                result.setHospitalDescOne(getHospitalDescOne(doctorBaseInfoClientDTO.getHospitalId()));
            }
            InnerBusinessData innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo();
            if(Objects.equals(innerBusinessDataInfo.getBusinessScene(),650)){
                List<OriginDetail.PriceInfo> priceInfoList = innerBusinessDataInfo.getPaymentInfo().getOriginDetail().getPriceInfoList();
                OriginDetail.PriceInfo master = priceInfoList.stream().filter(item-> "1".equals(item.getMasterSku())).findFirst().orElse(null);
                if(Objects.nonNull(master)){
                    if(Objects.equals(master.getBusinessScene(),115) || Objects.equals(master.getBusinessScene(),114)){
                        result.setDoctorName("医生分配中...");
                    }
                }
            }
            if(Objects.equals(innerBusinessDataInfo.getBusinessScene(),649)){
                if(Objects.isNull(nethpDiagInfo.getReceptionDoctorId())){
                    result.setDoctorName("医生分配中...");
                }
            }
            log.info("OrderDetailDoctorInfoImpl-->buildOrderDetailInfo result={}", JsonUtil.toJSONString(result));
        } catch (Exception e) {
            log.error("OrderDetailDoctorInfoImpl buildOrderDetailInfo error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILDOCTORINFOIMPL_BUILDORDERDETAILINFO_ERROR, String.format("OrderDetailDoctorInfoImpl buildOrderDetailInfo error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
    }

    /**
     * 获取医院简称中的第一个简称
     * @param hospitalId
     * @return
     */
    private String getHospitalDescOne(Long hospitalId) {
        Set<Long> hospitalIdSet = new HashSet<>();
        hospitalIdSet.add(hospitalId);
        Map<Long, String> map = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);
        return map.get(hospitalId);
    }

    /**
     * 转换医生姓名
     *
     * @param nethpDiagInfo 问诊单信息
     * @return 医生姓名
     */
    private String convertDoctorName(NethpDiagInfo nethpDiagInfo,DoctorBaseInfoClientDTO doctorBaseInfoClientDTO) {
        if(!DiagCheckUtil.checkExtremeSpeedDiag(nethpDiagInfo.getDiagType())){
            return nethpDiagInfo.getDoctorName();
        }
        if(DiagCheckUtil.checkDiagStatusHasEnd(nethpDiagInfo.getDiagnoseStatus(), nethpDiagInfo.getCancelStatus())){
            return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : nethpDiagInfo.getDoctorName();
        } else {
            // 一问多答特殊处理
            if(DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(nethpDiagInfo.getDiagType())){
                return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : nethpDiagInfo.getDoctorName();
            }
            return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : "医生分配中...";
        }
    }

    /**
     * 构建医生头像和职称信息
     *
     * @param result 主站订单详情信息
     */
    private void buildDoctorTitleAndHeadPic(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        try {
            Long productId = nethpDiagInfo.getReceptionSkuId() == null ? nethpDiagInfo.getSkuId() : nethpDiagInfo.getReceptionSkuId();
            // 医生头像缓存key
            final String headPicCacheKey = RedisConstant.DOCTOR_HEAD_PIC + productId;
            // 医生职称缓存key
            final String doctorTitleCacheKey = RedisConstant.DOCTOR_TITLE + productId;
            log.info("MainOrderDetailServiceImpl->buildDoctorTitleAndHeadPic->headPicCacheKey={}, doctorTitleCacheKey={}", headPicCacheKey, doctorTitleCacheKey);
            String headPic = jimRedisService.get(headPicCacheKey);
            String doctorTitle = jimRedisService.get(doctorTitleCacheKey);
            if (StringUtil.isBlank(headPic) || StringUtil.isBlank(doctorTitle)) {
                JsfResult<DoctorDiagDTO> doctorDiagResult = doctorInfoForDiagExportService.queryDoctorInfoBySkuId(productId);
                if(doctorDiagResult != null && (doctorDiagResult.getData()) != null){
                    headPic = doctorDiagResult.getData().getDoctorHeadPic();
                    doctorTitle = doctorDiagResult.getData().getDoctorTitleName();
                    jimRedisService.setEx(headPicCacheKey, headPic, 60*30, TimeUnit.SECONDS);
                    jimRedisService.setEx(doctorTitleCacheKey, doctorTitle, 60*30, TimeUnit.SECONDS);
                }
            }
            result.setDoctorHeadPic(headPic);
            result.setDocTitle(doctorTitle);
        } catch (Throwable t) {
            log.error("MainOrderDetailServiceImpl->buildDoctorTitleAndHeadPic-> error", t);
        }
    }

    /**
     * 获取科室名称
     * @param nethpDiagInfo  问诊单信息
     * @return               科室信息
     */
    private String departmentName(NethpDiagInfo nethpDiagInfo){
        boolean isNext = true;
        String departmentName = null;
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getReceptionSecondDepartmentName())){
            departmentName = nethpDiagInfo.getReceptionSecondDepartmentName();
            isNext = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getReceptionFirstDepartmentName())){
            departmentName = nethpDiagInfo.getReceptionFirstDepartmentName();
            isNext  = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getSecondDepartmentName())){
            departmentName = nethpDiagInfo.getSecondDepartmentName();
            isNext = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getFirstDepartmentName())){
            departmentName = nethpDiagInfo.getFirstDepartmentName();
        }
        return departmentName;
    }

}