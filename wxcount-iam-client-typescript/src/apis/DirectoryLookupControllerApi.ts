/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type TenantView,
    TenantViewFromJSON,
    TenantViewToJSON,
} from '../models/TenantView';
import {
    type UserDirectoryResponse,
    UserDirectoryResponseFromJSON,
    UserDirectoryResponseToJSON,
} from '../models/UserDirectoryResponse';

export interface DirectoryLookupControllerApiFindTenantRequest {
    code: string;
}

export interface DirectoryLookupControllerApiFindUsersByIdsRequest {
    tenantCode: string;
    ids: Array<string>;
}

export interface DirectoryLookupControllerApiListTenantUsersRequest {
    tenantCode: string;
}

export class DirectoryLookupControllerApi extends runtime.BaseAPI {

    async findTenantRequestOpts(requestParameters: DirectoryLookupControllerApiFindTenantRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['code'] == null) {
            throw new runtime.RequiredError(
                'code',
                'Required parameter "code" was null or undefined when calling findTenant().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/tenants/{code}`;
        urlPath = urlPath.replace('{code}', encodeURIComponent(String(requestParameters['code'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async findTenantRaw(requestParameters: DirectoryLookupControllerApiFindTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TenantView>> {
        const requestOptions = await this.findTenantRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TenantViewFromJSON(jsonValue));
    }

    async findTenant(requestParameters: DirectoryLookupControllerApiFindTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TenantView> {
        const response = await this.findTenantRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async findUsersByIdsRequestOpts(requestParameters: DirectoryLookupControllerApiFindUsersByIdsRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['tenantCode'] == null) {
            throw new runtime.RequiredError(
                'tenantCode',
                'Required parameter "tenantCode" was null or undefined when calling findUsersByIds().'
            );
        }

        if (requestParameters['ids'] == null) {
            throw new runtime.RequiredError(
                'ids',
                'Required parameter "ids" was null or undefined when calling findUsersByIds().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['tenantCode'] != null) {
            queryParameters['tenantCode'] = requestParameters['tenantCode'];
        }

        if (requestParameters['ids'] != null) {
            queryParameters['ids'] = requestParameters['ids'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users/by-ids`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async findUsersByIdsRaw(requestParameters: DirectoryLookupControllerApiFindUsersByIdsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<UserDirectoryResponse>>> {
        const requestOptions = await this.findUsersByIdsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(UserDirectoryResponseFromJSON));
    }

    async findUsersByIds(requestParameters: DirectoryLookupControllerApiFindUsersByIdsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<UserDirectoryResponse>> {
        const response = await this.findUsersByIdsRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async listTenantUsersRequestOpts(requestParameters: DirectoryLookupControllerApiListTenantUsersRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['tenantCode'] == null) {
            throw new runtime.RequiredError(
                'tenantCode',
                'Required parameter "tenantCode" was null or undefined when calling listTenantUsers().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/tenants/{tenantCode}/users`;
        urlPath = urlPath.replace('{tenantCode}', encodeURIComponent(String(requestParameters['tenantCode'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async listTenantUsersRaw(requestParameters: DirectoryLookupControllerApiListTenantUsersRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<UserDirectoryResponse>>> {
        const requestOptions = await this.listTenantUsersRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(UserDirectoryResponseFromJSON));
    }

    async listTenantUsers(requestParameters: DirectoryLookupControllerApiListTenantUsersRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<UserDirectoryResponse>> {
        const response = await this.listTenantUsersRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async listTenantsRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/tenants`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async listTenantsRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<TenantView>>> {
        const requestOptions = await this.listTenantsRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(TenantViewFromJSON));
    }

    async listTenants(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<TenantView>> {
        const response = await this.listTenantsRaw(initOverrides);
        return await response.value();
    }

}
