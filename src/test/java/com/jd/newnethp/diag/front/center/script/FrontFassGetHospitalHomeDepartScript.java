package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.NethpHospitalDepartRelationClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取医院主页科室
 *
 * @author zhangyafeng1
 * @date 2024-04-25 11:30
 */
public class FrontFassGetHospitalHomeDepartScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetHospitalHomeDepartScript.class);

    private static String duccKey = "hospital_home";

    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private EntityTagRelationExportServiceRpc entityTagRelationExportServiceRpc;


    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetHospitalHomeDepartScript->run->binding:{}", JsonUtil.toJSONString(binding));
        Long hospitalId = (Long) binding.getVariable("hospitalId");
        if (Objects.isNull(hospitalId)) {
            logger.info("FrontFassGetHospitalHomeDepartScript->run->入参没有医院id，返回空");
            return Collections.emptyMap();
        }

        HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
        param.setHospitalIdList(Sets.newHashSet(hospitalId));
        //这里传固定入参，第一位=1查询基础信息，第二位=1查询医院标签，第三位=1查询医院下重点科室、收录专家等，如其他地点需服用此接口，请找朱良舜、庞金宝沟通入参
        param.setQueryType("111");
        List<HospitalDetailInfoClientDTO> dtoList = hospitalInfoSearchExportClientRpc.queryHospitalDetailList(param);
        if (CollectionUtil.isEmpty(dtoList) || CollectionUtil.isEmpty(dtoList.get(0).getRelationClientDTOS())) {
            logger.info("FrontFassGetHospitalHomeDepartScript->run->未查询到医院下的科室，返回空，hospitalId:{}", hospitalId);
            return Collections.emptyMap();
        }
        // 只查了一个医院，获取第0条即可
        HospitalDetailInfoClientDTO dto = dtoList.get(0);
        // 医院下的所有科室
        List<NethpHospitalDepartRelationClientDTO> relationClientDTOList = dto.getRelationClientDTOS();
        // 理论上返参中一定有二级科室id，为了避免脏数据影响还是过滤一下，同时也对出参的重复性做一下处理，避免前端出现重复科室
        Set<Long> secondDepartmentIdSet = new HashSet<>();
        // 所有二级科室list，这个list是跨一级科室的，为了在页面上平铺一些二级科室
        List<JSONObject> allSecondDepartList = new ArrayList<>();
        // 计算这个医院下所有医生数量，前端在页面上做兼容逻辑使用，本次需求兼容页面上"医院医生为0时展示极速"逻辑用到这个字段
        int doctorAmount = 0;

        // 两级科室map，这是个临时变量，为了循环数据时方便找到一级科室
        Map<Long, JSONObject> departMap = new HashMap();
        // 所有一级科室列表
        List<JSONObject> allFirstDepartList = new ArrayList<>();
        // 二级科室id对一级科室id的映射map key:二级科室id value:一级科室id
        Map<Long, Long> secondToFirstDepartIdMap = new HashMap<>();

        for (NethpHospitalDepartRelationClientDTO relationClientDTO : relationClientDTOList) {
            // 二级科室id不为空(防止脏数据) && 状态为有效 && 医生数量大于0
            boolean b = Objects.nonNull(relationClientDTO.getSecondDepartmentId()) && Objects.equals(NumberUtil.INTEGER_ONE, relationClientDTO.getStatus())
                    && Objects.nonNull(relationClientDTO.getDoctorCount()) && relationClientDTO.getDoctorCount().compareTo(NumberUtil.INTEGER_ZERO) > 0 &&
                    !secondDepartmentIdSet.contains(relationClientDTO.getSecondDepartmentId());
            if (b) {
                // 先看看这个二级科室对应的一级科室是不是已经被new过对象
                if (!departMap.containsKey(relationClientDTO.getDepartmentId())) {
                    // 构造一级科室对象
                    JSONObject firstDepartJson = new JSONObject();
                    firstDepartJson.put("id", relationClientDTO.getDepartmentId());
                    firstDepartJson.put("departName", relationClientDTO.getDepartmentName());
                    firstDepartJson.put("departLevel", 1);
                    // 一级科室下的医生数量
                    firstDepartJson.put("doctorAmount", 0);
                    // 一级科室下的所有二级科室的标签数量之和
                    firstDepartJson.put("tagAmount", 0);
                    // 放一个二级科室list
                    firstDepartJson.put("subDepartList", new ArrayList<JSONObject>());

                    allFirstDepartList.add(firstDepartJson);
                    departMap.put(relationClientDTO.getDepartmentId(), firstDepartJson);
                }
                // 记录二级科室对一级科室id的映射关系
                secondToFirstDepartIdMap.put(relationClientDTO.getSecondDepartmentId(), relationClientDTO.getDepartmentId());

                // 构造二级科室对象
                JSONObject secondDepartJson = new JSONObject();
                secondDepartJson.put("id", relationClientDTO.getSecondDepartmentId());
                secondDepartJson.put("departName", relationClientDTO.getSecondDepartmentName());
                secondDepartJson.put("departLevel", 2);
                secondDepartJson.put("doctorCount", relationClientDTO.getDoctorCount());
                secondDepartJson.put("firstDepartId", relationClientDTO.getDepartmentId());

                // 从map中取出一级科室对象
                JSONObject firstDepartJson = departMap.get(relationClientDTO.getDepartmentId());
                logger.info("FrontFassGetHospitalHomeDepartScript->run->firstDepartJson:{}", firstDepartJson.toJSONString());
                // 取出一级科室对象中二级科室list
                List subDepartList = (List) firstDepartJson.get("subDepartList");
                // 将这里构造好的二级科室对象放入对应的一级科室对象中二级科室list中
                subDepartList.add(secondDepartJson);
                // 重算一级科室下的医生数量
                firstDepartJson.put("doctorAmount", firstDepartJson.getInteger("doctorAmount") + relationClientDTO.getDoctorCount());

                // 放入所有二级科室的list中
                allSecondDepartList.add(secondDepartJson);

                secondDepartmentIdSet.add(relationClientDTO.getSecondDepartmentId());
                doctorAmount += relationClientDTO.getDoctorCount();
            }
        }
        if (CollectionUtil.isEmpty(allSecondDepartList)) {
            logger.info("FrontFassGetHospitalHomeDepartScript->run->医院下没有有效科室，返回空，hospitalId:{}", hospitalId);
            return Collections.emptyMap();
        }

        /*
            标签信息
            type=1：专科全国前十 此时relationId就是科室id
            type=5：地区专科声誉前五 此时relationId就是科室id
            type=6：地区专科声誉上榜提名 此时relationId就是科室id
            type=7：重点临床专科 (tagId=1是国家重点，tagId=2是省重点) 此时relationId就是科室id
         */
        List<EntityTagRelationDTO> tagList = dto.getEntityTagRelationDTOS();
        Map<String, EntityTagRelationDTO> tagMap = null;
        if (CollectionUtil.isNotEmpty(tagList)) {
            // 如果能查到标签，则过滤出全国前十的科室标签，type==1的专科全国前十标签，一个科室只会有一个，所以不会出现key覆盖的情况
            tagMap = tagList.stream().filter(e -> Objects.equals(NumberUtil.INTEGER_ONE, e.getType())).collect(Collectors.toMap(e -> e.getRelationId(), e -> e, (k1, k2) -> k1));
        }
        // 开始找出有标签的二级科室，为其赋值，并对二级科室排序
        if (MapUtils.isNotEmpty(tagMap)) {
            // 如果tagMap有数据，就开始处理排序，一级排序规则：有全国前十标签的科室在前无标签在后，二级排序规则：科室下医生数量多的在前少的在后
            for (JSONObject departJson : allSecondDepartList) {
                if (tagMap.containsKey(String.valueOf(departJson.getLong("id")))) {
                    departJson.put("tagName", "全国前十");
                    // 找到这个二级科室对应的一级科室
                    JSONObject firstDepart = departMap.get(secondToFirstDepartIdMap.get(departJson.getLong("id")));
                    // 标签数量 +1
                    firstDepart.put("tagAmount", firstDepart.getInteger("tagAmount") + 1);
                }
            }
        }
        // 对所有二级科室排序
        sortSecondDepartList(allSecondDepartList);
        /*
            对具有一二级结构的科室排序
            1、一级科室按医生数量倒序
            2、一级排序规则：有全国前十标签的科室在前无标签在后，二级排序规则：科室下医生数量多的在前少的在后
         */
        Collections.sort(allFirstDepartList, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject o1, JSONObject o2) {
                return o2.getInteger("doctorAmount").compareTo(o1.getInteger("doctorAmount"));
            }
        });
        // 循环一级科室list，以便为每个一级科室下的二级科室排序
        for (JSONObject jsonObject : allFirstDepartList) {
            // 拿到一级科室下的二级科室
            List<JSONObject> secondDepartList = (List<JSONObject>) jsonObject.get("subDepartList");
            sortSecondDepartList(secondDepartList);
        }


        Map result = new HashMap<>();
//        result.put("departList", CovertResultUtil.getFinalResult(allSecondDepartList));
        result.put("allSecondDepartList", CovertResultUtil.getFinalResult(allSecondDepartList));
        result.put("departList", CovertResultUtil.getFinalResult(allFirstDepartList));
        result.put("doctorAmount", doctorAmount);
        return result;
    }

    /**
     * 对二级科室排序
     * @param secondDepartList
     */
    private void sortSecondDepartList(List<JSONObject> secondDepartList) {
        Collections.sort(secondDepartList, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject o1, JSONObject o2) {
                if (Objects.isNull(o1.getString("tagName")) && Objects.nonNull(o2.getString("tagName"))) {
                    return 1;
                } else if (Objects.nonNull(o1.getString("tagName")) && Objects.isNull(o2.getString("tagName"))) {
                    return -1;
                }else {
                    // o1、o2都有tagName或都没有tagName就按医生数量倒序。
                    return o2.getInteger("doctorCount").compareTo(o1.getInteger("doctorCount"));
                }
            }
        });
    }
}
