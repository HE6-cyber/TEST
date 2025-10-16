package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.material.InstitutionDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.material.LocationDTO;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijingyi30
 * @date 2023-06-07 10:38
 */
public class CountInstitutionByRegionUtil{
    /**
     * 根据地址统计向下一级的机构数量
     * @param locationDTO
     * @param InstitutionList
     * @return
     */
     public static List<Map<String,Object>> countInstitutionNumber(LocationDTO locationDTO, List<InstitutionDTO> InstitutionList){
         //从InstitutionList中过滤调不含locationMap字段的map
         List<Map<String,Object>> reultList = new ArrayList<>();
         //如果入参最小为城市或区，按照区过滤
         if(!ObjectUtils.isEmpty(locationDTO.getRegionId())){
             Map<Integer, List<InstitutionDTO>> groupedList = InstitutionList.stream().filter(dto -> dto.getRegionId() != null).collect(Collectors.groupingBy(InstitutionDTO::getRegionId));
             Set<Integer> groupKey = groupedList.keySet();
             for (Integer key:groupKey){
                 if(key==locationDTO.getRegionId()){
                     HashMap result = new HashMap();
                     result.put("region",groupedList.get(key).get(0).getRegion());
                     result.put("regionId",groupedList.get(key).get(0).getRegionId());
                     result.put("count",groupedList.get(key).size());
                     for(InstitutionDTO dto:groupedList.get(key)){
                         if(StringUtil.isNotBlank(dto.getCoordinate())){
                             result.put("coordinate",dto.getCoordinate());
                             break;
                         }
                     }
                     reultList.add(result);
                     break;
                 }
             }
         }else if(!ObjectUtils.isEmpty(locationDTO.getCityId())){
             Map<Integer, List<InstitutionDTO>> groupedList = InstitutionList.stream().filter(dto -> dto.getRegionId() != null).collect(Collectors.groupingBy(InstitutionDTO::getRegionId));
             Set<Integer> groupKey = groupedList.keySet();
             for (Integer key:groupKey){
                 HashMap result = new HashMap();
                 result.put("region",groupedList.get(key).get(0).getRegion());
                 result.put("regionId",groupedList.get(key).get(0).getRegionId());
                 result.put("count",groupedList.size());
                 for(InstitutionDTO institutionDTO:groupedList.get(key)){
                     if(StringUtil.isNotBlank(institutionDTO.getCoordinate())){
                         result.put("coordinate",institutionDTO.getCoordinate());
                         break;
                     }
                 }
                 reultList.add(result);
             }
             //如果入参最小为省，按照市过滤
         }else if(!ObjectUtils.isEmpty(locationDTO.getProvinceId())){
             Map<Integer, List<InstitutionDTO>> groupedList = InstitutionList.stream().filter(dto -> dto.getCityId() != null).collect(Collectors.groupingBy(InstitutionDTO::getCityId));
             Set<Integer> groupKey = groupedList.keySet();
             for (Integer key:groupKey){
                 HashMap result = new HashMap();
                 result.put("city",groupedList.get(key).get(0).getCity());
                 result.put("cityId",groupedList.get(key).get(0).getCityId());
                 result.put("count",groupedList.get(key).size());
                 for(InstitutionDTO institutionDTO:groupedList.get(key)){
                     if(StringUtil.isNotBlank(institutionDTO.getCoordinate())){
                         result.put("coordinate",institutionDTO.getCoordinate());
                         break;
                     }
                 }
                 reultList.add(result);
             }
             //无入参，默认全国，按照省过滤
         }else {
             Map<Integer, List<InstitutionDTO>> groupedList = InstitutionList.stream().filter(dto -> dto.getProvinceId() != null).collect(Collectors.groupingBy(InstitutionDTO::getProvinceId));
             Set<Integer> groupKey = groupedList.keySet();
             for (Integer key:groupKey){
                 HashMap result = new HashMap();
                 result.put("province",groupedList.get(key).get(0).getProvince());
                 result.put("provinceId",groupedList.get(key).get(0).getProvinceId());
                 result.put("count",groupedList.get(key).size());
                 for(InstitutionDTO institutionDTO:groupedList.get(key)){
                     if(StringUtil.isNotBlank(institutionDTO.getCoordinate())){
                         result.put("coordinate",institutionDTO.getCoordinate());
                         break;
                     }
                 }
                 reultList.add(result);
             }
         }
         return reultList;
     }


}
