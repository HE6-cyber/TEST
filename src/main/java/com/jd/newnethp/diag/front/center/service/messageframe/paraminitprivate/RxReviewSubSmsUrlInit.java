package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceSceneCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.parsefunction.HasAfterDiagOrderImpl;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * rxReviewSubSmsUrl初始化
 *
 * @author chenweixu3
 * @date 2022-12-2 21:15
 */
@Slf4j
@Service
public class RxReviewSubSmsUrlInit implements MessageDataInit {

    private final static String IM = "https://im.healthjd.com/im/?diagId=%s";
    private final static String DOCTOR_MAIN_INFO = "https://m.healthjd.com/doctor/%s";
    private final String YF_SU_YU_URL = "weixin://dl/business/?appid=wxee9c7bd58597d6f4&path=pages/bridge/bridge&query=%s&env_version=trial";
    private final String PRO_SU_YU_URL = "weixin://dl/business/?appid=wxee9c7bd58597d6f4&path=pages/bridge/bridge&query=%s";
    @Value("${ducc-env}")
    private String env;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private HasAfterDiagOrderImpl hasAfterDiagOrder;
    @Autowired
    private ShortUrlService shortUrlService;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String rxReviewSubSmsUrl = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                log.info("RxReviewSubSmsUrlInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            // 1. 若为诊后场景时，落地页为im。
            // 2. 若非诊后场景，医生开通便捷复诊时，跳im。未开通时跳医生主页。
            if (hasAfterDiagOrder(diagInfo.getUserPin(), diagInfo.getDoctorPin())) {
                rxReviewSubSmsUrl = String.format(IM, diagInfo.getPlatformDiagId());
            } else {
                rxReviewSubSmsUrl = isBJFZ(diagInfo) ? String.format(IM, diagInfo.getPlatformDiagId()) : String.format(DOCTOR_MAIN_INFO, diagInfo.getDoctorId());
            }
            // 如果是宿豫单
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "sendFilter_switch", false) && Objects.equals(diagInfo.getSubsystemDiagSource(), 140)) {
                if (Objects.equals(env, "production")) {
                    rxReviewSubSmsUrl = String.format(PRO_SU_YU_URL, URLEncoder.encode("operate=h5&returnUrl=" + rxReviewSubSmsUrl, "UTF-8" ));
                } else {
                    rxReviewSubSmsUrl = String.format(YF_SU_YU_URL, URLEncoder.encode("operate=h5&returnUrl=" + rxReviewSubSmsUrl, "UTF-8" ));
                }
            }
            if (StringUtil.isNotBlank(rxReviewSubSmsUrl)) {
                rxReviewSubSmsUrl = shortUrlService.getShortUrl(rxReviewSubSmsUrl);
            }
        } catch (DataInitException de) {
            log.error("RxReviewSubSmsUrlInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("RxReviewSubSmsUrlInit#initData -> has error", e);
        }
        log.info("RxReviewSubSmsUrlInit#initData -> rxReviewSubSmsUrl={}", rxReviewSubSmsUrl);
        return rxReviewSubSmsUrl;
    }

    /**
     * 是否有诊后订单
     */
    private boolean hasAfterDiagOrder(String userPin, String doctorPin) {
        return Boolean.TRUE.toString().equals(hasAfterDiagOrder.execute(userPin + "," + doctorPin, null));
    }

    /**
     * 查询医生是否开通便捷复诊服务
     */
    private boolean isBJFZ(DiagInfoTransferDTO diagInfo) {
        // 查询医生是否开通通便捷复诊服务
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        doctorDetailClientParam.setDoctorId(diagInfo.getDoctorId());
        DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClient)) {
            log.error("RxReviewSubSmsUrlInit#isBJFZ -> queryDoctorInfoByDocId is null");
            return false;
        }
        if (CollectionUtil.isNotEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
            List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                    .filter(
                        doctorServiceInfo ->
                            (
                                DoctorServiceSceneCodeEnum.DIAG_FURTHER_CONSULTATION.getSceneCode().equals(doctorServiceInfo.getSceneCode())
                                &&
                                DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())
                            )
                    )
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(filterResult)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.RX_REVIEW_SUB_SMS_URL_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.RX_REVIEW_SUB_SMS_URL_INIT.getKey();
    }

}