package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import org.slf4j.Logger

/**
 * 医生卡组信息
 * @author zhangkai317
 * @date 2024年12月31日14:45:08
 */
class SubmitCardCardGroupDoctorMsgScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitCardCardGroupDoctorMsgScript.class);


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class) as DoctorInfoDetailClientDTO
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null
        }
        Map<String, Object> resultMap = new HashMap<>();
        ProfessionInfoClientDTO professionInfoClientDTO = getDoctorProfessionInfoClientDTO(doctorInfoDetailClientDTO)
        String doctorName = doctorInfoDetailClientDTO.getDoctorName()
        if(StringUtil.isBlank(doctorName)){
            resultMap.put("title","选择咨询方式")
        }else{
            doctorName = doctorName.length() <= 3 ? doctorName : doctorName.substring(0, 3) + "..."
            resultMap.put("title","咨询"+doctorName+professionInfoClientDTO.getProfessionName())
        }
        resultMap.put("icon","https://s3-relay.360buyimg.com/relay/c/cut/6/6f36eb9791a952917de1c8c4b81c1593")
        resultMap.put("desc","认证医生·未接诊可退款·不满意可申诉")
        return resultMap;
    }

    private ProfessionInfoClientDTO getDoctorProfessionInfoClientDTO(DoctorInfoDetailClientDTO doctorDiag){
        // 获取医生的职业信息
        List<ProfessionInfoClientDTO> professionInfoList = doctorDiag.getProfessionInfoList()
        ProfessionInfoClientDTO professionInfoDTO = null
        if(CollectionUtil.isNotEmpty(professionInfoList)){
            professionInfoDTO = professionInfoList.get(0)
        }
        if(Objects.isNull(professionInfoDTO)){
            professionInfoDTO = new ProfessionInfoClientDTO()
            professionInfoDTO.setProfessionType(1)
            professionInfoDTO.setProfessionName("医生")
        }
        return professionInfoDTO
    }
}
