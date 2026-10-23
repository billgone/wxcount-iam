/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type TenantLifecycleResponse,
    TenantLifecycleResponseFromJSON,
    TenantLifecycleResponseToJSON,
} from '../models/TenantLifecycleResponse';

export interface PlatformTenantLifecycleControllerApiDeprovisionRequest {
    code: string;
}

export interface PlatformTenantLifecycleControllerApiDisableRequest {
    code: string;
}

export interface PlatformTenantLifecycleControllerApiEnableRequest {
    code: string;
}

export class PlatformTenantLifecycleControllerApi extends runtime.BaseAPI {

    async deprovisionRequestOpts(requestParameters: PlatformTenantLifecycleControllerApiDeprovisionRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['code'] == null) {
            throw new runtime.RequiredError(
                'code',
                'Required parameter "code" was null or undefined when calling deprovision().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/tenants/{code}`;
        urlPath = urlPath.replace('{code}', encodeURIComponent(String(requestParameters['code'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async deprovisionRaw(requestParameters: PlatformTenantLifecycleControllerApiDeprovisionRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TenantLifecycleResponse>> {
        const requestOptions = await this.deprovisionRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TenantLifecycleResponseFromJSON(jsonValue));
    }

    async deprovision(requestParameters: PlatformTenantLifecycleControllerApiDeprovisionRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TenantLifecycleResponse> {
        const response = await this.deprovisionRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async disableRequestOpts(requestParameters: PlatformTenantLifecycleControllerApiDisableRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['code'] == null) {
            throw new runtime.RequiredError(
                'code',
                'Required parameter "code" was null or undefined when calling disable().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/tenants/{code}/disable`;
        urlPath = urlPath.replace('{code}', encodeURIComponent(String(requestParameters['code'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async disableRaw(requestParameters: PlatformTenantLifecycleControllerApiDisableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.disableRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async disable(requestParameters: PlatformTenantLifecycleControllerApiDisableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.disableRaw(requestParameters, initOverrides);
    }

    async enableRequestOpts(requestParameters: PlatformTenantLifecycleControllerApiEnableRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['code'] == null) {
            throw new runtime.RequiredError(
                'code',
                'Required parameter "code" was null or undefined when calling enable().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/platform/tenants/{code}/enable`;
        urlPath = urlPath.replace('{code}', encodeURIComponent(String(requestParameters['code'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async enableRaw(requestParameters: PlatformTenantLifecycleControllerApiEnableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.enableRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async enable(requestParameters: PlatformTenantLifecycleControllerApiEnableRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.enableRaw(requestParameters, initOverrides);
    }

}
