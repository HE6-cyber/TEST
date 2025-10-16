package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.HospitalBaseSearchGWExportService;
import com.jd.medicine.basedata.search.gw.export.nethp.RelationSearchGWExportService;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DropDownSearchDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.DropDownSearchParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.PhoneV2Util;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.*;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.mapdata.NethpMapDataInfoSearchQueryClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xuheng21
 * @date 2020/01/08 16:15:09
 */
@Service
public class HospitalBaseSearchGWExportRpcImpl implements HospitalBaseSearchGWExportRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 主数据-医院信息搜索接口-主搜
     * https://cf.jd.com/pages/viewpage.action?pageId=247513968
     */
    @Autowired
    private HospitalBaseSearchGWExportService hospitalBaseSearchGWExportService;

    /**
     * 通过条件搜索医院信息
     * https://cf.jd.com/pages/viewpage.action?pageId=247514949
     */
    @Autowired
    private RelationSearchGWExportService relationSearchGWExportService;

    @Autowired
    private HospitalInfoSearchExportClient hospitalInfoSearchExportClient;

    @Autowired
    private NethpMapDataInfoSearchQueryClient nethpMapDataInfoSearchQueryClient;
    private final String MAPDATA_FLAGCODE_PREFIX= "MapData_FlagCode_";
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 通过条件搜索医院信息
     *
     * @param param
     * @param pageIndex
     * @param pageSize
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.getHospitalList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public HospitalForPageDTO getHospitalList(HospitalListParamDTO param, Integer pageIndex, Integer pageSize) {
        logger.info("HospitalBaseSearchGWExportRpcImpl-->getHospitalList before rcp call| param={},pageIndex={},pageSize={}", JsonUtil.toJSONString(param), pageIndex, pageSize);
        HospitalForPageDTO result = null;
        JsfResult<HospitalForPageDTO> jsfResult = hospitalBaseSearchGWExportService.getHospitalList(param, pageIndex, pageSize);
        logger.info("HospitalBaseSearchGWExportRpcImpl-->getHospitalList after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 互医联想词搜索接口
     * @param dropDownSearchParamDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.getDropDownSearch", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DropDownSearchDTO> getDropDownSearch(DropDownSearchParamDTO dropDownSearchParamDTO) {
        logger.info("HospitalBaseSearchGWExportRpcImpl-->getDropDownSearch before rcp call| venderId={}", JsonUtil.toJSONString(dropDownSearchParamDTO));
        List<DropDownSearchDTO> result = null;
        JsfResult<List<DropDownSearchDTO>> jsfResult = relationSearchGWExportService.getDropDownSearch(dropDownSearchParamDTO);
        logger.info("HospitalBaseSearchGWExportRpcImpl-->getDropDownSearch after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryHospitalInfoById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalDetailInfoClientDTO> queryHospitalInfoById(List<Long> hospitalId) {
        HospitalInfoListQueryClientParam param = new HospitalInfoListQueryClientParam();
        param.setPageIndex(1);
        param.setPageSize(50);
        param.setHospitalIdSet(new HashSet<>(hospitalId));
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,queryHospitalInfoById,param:{}",JsonUtil.toJSONString(param));
        }
        JsfResult<Pagination<HospitalDetailInfoClientDTO>> result=null;
        try{
            result= hospitalInfoSearchExportClient.queryHospitalInfoListFromEs(param,RxClientUtil.getNhpClientInfo());
            if(logger.isInfoEnabled()){
                logger.info("HospitalBaseSearchGWExportRpcImpl-->queryHospitalInfoById after rcp call result={}", JsonUtil.toJSONString(result));
            }
            if (result != null && result.isSuccess()  && result.getData() != null && result.getData().getData()!=null ){
               return result.getData().getData();
            }
        }catch (Exception e){
            logger.error("newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryHospitalInfoById",e);
        }
        return new ArrayList(0);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryHospitalInfoMapById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, HospitalDetailInfoClientDTO> queryHospitalInfoMapById(List<Long> hospitalId) {
        HospitalInfoListQueryClientParam param = new HospitalInfoListQueryClientParam();
        param.setPageIndex(1);
        param.setPageSize(hospitalId.size());
        param.setHospitalIdSet(new HashSet<>(hospitalId));
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,queryHospitalInfoMapById,param:{}",JsonUtil.toJSONString(param));
        }
        JsfResult<Pagination<HospitalDetailInfoClientDTO>> result=null;
        try{
            result= hospitalInfoSearchExportClient.queryHospitalInfoListFromEs(param,RxClientUtil.getNhpClientInfo());
            if(logger.isInfoEnabled()){
                logger.info("HospitalBaseSearchGWExportRpcImpl-->queryHospitalInfoMapById after rcp call result={}", JsonUtil.toJSONString(result));
            }
            if (result != null && result.isSuccess()  && result.getData() != null && result.getData().getData()!=null ){
                return result.getData().getData().stream().collect(Collectors.toMap(item->{return item.getHospitalId();}, Function.identity(),(k1,k2)->{return k1;}));
            }
        }catch (Exception e){
            logger.error("newnethp-diag-front-center.queryHospitalInfoMapById.queryHospitalInfoById",e);
        }
        return new HashMap<>(0);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryMapDataRelationInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public HospitalListResultDTO queryMapDataRelationInfoList(HospitalListParam param) {
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,queryMapDataRelationInfoList,param:{}",JsonUtil.toJSONString(param));
        }
        if (param == null || StringUtil.isAnyEmpty(param.getMapId(),param.getTenantId())){
            return null;
        }
        JsfResult<Pagination<MapDataSearchQueryListClientDTO>> result = null;
        HospitalListResultDTO resultDTO = null;
        MapDataSearchQueryClientParam clientParam = converterToMapDataSearchQueryClientParam(param);
        logger.info("HospitalBaseSearchGWExportRpcImpl,queryMapDataRelationInfoList,clientParam:{}",JsonUtil.toJSONString(clientParam));
        result = nethpMapDataInfoSearchQueryClient.queryMapDataRelationInfoList(clientParam, RxClientUtil.getNhpClientInfo());
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl-->queryMapDataRelationInfoList after rcp call clientParam={},result={}", JsonUtil.toJSONString(clientParam),JsonUtil.toJSONString(result));
        }
        if (result != null && result.isSuccess()  && result.getData() != null){
            resultDTO = new HospitalListResultDTO();
            resultDTO.setPvId(param.getPvId());
            resultDTO.setLogId(param.getLogId());
            converterToHospitalListResultDTO(result.getData(),resultDTO);
        }
        return resultDTO;
    }
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.recommendMapDataInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public HospitalListResultDTO recommendMapDataInfoList(HospitalListParam param) {
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,recommendMapDataInfoList,param:{}",JsonUtil.toJSONString(param));
        }
        if (param == null || StringUtil.isAnyEmpty(param.getMapId(),param.getTenantId())){
            return null;
        }
        JsfResult<Pagination<MapDataSearchQueryListClientDTO>> result = null;
        HospitalListResultDTO resultDTO = null;
        MapDataSearchQueryClientParam clientParam = converterToMapDataSearchQueryClientParam(param);
        result = nethpMapDataInfoSearchQueryClient.recommendMapDataInfoList(clientParam, RxClientUtil.getNhpClientInfo());
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl-->recommendMapDataInfoList after rcp call clientParam={},result={}", JsonUtil.toJSONString(clientParam),JsonUtil.toJSONString(result));
        }
        if (result != null && result.isSuccess()  && result.getData() != null){
            resultDTO = new HospitalListResultDTO();
            resultDTO.setPvId(param.getPvId());
            resultDTO.setLogId(param.getLogId());
            converterToHospitalListResultDTO(result.getData(),resultDTO);
        }
        return resultDTO;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryMapDataConfigInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MapDataConfigClientDTO> queryMapDataConfigInfo(MapDataSearchQueryClientParam param) {
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,queryMapDataConfigInfo,param:{}",JsonUtil.toJSONString(param));
        }
        if (param == null || param.getMapProjectId() == null || StringUtil.isBlank(param.getTenantId())) {
            return null;
        }
        JsfResult<List<MapDataConfigClientDTO>> result = nethpMapDataInfoSearchQueryClient.queryMapDataConfigInfo(param, RxClientUtil.getNhpClientInfo());
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl-->queryMapDataConfigInfo after rcp call param={},result={}", JsonUtil.toJSONString(param),JsonUtil.toJSONString(result));
        }
        if (result != null && result.isSuccess()  && result.getData() != null && result.getData()!=null ){
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.HospitalBaseSearchGWExportRpcImpl.queryMapDataCountInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MapDataSearchCountResultClientDTO queryMapDataCountInfo(MapDataSearchQueryClientParam param) {
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl,queryMapDataCountInfo,param:{}",JsonUtil.toJSONString(param));
        }
        if (param == null || param.getMapProjectId() == null || StringUtil.isBlank(param.getTenantId())) {
            return null;
        }
        JsfResult<MapDataSearchCountResultClientDTO> result = nethpMapDataInfoSearchQueryClient.queryMapDataCountInfo(param, RxClientUtil.getNhpClientInfo());
        if(logger.isInfoEnabled()){
            logger.info("HospitalBaseSearchGWExportRpcImpl-->queryMapDataCountInfo after rcp call param={},result={}", JsonUtil.toJSONString(param),JsonUtil.toJSONString(result));
        }
        if (result != null && result.isSuccess()  && result.getData() != null && result.getData()!=null ){
            return result.getData();
        }
        return null;
    }

    /**
     * 内部HospitalListParam
     * 转换为外部类MapDataSearchQueryClientParam
     * @param param
     * @return
     */
    private MapDataSearchQueryClientParam converterToMapDataSearchQueryClientParam(HospitalListParam param) {
        MapDataSearchQueryClientParam clientParam = new MapDataSearchQueryClientParam();
        clientParam.setMapProjectId(Long.valueOf(param.getMapId()));
        clientParam.setTenantId(param.getTenantId());
        clientParam.setPageNo(param.getPageIndex());
        clientParam.setPageSize(param.getPageSize());
        if (StringUtil.isNoneEmpty(param.getLat(),param.getLon())){
            clientParam.setLat(Double.valueOf(param.getLat()));
            clientParam.setLon(Double.valueOf(param.getLon()));
        }
        clientParam.setProvinceId(param.getProvinceId());
        clientParam.setCityId(param.getCityId());
        clientParam.setRegionId(param.getRegionId());
        clientParam.setSearchInfoList(SearchTab.toMapDataSearchInfoClientParamListNew(param.getSearchTabList()));
        clientParam.setInstitutionId(param.getInstitutionId());
        return clientParam;
    }

    /**
     * 外部Pagination<MapDataSearchQueryListClientDTO>
     * 转换为内部类HospitalListResultDTO
     * @param data
     * @param resultDTO
     * @return
     */
    private void converterToHospitalListResultDTO(Pagination<MapDataSearchQueryListClientDTO> data, HospitalListResultDTO resultDTO) {
        if (data == null){
            return ;
        }
        resultDTO.setPageIndex(data.getPageNo());
        resultDTO.setPageSize(data.getPageSize());
        resultDTO.setHasNextPage(data.hasNextPage());
        resultDTO.setTotalCount(data.getTotalCount());
        if (CollectionUtil.isEmpty(data.getData())){
            return ;
        }
        List<HospitalFrontDTO> hospitalDTOList = new ArrayList<>();
        for (MapDataSearchQueryListClientDTO datum : data.getData()) {
            HospitalFrontDTO dto = new HospitalFrontDTO();
            dto.setHospitalId(datum.getInstitutionId());
            dto.setHospitalName(datum.getInstitutionName());
            dto.setInstitutionNature(datum.getInstitutionNature());
            dto.setCoordinatedistance(datum.getDistance());
            dto.setProvinceId(datum.getProvinceId());
            dto.setProvince(datum.getProvince());
            dto.setCityId(datum.getCityId());
            dto.setCity(datum.getCity());
            dto.setRegionId(datum.getRegionId());
            dto.setRegion(datum.getRegion());
            dto.setAddress(datum.getAddress());
            List<MapDataServiceInfoClientDTO> providerServiceList = datum.getProviderServiceList();
            if(CollectionUtil.isNotEmpty(providerServiceList)){
                List<HospitalFlagDTO> hospitalFlagSearchDTOList = new ArrayList<>(providerServiceList.size());
                for (MapDataServiceInfoClientDTO clientDTO : providerServiceList) {
                    HospitalFlagDTO flagDTO = new HospitalFlagDTO();
                    flagDTO.setFlagCode(MAPDATA_FLAGCODE_PREFIX+clientDTO.getServiceCode());
                    flagDTO.setFlagName(clientDTO.getServiceName());
                    flagDTO.setHospitalId(datum.getInstitutionId());
                    flagDTO.setForwardUrl(clientDTO.getForwardUrl());
                    hospitalFlagSearchDTOList.add(flagDTO);
                }
                dto.setHospitalFlagSearchDTOList(hospitalFlagSearchDTOList);
            }
            dto.setMapDataTeamRelationClientDTOS(datum.getMapDataTeamRelationClientDTOS());
            List<MapDataRelationQueryClientDTO> mapDataRelationList = datum.getMapDataRelationList();
            if (CollectionUtil.isNotEmpty(mapDataRelationList)){
                List<DoctorListItemDTO> dtoList = new ArrayList<>(mapDataRelationList.size());
                for (MapDataRelationQueryClientDTO clientDTO : mapDataRelationList) {
                    if (clientDTO.getDoctorId() == null){
                        continue;
                    }
                    DoctorListItemDTO itemDTO = new DoctorListItemDTO();
                    DoctorBaseInfoDTO doctorBaseInfoDTO = new DoctorBaseInfoDTO();
                    doctorBaseInfoDTO.setDoctorId(clientDTO.getDoctorId());
                    doctorBaseInfoDTO.setDoctorName(clientDTO.getDocName());
                    doctorBaseInfoDTO.setDoctorHeadPic(clientDTO.getDoctorHeadPic());
                    doctorBaseInfoDTO.setDoctorTitleId(clientDTO.getDoctorTitleId());
                    doctorBaseInfoDTO.setDoctorTitleName(clientDTO.getDoctorTitleName());
                    doctorBaseInfoDTO.setTenantId(clientDTO.getTenantId());
                    doctorBaseInfoDTO.setSecondDepartId(clientDTO.getSecondDepartId());
                    doctorBaseInfoDTO.setSecondDepartName(clientDTO.getSecondDepartName());
                    itemDTO.setDoctorId(clientDTO.getDoctorId());
                    itemDTO.setDoctorInfo(doctorBaseInfoDTO);
                    dtoList.add(itemDTO);
                }
                dto.setDoctorList(dtoList);
            }
            dto.setCoordinate(datum.getCoordinate());
            dto.setFormattedPhoneList(PhoneV2Util.formattedHospitalPhoneV2(datum.getPhone()));
            hospitalDTOList.add(dto);
        }
        resultDTO.setHospitalDTOList(hospitalDTOList);
    }

}
