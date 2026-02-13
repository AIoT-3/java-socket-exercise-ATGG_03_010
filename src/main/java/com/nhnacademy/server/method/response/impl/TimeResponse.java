/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.server.method.response.impl;

import com.nhnacademy.server.method.response.Response;
import org.apache.commons.lang3.StringUtils;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TimeResponse implements Response {

    private final static String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Override
    public String getMethod() {
        return "time";
    }

    @Override
    public String execute(String value) {
        //TODO#1 LocalDateTime을 이용해서 현재 시간을 설정하세요.
        LocalDateTime now = LocalDateTime.now();

        //TODO#2 value(date format) "" or null 이면 DEFAULT_DATETIME_FORMAT 으로 반환 합니다.
        if(value == null || value.isBlank()){
            return DateTimeFormatter.ofPattern(DEFAULT_DATETIME_FORMAT).format(now);
        }                // 연도 4자리 월 2자리 일 2자리 모양의 틀 만들거라 선언  // 방금 만든 틀에 현재 시간 넣어 글자로 바꾸는 함수

        //TODO#3  value(date format) 의해서 formatting 하는 과정에서 value의 형식이 잘못 되었 다면 DEFAULT_DATETIME_FORMAT 으로 반환 합니다.
        try{
            return DateTimeFormatter.ofPattern(value).format(now);
        } catch(IllegalArgumentException | DateTimeException e){
            return DateTimeFormatter.ofPattern(DEFAULT_DATETIME_FORMAT).format(now);
        }
    }
}