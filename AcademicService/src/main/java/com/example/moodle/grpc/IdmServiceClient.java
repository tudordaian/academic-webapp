package com.example.moodle.grpc;

import IdmService.IDMServiceGrpc;

import IdmService.IDMServiceProto.TokenResponse;
import IdmService.IDMServiceProto.TokenRequest;
import IdmService.IDMServiceProto;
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

    public IDMServiceProto.InsertUserResponse insertUser(IDMServiceProto.InsertUserRequest request) {
        return blockingStub.insertUser(request);
    }

    public IDMServiceProto.DeleteUserResponse deleteUser(IDMServiceProto.DeleteUserRequest request) {
        return blockingStub.deleteUser(request);
    }
}
