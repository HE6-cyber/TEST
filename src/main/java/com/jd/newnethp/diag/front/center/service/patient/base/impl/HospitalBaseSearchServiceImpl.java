package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.*;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.DropDownSearchParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseSearchService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author xuheng21
 * @date 2020/01/08 16:15:09
 */
@Service
public class HospitalBaseSearchServiceImpl implements HospitalBaseSearchService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private DoctorListService doctorListService;
    private final String FASS_HOSPITAL_SCRIPTCONFIG = "HospitalListScriptConfigVege";
    private final String FASS_HOSPITAL_SOURCE_KEY = "hospitalSource";
    private final String FASS_HOSPITAL_EXTENDINFO_KEY = "hospitalExtendInfo";

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    /**
     * 通过条件搜索医院信息
     *
     * @param param
     * @param pageIndex
     * @param pageSize
     * @return
     */
    @Override
    public HospitalForPageDTO getHospitalList(HospitalListParamDTO param, Integer pageIndex, Integer pageSize) {
        return hospitalBaseSearchGWExportRpc.getHospitalList(param, pageIndex, pageSize);
    }

    /**
     * 互医联想词搜索接口
     *
     * @param dropDownSearchParamDTO
     * @return
     */
    @Override
    public List<DropDownSearchDTO> getDropDownSearch(DropDownSearchParamDTO dropDownSearchParamDTO) {
        return hospitalBaseSearchGWExportRpc.getDropDownSearch(dropDownSearchParamDTO);
    }

    /**
     * 通过条件搜索医院信息-日志埋点接口
     * @param param
     * @param pageIndex
     * @param pageSize
     * @return
     */
    @Override
    public HospitalListResultDTO getHospitalListFront(HospitalListParamDTO param, Integer pageIndex, Integer pageSize) {
        //首次请求pvId为空，后端生成pvId与logId（值相同），翻页时前端携带后端返回的pvId，后端重新生成logId
        String pvId = StringUtil.isBlank(param.getPvId()) ? UUID.randomUUID().toString() : param.getPvId();
        String logId = StringUtil.isBlank(param.getPvId()) ? pvId : UUID.randomUUID().toString();
        param.setPvId(pvId);
        param.setLogId(logId);
        HospitalForPageDTO hospitalForPageDTO = hospitalBaseSearchGWExportRpc.getHospitalList(param, pageIndex, pageSize);
        if (hospitalForPageDTO == null) {
            return null;
        }
        HospitalListResultDTO hospitalListResultDTO = new HospitalListResultDTO();
        BeanUtil.copyProperties(hospitalForPageDTO, hospitalListResultDTO);
        hospitalListResultDTO.setPvId(pvId);
        hospitalListResultDTO.setLogId(logId);
        if (CollectionUtil.isEmpty(hospitalForPageDTO.getHospitalDTOList())) {
            return hospitalListResultDTO;
        }
        List<HospitalFrontDTO> hospitalFrontDTOS = new ArrayList<>();
        for (HospitalDTO hospitalDTO : hospitalForPageDTO.getHospitalDTOList()) {
            HospitalFrontDTO hospitalFrontDTO = new HospitalFrontDTO();
            BeanUtil.copyProperties(hospitalDTO, hospitalFrontDTO);
            hospitalFrontDTOS.add(hospitalFrontDTO);
            if (CollectionUtil.isEmpty(hospitalDTO.getHospitalFlagSearchDTOList())) {
                continue;
            }
            List<HospitalFlagDTO> hospitalFlagDTOS = new ArrayList<>();
            for (HospitalFlagSearchDTO hospitalFlagSearchDTO : hospitalDTO.getHospitalFlagSearchDTOList()) {
                HospitalFlagDTO hospitalFlagDTO = new HospitalFlagDTO();
                BeanUtil.copyProperties(hospitalFlagSearchDTO, hospitalFlagDTO);
                hospitalFlagDTOS.add(hospitalFlagDTO);
            }
            hospitalFrontDTO.setHospitalFlagSearchDTOList(hospitalFlagDTOS);
        }
        hospitalListResultDTO.setHospitalDTOList(hospitalFrontDTOS);
        return hospitalListResultDTO;
    }

    @Override
    public HospitalListResultDTO getHospitalListFront(HospitalListParam param) {
        //通过脚本根据入参解析业务
        Map scriptConfig = getScriptConfig(param);
        logger.info("HospitalBaseSearchServiceImpl#getHospitalListFront.getScriptConfig,config={}",JsonUtil.toJSONString(scriptConfig));
        if (MapUtils.isEmpty(scriptConfig)){
            return null;
        }

        //获取医院、机构list
        HospitalListResultDTO list = listHospital(param,(String) scriptConfig.get(FASS_HOSPITAL_SOURCE_KEY));
        logger.info("HospitalBaseSearchServiceImpl#getHospitalListFront.listHospital,list={}",JsonUtil.toJSONString(list));
        if (list == null || ( CollectionUtil.isEmpty(list.getHospitalDTOList()) && CollectionUtil.isEmpty(list.getRecommendHospitalDTOList()))){
            return list;
        }

        //医院及关联医生的信息加载
        List<HospitalFrontDTO> hospitalDTOList = list.getHospitalDTOList();
        if (CollectionUtil.isEmpty(hospitalDTOList)){
            hospitalDTOList = list.getRecommendHospitalDTOList();
        }
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        faasParam.put("hospitalDTOList",hospitalDTOList);
        List<String> stringList = (List<String>) scriptConfig.get(FASS_HOSPITAL_EXTENDINFO_KEY);
        fassExecuteService.executeFaasScriptList(faasParam,stringList);
        logger.info("HospitalBaseSearchServiceImpl#getHospitalListFront.listHospital,list2={}",JsonUtil.toJSONString(hospitalDTOList));
        list.setHospitalDTOList(list.getHospitalDTOList());
        list.setRecommendHospitalDTOList(list.getRecommendHospitalDTOList());
        return list;
    }

    private Map getScriptConfig(HospitalListParam param) {
        //解析param参数 获取配置信息
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList(FASS_HOSPITAL_SCRIPTCONFIG));
        return map;
    }

    private HospitalListResultDTO listHospital(HospitalListParam param,String scriptName) {
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList(scriptName));
        //获取医院列表
        HospitalListResultDTO listResultDTO = null;
        if (MapUtils.isNotEmpty(map)){
            listResultDTO = (HospitalListResultDTO) map.get("result");

        }
        return listResultDTO;
    }
}
