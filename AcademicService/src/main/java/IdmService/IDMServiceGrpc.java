package IdmService;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.42.1)",
    comments = "Source: idm_service.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class IDMServiceGrpc {

  private IDMServiceGrpc() {}

  public static final String SERVICE_NAME = "IdmService.IDMService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<IdmService.IDMServiceProto.AuthRequest,
      IdmService.IDMServiceProto.AuthResponse> getAuthenticateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Authenticate",
      requestType = IdmService.IDMServiceProto.AuthRequest.class,
      responseType = IdmService.IDMServiceProto.AuthResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<IdmService.IDMServiceProto.AuthRequest,
      IdmService.IDMServiceProto.AuthResponse> getAuthenticateMethod() {
    io.grpc.MethodDescriptor<IdmService.IDMServiceProto.AuthRequest, IdmService.IDMServiceProto.AuthResponse> getAuthenticateMethod;
    if ((getAuthenticateMethod = IDMServiceGrpc.getAuthenticateMethod) == null) {
      synchronized (IDMServiceGrpc.class) {
        if ((getAuthenticateMethod = IDMServiceGrpc.getAuthenticateMethod) == null) {
          IDMServiceGrpc.getAuthenticateMethod = getAuthenticateMethod =
              io.grpc.MethodDescriptor.<IdmService.IDMServiceProto.AuthRequest, IdmService.IDMServiceProto.AuthResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Authenticate"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.AuthRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.AuthResponse.getDefaultInstance()))
              .setSchemaDescriptor(new IDMServiceMethodDescriptorSupplier("Authenticate"))
              .build();
        }
      }
    }
    return getAuthenticateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest,
      IdmService.IDMServiceProto.TokenResponse> getValidateTokenMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ValidateToken",
      requestType = IdmService.IDMServiceProto.TokenRequest.class,
      responseType = IdmService.IDMServiceProto.TokenResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest,
      IdmService.IDMServiceProto.TokenResponse> getValidateTokenMethod() {
    io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest, IdmService.IDMServiceProto.TokenResponse> getValidateTokenMethod;
    if ((getValidateTokenMethod = IDMServiceGrpc.getValidateTokenMethod) == null) {
      synchronized (IDMServiceGrpc.class) {
        if ((getValidateTokenMethod = IDMServiceGrpc.getValidateTokenMethod) == null) {
          IDMServiceGrpc.getValidateTokenMethod = getValidateTokenMethod =
              io.grpc.MethodDescriptor.<IdmService.IDMServiceProto.TokenRequest, IdmService.IDMServiceProto.TokenResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ValidateToken"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.TokenRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.TokenResponse.getDefaultInstance()))
              .setSchemaDescriptor(new IDMServiceMethodDescriptorSupplier("ValidateToken"))
              .build();
        }
      }
    }
    return getValidateTokenMethod;
  }

  private static volatile io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest,
      IdmService.IDMServiceProto.DestroyResponse> getDestroyTokenMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DestroyToken",
      requestType = IdmService.IDMServiceProto.TokenRequest.class,
      responseType = IdmService.IDMServiceProto.DestroyResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest,
      IdmService.IDMServiceProto.DestroyResponse> getDestroyTokenMethod() {
    io.grpc.MethodDescriptor<IdmService.IDMServiceProto.TokenRequest, IdmService.IDMServiceProto.DestroyResponse> getDestroyTokenMethod;
    if ((getDestroyTokenMethod = IDMServiceGrpc.getDestroyTokenMethod) == null) {
      synchronized (IDMServiceGrpc.class) {
        if ((getDestroyTokenMethod = IDMServiceGrpc.getDestroyTokenMethod) == null) {
          IDMServiceGrpc.getDestroyTokenMethod = getDestroyTokenMethod =
              io.grpc.MethodDescriptor.<IdmService.IDMServiceProto.TokenRequest, IdmService.IDMServiceProto.DestroyResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DestroyToken"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.TokenRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.DestroyResponse.getDefaultInstance()))
              .setSchemaDescriptor(new IDMServiceMethodDescriptorSupplier("DestroyToken"))
              .build();
        }
      }
    }
    return getDestroyTokenMethod;
  }

  private static volatile io.grpc.MethodDescriptor<IdmService.IDMServiceProto.InsertUserRequest,
      IdmService.IDMServiceProto.InsertUserResponse> getInsertUserMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "InsertUser",
      requestType = IdmService.IDMServiceProto.InsertUserRequest.class,
      responseType = IdmService.IDMServiceProto.InsertUserResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<IdmService.IDMServiceProto.InsertUserRequest,
      IdmService.IDMServiceProto.InsertUserResponse> getInsertUserMethod() {
    io.grpc.MethodDescriptor<IdmService.IDMServiceProto.InsertUserRequest, IdmService.IDMServiceProto.InsertUserResponse> getInsertUserMethod;
    if ((getInsertUserMethod = IDMServiceGrpc.getInsertUserMethod) == null) {
      synchronized (IDMServiceGrpc.class) {
        if ((getInsertUserMethod = IDMServiceGrpc.getInsertUserMethod) == null) {
          IDMServiceGrpc.getInsertUserMethod = getInsertUserMethod =
              io.grpc.MethodDescriptor.<IdmService.IDMServiceProto.InsertUserRequest, IdmService.IDMServiceProto.InsertUserResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "InsertUser"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.InsertUserRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.InsertUserResponse.getDefaultInstance()))
              .setSchemaDescriptor(new IDMServiceMethodDescriptorSupplier("InsertUser"))
              .build();
        }
      }
    }
    return getInsertUserMethod;
  }

  private static volatile io.grpc.MethodDescriptor<IdmService.IDMServiceProto.DeleteUserRequest,
      IdmService.IDMServiceProto.DeleteUserResponse> getDeleteUserMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteUser",
      requestType = IdmService.IDMServiceProto.DeleteUserRequest.class,
      responseType = IdmService.IDMServiceProto.DeleteUserResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<IdmService.IDMServiceProto.DeleteUserRequest,
      IdmService.IDMServiceProto.DeleteUserResponse> getDeleteUserMethod() {
    io.grpc.MethodDescriptor<IdmService.IDMServiceProto.DeleteUserRequest, IdmService.IDMServiceProto.DeleteUserResponse> getDeleteUserMethod;
    if ((getDeleteUserMethod = IDMServiceGrpc.getDeleteUserMethod) == null) {
      synchronized (IDMServiceGrpc.class) {
        if ((getDeleteUserMethod = IDMServiceGrpc.getDeleteUserMethod) == null) {
          IDMServiceGrpc.getDeleteUserMethod = getDeleteUserMethod =
              io.grpc.MethodDescriptor.<IdmService.IDMServiceProto.DeleteUserRequest, IdmService.IDMServiceProto.DeleteUserResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteUser"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.DeleteUserRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  IdmService.IDMServiceProto.DeleteUserResponse.getDefaultInstance()))
              .setSchemaDescriptor(new IDMServiceMethodDescriptorSupplier("DeleteUser"))
              .build();
        }
      }
    }
    return getDeleteUserMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static IDMServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<IDMServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<IDMServiceStub>() {
        @java.lang.Override
        public IDMServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new IDMServiceStub(channel, callOptions);
        }
      };
    return IDMServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static IDMServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<IDMServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<IDMServiceBlockingStub>() {
        @java.lang.Override
        public IDMServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new IDMServiceBlockingStub(channel, callOptions);
        }
      };
    return IDMServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static IDMServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<IDMServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<IDMServiceFutureStub>() {
        @java.lang.Override
        public IDMServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new IDMServiceFutureStub(channel, callOptions);
        }
      };
    return IDMServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public static abstract class IDMServiceImplBase implements io.grpc.BindableService {

    /**
     */
    public void authenticate(IdmService.IDMServiceProto.AuthRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.AuthResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAuthenticateMethod(), responseObserver);
    }

    /**
     */
    public void validateToken(IdmService.IDMServiceProto.TokenRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.TokenResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getValidateTokenMethod(), responseObserver);
    }

    /**
     */
    public void destroyToken(IdmService.IDMServiceProto.TokenRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DestroyResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getDestroyTokenMethod(), responseObserver);
    }

    /**
     */
    public void insertUser(IdmService.IDMServiceProto.InsertUserRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.InsertUserResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getInsertUserMethod(), responseObserver);
    }

    /**
     */
    public void deleteUser(IdmService.IDMServiceProto.DeleteUserRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DeleteUserResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getDeleteUserMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getAuthenticateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                IdmService.IDMServiceProto.AuthRequest,
                IdmService.IDMServiceProto.AuthResponse>(
                  this, METHODID_AUTHENTICATE)))
          .addMethod(
            getValidateTokenMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                IdmService.IDMServiceProto.TokenRequest,
                IdmService.IDMServiceProto.TokenResponse>(
                  this, METHODID_VALIDATE_TOKEN)))
          .addMethod(
            getDestroyTokenMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                IdmService.IDMServiceProto.TokenRequest,
                IdmService.IDMServiceProto.DestroyResponse>(
                  this, METHODID_DESTROY_TOKEN)))
          .addMethod(
            getInsertUserMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                IdmService.IDMServiceProto.InsertUserRequest,
                IdmService.IDMServiceProto.InsertUserResponse>(
                  this, METHODID_INSERT_USER)))
          .addMethod(
            getDeleteUserMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                IdmService.IDMServiceProto.DeleteUserRequest,
                IdmService.IDMServiceProto.DeleteUserResponse>(
                  this, METHODID_DELETE_USER)))
          .build();
    }
  }

  /**
   */
  public static final class IDMServiceStub extends io.grpc.stub.AbstractAsyncStub<IDMServiceStub> {
    private IDMServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected IDMServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new IDMServiceStub(channel, callOptions);
    }

    /**
     */
    public void authenticate(IdmService.IDMServiceProto.AuthRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.AuthResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAuthenticateMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void validateToken(IdmService.IDMServiceProto.TokenRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.TokenResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getValidateTokenMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void destroyToken(IdmService.IDMServiceProto.TokenRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DestroyResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDestroyTokenMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void insertUser(IdmService.IDMServiceProto.InsertUserRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.InsertUserResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getInsertUserMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void deleteUser(IdmService.IDMServiceProto.DeleteUserRequest request,
        io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DeleteUserResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteUserMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   */
  public static final class IDMServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<IDMServiceBlockingStub> {
    private IDMServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected IDMServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new IDMServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public IdmService.IDMServiceProto.AuthResponse authenticate(IdmService.IDMServiceProto.AuthRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAuthenticateMethod(), getCallOptions(), request);
    }

    /**
     */
    public IdmService.IDMServiceProto.TokenResponse validateToken(IdmService.IDMServiceProto.TokenRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getValidateTokenMethod(), getCallOptions(), request);
    }

    /**
     */
    public IdmService.IDMServiceProto.DestroyResponse destroyToken(IdmService.IDMServiceProto.TokenRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDestroyTokenMethod(), getCallOptions(), request);
    }

    /**
     */
    public IdmService.IDMServiceProto.InsertUserResponse insertUser(IdmService.IDMServiceProto.InsertUserRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getInsertUserMethod(), getCallOptions(), request);
    }

    /**
     */
    public IdmService.IDMServiceProto.DeleteUserResponse deleteUser(IdmService.IDMServiceProto.DeleteUserRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteUserMethod(), getCallOptions(), request);
    }
  }

  /**
   */
  public static final class IDMServiceFutureStub extends io.grpc.stub.AbstractFutureStub<IDMServiceFutureStub> {
    private IDMServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected IDMServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new IDMServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<IdmService.IDMServiceProto.AuthResponse> authenticate(
        IdmService.IDMServiceProto.AuthRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAuthenticateMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<IdmService.IDMServiceProto.TokenResponse> validateToken(
        IdmService.IDMServiceProto.TokenRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getValidateTokenMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<IdmService.IDMServiceProto.DestroyResponse> destroyToken(
        IdmService.IDMServiceProto.TokenRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDestroyTokenMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<IdmService.IDMServiceProto.InsertUserResponse> insertUser(
        IdmService.IDMServiceProto.InsertUserRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getInsertUserMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<IdmService.IDMServiceProto.DeleteUserResponse> deleteUser(
        IdmService.IDMServiceProto.DeleteUserRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteUserMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_AUTHENTICATE = 0;
  private static final int METHODID_VALIDATE_TOKEN = 1;
  private static final int METHODID_DESTROY_TOKEN = 2;
  private static final int METHODID_INSERT_USER = 3;
  private static final int METHODID_DELETE_USER = 4;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final IDMServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(IDMServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_AUTHENTICATE:
          serviceImpl.authenticate((IdmService.IDMServiceProto.AuthRequest) request,
              (io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.AuthResponse>) responseObserver);
          break;
        case METHODID_VALIDATE_TOKEN:
          serviceImpl.validateToken((IdmService.IDMServiceProto.TokenRequest) request,
              (io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.TokenResponse>) responseObserver);
          break;
        case METHODID_DESTROY_TOKEN:
          serviceImpl.destroyToken((IdmService.IDMServiceProto.TokenRequest) request,
              (io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DestroyResponse>) responseObserver);
          break;
        case METHODID_INSERT_USER:
          serviceImpl.insertUser((IdmService.IDMServiceProto.InsertUserRequest) request,
              (io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.InsertUserResponse>) responseObserver);
          break;
        case METHODID_DELETE_USER:
          serviceImpl.deleteUser((IdmService.IDMServiceProto.DeleteUserRequest) request,
              (io.grpc.stub.StreamObserver<IdmService.IDMServiceProto.DeleteUserResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  private static abstract class IDMServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    IDMServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return IdmService.IDMServiceProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("IDMService");
    }
  }

  private static final class IDMServiceFileDescriptorSupplier
      extends IDMServiceBaseDescriptorSupplier {
    IDMServiceFileDescriptorSupplier() {}
  }

  private static final class IDMServiceMethodDescriptorSupplier
      extends IDMServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    IDMServiceMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (IDMServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new IDMServiceFileDescriptorSupplier())
              .addMethod(getAuthenticateMethod())
              .addMethod(getValidateTokenMethod())
              .addMethod(getDestroyTokenMethod())
              .addMethod(getInsertUserMethod())
              .addMethod(getDeleteUserMethod())
              .build();
        }
      }
    }
    return result;
  }
}
