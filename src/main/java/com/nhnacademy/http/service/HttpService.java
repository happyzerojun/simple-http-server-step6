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

/*TODO#1 Http Request, Http Response를 parameter를 인자로 받고 http 요청을 처리 하고 응답하는 역할을 합니다.
    - HttpService interface 이해 합니다.

    [해석]
    - HttpService는 "요청 하나를 처리하는 객체"의 공통 규약(interface)입니다. (Servlet의 HttpServlet과 같은 구조)
    - service()는 템플릿 메서드 역할을 합니다. 요청 Method(GET/POST)를 보고 doGet() 또는 doPost()로 분기만 합니다.
    - doGet()/doPost()의 default 구현은 "405 - Method Not Allowd" RuntimeException을 던집니다.
      -> 구현 클래스는 자신이 지원하는 메서드만 override 하면 되고,
         override 하지 않은 메서드로 요청이 들어오면 자동으로 405 예외가 발생합니다.
    - 이 예외는 HttpJob(TODO#7)에서 잡아서 MethodNotAllowedService로 405 응답을 보냅니다.
 */
public interface HttpService {

    default void service(HttpRequest httpRequest, HttpResponse httpResponse){
        //httpRequest.getMethod()에 따라서 doGet() or doPost()를 호출 합니다.
        if(httpRequest.getMethod().equals("GET")){
            doGet(httpRequest, httpResponse);
        }else if(httpRequest.getMethod().equals("POST")){
            doPost(httpRequest, httpResponse);
        }
    }

    default void doGet(HttpRequest httpRequest, HttpResponse httpResponse){
        throw new RuntimeException("405 - Method Not Allowd");
    }

    default void doPost(HttpRequest httpRequest, HttpResponse httpResponse){
        throw new RuntimeException("405 - Method Not Allowd");
    }
}
