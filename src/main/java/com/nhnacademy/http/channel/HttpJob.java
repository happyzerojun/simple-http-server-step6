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

package com.nhnacademy.http.channel;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.request.HttpRequestImpl;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.response.HttpResponseImpl;
import com.nhnacademy.http.service.*;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.Objects;

@Slf4j
public class HttpJob implements Executable {

    private final HttpRequest httpRequest;
    private final HttpResponse httpResponse;

    private final Socket client;

    public HttpJob(Socket client) {
        this.httpRequest = new HttpRequestImpl(client);
        this.httpResponse = new HttpResponseImpl(client);
        this.client = client;
    }

    public HttpRequest getHttpRequest() {
        return httpRequest;
    }

    @Override
    public void execute(){

        log.debug("method:{}", httpRequest.getMethod());
        log.debug("uri:{}", httpRequest.getRequestURI());
        log.debug("clinet-closed:{}",client.isClosed());

        HttpService httpService = null;

        /*TODO#6 RequestURI에 따른 HttpService를 생성 합니다.
            - httpService.service(httpRequest, httpResponse) 호출하면
            - service()에서 Request Method에 의해서 doGet or doPost를 호출 합니다
            - ex1) /test.html존재 하지 않는다면 NotFoundHttpService 를 httpService에 할당 합니다.
            - ex2) /index.html -> IndexHttpService 객체를 httpService에 할당 합니다.
            - ex3) /info.html -> InfoHttpService 객체를 httpService에 할당 합니다.

            [해석]
            - 요청 경로(URI)를 보고 "누가 이 요청을 처리할지" 결정하는 라우팅(routing) 단계입니다.
              (Spring의 DispatcherServlet이 URL에 맞는 Controller를 찾는 것과 같은 역할)
            - 파일이 존재하지 않으면 경로와 상관없이 404를 먼저 결정하고,
              존재한다면 경로별로 알맞은 HttpService 구현체를 선택합니다.
        */
        String requestURI = httpRequest.getRequestURI();

        if(!ResponseUtils.isExist(requestURI)){
            //resources 하위에 파일이 없으면 404 Not Found
            httpService = new NotFoundHttpService();
        }else if(requestURI.equals("/index.html")){
            httpService = new IndexHttpService();
        }else if(requestURI.equals("/info.html")){
            httpService = new InfoHttpService();
        }else{
            //파일은 존재하지만 처리할 HttpService가 없는 경우(ex: /404.html 직접 요청)도 404로 처리합니다.
            httpService = new NotFoundHttpService();
        }

        //TODO#7 httpService.service() 호출 합니다. 호출시 예외 Method Not Allowd 관련 Exception이 발생하면 httpService에 MethodNotAllowdService 객체를 생성해서 할당 합니다.
        /*  [해석]
            - service()가 GET/POST에 따라 doGet()/doPost()를 호출합니다.
            - 구현되지 않은 메서드(ex: IndexHttpService에 POST)는 HttpService의 default 메서드가
              "405 - Method Not Allowd" RuntimeException을 던집니다.
            - 그 예외를 여기서 잡아서 MethodNotAllowedService로 교체한 뒤 다시 service()를 호출 -> 405.html 응답.
            - 405와 관련 없는 예외는 숨기지 않고 로그로 남깁니다.
        */
        try {
            httpService.service(httpRequest, httpResponse);
        }catch (RuntimeException e){
            if(Objects.nonNull(e.getMessage()) && e.getMessage().contains("405")){
                httpService = new MethodNotAllowedService();
                httpService.service(httpRequest, httpResponse);
            }else{
                log.error("httpService error:{}", e.getMessage(), e);
            }
        }

        //TODO#8 client 연결을 종료 합니다.
        /*  [해석]
            - HTTP/1.0 + "Connection: Closed" 헤더 방식이므로 응답 1번 후 연결을 끊습니다.
            - 소켓을 닫아야 client(브라우저, HttpClient)가 "응답이 끝났다"는 것을 알고 대기를 멈춥니다.
            - close()에서 IOException이 날 수 있으므로 try-catch로 처리합니다.
        */
        try {
            client.close();
        } catch (IOException e) {
            log.error("client close error:{}", e.getMessage(), e);
        }

    }
}
