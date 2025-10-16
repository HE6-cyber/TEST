package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam
import net.sf.cglib.beans.BeanMap
import org.slf4j.Logger
import org.springframework.beans.BeanUtils
import org.springframework.beans.factory.annotation.Autowired

/**
 * 查询医院信息和科室信息
 * 文档地址：https://joyspace.jd.com/pages/bmsWxJC1jp8jnOYg2E6n
 * @author zhangyafeng1
 * @date 2023-07-21 12:59
 */
class QueryHospitalAndDepartScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(QueryHospitalAndDepartScript.class);
    // 互医医院主页链接前缀
    private static final String HOSPITAL_HOME_URL_PREFIX = "https://m.healthjd.com/s/hospital/detail?hospitalId=";

    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private DepartmentService departmentService;

    @Override
    public Object run(Binding binding) {
        Map result = new HashMap();

        Long hospitalId = null;
        if (binding.hasVariable("hospitalId")) {
            hospitalId = binding.getVariable("hospitalId") as Long;
        }
        Long departId = null;
        if (binding.hasVariable("departId")) {
            departId = binding.getVariable("departId") as Long;
        }
        logger.info("QueryHospitalAndDepartScript->run,hospitalId:{},departId:{}", hospitalId, departId);
        if (Objects.isNull(hospitalId) || Objects.isNull(departId)) {
            logger.error("QueryHospitalAndDepartScript->run,参数错误医院id和科室id都不能为空,hospitalId:{},departId:{}", hospitalId, departId);
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
        param.setHospitalId(hospitalId);
        HospitalDetailInfoClientDTO hospitalDto = hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(param);
        logger.info("QueryHospitalAndDepartScript->run,hospitalId:{},departId:{},hospitalDto:{}", hospitalId, departId, JsonUtil.toJSONString(hospitalDto));
        if (Objects.isNull(hospitalDto)) {
            logger.error("QueryHospitalAndDepartScript->run,参数错误医院id查不到医院,hospitalId:{},departId:{}", hospitalId, departId);
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 将医院信息赋值到出参map中
        bean2Map(hospitalDto, result);
//        BeanUtils.copyProperties(hospitalDto, result);
        List<AllDepartmentDTO> departmentDTOList = departmentService.getAllDepartment();
        logger.info("QueryHospitalAndDepartScript->run,departmentDTOList:{}", JsonUtil.toJSONString(departmentDTOList));
        Map<Long, AllDepartmentDTO> departMap = departList2Map(departmentDTOList);
        AllDepartmentDTO departmentDTO = departMap.get(departId);
        if (Objects.isNull(departmentDTO)) {
            logger.error("QueryHospitalAndDepartScript->run,参数错误科室id查不到科室,hospitalId:{},departId:{}", hospitalId, departId);
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        result.put("departId", departId);
        result.put("departName", departmentDTO.getDepartName());
        result.put("departLevel", departmentDTO.getDepartLevel());
        result.put("hospitalHomeUrl", HOSPITAL_HOME_URL_PREFIX + hospitalId);
        return result;
    }

    /**
     * 科室列表转为map
     * @param departmentDTOList
     * @return
     */
    private Map<Long, AllDepartmentDTO> departList2Map(List<AllDepartmentDTO> departmentDTOList) {
        Map<Long, AllDepartmentDTO> departMap =  new HashMap<>();
        for (AllDepartmentDTO depart in departmentDTOList) {
            departMap.put(depart.getId(), depart);
            if (CollectionUtil.isNotEmpty(depart.getSubDepartList())) {
                Map<Long, AllDepartmentDTO> subDepartMap = departList2Map(depart.getSubDepartList());
                if (subDepartMap != null && subDepartMap.size() > 0) {
                    departMap.putAll(subDepartMap);
                }
            }
        }
        return departMap;
    }

    /**
     * 将hospitalDto的属性赋值给result
     * @param hospitalDto
     * @param result
     */
    private void bean2Map(HospitalDetailInfoClientDTO hospitalDto, Map result) {
        if (Objects.nonNull(hospitalDto)) {
            Map map = JsonUtil.parseObject(JsonUtil.toJSONString(hospitalDto), Map.class);
            result.putAll(map);
        }
    }
}
