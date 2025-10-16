package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Maps
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取协议
 * @author zhangyafeng1
 * @date 2023-11-22 22:12
 */
class FrontFassGetProtocolScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetProtocolScript.class);

    private static Map PROTOCOL_MAP = Maps.newHashMap();
    static {
        // 医生电话问诊
        PROTOCOL_MAP.put("doctor_3_0_basic", "https://cont.jd.com/content/12080837?source=proxy");
        PROTOCOL_MAP.put("doctor_3_0_customTime", "https://cont.jd.com/content/12080837?source=proxy");
        // 非医电话咨询
        PROTOCOL_MAP.put("nonDoctor_3_0_basic", "https://cont.jd.com/content/12080838?source=proxy");
        PROTOCOL_MAP.put("nonDoctor_3_0_customTime", "https://cont.jd.com/content/12080838?source=proxy");
        // 医生视频问诊
        PROTOCOL_MAP.put("doctor_2_0_basic", "https://cont.jd.com/content/12080840?source=proxy");
        PROTOCOL_MAP.put("doctor_2_0_customTime", "https://cont.jd.com/content/12080840?source=proxy");
        // 非医视频咨询
        PROTOCOL_MAP.put("nonDoctor_2_0_basic", "https://cont.jd.com/content/12080841?source=proxy");
        PROTOCOL_MAP.put("nonDoctor_2_0_customTime", "https://cont.jd.com/content/12080841?source=proxy");
    }

    @Autowired
    private DoctorInfoSearchRpc doctorInfoSearchRpc;

    @Override
    Object run(Binding binding) {
        /*
            1:按医生服务获取对应的退款协议
         */
        Integer type = binding.getVariable("type") as Integer;

        switch (type) {
            case 1:
                Long skuId = binding.getVariable("skuId") as Long;
                if (Objects.isNull(skuId)) {
                    logger.error("FrontFassGetProtocolScript->run，skuId为空错误");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
                }
                Map result = getRefundProtolByDoctorService(skuId);
                return result;
            default:
                logger.info("FrontFassGetProtocolScript->run，不是预期的业务，返回空数据");
                Profiler.businessAlarm("netnethpfront_FrontFassGetProtocolScript_ump_customized_error", "不是预期的业务，请通过日志检查入参，代码在FrontFassGetProtocolScript");
                return new HashMap();
        }

    }

    /**
     * 根据医生服务获取对应的退款协议
     * @param skuId
     */
    private Map getRefundProtolByDoctorService(Long skuId) {
        // 根据skuId查询服务信息和职业，提前servieType businessType sceneCode
        DoctorServiceQueryClientParam param = new DoctorServiceQueryClientParam();
        param.setSkuId(skuId);
        DoctorServiceInfoClientDTO dto = doctorInfoSearchRpc.queryDoctorServiceBySkuId(param);
        if (Objects.isNull(dto) || Objects.isNull(dto.getDoctorBaseInfoClientDTO())) {
            Profiler.businessAlarm("netnethpfront_FrontFassGetProtocolScript_ump_customized_error", "sku错误，无法根据医生服务获取对应的退款协议，代码在FrontFassGetProtocolScript");
            return new HashMap();
        }
        // 处理医生非医标识，这个协议只区分医生和非医，并不需要具体的医生职业，所以将职业转换为flag
        String professionTypeFlag = Objects.equals(dto.getDoctorBaseInfoClientDTO().getProfessionType(), Integer.valueOf(1)) ? "doctor" : "nonDoctor";
        String key = new StringBuilder().append(professionTypeFlag).append(FrontConstant.UNDER_LINE)
                .append(dto.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                .append(dto.getBusinessTypeId()).append(FrontConstant.UNDER_LINE)
                .append(dto.getSceneCode()).toString();
        String protolUrl = PROTOCOL_MAP.get(key);
        Map protolMap = new HashMap();
        // 如果找不到协议，就不返还对象了，前端会直接将掉协议展示
        if (StringUtil.isNotBlank(protolUrl)) {
            protolMap.put("protocolUrl", protolUrl);
            protolMap.put("protocolUrlText", "退款规则>");
            protolMap.put("protocolOtherText", "接诊前可退款，接诊后如需退款可联系客服 ");
        }
        return protolMap;
    }
}
