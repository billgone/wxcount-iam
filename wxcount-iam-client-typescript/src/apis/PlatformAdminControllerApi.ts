/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type AdminResponse,
    AdminResponseFromJSON,
    AdminResponseToJSON,
} from '../models/AdminResponse';
import {
    type CreateAdminRequest,
    CreateAdminRequestFromJSON,
    CreateAdminRequestToJSON,
} from '../models/CreateAdminRequest';
import {
    type ResetPasswordRequest,
    ResetPasswordRequestFromJSON,
    ResetPasswordRequestToJSON,
} from '../models/ResetPasswordRequest';

export interface PlatformAdminControllerApiCreate1Request {
    createAdminRequest: CreateAdminRequest;
}

export interface PlatformAdminControllerApiDisableRequest {
    id: number;
}

export interface PlatformAdminControllerApiEnableRequest {
    id: number;
}

export interface PlatformAdminControllerApiResetPasswordOperationRequest {
    id: number;
    resetPasswordRequest: ResetPasswordRequest;
}

export class PlatformAdminControllerApi extends runtime.BaseAPI {

    async create1RequestOpts(requestParameters: PlatformAdminControllerApiCreate1Request): Promise<runtime.RequestOpts> {
        if (requestParameters['createAdminRequest'] == null) {
            throw new runtime.RequiredError(
                'createAdminRequest',
                'Required parameter "createAdminRequest" was null or undefined when calling create1().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/admins`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: CreateAdminRequestToJSON(requestParameters['createAdminRequest']),
        };
    }

    async create1Raw(requestParameters: PlatformAdminControllerApiCreate1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<AdminResponse>> {
        const requestOptions = await this.create1RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => AdminResponseFromJSON(jsonValue));
    }

    async create1(requestParameters: PlatformAdminControllerApiCreate1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<AdminResponse> {
        const response = await this.create1Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async disableRequestOpts(requestParameters: PlatformAdminControllerApiDisableRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling disable().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/admins/{id}/disable`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async disableRaw(requestParameters: PlatformAdminControllerApiDisableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.disableRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async disable(requestParameters: PlatformAdminControllerApiDisableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.disableRaw(requestParameters, initOverrides);
    }

    async enableRequestOpts(requestParameters: PlatformAdminControllerApiEnableRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling enable().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/admins/{id}/enable`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async enableRaw(requestParameters: PlatformAdminControllerApiEnableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.enableRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async enable(requestParameters: PlatformAdminControllerApiEnableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.enableRaw(requestParameters, initOverrides);
    }

    async list1RequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/admins`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async list1Raw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<AdminResponse>>> {
        const requestOptions = await this.list1RequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(AdminResponseFromJSON));
    }

    async list1(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<AdminResponse>> {
        const response = await this.list1Raw(initOverrides);
        return await response.value();
    }

    async resetPasswordRequestOpts(requestParameters: PlatformAdminControllerApiResetPasswordOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling resetPassword().'
            );
        }

        if (requestParameters['resetPasswordRequest'] == null) {
            throw new runtime.RequiredError(
                'resetPasswordRequest',
                'Required parameter "resetPasswordRequest" was null or undefined when calling resetPassword().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/admins/{id}/password/reset`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: ResetPasswordRequestToJSON(requestParameters['resetPasswordRequest']),
        };
    }

    async resetPasswordRaw(requestParameters: PlatformAdminControllerApiResetPasswordOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.resetPasswordRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async resetPassword(requestParameters: PlatformAdminControllerApiResetPasswordOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.resetPasswordRaw(requestParameters, initOverrides);
    }

}
