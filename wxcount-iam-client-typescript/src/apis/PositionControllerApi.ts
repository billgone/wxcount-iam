/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type PageResultPositionResponse,
    PageResultPositionResponseFromJSON,
    PageResultPositionResponseToJSON,
} from '../models/PageResultPositionResponse';
import {
    type PositionCreateRequest,
    PositionCreateRequestFromJSON,
    PositionCreateRequestToJSON,
} from '../models/PositionCreateRequest';
import {
    type PositionResponse,
    PositionResponseFromJSON,
    PositionResponseToJSON,
} from '../models/PositionResponse';
import {
    type PositionUpdateRequest,
    PositionUpdateRequestFromJSON,
    PositionUpdateRequestToJSON,
} from '../models/PositionUpdateRequest';

export interface PositionControllerApiCreateEndpointRequest {
    positionCreateRequest: PositionCreateRequest;
}

export interface PositionControllerApiDeleteEndpointRequest {
    id: string;
}

export interface PositionControllerApiGetByIdRequest {
    id: string;
}

export interface PositionControllerApiList1Request {
    keyword?: string;
    page?: number;
    size?: number;
}

export interface PositionControllerApiUpdateEndpoint1Request {
    id: string;
    positionUpdateRequest: PositionUpdateRequest;
}

export class PositionControllerApi extends runtime.BaseAPI {

    async createEndpointRequestOpts(requestParameters: PositionControllerApiCreateEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['positionCreateRequest'] == null) {
            throw new runtime.RequiredError(
                'positionCreateRequest',
                'Required parameter "positionCreateRequest" was null or undefined when calling createEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/positions`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: PositionCreateRequestToJSON(requestParameters['positionCreateRequest']),
        };
    }

    async createEndpointRaw(requestParameters: PositionControllerApiCreateEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PositionResponse>> {
        const requestOptions = await this.createEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PositionResponseFromJSON(jsonValue));
    }

    async createEndpoint(requestParameters: PositionControllerApiCreateEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PositionResponse> {
        const response = await this.createEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async deleteEndpointRequestOpts(requestParameters: PositionControllerApiDeleteEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling deleteEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/positions/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async deleteEndpointRaw(requestParameters: PositionControllerApiDeleteEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.deleteEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async deleteEndpoint(requestParameters: PositionControllerApiDeleteEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.deleteEndpointRaw(requestParameters, initOverrides);
    }

    async getByIdRequestOpts(requestParameters: PositionControllerApiGetByIdRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling getById().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/positions/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async getByIdRaw(requestParameters: PositionControllerApiGetByIdRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PositionResponse>> {
        const requestOptions = await this.getByIdRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PositionResponseFromJSON(jsonValue));
    }

    async getById(requestParameters: PositionControllerApiGetByIdRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PositionResponse> {
        const response = await this.getByIdRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async list1RequestOpts(requestParameters: PositionControllerApiList1Request): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        if (requestParameters['keyword'] != null) {
            queryParameters['keyword'] = requestParameters['keyword'];
        }

        if (requestParameters['page'] != null) {
            queryParameters['page'] = requestParameters['page'];
        }

        if (requestParameters['size'] != null) {
            queryParameters['size'] = requestParameters['size'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/positions`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async list1Raw(requestParameters: PositionControllerApiList1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PageResultPositionResponse>> {
        const requestOptions = await this.list1RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PageResultPositionResponseFromJSON(jsonValue));
    }

    async list1(requestParameters: PositionControllerApiList1Request = {}, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PageResultPositionResponse> {
        const response = await this.list1Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async updateEndpoint1RequestOpts(requestParameters: PositionControllerApiUpdateEndpoint1Request): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling updateEndpoint1().'
            );
        }

        if (requestParameters['positionUpdateRequest'] == null) {
            throw new runtime.RequiredError(
                'positionUpdateRequest',
                'Required parameter "positionUpdateRequest" was null or undefined when calling updateEndpoint1().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/positions/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: PositionUpdateRequestToJSON(requestParameters['positionUpdateRequest']),
        };
    }

    async updateEndpoint1Raw(requestParameters: PositionControllerApiUpdateEndpoint1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PositionResponse>> {
        const requestOptions = await this.updateEndpoint1RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PositionResponseFromJSON(jsonValue));
    }

    async updateEndpoint1(requestParameters: PositionControllerApiUpdateEndpoint1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PositionResponse> {
        const response = await this.updateEndpoint1Raw(requestParameters, initOverrides);
        return await response.value();
    }

}
