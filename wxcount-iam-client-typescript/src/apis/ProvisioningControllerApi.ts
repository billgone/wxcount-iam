/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type ApproveRequest,
    ApproveRequestFromJSON,
    ApproveRequestToJSON,
} from '../models/ApproveRequest';
import {
    type CreateProvisioningRequest,
    CreateProvisioningRequestFromJSON,
    CreateProvisioningRequestToJSON,
} from '../models/CreateProvisioningRequest';
import {
    type ProvisioningResponse,
    ProvisioningResponseFromJSON,
    ProvisioningResponseToJSON,
} from '../models/ProvisioningResponse';
import {
    type RejectRequest,
    RejectRequestFromJSON,
    RejectRequestToJSON,
} from '../models/RejectRequest';

export interface ProvisioningControllerApiApproveOperationRequest {
    id: number;
    approveRequest?: ApproveRequest;
}

export interface ProvisioningControllerApiCreateRequest {
    createProvisioningRequest: CreateProvisioningRequest;
}

export interface ProvisioningControllerApiGet1Request {
    id: number;
}

export interface ProvisioningControllerApiListRequest {
    status?: ListStatusEnum;
    requestType?: ListRequestTypeEnum;
}

export interface ProvisioningControllerApiRejectOperationRequest {
    id: number;
    rejectRequest?: RejectRequest;
}

export class ProvisioningControllerApi extends runtime.BaseAPI {

    async approveRequestOpts(requestParameters: ProvisioningControllerApiApproveOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling approve().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/provisioning/requests/{id}/approve`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: ApproveRequestToJSON(requestParameters['approveRequest']),
        };
    }

    async approveRaw(requestParameters: ProvisioningControllerApiApproveOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ProvisioningResponse>> {
        const requestOptions = await this.approveRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ProvisioningResponseFromJSON(jsonValue));
    }

    async approve(requestParameters: ProvisioningControllerApiApproveOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ProvisioningResponse> {
        const response = await this.approveRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async createRequestOpts(requestParameters: ProvisioningControllerApiCreateRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['createProvisioningRequest'] == null) {
            throw new runtime.RequiredError(
                'createProvisioningRequest',
                'Required parameter "createProvisioningRequest" was null or undefined when calling create().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/provisioning/requests`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: CreateProvisioningRequestToJSON(requestParameters['createProvisioningRequest']),
        };
    }

    async createRaw(requestParameters: ProvisioningControllerApiCreateRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ProvisioningResponse>> {
        const requestOptions = await this.createRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ProvisioningResponseFromJSON(jsonValue));
    }

    async create(requestParameters: ProvisioningControllerApiCreateRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ProvisioningResponse> {
        const response = await this.createRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async get1RequestOpts(requestParameters: ProvisioningControllerApiGet1Request): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling get1().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/provisioning/requests/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async get1Raw(requestParameters: ProvisioningControllerApiGet1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ProvisioningResponse>> {
        const requestOptions = await this.get1RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ProvisioningResponseFromJSON(jsonValue));
    }

    async get1(requestParameters: ProvisioningControllerApiGet1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ProvisioningResponse> {
        const response = await this.get1Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async listRequestOpts(requestParameters: ProvisioningControllerApiListRequest): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        if (requestParameters['status'] != null) {
            queryParameters['status'] = requestParameters['status'];
        }

        if (requestParameters['requestType'] != null) {
            queryParameters['requestType'] = requestParameters['requestType'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/provisioning/requests`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async listRaw(requestParameters: ProvisioningControllerApiListRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<ProvisioningResponse>>> {
        const requestOptions = await this.listRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(ProvisioningResponseFromJSON));
    }

    async list(requestParameters: ProvisioningControllerApiListRequest = {}, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<ProvisioningResponse>> {
        const response = await this.listRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async rejectRequestOpts(requestParameters: ProvisioningControllerApiRejectOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling reject().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/provisioning/requests/{id}/reject`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: RejectRequestToJSON(requestParameters['rejectRequest']),
        };
    }

    async rejectRaw(requestParameters: ProvisioningControllerApiRejectOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ProvisioningResponse>> {
        const requestOptions = await this.rejectRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ProvisioningResponseFromJSON(jsonValue));
    }

    async reject(requestParameters: ProvisioningControllerApiRejectOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ProvisioningResponse> {
        const response = await this.rejectRaw(requestParameters, initOverrides);
        return await response.value();
    }

}

export const ListStatusEnum = {
    Pending: 'pending',
    Approved: 'approved',
    Rejected: 'rejected',
    InProgress: 'in_progress',
    Completed: 'completed',
    Failed: 'failed'
} as const;
export type ListStatusEnum = typeof ListStatusEnum[keyof typeof ListStatusEnum];

export const ListRequestTypeEnum = {
    CreateTenant: 'create_tenant',
    ResizeStorage: 'resize_storage',
    ChangePlan: 'change_plan',
    PurgeData: 'purge_data',
    ToggleStatus: 'toggle_status'
} as const;
export type ListRequestTypeEnum = typeof ListRequestTypeEnum[keyof typeof ListRequestTypeEnum];
