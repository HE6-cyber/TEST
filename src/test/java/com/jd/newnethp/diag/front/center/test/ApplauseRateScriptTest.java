package com.jd.newnethp.diag.front.center.test;

import groovy.lang.Binding;
import org.junit.Test;

import java.math.BigDecimal;

/**
 * @author lijingyi30
 * @date 2023-08-16 11:27
 */
public class ApplauseRateScriptTest {
    public Object run(Binding binding) {
        if (!binding.hasVariable("patientEvaluationRate")) {
            return "-";
        }
        Double patientEvaluationRate = (Double) binding.getVariable("patientEvaluationRate");
        BigDecimal rateNum = BigDecimal.valueOf(patientEvaluationRate * 100);
        if (rateNum.compareTo(BigDecimal.valueOf(0)) <= 0) {
            return "-";
        } else if(rateNum.compareTo(BigDecimal.valueOf(0)) > 0 &&rateNum.compareTo(BigDecimal.valueOf(1)) < 0){
            return rateNum.setScale(0, BigDecimal.ROUND_UP).toString();
        }else if(rateNum.compareTo(BigDecimal.valueOf(1)) >= 0 &&rateNum.compareTo(BigDecimal.valueOf(99)) <= 0){
            return rateNum.setScale(0,BigDecimal.ROUND_HALF_UP).toString();
        }else {
            return rateNum.setScale(0,BigDecimal.ROUND_DOWN).toString();
        }
    }
    @Test
    public void test0(){
        Binding binding = new Binding();
        binding.setVariable("patientEvaluationRate",0.000D);
        System.out.println(run(binding));
    }
    @Test
    public void test1(){
        Binding binding = new Binding();
        binding.setVariable("patientEvaluationRate",0.009D);
        System.out.println(run(binding));
        binding.setVariable("patientEvaluationRate",0.002D);
        System.out.println(run(binding));
    }
    @Test
    public void testFuShu(){
        Binding binding = new Binding();
        binding.setVariable("patientEvaluationRate",-0.012D);
        System.out.println(run(binding));
    }
    @Test
    public void test98(){
        Binding binding = new Binding();
        binding.setVariable("patientEvaluationRate",0.985D);
        System.out.println(run(binding));
    }
    @Test
    public void test99(){
        Binding binding = new Binding();
        binding.setVariable("patientEvaluationRate",0.998D);
        System.out.println(run(binding));
        binding.setVariable("patientEvaluationRate",0.995D);
        System.out.println(run(binding));
    }
    @Test
    public void testNull(){
        Binding binding = new Binding();
        System.out.println(run(binding));
    }
}
