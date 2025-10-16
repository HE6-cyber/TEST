package com.jd.newnethp.diag.front.center.service.patient.rxsku.impl;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.DrugSkuInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.param.QueryReDrugParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.rxSku.RxDrugSkuInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.rxSku.RxReDrugInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CheckDoctorOpenServiceDTO;
import com.jd.newnethp.diag.front.center.service.patient.rxsku.RxSkuService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 处方商品相关实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class RxSkuServiceImpl implements RxSkuService {

    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;

    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public RxReDrugInfoDTO queryReDrugInfo(QueryReDrugParam queryReDrugParam) {
        RxReDrugInfoDTO rxReDrugInfoDTO = new RxReDrugInfoDTO();
        try {
            // 获取医生pin检验服务是否开通逻辑
            String doctorPin = queryReDrugParam.getDoctorPin();
            // 大药房购药单列表过来的需要查询一下处方信息，然后获取医生pin信息
            if (Objects.nonNull(queryReDrugParam.getOrderId()) && Objects.nonNull(queryReDrugParam.getRxId())) {
                // 查询处方信息
                RxInfoDTO rxInfo = rxCenterDoctorExportServiceRpc.findRxInfoByRxId(queryReDrugParam.getRxId());
                if (Objects.isNull(rxInfo) || Objects.isNull(rxInfo.getDoctorPin())) {
                    log.error("RxSkuServiceImpl->queryReDrugInfo->findRxInfoByRxId error, rxId={}, rxInfo={}", queryReDrugParam.getRxId(), JsonUtil.toJSONString(rxInfo));
                    rxReDrugInfoDTO.setOpenApplyPrescribe(false);
                    return rxReDrugInfoDTO;
                }
                doctorPin = rxInfo.getDoctorPin();
                queryReDrugParam.setDoctorPin(doctorPin);
            }
            // 校验医生是否开通服务
            CheckDoctorOpenServiceDTO checkDoctorOpenServiceDTO = doctorBaseInfoService.checkDoctorOpenService(doctorPin, null, 1, 0, "applyPrescribe");
            rxReDrugInfoDTO.setOpenApplyPrescribe(Objects.nonNull(checkDoctorOpenServiceDTO) && Objects.nonNull(checkDoctorOpenServiceDTO.getDoctorServiceInfoClientDTO()));
            if (Objects.isNull(checkDoctorOpenServiceDTO) || Objects.isNull(checkDoctorOpenServiceDTO.getDoctorServiceInfoClientDTO())) {
                return rxReDrugInfoDTO;
            }
            rxReDrugInfoDTO.setSecondDepartId(checkDoctorOpenServiceDTO.getSecondDepartId());
            // 获取药品详情页配置
            String detailsLinke = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_DETAILS_LINK, "");
            List<DrugSkuInfoDTO> result = rxCenterPatientExportServiceRpc.queryReDrugInfo(queryReDrugParam);
            if (CollectionUtils.isNotEmpty(result)) {
                List<RxDrugSkuInfoDTO> disabledDrugSkuInfo = new ArrayList<>();
                List<RxDrugSkuInfoDTO> availableDrugSkuInfo = new ArrayList<>();
                result.forEach(drugSkuInfo -> {
                    RxDrugSkuInfoDTO rxDrugSkuInfo = new RxDrugSkuInfoDTO();
                    BeanUtil.copyProperties(drugSkuInfo, rxDrugSkuInfo);
                    rxDrugSkuInfo.setDetailsLink(StringUtil.isEmpty(detailsLinke) ? "" : detailsLinke+rxDrugSkuInfo.getSkuId());
                    // 商品下架状态或者限购数量为0
                    if ((Objects.nonNull(drugSkuInfo.getOnSellStatus()) && drugSkuInfo.getOnSellStatus() == 2)
                            || (Objects.nonNull(drugSkuInfo.getLimitBuyNum()) && drugSkuInfo.getLimitBuyNum() == 0)
                            || (Objects.nonNull(drugSkuInfo.getIsKepler()) && drugSkuInfo.getIsKepler() == 0)) {
                        disabledDrugSkuInfo.add(rxDrugSkuInfo);
                    } else {
                        availableDrugSkuInfo.add(rxDrugSkuInfo);
                    }
                });
                rxReDrugInfoDTO.setDisabledDrugSkuInfo(disabledDrugSkuInfo);
                rxReDrugInfoDTO.setAvailableDrugSkuInfo(availableDrugSkuInfo);
            }
        } catch (Throwable e) {
            log.error("RxSkuServiceImpl->queryReDrugInfo->异常=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_REPEAT_DRUG_INFO_PROCESS_ERROR,  System.currentTimeMillis(),String.format("查询本次续方药品信息处理异常-> error= %s", JsonUtil.toJSONString(e)));
        }
        return rxReDrugInfoDTO;
    }
}
