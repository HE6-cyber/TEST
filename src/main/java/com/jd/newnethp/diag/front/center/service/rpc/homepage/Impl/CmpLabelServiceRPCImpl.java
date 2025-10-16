package com.jd.newnethp.diag.front.center.service.rpc.homepage.Impl;

import com.jd.cmp.soa.client.CmpLabelService;
import com.jd.cmp.soa.vo.CmpLabelVO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpLabelServiceRPC;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpLabelDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.xml.ws.soap.Addressing;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-09-18 14:51
 */
@Service
public class CmpLabelServiceRPCImpl implements CmpLabelServiceRPC {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 标签外部依赖服务
     */
    @Autowired
    private CmpLabelService cmpLabelService;

    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-CmpLabelServiceRPCImpl.getDiseaseClassifyTagByParentId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CmpLabelDTO> getDiseaseClassifyTagByParentId(String parentId) {
        if(StringUtil.isBlank(parentId)){
            return new ArrayList<>();
        }
        logger.info("CmpLabelServiceRPCImpl-->getDiseaseClassifyTag调用com.jd.cmp.soa.client.CmpLabelService.getDiseaseClassifyTagByParentId 入参ids={}", parentId);
        List<CmpLabelVO> resultList = cmpLabelService.getLabelsByParentId(Integer.valueOf(parentId));
        logger.info("CmpLabelServiceRPCImpl-->getDiseaseClassifyTag调用com.jd.cmp.soa.client.CmpLabelService.getDiseaseClassifyTagByParentId 出参resultList={}", JsonUtil.toJSONString(resultList));
        return getCmpLabelDTOList(resultList);

    }
    /**
     * 返回DTO结果
     * @param resultList
     * @return
     */
    private List<CmpLabelDTO> getCmpLabelDTOList(List<CmpLabelVO> resultList){
        if (CollectionUtils.isEmpty(resultList)) {
            return new ArrayList<>();
        } else {
            List<CmpLabelDTO> dtoList = new ArrayList<>();
            for (CmpLabelVO vo : resultList) {
                CmpLabelDTO dto = new CmpLabelDTO();
                dto.setId(vo.getId());
                dto.setLabelName(vo.getLabelName());
                dtoList.add(dto);
            }
            return dtoList;
        }
    }

}
