package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.jd.medicine.base.common.util.JsonUtil;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoctorListVegaTest extends Script {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run() {
        Binding binding = this.getBinding();
        logger.info("DoctorListVegaTest->param={}", JsonUtil.toJSONString(binding.getVariables()));
        Map<String, Object> map = new HashMap<>();
        map.put("doctorVegaField", "vegaScriptAdd");
        return map;
    }

    public static void main(String[] args) {
        List<String> ll = new ArrayList<>();
        ll.add("a");
        ll.add("b");
        ll.add("c");
        System.out.println(JsonUtil.toJSONString(ll));
        ll = ll.subList(0, 2);
        System.out.println(JsonUtil.toJSONString(ll));
    }
}
