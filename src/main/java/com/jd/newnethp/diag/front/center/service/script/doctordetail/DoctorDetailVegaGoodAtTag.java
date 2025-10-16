package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;

/**
 * 医生擅长标签
 * author zhangshaodi
 * doctorDetailVegaGoodAtTag
 * @date 2023/5/22 16:50
 */
public class DoctorDetailVegaGoodAtTag extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.isNull(binding.getVariable("originalDoctorDetail"))) {
            logger.info("DoctorDetailVegaGoodAtTag script originalDoctorDetail is null");
            return result;
        }
//
        originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }
//        {
//                "10480":"擅长领域",
//                "10496":"擅长人群",
//                "10497":"擅长流派"
//        }
        // ducc 配置项
        String doctorGooAtTagConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_GOOD_AT_TAG_CONFIG, "");
        if (StringUtils.isBlank(doctorGooAtTagConfig)) {
            // 开关没有内容，则直接退出
            logger.info("DoctorDetailVegaGoodAtTag script doctorGooAtTagConfig = {}", JsonUtil.toJSONString(doctorGooAtTagConfig));
            return result;
        }
        // ducc配置项中的标签信息
        Map<Integer, String> tagMap = JsonUtil.parseObject(doctorGooAtTagConfig,new TypeReference<Map<Integer,String>>(){});
        // 标签列表
        Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap = originalDoctorDetail.getDoctorTagDTOMap();
        if (Objects.isNull(doctorTagDTOMap) || doctorTagDTOMap.size() == 0) {
            logger.info("DoctorDetailVegaGoodAtTag script doctorTagDTOMap is empty");
            return result;
        }
        // 返回值
        List<Map<String, Object>> goodAtTagList = new ArrayList<>();
        // 根据ducc筛选获得标签列表
        tagMap.forEach((key, value) -> {
            List<DoctorTagClientDTO> doctorTagClientDTOS = doctorTagDTOMap.get(key);
            if (CollectionUtils.isNotEmpty(doctorTagClientDTOS)) {

//                Map<String, Object> tagItemMap = new HashMap<String, Object>(){{
//                    put("id", key);
//                    put("name", value);
//                }};

                Map<String, Object> tagItemMap = new HashMap<String, Object>();
                tagItemMap.put("id", key);
                tagItemMap.put("name", value);


                List<Map> children = Lists.newArrayList();
                for (DoctorTagClientDTO doctorTagClientDTO : doctorTagClientDTOS) {
//                    Map<String, Object> childMap = new HashMap<String, Object>(){{
//                        put("id", doctorTagClientDTO.getDictionaryId());
//                        put("name", doctorTagClientDTO.getDictionaryDesc());
//                    }};
                    Map<String, Object> childMap = new HashMap<String, Object>();
                    childMap.put("id", doctorTagClientDTO.getDictionaryId());
                    childMap.put("name", doctorTagClientDTO.getDictionaryDesc());

                    children.add(childMap);
                }

                tagItemMap.put("child", children);
                goodAtTagList.add(tagItemMap);
            }
        });
        result.put("goodAtTags",goodAtTagList);
        return result;
    }
}
