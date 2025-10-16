package com.jd.newnethp.diag.front.center.service.patient.ant.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.bloodglucose.center.dto.HealthDataResponse;
import com.jd.fce.components.domain.AiBaseRequest;
import com.jd.health.data.center.HealthDataService;
import com.jd.hub.export.param.OpenidReplaceParam;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.medicine.settlement.purse.export.enums.BeneficialProviderEnum;
import com.jd.nethp.export.common.Result;
import com.jd.nethp.export.dto.QualificationDTO;
import com.jd.nethp.export.service.DoctorExportToDoctorAppService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.AntHttpClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.AntUserBindDTO;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.BloodSugarRecordDTO;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.DailyTaskDTO;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.SkuInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.ant.AntService;
import com.jd.newnethp.diag.front.center.service.patient.ant.JdXkService;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.*;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.request.SyncAntOrderInfo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.request.SyncAntSkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntPatientDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntResponseSkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntResultModel;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.man.center.export.DiagInfoManExport;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderDetailVO;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderFeeVO;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderInfoDTO;
import com.jd.newnethp.diag.man.center.export.param.AntOrderESQueryExportParam;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PatientRelationBaseDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.submit.StableDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PatientDoctorDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.StableDiagOrderExport;
import com.jd.newnethp.diag.patient.center.export.core.service.mydiag.PatientDoctorRelationExport;
import com.jd.newnethp.diag.patient.center.export.core.service.relation.DoctorPatientRelationExport;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.service.MemberInfoExport;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.DoctorServiceDetailInfoDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.PatientInfoDTO;
import com.jd.pop.patient.client.domain.PatientTagInfoParam;
import com.jd.pop.patient.client.service.PatientInfoManageService;
import com.jd.pop.patient.client.service.PatientTagInfoService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;

/**
 * @author wangmeng247
 * @date 2019/12/11 16:41:23
 */
@Service
public class AntServiceImpl implements AntService {
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    WxServiceRpc wxServiceRpc;

    @Autowired
    JdXkService jdXkService;

    @Autowired
    DiagInfoManExport diagInfoManExport;
    /**
     * 商品服务
     */
    @Autowired
    ProductInfoRpc productInfoRpc;

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * patientTagInfoService
     */
    @Autowired
    private PatientTagInfoService patientTagInfoService;
    /**
     * 医生服务
     */
    @Resource
    private DoctorExportToDoctorAppService doctorExportToDoctorAppService;

    @Resource
    DuccUtil duccUtil;
    /**
     * healthDataService abc
     */
    @Autowired
    private HealthDataService healthDataService;
    /**
     * stableDiagOrderExport 定向单服务
     */
    @Autowired
    private StableDiagOrderExport stableDiagOrderExport;

    /**
     * userAccountForAppExportServiceRpc
     */
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    /**
     * memberInfoExport
     */
    @Autowired
    private MemberInfoExport memberInfoExport;
    /**
     * doctorInfoForDiagExportService
     */
    @Autowired
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    /**
     * 健康档案信息
     */
    @Autowired
    private PatientInfoManageService patientInfoManageService;

    /**
     * doctorPatientRelationExport
     */
    @Autowired
    private DoctorPatientRelationExport doctorPatientRelationExport;

    /**
     * nethpDiagInfoExportService
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;
    /**
     * PatientDoctorRelationExport
     */
    @Autowired
    private PatientDoctorRelationExport patientDoctorRelationExport;

    /**
     * dongDongMessageExport
     */
    @Autowired
    private DongDongMessageExport dongDongMessageExport;

    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    /**
     * 取消
     */
    private static final Integer CANCEL = 3;
    /**
     * 已完成
     */
    private static final Integer FINISH = 17;
    /**
     * 已付款
     */
    private static final Integer PAY = 16;
    /**
     * 是vip
     */
    private final static Integer isvip = 2;
    /**
     * 默认蚂蚁sku
     */
    private static final Long DEFAULTSKUID = 9104023L;
    /**
     * 默认蚂蚁的医生pin
     */
    private static final String DEFAULTPIN = "jd_uWGbGXJRzBTs";
    /**
     * 蚂蚁用户的病情描述
     */
    private static final String ANTDISEASEDESC = "慢病管理";


    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>>> AntResultModel_TYPE = new TypeReference<AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>>>() {
    };

    /**
     * map类型
     */
    private static final TypeReference<AntOrderInfo<List<AntSkuInfo>>> AntOrderInfo_TYPE = new TypeReference<AntOrderInfo<List<AntSkuInfo>>>() {
    };

    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<List<BloodSugarRecordDTO>>> AntResultModel_bloodSugarRecord_TYPE = new TypeReference<AntResponseVo<List<BloodSugarRecordDTO>>>() {
    };
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<List<DailyTaskDTO>>> AntResultModel_dailyTaskDTO_TYPE = new TypeReference<AntResponseVo<List<DailyTaskDTO>>>() {
    };
    /**
     * String类型
     */
    private static final TypeReference<AntResponseVo<String>> AntResultModel_String_TYPE = new TypeReference<AntResponseVo<String>>() {
    };

    private static final String defaultImg = "jfs/t1/106113/6/13028/4196/5e54b51fE86c0c2d3/a4500e1402bff4a9.png";

    private static final String imgPre = "https://img30.360buyimg.com/yiyaoapp/";

    /**
     * @param antRequestVo
     * @return
     */
    @Override
    public List<SkuInfoDTO> getAntSkuInfoList(AntRequestVo antRequestVo) {
        String openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
        if (StringUtil.hasBlank(openId)) {
            openId = "123456";
        }
        Map<String, String> map = new HashMap<>();
        map.put("openId", openId);
        if (StringUtil.hasBlank(antRequestVo.getKeyWord())) {
            map.put("inputContent", "");
        } else {
            map.put("inputContent", antRequestVo.getKeyWord());
        }
        logger.info("AntServiceImpl-->getAntSkuInfoList-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getProductInfo", JsonUtil.toJSONString(map), "/api/shop/getProductInfo");
        logger.info("AntServiceImpl-->getAntSkuInfoList-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        List<SkuInfoDTO> skuInfoDTOList = new ArrayList<>();
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            AntResultModel<List<AntResponseSkuInfo>> antResultModel = antResponseVo.getResult_model();
            if (antResultModel != null) {
                List<AntResponseSkuInfo> antResponseSkuInfoList = antResultModel.getSkuIdInfo();
                if (CollectionUtil.isNotEmpty(antResponseSkuInfoList)) {
                    for (AntResponseSkuInfo antResponseSkuInfo : antResponseSkuInfoList) {
                        SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
                        skuInfoDTO.setFacilitatorId(Long.valueOf(antResultModel.getFacilitatorId()));
                        skuInfoDTO.setSubUnionId(antResultModel.getSubUnionId());
                        skuInfoDTO.setSkuId(Long.valueOf(antResponseSkuInfo.getSkuId()));
                        skuInfoDTO.setVip(antResponseSkuInfo.getTypeId());
                        productInfoRpc.getSkuInfoDTOForAnt(skuInfoDTO);
                        if (skuInfoDTO.getJdPrice() != null && skuInfoDTO.getJdPrice().compareTo(BigDecimal.ZERO) > 0) {
                            skuInfoDTOList.add(skuInfoDTO);
                        }
                    }
                }
            }
        }

        return skuInfoDTOList;
    }

    /**
     * @param antRequestVo
     * @return
     */
    @Override
    public SkuInfoDTO getSkuDetailUrl(AntRequestVo antRequestVo) {
        SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
        String preUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "antSkuPreUrl", "https://item.m.jd.com/product/%s.html");
        String skuDetailUrl = String.format(preUrl, antRequestVo.getSkuId());
        skuInfoDTO.setSkuDetailUrl(skuDetailUrl);
        return skuInfoDTO;
    }

    /**
     * 查询订单
     *
     * @param antOrderESQueryExportParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.patient.AntServiceImpl.listAntOrderDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Pagination<AntOrderDetailVO> listAntOrderDetail(AntOrderESQueryExportParam antOrderESQueryExportParam) {
        logger.info("AntServiceImpl-->listAntOrderDetail-->before-->antOrderESQueryExportParam:{}", JsonUtil.toJSONString(antOrderESQueryExportParam));
        JsfResult<Pagination<AntOrderDetailVO>> result = diagInfoManExport.listAntOrderDetail(antOrderESQueryExportParam);
        logger.info("AntServiceImpl-->listAntOrderDetail-->after-->result:{}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            return result.getData();
        }
        return null;
    }

    /**
     * 聚合查询 服务商信息
     *
     * @param antOrderESQueryExportParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.patient.AntServiceImpl.listAntOrderFee", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Pagination<AntOrderFeeVO> listAntOrderFee(AntOrderESQueryExportParam antOrderESQueryExportParam) {
        logger.info("AntServiceImpl-->listAntOrderFee-->before-->antOrderESQueryExportParam:{}", JsonUtil.toJSONString(antOrderESQueryExportParam));
        JsfResult<Pagination<AntOrderFeeVO>> result = diagInfoManExport.listAntOrderFee(antOrderESQueryExportParam);
        logger.info("AntServiceImpl-->listAntOrderFee-->after-->result:{}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            return result.getData();
        }
        return null;
    }

    /**
     * 查询单条订单信息
     *
     * @param orderId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.patient.AntServiceImpl.getAntOrderInfoByOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AntOrderInfoDTO getAntOrderInfoByOrderId(Long orderId) {
        logger.info("AntServiceImpl-->getAntOrderInfoByOrderId-->before-->orderId:{}", JsonUtil.toJSONString(orderId));
        JsfResult<AntOrderInfoDTO> result = diagInfoManExport.getAntOrderInfoByOrderId(RxClientUtil.getRxClientDTO(null), orderId);
        logger.info("AntServiceImpl-->getAntOrderInfoByOrderId-->after-->result:{}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            return result.getData();
        }
        return null;
    }

    /**
     * 同步蚂蚁订单信息
     *
     * @param orderId
     * @return
     */
    @Override
    public Boolean syncOrderStatusToAnt(Long orderId) {
        AntOrderInfoDTO antOrderInfoDTO = this.getAntOrderInfoByOrderId(orderId);
        if (antOrderInfoDTO == null) {
            return true;
        }
        Integer orderStatus = antOrderInfoDTO.getOrderStatus();
        if (FINISH.equals(orderStatus) || PAY.equals(orderStatus) || CANCEL.equals(orderStatus)) {
            String antBusinessData = antOrderInfoDTO.getAntBusinessData();
            JSONObject jsonObject = JsonUtil.parseObject(antBusinessData);
            String antOrderJDXK = jsonObject.getString("antOrderJDXK");
            logger.info("AntServiceImpl-->syncOrderStatusToAnt-->antOrderJDXK:{}", antOrderJDXK);
            AntOrderInfo<List<AntSkuInfo>> antOrderInfo = JsonUtil.parseObject(antOrderJDXK, AntOrderInfo_TYPE);
            logger.info("AntServiceImpl-->syncOrderStatusToAnt-->antOrderInfo:{}", JsonUtil.toJSONStringWithDateFormat(antOrderInfo));
            SyncAntOrderInfo syncAntOrderInfo = new SyncAntOrderInfo();
            syncAntOrderInfo.setCreated(antOrderInfo.getCreated());
            syncAntOrderInfo.setOpenId(antOrderInfoDTO.getOpenid());
            syncAntOrderInfo.setOrderEmt(antOrderInfo.getOrderEmt());
            syncAntOrderInfo.setOrderFinishTime(antOrderInfo.getOrderFinishTime());
            syncAntOrderInfo.setOrderId(antOrderInfo.getOrderId().toString());
            syncAntOrderInfo.setOrderTime(antOrderInfo.getOrderTime());
            syncAntOrderInfo.setPrice(antOrderInfo.getPrice());
            syncAntOrderInfo.setSkuNum(antOrderInfoDTO.getSkuNum());
            syncAntOrderInfo.setFacilitatorId(antOrderInfoDTO.getFacilitatorId());
            syncAntOrderInfo.setSubUnionId(antOrderInfoDTO.getSubUnionId());
            List<SyncAntSkuInfo> syncAntSkuInfoList = new ArrayList<>();
            syncAntOrderInfo.setSkuInfoList(syncAntSkuInfoList);

            List<AntSkuInfo> antSkuInfoList = antOrderInfo.getSkuInfoList();
            if (CollectionUtil.isNotEmpty(antSkuInfoList)) {
                for (AntSkuInfo antSkuInfo : antSkuInfoList) {
                    SyncAntSkuInfo syncAntSkuInfo = new SyncAntSkuInfo();
                    if (antSkuInfo.getSkuReturnNum() == null) {
                        antSkuInfo.setSkuReturnNum(0);
                    }
                    syncAntSkuInfo.setSkuReturnNum(antSkuInfo.getSkuReturnNum());
                    syncAntSkuInfo.setSkuId(antSkuInfo.getSkuId().toString());
                    syncAntSkuInfo.setSkuNum(antSkuInfo.getSkuNum());
                    syncAntSkuInfoList.add(syncAntSkuInfo);
                    if (antSkuInfo.getSkuReturnNum() != null && antSkuInfo.getSkuReturnNum() > 0) {
                        orderStatus = CANCEL;
                    }
                }
            }
            syncAntOrderInfo.setOrderStatus(orderStatus);
            logger.info("AntServiceImpl-->syncOrderStatusToAnt-->param:{}", JsonUtil.toJSONStringWithDateFormat(syncAntOrderInfo));
            String result = AntHttpClientUtil.post("syncOrderStatus", JsonUtil.toJSONStringWithDateFormat(syncAntOrderInfo), "/api/shop/syncOrderStatus");
            logger.info("AntServiceImpl-->syncOrderStatusToAnt-->result:{}", result);
            AntResponseVo antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
            if (antResponseVo != null && antResponseVo.isSuccess()) {
                return true;
            } else {
                logger.info("AntServiceImpl-->syncOrderStatusToAnt-->result false");
                return false;
            }
        }
        return true;
    }

    /**
     * vip弹窗
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public Boolean vipTip(AntRequestVo antRequestVo) {
        String openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
        if (StringUtil.hasBlank(openId)) {
            return false;
        }
        Map<String, String> map = new HashMap<>();
        map.put("openId", openId);
        logger.info("AntServiceImpl-->vipTip-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("checkUserIsVip", JsonUtil.toJSONString(map), "/api/shop/checkUserIsVip");
        logger.info("AntServiceImpl-->vipTip-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            AntResultModel antResultModel = antResponseVo.getResult_model();
            if (antResultModel != null && antResultModel.isVip()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取血糖仪记录信息
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public List<BloodSugarRecordDTO> getBloodSugarRecord(AntRequestVo antRequestVo) {
        if (antRequestVo.getDays() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("days", antRequestVo.getDays());
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        map.put("openId", openId);

        logger.info("AntServiceImpl-->getBloodSugarRecord-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getBloodSugarRecordInfo", JsonUtil.toJSONString(map), "/api/patient/getBloodSugarRecordInfo");
        logger.info("AntServiceImpl-->getBloodSugarRecord-->result:{}", result);
        AntResponseVo<List<BloodSugarRecordDTO>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_bloodSugarRecord_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            return antResponseVo.getResult_model();
        }
        return null;
    }

    /**
     * 获取血糖仪记录信息
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public List<DailyTaskDTO> getDailyTaskInfo(AntRequestVo antRequestVo) {
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);

        logger.info("AntServiceImpl-->getDailyTaskInfo-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getDailyTaskInfo", JsonUtil.toJSONString(map), "/api/patient/getDailyTaskInfo");
        logger.info("AntServiceImpl-->getDailyTaskInfo-->result:{}", result);
        AntResponseVo<List<DailyTaskDTO>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_dailyTaskDTO_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            return antResponseVo.getResult_model();
        }
        return null;
    }

    /**
     * 获取血糖仪记录信息
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public AntResultModel checkPatientIsExit(AntRequestVo antRequestVo) {
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);
        logger.info("AntServiceImpl-->checkPatientIsExit-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("checkPatientIsExit", JsonUtil.toJSONString(map), "/api/patient/checkPatientIsExit");
        logger.info("AntServiceImpl-->checkPatientIsExit-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            return antResponseVo.getResult_model();
        }
        return null;
    }

    /**
     * 获取血糖测量总数
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public AntResultModel getSugarStatistics(AntRequestVo antRequestVo) {
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);
        logger.info("AntServiceImpl-->getSugarStatistics-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getSugarStatistics", JsonUtil.toJSONString(map), "/api/patient/getSugarStatistics");
        logger.info("AntServiceImpl-->getSugarStatistics-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            return antResponseVo.getResult_model();
        }
        return null;
    }

    /**
     * 获取名人名言
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public AntResultModel getFamous(AntRequestVo antRequestVo) {
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);
        logger.info("AntServiceImpl-->getFamous-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getfamous", JsonUtil.toJSONString(map), "/api/famoussaying/getfamous");
        logger.info("AntServiceImpl-->getFamous-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            return antResponseVo.getResult_model();
        }
        return null;
    }

    /**
     * 获取医生关键信息
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public AntResultModel getDoctorAndIm(AntRequestVo antRequestVo) {
        String openId = antRequestVo.getOpenId();
        if (StringUtil.hasBlank(openId)) {
            openId = wxServiceRpc.getOpenIdByPin(getAppId(), antRequestVo.getUserPin());
            if (StringUtil.hasBlank(openId)) {
                openId = "123456";
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);
        logger.info("AntServiceImpl-->getDoctorAndIm-->入参:{}", JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("getdoctorandim", JsonUtil.toJSONString(map), "/api/patient/getdoctorandim");
        logger.info("AntServiceImpl-->getDoctorAndIm-->result:{}", result);
        AntResponseVo<AntResultModel<List<AntResponseSkuInfo>>> antResponseVo = JsonUtil.parseObject(result, AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()) {
            AntResultModel<List<AntResponseSkuInfo>> antResultModel = antResponseVo.getResult_model();
            if (antResultModel != null) {
                antResultModel.setDoctorImgUrl(imgPre + defaultImg);
            }
            if (!StringUtil.hasBlank(antResultModel.getOpenId())) {
                String doctorPin = wxServiceRpc.getPinByOpenId(getDoctorAppId(), antResultModel.getOpenId());
                if (!StringUtil.hasBlank(doctorPin)) {
                    QualificationDTO qualificationDTO = getQualificationByPin(doctorPin);
                    if (qualificationDTO != null && !StringUtil.hasBlank(qualificationDTO.getImg())) {
                        antResultModel.setDoctorImgUrl(imgPre + qualificationDTO.getImg());
                    }
                }
            }
            return antResultModel;
        }
        return null;
    }

    private QualificationDTO getQualificationByPin(String doctorPin) {
        logger.info("AntServiceImpl-->getQualificationByPin doctorPin={}", doctorPin);
        Result<QualificationDTO> rpcResult = doctorExportToDoctorAppService.getQualificationByPin(doctorPin);
        logger.info("AntServiceImpl-->getQualificationByPin rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (null != rpcResult && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode())) {
            return rpcResult.getData();
        }
        return null;
    }

    /**
     * 更新openId
     *
     * @param openidReplaceParam
     * @return
     */
    @Override
    public Boolean updateOpenId(OpenidReplaceParam openidReplaceParam) {
        Boolean result = wxServiceRpc.updateOpenId(openidReplaceParam);
        return result;
    }

    private String getAppId() {
        String appId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "patientAppId", "wx6f9b5e890a04d650");
        return appId;
    }

    private String getDoctorAppId() {
        String appId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctorAppId", "wx1f421573f174c379");
        return appId;
    }

    @Override
    public Long recordDiabetesCenterPV() {
        return jimRedisService.inc(RedisConstant.KEY_PV_ANT_DIABETES_CENTER);
    }

    @Override
    public Boolean antUserBind(AntUserBindDTO antUserBindDTO) {
        // 查询蚂蚁患者数据
        AntPatientVo antPatientVo = getAntPatientVo(antUserBindDTO.getOpenId());
        if (antPatientVo == null) {
            logger.info("AntServiceImpl-->antUserBind  ignore user");
            return true;
        }
        // 创建健康档案
        Long patientId = creatAntPatient(antPatientVo, antUserBindDTO);
        // 查询医生信息   根据医生opId
        String doctorPin = getAntDoctorPin(antPatientVo.getDoctorOpenId());
        Long skuId = getDoctorSkuId(doctorPin);
        // 创建医患关系，下 诊后订单
        Long diagId = createAntNhpOrder(antUserBindDTO.getUserPin(), doctorPin, patientId, antPatientVo.getPatientName(), skuId);

        // 创建会员信息
        creatAntMember(diagId, antUserBindDTO.getUserPin(), doctorPin, antPatientVo);
        // 通知同步血糖数据、标签数据
        noticeAnt(antPatientVo, antUserBindDTO, patientId.toString());

        // 返回成功
        return true;
    }

    @Override
    public Boolean patientSyncAbc(String encryptParam) {

        try {
            logger.info("AntServiceImpl-->patientSyncAbc sendMessage={}", encryptParam);
            // 发送血糖数据
            AiBaseRequest aiBaseRequest = new AiBaseRequest();
            aiBaseRequest.setParams(JsonUtil.parseObject(encryptParam));
            HealthDataResponse healthDataResponse = healthDataService.antDoctor(aiBaseRequest);
            String s = JsonUtil.toJSONStringWithDateFormat(healthDataResponse);
            logger.info("AntServiceImpl-->patientSyncAbc sendMessage healthDataResponse {}", s);
            int bizCode = healthDataResponse.getBizCode();
            return bizCode == 1;
        } catch (Throwable t) {
            logger.error("AntServiceImpl-->patientSyncAbc sendMessage error", t);
        }
        return false;
    }

    @Override
    public String queryAbc(String encryptParam) {

        try {
            logger.info("AntServiceImpl-->queryAbc sendMessage={}", encryptParam);
            // 发送血糖数据
            AiBaseRequest aiBaseRequest = new AiBaseRequest();
            aiBaseRequest.setUmpSource("nethp");
            aiBaseRequest.setParams(JsonUtil.parseObject(encryptParam));
            HealthDataResponse healthDataResponse = healthDataService.getHealthData(aiBaseRequest);
            String s = JsonUtil.toJSONStringWithDateFormat(healthDataResponse);
            logger.info("AntServiceImpl-->queryAbc sendMessage healthDataResponse {}", s);
            return s;
        } catch (Throwable t) {
            logger.error("AntServiceImpl-->patientSyncAbc sendMessage error", t);
        }
        return "";

    }

    @Override
    public Boolean patientSyncTag(String encryptParam) {

        try {
            logger.info("AntServiceImpl-->patientSyncAbc sendMessage={}", encryptParam);
            JSFClientInfo info = RxClientUtil.getJSFClientInfo1("com.jd.newnethp.diag.front.center.service.patient.ant.impl.AntServiceImpl.patientSyncTag", "");
            List<PatientTagInfoParam> patientTagInfoParam = JsonUtil.parseArray(encryptParam, PatientTagInfoParam.class);

            // 发送患者标签数据
            com.jd.pop.patient.client.domain.JsfResult<Boolean> booleanJsfResult = patientTagInfoService.savePatientTagInfo(patientTagInfoParam, info);

            String s = JsonUtil.toJSONStringWithDateFormat(booleanJsfResult);
            logger.info("AntServiceImpl-->patientSyncAbc sendMessage healthDataResponse {}", s);
            String code = booleanJsfResult.getCode();
            return "0".equals(code) && booleanJsfResult.getData() != null && booleanJsfResult.getData();
        } catch (Throwable t) {
            logger.error("AntServiceImpl-->patientSyncAbc sendMessage error", t);
        }
        return false;
    }

    @Override
    public com.jd.medicine.b2c.base.export.domain.Result getAntDoctor(String userPin) {
        List<AntPatientDoctorDetailDTO> dtos = getAntPatientDoctorDetailDTO(userPin);
        return JsfResultUtil.buildSuccessJsfResult(dtos);
    }

    private List<AntPatientDoctorDetailDTO> getAntPatientDoctorDetailDTO(String userPin) {

        //需要查询的sid集合
        List<String> sids = new ArrayList<>();
        //查询老的会员数据
        SidMemberInfoVo sidMemberInfoVo = getSidMemberInfoVo(userPin);
        if (sidMemberInfoVo != null) {
            if (StringUtil.isNotEmpty(sidMemberInfoVo.getSid())) {
                sids.add(sidMemberInfoVo.getSid());
            }
        }
        // 查询权益数据  sid   权益
        UserBeneficialDetailResult beneficialDetailDTOMap = getUserBeneficialDetailDTO(userPin);
        for (Map.Entry<String, UserBeneficialDetailDTO> entry : beneficialDetailDTOMap.userBeneficialDetailDTOMap.entrySet()) {
            String sidben = entry.getKey();
            if (StringUtil.isEmpty(sidben)) {
                continue;
            }
            sids.add(sidben);
        }

        //查询会话信息
        com.jd.medicine.b2c.base.export.domain.Result<List<PatientDoctorDetailDTO>> bySid = patientDoctorRelationExport.getPatientDoctorBySids(RxClientUtil.getRxClientDTO(""), userPin, sids);
        logger.info("AntServiceImpl-->getAntDoctor getPatientDoctorBySid {}", JsonUtil.toJSONStringWithDateFormat(bySid));
        Map<String, PatientDoctorDetailDTO> sidDataMap = getPatientDoctorDetailDTOMap(bySid.getData());


        List<AntPatientDoctorDetailDTO> dtos = new ArrayList<>();
        //添加权益
        addUserBeneficialDetailDTO(dtos, beneficialDetailDTOMap, sidDataMap);
        // 添加会员
        addSidMemberInfoVo(dtos, sidMemberInfoVo, sidDataMap);
        // 添加默认
        addDefault(dtos, sidMemberInfoVo, sidDataMap);

        return dtos;
    }

    /**
     * 默认
     */
    private void addDefault(List<AntPatientDoctorDetailDTO> dtos, SidMemberInfoVo sidMemberInfoVo, Map<String, PatientDoctorDetailDTO> sidDataMap) {
        if (CollectionUtil.isNotEmpty(dtos)) {
            return;
        }
        if (sidMemberInfoVo == null) {
            return;
        }
        String businessField = sidMemberInfoVo.getMemberInfoDTO().getBusinessField();
        if (StringUtil.isNotEmpty(businessField)) {
            JSONObject object = JsonUtil.parseObject(businessField);
            Integer vipFlag = object.getInteger("vipFlag");

            PatientDoctorDetailDTO patientDoctorDetailDTO = sidDataMap.get(sidMemberInfoVo.getSid());
            if (patientDoctorDetailDTO == null) {
                return;
            }
            AntPatientDoctorDetailDTO antPatientDoctorDetailDTO = new AntPatientDoctorDetailDTO();
            BeanUtil.copyProperties(patientDoctorDetailDTO, antPatientDoctorDetailDTO);
            antPatientDoctorDetailDTO.setVipFlag(vipFlag);
            antPatientDoctorDetailDTO.setVipTime(object.getLong("vipTime"));
            dtos.add(antPatientDoctorDetailDTO);
        }

    }

    private void addSidMemberInfoVo(List<AntPatientDoctorDetailDTO> dtos, SidMemberInfoVo sidMemberInfoVo, Map<String, PatientDoctorDetailDTO> sidDataMap) {
        if (sidMemberInfoVo == null) {
            return;
        }
        String businessField = sidMemberInfoVo.getMemberInfoDTO().getBusinessField();
        if (StringUtil.isNotEmpty(businessField)) {
            JSONObject object = JsonUtil.parseObject(businessField);
            Integer vipFlag = object.getInteger("vipFlag");
            // 不忽略  且 不是会员
            if (!isvip.equals(vipFlag)) {
                return;
            }
            PatientDoctorDetailDTO patientDoctorDetailDTO = sidDataMap.get(sidMemberInfoVo.getSid());
            if (patientDoctorDetailDTO == null) {
                return;
            }
            AntPatientDoctorDetailDTO antPatientDoctorDetailDTO = new AntPatientDoctorDetailDTO();
            BeanUtil.copyProperties(patientDoctorDetailDTO, antPatientDoctorDetailDTO);

            antPatientDoctorDetailDTO.setVipFlag(vipFlag);
            antPatientDoctorDetailDTO.setVipTime(object.getLong("vipTime"));
            dtos.add(antPatientDoctorDetailDTO);
        }
    }

    private void addUserBeneficialDetailDTO(List<AntPatientDoctorDetailDTO> dtos,UserBeneficialDetailResult userBeneficialDetailResult, Map<String, PatientDoctorDetailDTO> sidDataMap) {
        if (userBeneficialDetailResult == null) {
            return;
        }
        List<AntPatientDoctorDetailDTO> results = new ArrayList<>();
        Map<String, UserBeneficialDetailDTO> beneficialDetailDTOMap = userBeneficialDetailResult.userBeneficialDetailDTOMap;
        Set<Map.Entry<String, UserBeneficialDetailDTO>> entrySet = beneficialDetailDTOMap.entrySet();
        //已经使用
        for (Map.Entry<String, UserBeneficialDetailDTO> dtoEntry : entrySet) {
            String sid = dtoEntry.getKey();
            UserBeneficialDetailDTO value = dtoEntry.getValue();
            PatientDoctorDetailDTO doctorDetailDTO = sidDataMap.get(sid);
            if (doctorDetailDTO == null) {
                continue;
            }
            AntPatientDoctorDetailDTO antPatientDoctorDetailDTO = new AntPatientDoctorDetailDTO();
            BeanUtil.copyProperties(doctorDetailDTO, antPatientDoctorDetailDTO);

            antPatientDoctorDetailDTO.setBeneficialFlag(2);
            antPatientDoctorDetailDTO.setBeneficialId(value.getBeneficialId());
            antPatientDoctorDetailDTO.setBeneficialLimitTime(value.getExpiryDate().getTime());
            antPatientDoctorDetailDTO.setSkuId(value.getSkuId());
            results.add(antPatientDoctorDetailDTO);
        }
        //未使用
        for (UserBeneficialDetailDTO userBeneficialDetailDTO : userBeneficialDetailResult.userBeneficialDetailDTOS) {
            PatientDoctorDetailDTO doctorDetailDTO = new PatientDoctorDetailDTO();
            //查询医生信息
            DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(userBeneficialDetailDTO.getRelationId());
            if (doctorBaseDTO == null) {
                continue;
            }
            doctorDetailDTO.setDoctorName(doctorBaseDTO.getDocName());
            doctorDetailDTO.setDoctorPortrait(doctorBaseDTO.getDocHeadPic());
            doctorDetailDTO.setHospital(doctorBaseDTO.getHospitalName());
            doctorDetailDTO.setDoctorTitle(doctorBaseDTO.getDocTitleName());
            doctorDetailDTO.setDepartment(doctorBaseDTO.getDepartName());

            AntPatientDoctorDetailDTO antPatientDoctorDetailDTO = new AntPatientDoctorDetailDTO();
            BeanUtil.copyProperties(doctorDetailDTO, antPatientDoctorDetailDTO);

            antPatientDoctorDetailDTO.setBeneficialFlag(2);
            antPatientDoctorDetailDTO.setBeneficialId(userBeneficialDetailDTO.getBeneficialId());
            antPatientDoctorDetailDTO.setBeneficialLimitTime(userBeneficialDetailDTO.getExpiryDate().getTime());
            antPatientDoctorDetailDTO.setSkuId(userBeneficialDetailDTO.getSkuId());
            results.add(antPatientDoctorDetailDTO);
        }
        dtos.addAll(results);
    }

    private Map<String, PatientDoctorDetailDTO> getPatientDoctorDetailDTOMap(List<PatientDoctorDetailDTO> data) {
        Map<String, PatientDoctorDetailDTO> doctorDetailDTOMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(data)) {
            for (PatientDoctorDetailDTO datum : data) {
                if (datum == null || StringUtil.isBlank(datum.getSid())) {
                    continue;
                }
                doctorDetailDTOMap.put(datum.getSid(), datum);
            }
        }
        return doctorDetailDTOMap;
    }

    @Override
    public Boolean patientSync(String encryptParam) {
        //openId 和appid
        AntUserBindDTO antUserBindDTO = JsonUtil.parseObject(encryptParam, AntUserBindDTO.class);
        // 查询绑定的用户pin
        String pinByOpenId = wxServiceRpc.getPinByOpenId(antUserBindDTO.getAppId(), antUserBindDTO.getOpenId());
        antUserBindDTO.setUserPin(pinByOpenId);

        return antUserBind(antUserBindDTO);
    }

    @Override
    public boolean getSyncState(String pin, String appId) {
        Integer bind = 1;
        Map<String, Object> map = new HashMap<>();
        map.put("pin", pin);
        String result = AntHttpClientUtil.post("getSyncState", JsonUtil.toJSONStringWithDateFormat(map), "/api/patient/getSyncState");
        boolean isBind = false;
        logger.info("AntServiceImpl-->getSyncState result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (StringUtil.isNotEmpty(result)) {
            AntResponseVo<String> responseVo = JsonUtil.parseObject(result, AntResultModel_String_TYPE);
            String model = responseVo.getResult_model();
            if (responseVo.isSuccess() && StringUtil.isNotEmpty(model)) {
                JSONObject parseObject = JsonUtil.parseObject(model);
                if (parseObject != null) {
                    isBind = bind.equals(parseObject.getInteger("State"));
                }
            }
        }
        if (!isBind) {
            AntUserBindDTO antUserBindDTO = new AntUserBindDTO();
            String openIdByPin = wxServiceRpc.getOpenIdByPin(appId, pin);
            antUserBindDTO.setUserPin(pin);
            antUserBindDTO.setAppId(appId);
            antUserBindDTO.setOpenId(openIdByPin);
            antUserBind(antUserBindDTO);
        }
        return isBind;
    }

    @Override
    public com.jd.medicine.b2c.base.export.domain.Result getNewPatient(String appId, String openId) {
        appId = getAppId();
        String pinByOpenId = wxServiceRpc.getPinByOpenId(appId, openId);
        List<AntPatientDoctorDetailDTO> detailDTO = getAntPatientDoctorDetailDTO(pinByOpenId);
        if (CollectionUtil.isNotEmpty(detailDTO)) {
            AntPatientDoctorDetailDTO dto = detailDTO.get(0);
            dto.setUserPin(pinByOpenId);
            dto.setAppId(appId);
            String value = JsonUtil.toJSONStringWithDateFormat(dto);
            String encrypt = AesUtil.encrypt(value, FrontConstant.ANTDOCTOR_AES_KEY);
            return JsfResultUtil.buildSuccessJsfResult(encrypt);
        }
        return JsfResultUtil.buildJsfFaultResult();
    }

    /**
     * 获取用户的信息
     *
     * @param userPin 用户pin
     * @return sid, 权益信息
     */
    private UserBeneficialDetailResult getUserBeneficialDetailDTO(String userPin) {
        Map<String, UserBeneficialDetailDTO> tempMap = new LinkedHashMap<>();
        List<UserBeneficialPackageDTO> packageDTOS = userAccountForAppExportServiceRpc.queryBeneficialPackage(userPin, BeneficialProviderEnum.JD_CHRONIC_DISEASES_BLOOD_SUGAR.getCode(), null);
        List<String> ruleKeyList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(packageDTOS)) {
            for (UserBeneficialPackageDTO packageDTO : packageDTOS) {
                List<UserBeneficialDetailDTO> dtoList = packageDTO.getUserBeneficialDetailDTOList();
                for (UserBeneficialDetailDTO detailDTO : dtoList) {
                    String ruleKey9 = DongDongSIdUtil.genGidRuleKey9(userPin, detailDTO.getBeneficialId(), DongDongSIdUtil.SID_STYLE_GROUP_RIGHTSID_AND_USERPIN);
                    tempMap.put(ruleKey9, detailDTO);
                    ruleKeyList.add(ruleKey9);
                }
            }
        }

        Map<String, UserBeneficialDetailDTO> resultMap = new LinkedHashMap<>();
        List<UserBeneficialDetailDTO> resultList = new ArrayList<>();
        //规则转换gid
        com.jd.medicine.b2c.base.export.domain.Result<Map<String, String>> byRkeys = dongDongMessageExport.queryByRkeys(RxClientUtil.getRxClientDTO(""), ruleKeyList);
        logger.info("AntServiceImpl-->getUserBeneficialDetailDTO param={}, result={}", ruleKeyList, JsonUtil.toJSONStringWithDateFormat(byRkeys));
        if (byRkeys.getData() != null) {
            Map<String, String> map = byRkeys.getData();

            for (String ruleKey : ruleKeyList) {
                UserBeneficialDetailDTO userBeneficialDetailDTO = tempMap.get(ruleKey);
                String sid = map.get(ruleKey);
                if (StringUtil.isNotBlank(sid)) {
                    resultMap.put(sid, userBeneficialDetailDTO);
                } else {
                    resultList.add(userBeneficialDetailDTO);
                }
            }
        }

        UserBeneficialDetailResult userBeneficialDetailResult = new UserBeneficialDetailResult();
        userBeneficialDetailResult.userBeneficialDetailDTOMap = resultMap;
        userBeneficialDetailResult.userBeneficialDetailDTOS = resultList;
        return userBeneficialDetailResult;

    }

    class  UserBeneficialDetailResult {
        /**
         * 已经使用的权益
         */
        private Map<String, UserBeneficialDetailDTO> userBeneficialDetailDTOMap;
        /**
         * 未使用的权益
         */
        private List<UserBeneficialDetailDTO> userBeneficialDetailDTOS;
    }
    private SidMemberInfoVo getSidMemberInfoVo(String userPin) {
        MemberInfoDTO paramDto = new MemberInfoDTO();
        paramDto.setPatientPin(userPin);
        paramDto.setMemberType(1);
        com.jd.medicine.b2c.base.export.domain.Result<List<MemberInfoDTO>> listResult = memberInfoExport.queryByCondition(paramDto);
        logger.info("AntServiceImpl-->getAntDoctor MemberInfoDTO {}", JsonUtil.toJSONStringWithDateFormat(listResult));
        List<MemberInfoDTO> data = listResult.getData();
        if (data != null && data.size() > 0) {
            SidMemberInfoVo sidMemberInfoVo = new SidMemberInfoVo();
            MemberInfoDTO memberInfoDTO = data.get(0);
            sidMemberInfoVo.setMemberInfoDTO(memberInfoDTO);

            Long diagId = memberInfoDTO.getDiagId();
            //查询sid
            com.jd.medicine.b2c.base.export.domain.Result<DiagInfoDTO> infoByDiagId = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
            logger.info("AntServiceImpl-->getAntDoctor getNethpDiagInfoByDiagId {}", JsonUtil.toJSONStringWithDateFormat(infoByDiagId));
            String sid = infoByDiagId.getData().getSid();
            sidMemberInfoVo.setSid(sid);
            return sidMemberInfoVo;
        }
        return null;
    }

    /**
     * 获取医生skuId
     *
     * @param doctorPin 医生pin
     */
    private Long getDoctorSkuId(String doctorPin) {
        com.jd.pop.nethp.base.export.JsfResult<DoctorDetailInfoDTO> doctorInfoByPin = doctorInfoForDiagExportService.getDoctorInfoByPin(doctorPin);
        if (doctorInfoByPin != null && doctorInfoByPin.getData() != null) {
            DoctorDetailInfoDTO data = doctorInfoByPin.getData();
            List<DoctorServiceDetailInfoDTO> dtoList = data.getDoctorServiceDetailInfoDTOList();
            for (DoctorServiceDetailInfoDTO doctorServiceDetailInfoDTO : dtoList) {
                if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceDetailInfoDTO.getServiceTypeId())
                        && BusinessTypeEnum.AFTER_IMAGE_TEXT.getType().equals(doctorServiceDetailInfoDTO.getBusinessTypeId())) {
                    return doctorServiceDetailInfoDTO.getSkuId();
                }
            }
        }
        return DEFAULTSKUID;
    }

    /**
     * 获取医生pin
     *
     * @param dopenid openid
     */
    private String getAntDoctorPin(String dopenid) {
        if (StringUtil.isEmpty(dopenid)) {
            return DEFAULTPIN;
        }
        String pin = wxServiceRpc.getPinByOpenId(getDoctorAppId(), dopenid);
        if (StringUtil.isEmpty(pin)) {
            return DEFAULTPIN;
        }
        return pin;
    }

    /**
     * 创建会员信息
     */
    private void creatAntMember(Long diagId, String userPin, String doctorPin, AntPatientVo antPatientVo) {
        Date now = new Date();
        Date vipEndTime = now;
        if (isvip.equals(antPatientVo.getVip())) {
            vipEndTime = antPatientVo.getVipInvalidDate();
        }

        MemberInfoDTO memberInfoDTO = new MemberInfoDTO();
        memberInfoDTO.setDiagId(diagId);
        memberInfoDTO.setPatientPin(userPin);
        memberInfoDTO.setDoctorPin(doctorPin);
        memberInfoDTO.setMemberType(1);
        memberInfoDTO.setMemberStartTime(now);
        memberInfoDTO.setMemberEndTime(vipEndTime);

        JSONObject object = new JSONObject();
        object.put("vipFlag", antPatientVo.getVip());
        if (isvip.equals(antPatientVo.getVip())) {
            object.put("vipTime", vipEndTime.getTime());
        }
        memberInfoDTO.setBusinessField(object.toJSONString());

        logger.info("AntServiceImpl-->creatAntMember param={}", JsonUtil.toJSONStringWithDateFormat(memberInfoDTO));
        com.jd.medicine.b2c.base.export.domain.Result<Boolean> result = memberInfoExport.insert(memberInfoDTO);
        logger.info("AntServiceImpl-->creatAntMember result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            if (result.getData() && result.getData()) {
                return;
            }
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.ANTMEMBER_ERROR);
    }

    /**
     * 创建蚂蚁问诊单
     *
     * @param userPin
     * @param doctorPin
     * @param patientId
     * @param patientName
     * @param skuId
     * @return
     */
    private Long createAntNhpOrder(String userPin, String doctorPin, Long patientId, String patientName, Long skuId) {
        // 判断是否存在该医患的订单
        StableDiagOrderExportParam stableDiagOrderExportParam = new StableDiagOrderExportParam();
        stableDiagOrderExportParam.setDiseaseDesc(ANTDISEASEDESC);
        stableDiagOrderExportParam.setProductId(skuId);
        stableDiagOrderExportParam.setPatientId(patientId);
        stableDiagOrderExportParam.setPatientName(patientName);
        stableDiagOrderExportParam.setSource(14);
        stableDiagOrderExportParam.setPayType(4);
        stableDiagOrderExportParam.setChannel(5);
        stableDiagOrderExportParam.setUserPin(userPin);
        //"extendData":"{\"businessScene\":18}
        JSONObject param = new JSONObject();
        param.put("businessScene", 18);
        stableDiagOrderExportParam.setExtendData(param.toJSONString());
        logger.info("AntServiceImpl-->createAntNhpOrder  stableDiagOrderExportParam={}", JsonUtil.toJSONStringWithDateFormat(stableDiagOrderExportParam));
        com.jd.medicine.b2c.base.export.domain.Result<DiagOrderSubmitResult> resultResult = stableDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(""), stableDiagOrderExportParam, null);
        logger.info("AntServiceImpl-->createAntNhpOrder  resultResult={}", JsonUtil.toJSONStringWithDateFormat(resultResult));
        if (BusinessErrorCode.SUCCESS.getCode().equals(resultResult.getCode())) {
            DiagOrderSubmitResult data = resultResult.getData();
            if (data != null) {
                long diagId = data.getDiagId();
                if (diagId > 0) {
                    return diagId;
                }
            }
        }
        if ("201093".equals(resultResult.getCode()) || "201078".equals(resultResult.getCode())) {
            // 重复调用 查询医患关系的问诊单
            com.jd.medicine.b2c.base.export.domain.Result<PatientRelationBaseDTO> pidAndDpin = doctorPatientRelationExport.getUnDeleteRelationBaseDTOByPidAndDpin(doctorPin, patientId);
            if (pidAndDpin != null && pidAndDpin.getData() != null) {
                Long textDiagId = pidAndDpin.getData().getTextDiagId();
                if (textDiagId != null && textDiagId > 0) {
                    return textDiagId;
                }
            }
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.CREATEANTNHPORDER_ERROR);
    }

    /**
     * 创建蚂蚁健康档案
     *
     * @param antPatientVo
     * @param antUserBindDTO
     * @return
     */
    private Long creatAntPatient(AntPatientVo antPatientVo, AntUserBindDTO antUserBindDTO) {
        PatientInfoDTO patientInfoDTO = new PatientInfoDTO();
        patientInfoDTO.setPatientName(antPatientVo.getPatientName());
        patientInfoDTO.setUserPin(antUserBindDTO.getUserPin());
        patientInfoDTO.setChannel(18);
        patientInfoDTO.setRelation(1);
        patientInfoDTO.setSex(getSex(antPatientVo.getSex()));
        patientInfoDTO.setPhone(getPhone(antPatientVo.getTelephone()));

        patientInfoDTO.setBirthday(getBirthDay(antPatientVo.getDateOfBirth()));
        patientInfoDTO.setMarried(getMarried(antPatientVo.getMaritalStatus()));
        patientInfoDTO.setBloodGroup(getBlood(antPatientVo.getBloodType()));
        // 身高（CM）
        patientInfoDTO.setHeight(getWeight(antPatientVo.getHeight()));
        // 体重(KG)
        patientInfoDTO.setWeight(getWeight(antPatientVo.getWeight()));

        logger.info("AntServiceImpl-->creatAntPatient param={}", JsonUtil.toJSONStringWithDateFormat(patientInfoDTO));
        com.jd.pop.patient.client.domain.JsfResult<PatientInfoDTO> result = patientInfoManageService.savePatientInfo(patientInfoDTO);
        logger.info("AntServiceImpl-->creatAntPatient result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result.getData() != null && result.getData().getPatientId() > 0) {
            return result.getData().getPatientId();
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.CREATANTPATIENTERROR);
    }

    /**
     * 体重处理
     *
     * @param weight 保留整数
     * @return 保留整数
     */
    private String getWeight(String weight) {
        try {
            int indexOf = weight.indexOf(".");
            if (indexOf != -1) {
                String substring = weight.substring(0, indexOf);
                int anInt = Integer.parseInt(substring);
                if (anInt <= 0) {
                    return null;
                }
                return Integer.toString(anInt);
            } else {
                int anInt = Integer.parseInt(weight);
                if (anInt <= 0) {
                    return null;
                }
                return Integer.toString(anInt);
            }
        } catch (Exception e) {
            logger.error("AntServiceImpl-->getWeight error", e);
            return null;
        }
    }

    /**
     * 获取日期
     */
    private String getBirthDay(String dateOfBirth) {
        //
        if (StringUtil.isEmpty(dateOfBirth)) {
            return DateUtil.getDate();
        }
        return dateOfBirth;
    }

    /**
     * 获取加密后的手机号
     *
     * @param telephone 手机号
     * @return 加密后的手机号
     */
    private String getPhone(String telephone) {
        String pub = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCP/zZ88L2+DP9ePx77g1tXn0HWchrSnCc7o8iuplIZu6qnZiSoGzpv68U+RX43S1SOpW25pkes4CqbXBhj/kE1qbr5OT1XKjWoVEaHkdO8gZmALALWtTPQTerIoMEfU1lz1fo6De1XuK5WLXwKVPeLfZpRGyxQOmQNdvv78ezA0QIDAQAB";
        byte[] bytes;
        try {
            String tel = getRandom() + telephone;
            bytes = RsaUtil.encryptByPublicKey(tel.getBytes(), pub);
            return EncodeUtil.encodeBase64(bytes);
        } catch (Exception e) {
            logger.error("AntServiceImpl-->getPhone error", e);
        }
        return "";
    }

    private String getRandom() {
        long nanoTime = System.nanoTime();
        String string = Long.toString(nanoTime);
        return string.substring(string.length() - 6);
    }

    /**
     * 性别转换
     *
     * @param sex 0未知性别，1男，2女，9未说明性别
     * @return 性别【1男，2女】
     */
    private Integer getSex(String sex) {
        String sexn = "1";
        if (sexn.equals(sex)) {
            return 1;
        }
        String sexnv = "2";
        if (sexnv.equals(sex)) {
            return 2;
        }
        return 1;
    }

    /**
     * 婚否 转换
     *
     * @param maritalStatus 10未婚，20已婚
     */
    private Integer getMarried(String maritalStatus) {
        //婚否 1-未婚 2-已婚, 3-丧偶；4-离异
        String married = "20";
        if (married.equals(maritalStatus)) {
            return 1;
        } else {
            return 2;
        }
    }

    /**
     * 血型转换
     *
     * @param bloodType 血型（O、AB、A、B）
     * @return 血型：1.A型 2.B型 3.O型 4.AB型
     */
    private Integer getBlood(String bloodType) {
        //
        String o = "O";
        if (o.equals(bloodType)) {
            return 3;
        }
        String ab = "AB";
        if (ab.equals(bloodType)) {
            return 4;
        }
        String a = "A";
        if (a.equals(bloodType)) {
            return 1;
        }
        String b = "B";
        if (b.equals(bloodType)) {
            return 2;
        }
        return null;
    }

    /**
     * 通知蚂蚁
     */
    private void noticeAnt(AntPatientVo antPatientVo, AntUserBindDTO antUserBindDTO, String patientId) {
        //蚂蚁患者ID
        //互医患者ID
        //京东Pin
        //微信AppId
        //微信OpenId
        Map<String, Object> map = new HashMap<>();
        map.put("PatientID", antPatientVo.getPatientId());
        map.put("HyPatientID", patientId);
        map.put("HyPin", antUserBindDTO.getUserPin());
        map.put("AppId", antUserBindDTO.getAppId());
        map.put("OpenId", antUserBindDTO.getOpenId());
        String result = AntHttpClientUtil.post("tiggersugarsync", JsonUtil.toJSONStringWithDateFormat(map), "/api/patient/tiggersugarsync");
        AntResponseVo<String> responseVo = JsonUtil.parseObject(result, AntResultModel_String_TYPE);
        if (responseVo.isSuccess()) {
            return;
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.NOTICE_ANT_ERROR);
    }

    /**
     * 获取蚂蚁信息
     */
    private AntPatientVo getAntPatientVo(String openId) {
        Map<String, Object> map = new HashMap<>();
        map.put("openId", openId);
        String result = AntHttpClientUtil.post("getPatientInfo", JsonUtil.toJSONStringWithDateFormat(map), "/api/patient/getPatientInfo");

        logger.info("AntServiceImpl-->getAntPatientVo result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (StringUtil.isNotEmpty(result)) {
            AntResponseVo<String> responseVo = JsonUtil.parseObject(result, AntResultModel_String_TYPE);
            String model = responseVo.getResult_model();
            if (!responseVo.isSuccess() || StringUtil.isEmpty(model)) {
                return null;
            }
            JSONObject parseObject = JsonUtil.parseObject(model);

            AntPatientVo antPatientVo = new AntPatientVo();
            antPatientVo.setPatientId(parseObject.getString("PatientId"));
            antPatientVo.setPatientName(parseObject.getString("PatientName"));
            antPatientVo.setImei(parseObject.getString("IMEI"));
            antPatientVo.setSex(parseObject.getString("Sex"));
            antPatientVo.setDateOfBirth(parseObject.getString("DateOfBirth"));
            antPatientVo.setTelephone(parseObject.getString("Telephone"));
            antPatientVo.setMaritalStatus(parseObject.getString("MaritalStatus"));
            antPatientVo.setBloodType(parseObject.getString("BloodType"));
            antPatientVo.setHeight(parseObject.getString("Height"));
            antPatientVo.setWeight(parseObject.getString("Weight"));
            antPatientVo.setDoctorOpenId(parseObject.getString("DoctorOpenId"));
            antPatientVo.setVip(parseObject.getInteger("IsVip"));
            if (isvip.equals(antPatientVo.getVip())) {
                String vipInvalidDate = parseObject.getString("VipInvalidDate");
                try {
                    Date date = DateUtil.parseDate(vipInvalidDate, "yyyy-MM-dd HH:mm:ss");
                    antPatientVo.setVipInvalidDate(date);
                } catch (ParseException e) {
                    logger.warn("", e);
                }
            }
            logger.info("AntServiceImpl-->getAntPatientVo antPatientVo={}", JsonUtil.toJSONStringWithDateFormat(antPatientVo));
            return antPatientVo;
        }
        return null;
    }
}
