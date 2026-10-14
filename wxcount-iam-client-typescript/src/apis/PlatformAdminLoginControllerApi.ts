/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type BindTotpRequest,
    BindTotpRequestFromJSON,
    BindTotpRequestToJSON,
} from '../models/BindTotpRequest';
import {
    type BindTotpResponse,
    BindTotpResponseFromJSON,
    BindTotpResponseToJSON,
} from '../models/BindTotpResponse';
import {
    type ChangePasswordRequest,
    ChangePasswordRequestFromJSON,
    ChangePasswordRequestToJSON,
} from '../models/ChangePasswordRequest';
import {
    type TotpSetupResponse,
    TotpSetupResponseFromJSON,
    TotpSetupResponseToJSON,
} from '../models/TotpSetupResponse';

export interface PlatformAdminLoginControllerApiBindTotpOperationRequest {
    bindTotpRequest: BindTotpRequest;
}

export interface PlatformAdminLoginControllerApiChangePasswordOperationRequest {
    changePasswordRequest: ChangePasswordRequest;
}

export class PlatformAdminLoginControllerApi extends runtime.BaseAPI {

    async bindTotpRequestOpts(requestParameters: PlatformAdminLoginControllerApiBindTotpOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['bindTotpRequest'] == null) {
            throw new runtime.RequiredError(
                'bindTotpRequest',
                'Required parameter "bindTotpRequest" was null or undefined when calling bindTotp().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/totp/bind`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: BindTotpRequestToJSON(requestParameters['bindTotpRequest']),
        };
    }

    async bindTotpRaw(requestParameters: PlatformAdminLoginControllerApiBindTotpOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<BindTotpResponse>> {
        const requestOptions = await this.bindTotpRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => BindTotpResponseFromJSON(jsonValue));
    }

    async bindTotp(requestParameters: PlatformAdminLoginControllerApiBindTotpOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<BindTotpResponse> {
        const response = await this.bindTotpRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async changePasswordRequestOpts(requestParameters: PlatformAdminLoginControllerApiChangePasswordOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['changePasswordRequest'] == null) {
            throw new runtime.RequiredError(
                'changePasswordRequest',
                'Required parameter "changePasswordRequest" was null or undefined when calling changePassword().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/password/change`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: ChangePasswordRequestToJSON(requestParameters['changePasswordRequest']),
        };
    }

    async changePasswordRaw(requestParameters: PlatformAdminLoginControllerApiChangePasswordOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.changePasswordRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async changePassword(requestParameters: PlatformAdminLoginControllerApiChangePasswordOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.changePasswordRaw(requestParameters, initOverrides);
    }

    async setupTotpRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/totp/setup`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async setupTotpRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TotpSetupResponse>> {
        const requestOptions = await this.setupTotpRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TotpSetupResponseFromJSON(jsonValue));
    }

    async setupTotp(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TotpSetupResponse> {
        const response = await this.setupTotpRaw(initOverrides);
        return await response.value();
    }

}
