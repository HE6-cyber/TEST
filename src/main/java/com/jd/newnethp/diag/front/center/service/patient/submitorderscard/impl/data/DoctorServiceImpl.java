package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.DoctorService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author zhangqi1011
 * @Date 2023/1/3 18:30
 * @PackageName: com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data
 * @ClassName: DoctorServiceImpl
 * @Description: TODO
 * @Version 1.0
 */
@Service("doctorService")
public class DoctorServiceImpl implements GetCardInfoService {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(DoctorServiceImpl.class);

    /**
     * doctorBaseInfoService
     */
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 构建服务卡片信息
     *
     * @param submitOrderCardContext 服务卡片信息上下文
     * @param submitOrdersCardParam  获取提单卡片接口入参
     * @param cardConfigInfo         提单卡片配置信息
     */
    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        try {
            logger.info("DoctorFastServiceImpl -> buildCardInfo, submitOrderCardContext={},submitOrdersCardParam={},cardConfigInfo={}", submitOrderCardContext, submitOrdersCardParam, cardConfigInfo);
            Long doctorId = getDoctorId(submitOrderCardContext);
            if (Objects.isNull(doctorId)) {
                return;
            }
            String userPin = submitOrderCardContext.getUserPin();
            if (StringUtil.isBlank(userPin)) {
                logger.info("DoctorServiceImpl -> getDoctorId, userPin 为空  userPin={}", userPin);
                return;
            }
            Boolean isShowFastService = doctorBaseInfoService.checkDoctorShowFastService(doctorId, userPin);
            DoctorService doctorService = new DoctorService();
            doctorService.setShowConvenientService(isShowFastService);
            submitOrderCardContext.setDoctorService(doctorService);
            logger.info("DoctorFastServiceImpl -> buildCardInfo, contextParam={}", JSON.toJSONString(submitOrderCardContext));
        } catch (Throwable t) {
            logger.error("DoctorServiceImpl -> buildCardInfo, error", t);
            DoctorService doctorService = new DoctorService();
            doctorService.setShowConvenientService(Boolean.FALSE);
            submitOrderCardContext.setDoctorService(doctorService);
        }

        try {
            Object objectDto = submitOrderCardContext.getContextParam().get(SubmitOrderCardConstant.DOCTOR_DIAG_DTO);
            if (Objects.isNull(objectDto)){
                return;
            }
            logger.info("DoctorServiceImpl -> buildCardInfo|doctorDiagDTO={}", objectDto);

            DoctorDiagDTO doctorDiagDTO = (DoctorDiagDTO) objectDto;
            List<ProfessionInfoDTO> professionInfoList = doctorDiagDTO.getProfessionInfoList();
            //医生职业
            if (CollectionUtil.isNotEmpty(professionInfoList)){
                ProfessionInfoDTO professionInfoDTO = professionInfoList.get(0);
                submitOrderCardContext.getContextParam().put("professionType",professionInfoDTO.getProfessionType());
            }
            // 医生的兼职全职情况 1兼职 2 全职
            Integer jobType = doctorDiagDTO.getJobType();
            submitOrderCardContext.getContextParam().put("jobType",jobType);

            List<DoctorSKUDTO> skus = doctorDiagDTO.getSkus();
            if (CollectionUtil.isEmpty(skus)){
                return;
            }
            DoctorSKUDTO doctorSKUDTO = skus.stream().filter(e -> Objects.equals(submitOrdersCardParam.getSkuId(), e.getSkuId())).findFirst().orElse(null);
            if (doctorSKUDTO != null){
                Integer serviceLength = doctorSKUDTO.getServiceLength();
                if (Objects.nonNull(serviceLength)){
                    String hour = TimeUtil.minuteToHour(serviceLength);
                    logger.info("DoctorServiceImpl->buildCardInfo hour:{}",hour);
                    submitOrderCardContext.getContextParam().put("serviceLength",hour);
                }
            }
        } catch (Throwable e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.SUBMIT_CARD_PROCESS_ERROR, String.format("DoctorServiceImpl处理医生职业或者服务时长异常->error, logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            logger.error("DoctorServiceImpl -> buildCardInfo-getDoctorBySkuId, error", e);
            submitOrderCardContext.getContextParam().put("professionType", ProfessionTypeEnum.PROFESSION_DOCTOR.getType());
        }

    }

    private Long getDoctorId(SubmitOrderCardContext submitOrderCardContext) {
        Map<String, Object> param = submitOrderCardContext.getContextParam();
        if (MapUtils.isEmpty(param)) {
            logger.info("DoctorServiceImpl -> getDoctorId, param 为空  param={}", param);
            return null;
        }
        Object doctorIdObject = param.get(SubmitOrderCardConstant.DOCTOR_ID);
        if (Objects.isNull(doctorIdObject)) {
            logger.info("DoctorServiceImpl -> getDoctorId, doctorIdObject 为空  doctorIdObject={}", doctorIdObject);
            return null;
        }
        return (Long) doctorIdObject;
    }
}
