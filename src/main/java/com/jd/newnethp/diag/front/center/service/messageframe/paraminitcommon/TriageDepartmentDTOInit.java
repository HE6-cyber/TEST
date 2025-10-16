package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.PreTriageBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DepartmentHitDTO;
import com.jd.pop.nethp.base.export.service.BaseInfoForAppExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * triageDepartmentDTO初始化
 *
 * @author chenweixu3
 * @date 2021-06-21 15:01
 */
@Service
public class TriageDepartmentDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(TriageDepartmentDTOInit.class);
    /**
     * 科室信息缓存
     */
    private final static String DEPARTMENT_KEY = "triagedepartmentdtoinit_department";
    /**
     * 科室信息缓存过期时间
     */
    private final static Integer DEPARTMENT_KEY_EXPIRE_TIMES = 3600;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private BaseInfoForAppExportService baseInfoForAppExportService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        TriageDepartmentDTO triageDepartmentDTO = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("TriageDepartmentDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            PreTriageBusinessData preTriageBusinessData = null;
            if (innerBusinessData != null) {
                preTriageBusinessData = innerBusinessData.getPreTriageBusinessData();
            }
            if (preTriageBusinessData != null && StringUtil.isNotEmpty(preTriageBusinessData.getTriageDepCode())) {
                if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())){
                    Long departmentId = NumberUtil.isNumber(preTriageBusinessData.getTriageDepCode()) ? Long.valueOf(preTriageBusinessData.getTriageDepCode()) : null;
                    if (departmentId != null) {
                        triageDepartmentDTO = queryDepartmentByDepartmentId(departmentId);
                    }
                }
            }
        } catch (DataInitException de) {
            logger.error("TriageDepartmentDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("TriageDepartmentDTOInit#initData -> has error", e);
        }
        logger.info("TriageDepartmentDTOInit#initData -> triageDepartmentDTO={}", JsonUtil.toJSONString(triageDepartmentDTO));
        return triageDepartmentDTO;
    }

    private TriageDepartmentDTO queryDepartmentByDepartmentId(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        TriageDepartmentDTO triageDepartmentDTO = null;
        List<DepartmentHitDTO> departmentList = queryHitDepartments();
        if (CollectionUtil.isNotEmpty(departmentList)) {
            for (DepartmentHitDTO departmentHitDTO : departmentList) {
                if (NumberUtil.INTEGER_ONE.equals(departmentHitDTO.getDepartLevel())) {
                    if (departmentId.toString().equals(departmentHitDTO.getThirdDepartId())) {
                        // 该科室id为一级科室id
                        triageDepartmentDTO = new TriageDepartmentDTO();
                        triageDepartmentDTO.setFirstDepartmentId(Long.valueOf(departmentHitDTO.getThirdDepartId()));
                        triageDepartmentDTO.setFirstDepartmentName(departmentHitDTO.getThirdDepartName());
                        return triageDepartmentDTO;
                    }
                    for (DepartmentHitDTO hitDTO : departmentHitDTO.getSubDepartList()) {
                        if (departmentId.toString().equals(hitDTO.getThirdDepartId())) {
                            // 该科室id为二级科室id
                            triageDepartmentDTO = new TriageDepartmentDTO();
                            triageDepartmentDTO.setFirstDepartmentId(Long.valueOf(departmentHitDTO.getThirdDepartId()));
                            triageDepartmentDTO.setFirstDepartmentName(departmentHitDTO.getThirdDepartName());
                            triageDepartmentDTO.setSecondDepartmentId(Long.valueOf(hitDTO.getThirdDepartId()));
                            triageDepartmentDTO.setSecondDepartmentName(hitDTO.getThirdDepartName());
                            return triageDepartmentDTO;
                        }
                    }
                }
            }
        }
        return triageDepartmentDTO;
    }

    public List<DepartmentHitDTO> queryHitDepartments() {
        if (jimRedisService.exsits(DEPARTMENT_KEY)) {
            String departments = jimRedisService.get(DEPARTMENT_KEY);
            return JsonUtil.parseArray(departments, DepartmentHitDTO.class);
        } else {
            CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.TriageDepartmentDTOInit_queryHitDepartments");
            List<DepartmentHitDTO> departments = new ArrayList<>();
            try {
                JsfResult<List<DepartmentHitDTO>> listJsfResult = baseInfoForAppExportService.queryHitDepartments();
                if (listJsfResult == null || !DefaultErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                    logger.debug("TriageDepartmentDTOInit-->queryHitDepartments,listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
                    return null;
                }
                if (CollectionUtil.isEmpty(listJsfResult.getData())) {
                    return null;
                }
                departments = listJsfResult.getData();
                logger.debug("TriageDepartmentDTOInit-->queryHitDepartment,departments={}", JsonUtil.toJSONString(departments));
                jimRedisService.setEx(DEPARTMENT_KEY, JsonUtil.toJSONString(departments), DEPARTMENT_KEY_EXPIRE_TIMES, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                UmpUtil.getInstance().error(callerInfo);
                logger.debug("TriageDepartmentDTOInit#queryHitDepartments -> has error", e);
            } finally {
                UmpUtil.getInstance().end(callerInfo);
            }
            return departments;
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_TRIAGEDEPARTMENTDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_TRIAGEDEPARTMENTDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}