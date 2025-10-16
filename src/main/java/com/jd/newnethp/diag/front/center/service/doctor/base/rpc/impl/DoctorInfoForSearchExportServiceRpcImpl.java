package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.common.Pagination;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.pop.nethp.base.export.param.DoctorEsBaseQueryParam;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.page.EsSearchPagination;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoDataEsSearchQueryClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * @author chaijin12
 * @date 2020-02-06 18:11
 */
@Service
public class DoctorInfoForSearchExportServiceRpcImpl implements DoctorInfoForSearchExportServiceRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DoctorInfoForSearchExportService doctorInfoForSearchExportService;
    @Resource
    private DoctorInfoForAppExportService doctorInfoForAppExportService;
    @Autowired
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Autowired
    private DoctorInfoDataEsSearchQueryClient doctorInfoDataEsSearchQueryClient;


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.getDoctorInfoByPin.queryDoctorInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorBaseDTO queryDoctorInfoByPin(String doctorPin) {
        logger.info("DoctorServiceRpcImpl-->queryDoctorInfoByPin,doctorPin={}", doctorPin);
        DoctorBaseDTO res = null;
        try {
            if (StringUtil.isNotBlank(doctorPin)) {
                JsfResult<DoctorBaseDTO> result = doctorInfoForSearchExportService.queryDoctorInfoByPin(doctorPin);
                logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByPin,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByPin,error", e);
        }
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByPin is end,doctorPin={},res={}", doctorPin, JsonUtil.toJSONString(res));
        return res;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.getDoctorInfoByPin.queryDoctorAndExtendsByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorIncludeExtendsInfoDTO queryDoctorAndExtendsByDocId(Long docId, JSFClientInfo clientInfo) throws Exception {
        logger.info("DoctorServiceRpcImpl-->queryDoctorAndExtendsByDocId,docId={}", docId);
        DoctorIncludeExtendsInfoDTO res = null;
        try {
            if (docId != null && docId > 0) {
                JsfResult<DoctorIncludeExtendsInfoDTO> result = doctorInfoForSearchExportService.queryDoctorAndExtendsByDocId(docId, clientInfo);
                logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorAndExtendsByDocId,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorAndExtendsByDocId,error", e);
        }
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorAndExtendsByDocId is end,docId={},res={}", docId, JsonUtil.toJSONString(res));
        return res;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.queryDoctorInfoByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorBaseDTO queryDoctorInfoByDoctorId(Long doctorId) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByDoctorId,doctorId={}", doctorId);
        DoctorBaseDTO res = new DoctorBaseDTO();
        if (null != doctorId) {
            JsfResult<DoctorBaseDTO> result = doctorInfoForSearchExportService.queryDoctorInfo(doctorId);
            logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByDoctorId,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                res = result.getData();
            }
        }
        return res;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.queryDoctorDetailByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailDTO queryDoctorDetailByDoctorId(Long doctorId, List<Integer> businessTypeList) {

        return queryDoctorDetail(doctorId, null, businessTypeList);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.queryDoctorDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailDTO queryDoctorDetail(Long doctorId, Integer serviceType, List<Integer> businessTypeList) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorDetail,doctorId={}, serviceType={}, businessTypeList={}", doctorId, serviceType, JsonUtil.toJSONString(businessTypeList));

        if (null != doctorId) {

            DoctorDetailParam param = new DoctorDetailParam();
            param.setDoctorId(doctorId);
            param.setServiceType(serviceType);
            param.setBusinessTypeList(businessTypeList);
            JsfResult<DoctorInfoDetailDTO> result = doctorInfoForAppExportService.queryDoctorDetail(param);
            logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorDetail,result={}", JsonUtil.toJSONString(result));

            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }

        return null;
    }

    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.pageFromEs", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Pagination<DoctorBaseDTO> pageFromEs(DoctorEsBaseQueryParam param) {
        try {
            logger.info("newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.pageFromEs.DoctorServiceImpl -> pageFromEs param={}", JsonUtil.toJSONString(param));
            // 默认取第一页 10条
            if (null == param.getPageIndex()) {
                param.setPageIndex(1);
            }
            if (null == param.getPageSize()) {
                param.setPageSize(10);
            }
            JsfResult<Pagination<DoctorBaseDTO>> paginationJsfResult = doctorInfoForSearchExportService.pageFromEs(param, RxClientUtil.getJSFClientInfo("newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.pageFromEs", null));
            logger.info("newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.pageFromEs.DoctorServiceImpl -> pageFromEs result={}", JsonUtil.toJSONString(paginationJsfResult));
            if (paginationJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(paginationJsfResult.getCode())) {
                return paginationJsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.pageFromEs.DoctorInfoForSearchExportServiceRpcImpl ->Exception pageFromEs param={}", JsonUtil.toJSONString(param), e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.queryYellowPagesDoctorDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public YellowPagesDoctorDTO queryYellowPagesDoctorDetail(YellowPagesDoctorQueryParam yellowPagesDoctorQueryParam, JSFClientInfo clientInfo) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl.queryYellowPagesDoctorDetail -> yellowPagesDoctorQueryParam={}", JsonUtil.toJSONString(yellowPagesDoctorQueryParam));
        YellowPagesDoctorDTO yellowPagesDoctorDTO = null;
        try {
            JsfResult<YellowPagesDoctorDTO> result = doctorInfoForSearchExportService.queryYellowPagesDoctorDetail(yellowPagesDoctorQueryParam, clientInfo);
            logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryYellowPagesDoctorDetail,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                yellowPagesDoctorDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInfoForSearchExportServiceRpcImpl-->queryYellowPagesDoctorDetail,error", e);
        }
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryYellowPagesDoctorDetail is end, yellowPagesDoctorDTO={}", JsonUtil.toJSONString(yellowPagesDoctorDTO));
        return yellowPagesDoctorDTO;
    }

    /**
     * 根据虚拟类型查询虚拟医生信息
     *
     * @param fictitiousType
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInfoForSearchExportServiceRpcImpl.getVirtualDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDiagDTO getVirtualDoctor(Integer fictitiousType) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->getVirtualDoctor, fictitiousType={}", fictitiousType);
        JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryFictitiousDoctorByFictitiousType(fictitiousType);
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->getVirtualDoctor, result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        return null;
    }

    /**
     * 根据虚拟类型查询虚拟医生信息
     *
     * @param fictitiousType
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInfoForSearchExportServiceRpcImpl.getVirtualDoctorSku", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorSKUDTO getVirtualDoctorSku(Integer fictitiousType, Integer serviceType, Integer businessType, String sceneCode) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->getVirtualDoctorSku, fictitiousType={}, serviceType={}, businessScene={}, sceneCode={}", fictitiousType, serviceType, businessType, sceneCode);
        DoctorDiagDTO virtualDoctor = getVirtualDoctor(fictitiousType);

        if (virtualDoctor == null || CollectionUtil.isEmpty(virtualDoctor.getSkus())) {

            return null;
        }

        Predicate<DoctorSKUDTO> predicate = sku -> sku != null && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(sku.getOnSellStatus());

        if (serviceType != null) {
            predicate = predicate.and(sku -> serviceType.equals(sku.getServiceTypeId()));
        }

        if (businessType != null) {
            predicate = predicate.and(sku -> businessType.equals(sku.getBusinessType()));
        }

        if (sceneCode != null) {
            predicate = predicate.and(sku -> sceneCode.equals(sku.getSceneCode()));
        }

        Optional<DoctorSKUDTO> doctorSKUDTO = virtualDoctor.getSkus().stream().filter(predicate).findFirst();
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->getVirtualDoctorSku, doctorSKUDTO={}", JsonUtil.toJSONString(doctorSKUDTO));

        if (doctorSKUDTO.isPresent()) {
            return doctorSKUDTO.get();
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.queryDoctorServiceInfoByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorServiceInfoDTO> queryDoctorServiceInfoByDoctorId(Long doctorId) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByDoctorId,doctorId={}", doctorId);
        List<DoctorServiceInfoDTO> res = new ArrayList<>();
        if (null != doctorId) {
            JsfResult<List<DoctorServiceInfoDTO>> result = doctorInfoForSearchExportService.queryDoctorServiceInfo(doctorId);
            logger.info("DoctorInfoForSearchExportServiceRpcImpl-->queryDoctorInfoByDoctorId,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                res = result.getData();
            }
        }
        return res;
    }

    @Override
    @JProfiler(jKey = "fc.DoctorInfoForSearchExportServiceRpcImpl.queryDoctorInfoListBySearchAfter", mState = {JProEnum.TP, JProEnum.FunctionError})
    public EsSearchPagination<DoctorInfoClientDTO> queryDoctorInfoListBySearchAfter(DoctorListClientParam param) {
        logger.info("DoctorInfoForSearchExportServiceRpcImpl#queryDoctorInfoListBySearchAfter -> param={}", JsonUtil.toJSONString(param));
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<EsSearchPagination<DoctorInfoClientDTO>> result = doctorInfoDataEsSearchQueryClient.queryDoctorInfoListBySearchAfter(param, ClientUtil.buildClientInfo("frontCenter"));
            logger.info("DoctorInfoForSearchExportServiceRpcImpl#queryDoctorInfoListBySearchAfter -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.info("DoctorInfoForSearchExportServiceRpcImpl#queryDoctorInfoListBySearchAfter -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

}