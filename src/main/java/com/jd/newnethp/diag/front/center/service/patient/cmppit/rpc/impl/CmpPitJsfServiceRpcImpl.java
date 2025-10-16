package com.jd.newnethp.diag.front.center.service.patient.cmppit.rpc.impl;

import com.google.common.collect.Lists;
import com.jd.cmp.soa.client.CmpPitJsfService;
import com.jd.cmp.soa.vo.CmpJsfResult;
import com.jd.cmp.soa.vo.CmpPictureVO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.cmppit.rpc.CmpPitJsfServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 坑位相关查询实现
 *
 * @author pengdeman
 * @date 2021-04-22 17:12
 */
@Slf4j
@Service
public class CmpPitJsfServiceRpcImpl implements CmpPitJsfServiceRpc {

    @Resource
    private CmpPitJsfService cmpPitJsfService;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public List<CmpPictureDTO> getPicturesByPitId(Integer pitId) {
        log.info("CmpPitJsfServiceRpcImpl -> getPicturesByPitId call com.jd.cmp.soa.client.CmpPitJsfService.getPicturesByPitId, param pitId: {}", pitId);
        CmpJsfResult<List<CmpPictureVO>> cmpJsfResult = cmpPitJsfService.getPicturesByPitId(pitId);
        log.info("CmpPitJsfServiceRpcImpl -> getPicturesByPitId call com.jd.cmp.soa.client.CmpPitJsfService.getPicturesByPitId, response: {}", JsonUtil.toJSONString(cmpJsfResult));

        if (Objects.isNull(cmpJsfResult) || !cmpJsfResult.getSuccess() || CollectionUtils.isEmpty(cmpJsfResult.getData())) {
            return new ArrayList<>();
        }

        List<CmpPictureDTO> cmpPictures = Lists.newArrayListWithCapacity(cmpJsfResult.getData().size());
        cmpJsfResult.getData().forEach(cmpPictrue -> {
            CmpPictureDTO dto = new CmpPictureDTO();
            BeanUtils.copyProperties(cmpPictrue, dto);

            if (Objects.nonNull(dto.getBeginTime())) dto.setBeginTimeLong(dto.getBeginTime().getTime());
            if (Objects.nonNull(dto.getEndTime())) dto.setEndTimeLong(dto.getEndTime().getTime());
            dto.setSubTitle(cmpPictrue.getInterestPoint1());
            dto.setDialogShowRule(cmpPictrue.getInterestPoint2());
            dto.setMatchPictureFor21Scale(cmpPictrue.getPicUrl1());
            //防止排序报错
            dto.setMaterialSort(cmpPictrue.getMaterialSort() != null ? cmpPictrue.getMaterialSort() : 0);

            cmpPictures.add(dto);
        });

        Boolean allowSortPit = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_INDEX_PIT_ALLOW_MATERIAL_SORT_ID, pitId.toString());
        Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_INDEX_PIT_MATERIAL_SORT, false);

        if(booleanConfig || allowSortPit) {
            //依据坑位中的排序权重对每个素材进行排序
            Collections.sort(cmpPictures, Comparator.comparing(CmpPictureDTO::getMaterialSort));
        }
        log.info("CmpPitJsfServiceRpcImpl -> getPicturesByPitId, dtoList={}", JsonUtil.toJSONString(cmpPictures));
        return cmpPictures;
    }
}
