package com.jd.newnethp.diag.front.center.service.vega.script.familyDoctorOrderDetail

import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.CorpChannelLiveCodeServiceRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.CorpChannelLiveCodeResDto
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.QueryCorpChannelLiveCodeReqDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 糖尿病服务包订单详情页，展示私人药师服务卡片
 * @author zhangyafeng1
 * @date 2023-11-01 16:43
 */
class FamilyDoctorOrderPharmacistVage extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private CorpChannelLiveCodeServiceRpc corpChannelLiveCodeServiceRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("FamilyDoctorOrderPharmacistVage-->buildOrderDetailInfo inter");
        try {
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("FamilyDoctorOrderPharmacistVage paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            HashMap<String, Object> mapOrderDetailContextDTO = (HashMap<String, Object>) paramObj;
            OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) mapOrderDetailContextDTO.get("orderDetailContextDTO");
            logger.info("FamilyDoctorOrderPharmacistVage orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            FamilyCardOrderDetailDTO result = orderDetailContextDTO.getFamilyCardResult();
            List<UserBeneficialDTO> beneficialDTOList = userAccountForAppExportServiceRpc.queryOwnBeneficialsByOrderId(nethpDiagInfo.getUserPin(), nethpDiagInfo.getOrderId());
            if (CollectionUtil.isNotEmpty(beneficialDTOList)){
                logger.info("FamilyDoctorOrderPharmacistVage beneficialDTOList:{}", JsonUtil.toJSONString(beneficialDTOList));
                // 服务包中【没有】私人药师权益时的权益对象
                HashMap<Object, Object> pharmacistModuleHaveNotPrivatePharmacistBenefit = null;
                // 服务包中【有】私人药师权益时的权益对象
                HashMap<Object, Object> pharmacistModuleHavePrivatePharmacistBenefit = null;
                for (UserBeneficialDTO beneficialDTO : beneficialDTOList) {
                    // beneficialAttribute == 496  代表 糖尿病30分钟权益
                    if (Integer.valueOf("496").equals(beneficialDTO.getBeneficialAttribute())) {
                        logger.info("FamilyDoctorOrderPharmacistVage mark-1");
                        pharmacistModuleHaveNotPrivatePharmacistBenefit = new HashMap<>();
                        pharmacistModuleHaveNotPrivatePharmacistBenefit.put("backgroundUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/163702/1/37304/498880/646b5c25Faf183d64/8e1818e798d29795.png");
                        pharmacistModuleHaveNotPrivatePharmacistBenefit.put("skipUrl", "https://pro.m.jd.com/mall/active/2XkVPN7JUFs1TSHKkJW39TLzGZvi/index.html");
                        // location == 1代表私人药师服务卡在糖尿病服务包卡片【上面】展示，location == 2代表私人药师服务卡在糖尿病服务包卡片【下面】展示
                        pharmacistModuleHaveNotPrivatePharmacistBenefit.put("location", 1);
                    }
                    if (Objects.equals(beneficialDTO.getBeneficialAttribute(), Integer.valueOf(2701))) {
                        logger.info("FamilyDoctorOrderPharmacistVage mark-2");
                        // beneficialAttribute == 2701  代表 糖尿病权益，只要是2701这个beneficialAttribute就把权益卡单独返回给前端
                        // 糖尿病二期需求，在这里新增私人药师服务卡的展示规则：https://joyspace.jd.com/pages/DBbbQ5SFwbjViWQxUeiI（20231023感觉上只有药师这张权益卡单独做样式展示不太好，最好所有权益是统一的展示，这样用户体验一致）
                        String backgroundUrl = null;
                        String skipUrl = null;
                        // 根据状态选用不同的背景图，根据需求，只识别以下四个状态
                        // prd中权益状态的描述和健管对权益状态的描述文案不同，对应关系如下： 可使用(prd) <==> 2-已生效(健管)；已过期(prd) <==> 3-已过期(健管)；已用完(prd) <==> 4-已用完(健管)；已作废(prd) <==> 5-已退款(健管)；
                        if (Objects.equals(beneficialDTO.getCurrentStatus(), Integer.valueOf(2))) {
                            logger.info("FamilyDoctorOrderPharmacistVage mark-3");
                            // 2-已生效 返回图片和跳转链接
                            backgroundUrl = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/109804/40/37910/299985/6556d687F48f89605/cb2097a5ef01efc4.png";
                            // 从权益上获取家医的计划id
                            Long businessBeneficialAttributeId = beneficialDTO.getBusinessBeneficialAttributeId();
                            // 使用计划id调用家医接口获取跳转链接
                            QueryCorpChannelLiveCodeReqDTO reqDTO = new QueryCorpChannelLiveCodeReqDTO();
                            reqDTO.setBusinessSceneId(String.valueOf(businessBeneficialAttributeId));
                            CorpChannelLiveCodeResDto dto = corpChannelLiveCodeServiceRpc.queryCorpChannelLiveCodeByCondition(reqDTO);
                            if (Objects.nonNull(dto)) {
                                logger.info("FamilyDoctorOrderPharmacistVage mark-4");
                                // 如果能查到跳转链接，就取，如果查不到，说明有问题，不返回数据
                                skipUrl = dto.getShortUrl();
                                if (!skipUrl.startsWith("http")) {
                                    // 如果链接上没有协议就加上https协议
                                    skipUrl = "https://" + skipUrl;
                                }
                            } else {
                                logger.info("FamilyDoctorOrderPharmacistVage mark-5");
                                // 这里用continue而非break，是为了防止此服务包中有多个beneficialAttribute == 2701的权益，这个权益差不到链接，下一个可能能查到
                                continue;
                            }
                        } else if (Objects.equals(beneficialDTO.getCurrentStatus(), Integer.valueOf(3))) {
                            logger.info("FamilyDoctorOrderPharmacistVage mark-6");
                            // 3-已过期 返回图片 不返跳转链接
                            backgroundUrl = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/97275/16/43765/212217/655b2449F851e7bfa/dbc1e8209d70a9d6.png";
                        }  else if (Objects.equals(beneficialDTO.getCurrentStatus(), Integer.valueOf(4))) {
                            logger.info("FamilyDoctorOrderPharmacistVage mark-7");
                            // 4-已用完 返回图片 不返跳转链接
                            backgroundUrl = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/89806/22/40746/192755/655c4d49F1d718ce0/3a34675594104edf.png";
                        } else if (Objects.equals(beneficialDTO.getCurrentStatus(), Integer.valueOf(5))) {
                            logger.info("FamilyDoctorOrderPharmacistVage mark-8");
                            // 5-已退款 返回图片 不返跳转链接
                            backgroundUrl = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/222426/21/33806/193005/655b2449Fed61bc1a/55afa225bae258cf.png";
                        }
                        // 状态正确才能得到背景图，有正确的背景图才返回相关数据
                        if (StringUtil.isNotBlank(backgroundUrl)) {
                            logger.info("FamilyDoctorOrderPharmacistVage mark-9");
                            pharmacistModuleHavePrivatePharmacistBenefit = new HashMap<>();
                            pharmacistModuleHavePrivatePharmacistBenefit.put("backgroundUrl", backgroundUrl);
                            pharmacistModuleHavePrivatePharmacistBenefit.put("skipUrl", skipUrl);
                            // location == 1代表私人药师服务卡在糖尿病服务包卡片【上面】展示，location == 2代表私人药师服务卡在糖尿病服务包卡片【下面】展示
                            pharmacistModuleHavePrivatePharmacistBenefit.put("location", 1);
                            // 得到完整的出参，就可以结束循环了
                            break;
                        }
                    }
                }
                // 兼容以前的496逻辑，当非496有数据时优先用非496对象，否则判断496对象非空才用496对象
                /*
                 496业务是这样的：第一期做糖尿病用药问诊需求时，业务售卖糖尿病三甲专家问诊服务包，服务包中应包含一个私人药师服务的权益项，但不知为何当时私人药师服务的权益并不是一个真正的健管权益项，而是前台做了一个假的，当糖尿病三甲专家问诊服务包中含496权益项时，就构造一个假的权益卡数据对象即pharmacistModuleWhen496；
                 本次二期需求，私人药师服务做成了一个真正的健管权益，所以本次需要支持，同时由于已经卖出了一些糖尿病三甲专家问诊服务包，这些服务包中是没有这个真正的私人药师服务权益项的，故仍需继续支持假权益项逻辑，因此真权益优先，没有真权益且含496权益项时使用假权益项
                 */
                if (Objects.nonNull(pharmacistModuleHavePrivatePharmacistBenefit)) {
                    logger.info("FamilyDoctorOrderPharmacistVage mark-10");
                    result.getExtendMap().put("pharmacistModule", pharmacistModuleHavePrivatePharmacistBenefit);
                } else if (Objects.nonNull(pharmacistModuleHaveNotPrivatePharmacistBenefit)) {
                    logger.info("FamilyDoctorOrderPharmacistVage mark-11");
                    result.getExtendMap().put("pharmacistModule", pharmacistModuleHaveNotPrivatePharmacistBenefit);
                }
            }
        } catch (Exception e) {
            logger.error("FamilyDoctorOrderPharmacistVage#buildOrderDetailInfo error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILPHARMACISTSERVICEIMPL_BUILDORDERDETAILINFO_ERROR, String.format("FamilyDoctorOrderPharmacistVage error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }
}
