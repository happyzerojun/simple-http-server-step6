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

package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class InfoHttpService implements HttpService {
    /*TODO#3 InfoHttpService 구현
       - Request : http://localhost:8080/info.html?id=marco&age=40&name=마르코
       - 요청을 처리하고 응답하는 InfoHttpService 입니다.
       - IndexHttpService를 참고하여 doGet을 구현하세요.
       - info.html 파일은 /resources/info.html 위치 합니다.
       - info.html을 읽어 parameters{id,name,age}를 replace 후 응답 합니다.
       - ex)
            ${id} <- marco
            ${name} <- 마르코
            ${age} <- 40

       [해석]
       - info.html은 ${id}, ${name}, ${age} 같은 "자리표시자(placeholder)"가 들어있는 템플릿 파일입니다.
       - query string(?id=marco&age=40&name=마르코)으로 넘어온 값을 꺼내 placeholder를 치환한 뒤 응답합니다.
         -> 정적 파일이지만 요청마다 내용이 달라지는 "동적 페이지"의 가장 단순한 형태입니다. (JSP/Thymeleaf의 원리)
       - 브라우저는 URL의 한글을 %EB%A7%88... 처럼 퍼센트 인코딩해서 보내므로 name은 URLDecoder로 디코딩해야 합니다.
       - doGet()만 구현했으므로 POST 요청은 405 예외가 발생합니다.
    */

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {
        // body-설정
        //requestURI(/info.html)에 해당하는 템플릿 파일을 읽습니다.
        String responseBody = null;
        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //query parameter 값을 꺼냅니다. (HttpRequestImpl이 요청 첫 줄을 파싱해서 parameterMap에 저장해 둠)
        String id =  httpRequest.getParameter("id");
        String name= httpRequest.getParameter("name");
        //퍼센트 인코딩된 한글(%EB%A7%88%EB%A5%B4%EC%BD%94)을 "마르코"로 복원합니다.
        name = URLDecoder.decode(name, StandardCharsets.UTF_8);
        String age = httpRequest.getParameter("age");

        log.debug("id:{}",id);
        log.debug("name:{}",name);
        log.debug("age:{}",age);

        responseBody = responseBody.replace("${id}",id);
        responseBody = responseBody.replace("${name}",name);
        responseBody = responseBody.replace("${age}",age);

        //Header-설정
        //치환이 끝난 "최종 body"의 byte 길이로 Content-Length를 계산해야 합니다. (치환 전 길이로 계산하면 응답이 잘림)
        String responseHeader = ResponseUtils.createResponseHeader(
                ResponseUtils.HttpStatus.OK.getCode(),
                "UTF-8",
                responseBody.getBytes(StandardCharsets.UTF_8).length
        );

        //PrintWriter를 이용한 응답
        //header -> body 순서로 쓰고 flush 하여 client에게 전송합니다.
        try(PrintWriter bufferedWriter = httpResponse.getWriter();){
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
