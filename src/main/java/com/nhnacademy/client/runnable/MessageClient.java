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

package com.nhnacademy.client.runnable;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.net.Socket;
import java.util.Objects;

@Slf4j
public class MessageClient implements Runnable {
    // default server address
    private static final String DEFAULT_SERVER_ADDRESS = "localhost"; // 이건 자신 컴퓨터 네트워크 주소
    // default server port
    private static final int DEFAULT_PORT = 8888;

    private final String serverAddress;
    private final int serverPort;

    private final Socket clientSocket;

    public MessageClient() {
        // TODO#2-1 기본 생성자를 초기화 합니다.
        this(DEFAULT_SERVER_ADDRESS, DEFAULT_PORT);
    }
    // 주소 받아서 연결 시도
    public MessageClient(String serverAddress, int serverPort) {
        // TODO#2-2 (serverAddress null or "") or serverPort <=0
        // IllegalArgumentException 발생 합니다.
        if(StringUtils.isEmpty(serverAddress) || serverPort <= 0){ // null과 "" 한번에 확인하고 싶을 때 StringUtils 사용
            throw new IllegalArgumentException();
        }
        // TODO#2-3 serverAddress, serverProt를 초기화 합니다.
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;

        try {
            // TODO#2-4 (serverAddress, serverProt)를 이용해서 cleintSocket을 생성 합니다.
            // 서버에게 신호 보내서 serverSocket.accept() 상태라면 연결 성공해서 말하기 듣기 가능해짐
            clientSocket = new Socket(serverAddress, serverPort);
        } catch (Exception e) {
            log.debug("create client socket error : {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        /*
         * TODO#2-5 client -> try with resources 구문을 수정하세요.
         * - 서버로 데이터를 전송하기 위해서 PrintWriter out 객체를 초기화 합니다. (
         * clientSocket.getOutputStream() 을 사용하세요 )
         * - 서버로 부터 전송되는 데이터를 수신하기 위해서 BufferedReader clientIn 객체를 초기화 합니다. (
         * clientSocket.getInputStream(), InputStreamReader를 사용하세요)
         * - 사용자의 입력을 standard / io를 통해서 받기 위해서 BufferedReader stdIn 를 초기화
         * 하세요(System.in를 사용 하세요)
         */
        try (   // 텍스트 형식 데이터 보내는데 좋아서 사용? 버퍼드 리더 쓰면 너무 버위 큼?
                PrintWriter clientOut = new PrintWriter(new BufferedOutputStream(clientSocket.getOutputStream())); // 서버에 말 전달
                // 내 컴퓨터에서 서버로 데이터를 보내는 통로
                BufferedReader clientIn = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // 서버 말 듣기
                // 서버에서 내 컴퓨터로 데이터 받는 통로
                BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) { // 터미널에 치는 글자 읽기
                // 키보드랑 연결
            System.out.print("send-message:");
            String userMessage = null;

            /*
             * TODO#2-6 while 조건을 수정하세요
             * - stdIn.readLine() : 사용자로 부터 입력받은 값이 null 아니라면 입력받은 userMessage를
             * clientOut을 이용해서 서버로 전송 합니다.
             */
            while ((userMessage = stdIn.readLine()) != null) { // 사용자가 엔터 칠때까지 대기
                clientOut.println(userMessage); // 내가 쓴 말 서버로 전송
                System.out.println(String.format("[client]recv-message:%s", clientIn.readLine())); // 서버가 답장 줄 때까지 대기하다가 답장 오면 화면에 출력
                System.out.print("send-message:");
            }

        } catch (Exception e) {
            log.debug("message:{}", e.getMessage(), e);
            log.debug("client close");
            if (e instanceof InterruptedIOException) {
                log.debug("exit!");
            }
        } finally { // close()를 통해 확실히 종료
            // TODO#2-7 client가 종료되면 cleintSocket이 null 아니라면 clientSocket의 close() method를
            // 호출해서 정상 종료 합니다.
            if(clientSocket != null){
                try{
                    clientSocket.close();
                } catch(IOException e){
                    throw new RuntimeException();
                }
            } // 서버는 항상 열려 있어야함 클라이언트는 대화 끝나면 그냥 닫아버려도 됨
        }
    }
}
