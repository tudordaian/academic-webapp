import { GrpcWebFetchTransport } from '@protobuf-ts/grpcweb-transport';
import { IDMServiceClient } from '../idm_service.client';

const transport = new GrpcWebFetchTransport({
    baseUrl: 'http://localhost:8083'
});

const client = new IDMServiceClient(transport);

export default client;