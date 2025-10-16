package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.AreaRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 区域gw service
 *
 * @author jinxin25
 * @date 2019-01-02 10:32
 */
@Service
public class AreaServiceImpl implements AreaService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * areaRemoteService
     */
    @Resource
    private AreaRemoteService areaRemoteService;

    @Autowired
    private LbsServiceRpc lbsServiceRpc;


    /**
     * rpc 对 gw 参数转换
     *
     * @param areaDTO
     * @return AreaDTO
     */
    private AreaDTO buildAreaDtoFromAreaDto(com.jd.pop.nethp.base.export.dto.AreaDTO areaDTO) {
        if (areaDTO != null) {
            AreaDTO areaDTONew = new AreaDTO();
            areaDTONew.setId(areaDTO.getId());
            areaDTONew.setName(areaDTO.getName());
            areaDTONew.setAreaLevel(areaDTO.getAreaLevel());
            return areaDTONew;
        }
        return null;
    }

    /**
     * 获取热门城市
     *
     * @return List<AreaDTO>
     */
    @Override
    public List<AreaDTO> getHotCityList() {

        List<com.jd.pop.nethp.base.export.dto.AreaDTO> rpcResult = areaRemoteService.getHotCityList();
        if (!CollectionUtil.isEmpty(rpcResult)) {
            List<AreaDTO> areaDTOList = new ArrayList<>();
            for (com.jd.pop.nethp.base.export.dto.AreaDTO areaDTO : rpcResult) {
                AreaDTO areaDTONew = buildAreaDtoFromAreaDto(areaDTO);
                if (areaDTONew != null) {
                    areaDTOList.add(areaDTONew);
                }
            }
            return areaDTOList;
        }
        return null;
    }

    /**
     * 获取全国省份
     *
     * @return List<AreaDTO>
     */
    @Override
    public List<AreaDTO> getAllProvinces() {
        List<com.jd.pop.nethp.base.export.dto.AreaDTO> rpcResult = areaRemoteService.getAllProvinces();
        if (!CollectionUtil.isEmpty(rpcResult)) {
            List<AreaDTO> areaDTOList = new ArrayList<>();
            for (com.jd.pop.nethp.base.export.dto.AreaDTO areaDTO : rpcResult) {
                AreaDTO areaDTONew = buildAreaDtoFromAreaDto(areaDTO);
                if (areaDTONew != null) {
                    areaDTOList.add(areaDTONew);
                }
            }
            return areaDTOList;
        }
        return new ArrayList<>();
    }

    /**
     * 根据省id获取该省全部市
     *
     * @param provinceId
     * @return List<AreaDTO>
     */
    @Override
    public List<AreaDTO> getCityListByProvince(Integer provinceId) {
        if (provinceId == null) {
            return getAllProvinces();
        }
        List<AreaDTO> areaDTOList = new ArrayList<>();
        List<com.jd.pop.nethp.base.export.dto.AreaDTO> rpcResult = areaRemoteService.getCityListByProvince(provinceId);
        if (!CollectionUtil.isEmpty(rpcResult)) {
            for (com.jd.pop.nethp.base.export.dto.AreaDTO areaDTO : rpcResult) {
                AreaDTO areaDTONew = buildAreaDtoFromAreaDto(areaDTO);
                if (areaDTONew != null) {
                    areaDTOList.add(areaDTONew);
                }
            }
        }
        return areaDTOList;
    }

    @Override
    public Division getDivison(Object lng, Object lat) {
        if(Objects.isNull(lng) || Objects.isNull(lat)){
            return null;
        }
        Double lngConv = null;
        Double latConv = null;
        try{
            lngConv = Double.valueOf(lng.toString());
            latConv = Double.valueOf(lat.toString());
        }catch (Exception e){
            logger.info("FrontFassGetHumanDoctorSearchParamScript,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
