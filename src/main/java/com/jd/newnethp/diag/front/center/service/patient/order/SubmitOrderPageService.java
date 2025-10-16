package com.jd.newnethp.diag.front.center.service.patient.order;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.front.center.export.dto.AiIdentifyUserIntentResultDTO;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsProDiagDTO;
import com.jd.newnethp.diag.front.center.export.dto.DiagCardDTO;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.AiIdentifyUserIntentParam;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsContext;
import com.jd.newnethp.diag.patient.center.export.core.dto.SubmitSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PrePopupsActsDTO;
import com.jd.newnethp.diag.patient.center.export.core.param.GuideGreetingParam;
import com.jd.newnethp.diag.review.center.export.dto.DoctorUsableStatusDTO;

import java.util.List;

/**
 * 提单-页-服务
 *
 * @author liudehui1
 * @date 2019-11-14 10:24
 */
public interface SubmitOrderPageService {
    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param businessScene 业务场景
     * @param userPin       用户pin
     * @param body          请求参数
     * @param channel
     * @return
     */
    SkuAndCouponResultDTO getQuickShowSkuInfoList(Integer businessScene, String userPin, String body, Integer channel);

    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param businessScene 业务场景
     * @param userPin       用户pin
     * @param body          请求参数
     * @return
     */
    SkuAndCouponResultDTO getCardShowSkuInfoList(Integer businessScene, String userPin, Long doctorId, String body,JSONObject bodyJson);

    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param quickShowSkuInfoDTO
     * @return
     */
    List<SkuCouponDTO> getQuickShowSkuInfoList(QuickShowSkuInfoDTO quickShowSkuInfoDTO);

    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param param          请求参数
     * @return
     */
    List<SkuCouponDTO> getSkuList(GuideGreetingParam param);

    /**
     * 获取医生可用状态
     */
    DoctorUsableStatusDTO getDoctorUsableStatusById(Long doctorId);

    /**
     * 根据商品sku判断业务类型
     *
     * @param pin   用户pin
     * @param skuId 商品skuId
     * @return 业务类型
     */
    SubmitSkuDTO getSkuTypeBySkuId(String pin, String skuId);


    /**
     * 获取支付完成后跳转页面
     *
     * @param diagId  问诊单号
     * @param userPin 用户pin
     * @return RedirectPageDTO
     */
    RedirectPageDTO getRedirectPageInfo(Long diagId, String userPin);

    /**
     * 获取问诊信息
     * @param drugDiagOrderParamDTO
     * @return
     */
    DrugDiagOrderResultDTO getDiagInfo(DrugDiagOrderParamDTO drugDiagOrderParamDTO);

    /**
     * 获取配置位卡片
     * @param preDiagContext
     * @return
     */
    ConfigBitsProDiagDTO getPreDiagConfig(ConfigBitsContext preDiagContext);

    /**
     * 提醒sku是否可开方
     * @param remindDrugSkuRxParam
     * @return
     */
    DrugSkuStatusDTO remindDrugSkuUnavailable(RemindDrugSkuRxParam remindDrugSkuRxParam);


    /**
     * 获取提单前置重复校验结果
     * @param submitOrderRepCheckParamDTO
     * @return
     */
    SubmitOrderRepCheckResultDTO submitOrderRepCheck(SubmitOrderRepCheckParamDTO submitOrderRepCheckParamDTO);

    /**
     * 诊前AI识别用户咨询意图
     * @param aiIdentifyUserIntentParam
     * @return AiIdentifyUserIntentResultDTO
     */
    AiIdentifyUserIntentResultDTO diagBeforeAiIdentifyUserIntent(AiIdentifyUserIntentParam aiIdentifyUserIntentParam);

    /**
     * 获取提单活动
     * @param param
     * @return
     */
    List<DiagCardDTO> getSubmitOrderActivity(ExchangeableResourcesParam param);

    /**
     * 急速视频问诊弹窗逻辑接口
     * @param userPin
     * @param businessSence
     * @return
     */
    PrePopupsActsDTO getPopupsActs(String userPin, Integer businessSence);
}
