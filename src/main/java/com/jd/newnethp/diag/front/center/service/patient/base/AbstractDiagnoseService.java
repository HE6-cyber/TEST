package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.common.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 医生通用服务抽象 -支持多种场景下，电话，视频， 不同类型的扩展支持
 */
@Slf4j
public abstract class AbstractDiagnoseService implements DoctorDiagnoseService {

    /**
     * 医生服务请求token
     */
    @Value("${com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.token}")
    public String doctorInfoToken;

    @Resource
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    /**
     * 主数据医生RPC接口
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public List<DoctorPhoneDiagDTO> getDoctorService(DoctorServiceParam param) {
        JsfResult<List<DoctorOpenServiceClientDTO>> serviceRes = this.getServiceByDocId(param);
        if (serviceRes == null || serviceRes == null || CollectionUtils.isEmpty(serviceRes.getData())) {
            return new ArrayList<>();
        }
        List<DoctorPhoneDiagDTO> result = this.queryService(param, serviceRes.getData());
        log.info("AbstractDiagnoseService.queryService.param:{},result:{}",JsonUtil.toJSONString(param),JsonUtil.toJSONString(result));
        this.setRecentlySchedule(param, result);
        log.info("AbstractDiagnoseService.queryService.param:{},result:{}",JsonUtil.toJSONString(param),JsonUtil.toJSONString(result));
        return result;
    }

    protected DoctorServiceQueryClientParam buildParam(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setDocId(param.getDoctorId());
        doctorServiceQueryClientParam.setSkuId(param.getSkuId());
        doctorServiceQueryClientParam.setTenantId(StringUtils.isEmpty(param.getTenantId()) ? PatientHallAssembler.TEND_ID : param.getTenantId());
        return doctorServiceQueryClientParam;
    }

    /**
     * 根据医生id获取医生服务
     *
     * @param param
     * @return
     */
    protected JsfResult<List<DoctorOpenServiceClientDTO>> getServiceByDocId(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = this.buildParam(param);
        JsfResult<List<DoctorOpenServiceClientDTO>> doctorOpenServiceList = doctorInfoSearchExportClient.queryDoctorServiceByDocId(doctorServiceQueryClientParam, ClientUtil.buildClientInfo(doctorInfoToken));
        log.info("doctorInfoSearchExportClient.queryDoctorServiceByDocId.param:{},result:{}", JsonUtil.toJSONString(doctorServiceQueryClientParam),JsonUtil.toJSONString(doctorOpenServiceList));
        return doctorOpenServiceList;
    }

    /**
     * 获取最近可预约的排班
     *
     * @param list
     */
    protected abstract void setRecentlySchedule(DoctorServiceParam param, List<DoctorPhoneDiagDTO> list);

    /**
     * 组装医生服务
     *
     * @param param
     * @param list
     * @return
     */
    protected abstract List<DoctorPhoneDiagDTO> queryService(DoctorServiceParam param, List<DoctorOpenServiceClientDTO> list);

}
