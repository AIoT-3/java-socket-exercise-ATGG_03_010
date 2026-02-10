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

package com.nhnacademy;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Echo Server
 *
 */
public class ReconnectableServer {
    public static void echoHandler(Socket socket) {
        // TODO#1-1: 인수의 유효성의 검사합니다. 유효하지 않을 경우, IllegalArgumentException()을 발생시킵니다.
        if(socket == null){
            throw new IllegalArgumentException();
        }
        /*
         * TOOD#1-2: 소켓에서 데이터 송수신을 위한 I/O Stream을 가져와 관련 객체를 생성하고,
         * 클라이언트와 데이터를 주고 받습니다.
         */
        try(Scanner socketIn = new Scanner(socket.getInputStream());
            PrintStream socketOut = new PrintStream(socket.getOutputStream(), true)){
            while(!Thread.currentThread().isInterrupted()){
                System.out.println("메시지를 기다립니다.");
                String line = socketIn.nextLine();
                if (line.isEmpty()) {
                    System.out.println("빈 메시지를 받았습니다. 연결을 끊습니다.");
                    break;
                }
                System.out.print("메시지를 받았습니다: ");
                System.out.println(line); // 서버 관리자가 이런 데이터 들어왔다 기록 남기는 용도 클라이언트는 내용 알 수 없음
                socketOut.println(line); // 클라이언트에게 답장 보내는 용도
                System.out.println("메시지를 보냈습니다.");
            }
        } catch (NoSuchElementException e) {
            System.err.println("클라이언트에서 연결을 끊었습니다.");
        } catch (IOException e) {
            System.err.println("데이터 수신중 오류가 발생하였습니다: " + e.getMessage());
        }
        System.out.println("프로그램을 종료합니다.");
    }

    public static void main(String[] args) {
        int port = 12345;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("소켓을 생성하였습니다.");
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("클라이언트 연결을 기다립니다.");
                /*
                 * TODO#1-3: 클라이언트 접속을 기다리며, 접속하여 생성되는 소켓으로 메시지를 주고 받습니다.
                 * 연결이 끊어지면, 다시 접속을 기다립니다.
                 */
                try(Socket socket = serverSocket.accept()){
                    System.out.printf("클라이언트가 연결되었습니다. IP: %s, Port: %d%n", socket.getInetAddress().getHostAddress(), socket.getPort());
                    echoHandler(socket);
                }
            }
        } catch (IOException e) {
            System.err.println("연결에 오류가 발생하였습니다: " + e.getMessage());
        }
    }
}
