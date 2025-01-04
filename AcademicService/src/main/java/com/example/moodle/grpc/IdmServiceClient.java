package com.example.moodle.grpc;

import IdmService.IDMServiceGrpc;

import IdmService.IDMServiceProto.TokenResponse;
import IdmService.IDMServiceProto.TokenRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

public class IdmServiceClient {
    private final IDMServiceGrpc.IDMServiceBlockingStub blockingStub;

    public IdmServiceClient(String host, int port) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        blockingStub = IDMServiceGrpc.newBlockingStub(channel);
    }

    public TokenResponse validateToken(String token) {
        TokenRequest request = TokenRequest.newBuilder().setToken(token).build();
        try {
            return blockingStub.validateToken(request);
        } catch (StatusRuntimeException e) {
            return TokenResponse.newBuilder()
                                .setSuccess(false)
                                .build();
        }
    }

    public TokenResponse destroyToken(String token) {
    //TODO
        return null;
    }
}
