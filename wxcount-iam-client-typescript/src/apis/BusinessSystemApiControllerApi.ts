/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type BusinessStatusRequest,
    BusinessStatusRequestFromJSON,
    BusinessStatusRequestToJSON,
} from '../models/BusinessStatusRequest';
import {
    type PlatformConfigDto,
    PlatformConfigDtoFromJSON,
    PlatformConfigDtoToJSON,
} from '../models/PlatformConfigDto';
import {
    type ProvisioningRequestDto,
    ProvisioningRequestDtoFromJSON,
    ProvisioningRequestDtoToJSON,
} from '../models/ProvisioningRequestDto';
import {
    type TenantDto,
    TenantDtoFromJSON,
    TenantDtoToJSON,
} from '../models/TenantDto';

export interface BusinessSystemApiControllerApiInternalFindTenantRequest {
    code: string;
}

export interface BusinessSystemApiControllerApiInternalListProvisioningRequestsRequest {
    tenantCode: string;
    status?: string;
}

export interface BusinessSystemApiControllerApiInternalListTenantsRequest {
    status?: string;
}

export interface BusinessSystemApiControllerApiInternalReopenProvisioningForReconcileRequest {
    requestId: number;
}

export interface BusinessSystemApiControllerApiInternalReportBusinessStatusRequest {
    requestId: number;
    businessStatusRequest: BusinessStatusRequest;
}

export interface BusinessSystemApiControllerApiInternalRetryBusinessProvisioningRequest {
    requestId: number;
}

export interface BusinessSystemApiControllerApiInternalTriggerBusinessProvisioningRequest {
    requestId: number;
}

export class BusinessSystemApiControllerApi extends runtime.BaseAPI {

    async internalFindTenantRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalFindTenantRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['code'] == null) {
            throw new runtime.RequiredError(
                'code',
                'Required parameter "code" was null or undefined when calling internalFindTenant().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/tenants/{code}`;
        urlPath = urlPath.replace('{code}', encodeURIComponent(String(requestParameters['code'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalFindTenantRaw(requestParameters: BusinessSystemApiControllerApiInternalFindTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TenantDto>> {
        const requestOptions = await this.internalFindTenantRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TenantDtoFromJSON(jsonValue));
    }

    async internalFindTenant(requestParameters: BusinessSystemApiControllerApiInternalFindTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TenantDto> {
        const response = await this.internalFindTenantRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async internalListPlatformConfigRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/platform-config`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalListPlatformConfigRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<PlatformConfigDto>>> {
        const requestOptions = await this.internalListPlatformConfigRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(PlatformConfigDtoFromJSON));
    }

    async internalListPlatformConfig(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<PlatformConfigDto>> {
        const response = await this.internalListPlatformConfigRaw(initOverrides);
        return await response.value();
    }

    async internalListProvisioningRequestsRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalListProvisioningRequestsRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['tenantCode'] == null) {
            throw new runtime.RequiredError(
                'tenantCode',
                'Required parameter "tenantCode" was null or undefined when calling internalListProvisioningRequests().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['tenantCode'] != null) {
            queryParameters['tenantCode'] = requestParameters['tenantCode'];
        }

        if (requestParameters['status'] != null) {
            queryParameters['status'] = requestParameters['status'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/provisioning/requests`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalListProvisioningRequestsRaw(requestParameters: BusinessSystemApiControllerApiInternalListProvisioningRequestsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<ProvisioningRequestDto>>> {
        const requestOptions = await this.internalListProvisioningRequestsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(ProvisioningRequestDtoFromJSON));
    }

    async internalListProvisioningRequests(requestParameters: BusinessSystemApiControllerApiInternalListProvisioningRequestsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<ProvisioningRequestDto>> {
        const response = await this.internalListProvisioningRequestsRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async internalListTenantsRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalListTenantsRequest): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        if (requestParameters['status'] != null) {
            queryParameters['status'] = requestParameters['status'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/tenants`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalListTenantsRaw(requestParameters: BusinessSystemApiControllerApiInternalListTenantsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<TenantDto>>> {
        const requestOptions = await this.internalListTenantsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(TenantDtoFromJSON));
    }

    async internalListTenants(requestParameters: BusinessSystemApiControllerApiInternalListTenantsRequest = {}, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<TenantDto>> {
        const response = await this.internalListTenantsRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async internalReopenProvisioningForReconcileRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalReopenProvisioningForReconcileRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['requestId'] == null) {
            throw new runtime.RequiredError(
                'requestId',
                'Required parameter "requestId" was null or undefined when calling internalReopenProvisioningForReconcile().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/provisioning/{requestId}/reconcile-reopen`;
        urlPath = urlPath.replace('{requestId}', encodeURIComponent(String(requestParameters['requestId'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalReopenProvisioningForReconcileRaw(requestParameters: BusinessSystemApiControllerApiInternalReopenProvisioningForReconcileRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.internalReopenProvisioningForReconcileRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async internalReopenProvisioningForReconcile(requestParameters: BusinessSystemApiControllerApiInternalReopenProvisioningForReconcileRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.internalReopenProvisioningForReconcileRaw(requestParameters, initOverrides);
    }

    async internalReportBusinessStatusRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalReportBusinessStatusRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['requestId'] == null) {
            throw new runtime.RequiredError(
                'requestId',
                'Required parameter "requestId" was null or undefined when calling internalReportBusinessStatus().'
            );
        }

        if (requestParameters['businessStatusRequest'] == null) {
            throw new runtime.RequiredError(
                'businessStatusRequest',
                'Required parameter "businessStatusRequest" was null or undefined when calling internalReportBusinessStatus().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/internal/provisioning/{requestId}/business-status`;
        urlPath = urlPath.replace('{requestId}', encodeURIComponent(String(requestParameters['requestId'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: BusinessStatusRequestToJSON(requestParameters['businessStatusRequest']),
        };
    }

    async internalReportBusinessStatusRaw(requestParameters: BusinessSystemApiControllerApiInternalReportBusinessStatusRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.internalReportBusinessStatusRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async internalReportBusinessStatus(requestParameters: BusinessSystemApiControllerApiInternalReportBusinessStatusRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.internalReportBusinessStatusRaw(requestParameters, initOverrides);
    }

    async internalRetryBusinessProvisioningRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalRetryBusinessProvisioningRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['requestId'] == null) {
            throw new runtime.RequiredError(
                'requestId',
                'Required parameter "requestId" was null or undefined when calling internalRetryBusinessProvisioning().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/provisioning/requests/{requestId}/retry`;
        urlPath = urlPath.replace('{requestId}', encodeURIComponent(String(requestParameters['requestId'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalRetryBusinessProvisioningRaw(requestParameters: BusinessSystemApiControllerApiInternalRetryBusinessProvisioningRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<{ [key: string]: any; }>> {
        const requestOptions = await this.internalRetryBusinessProvisioningRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse<any>(response);
    }

    async internalRetryBusinessProvisioning(requestParameters: BusinessSystemApiControllerApiInternalRetryBusinessProvisioningRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<{ [key: string]: any; }> {
        const response = await this.internalRetryBusinessProvisioningRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async internalTriggerBusinessProvisioningRequestOpts(requestParameters: BusinessSystemApiControllerApiInternalTriggerBusinessProvisioningRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['requestId'] == null) {
            throw new runtime.RequiredError(
                'requestId',
                'Required parameter "requestId" was null or undefined when calling internalTriggerBusinessProvisioning().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/internal/provisioning/requests/{requestId}/trigger`;
        urlPath = urlPath.replace('{requestId}', encodeURIComponent(String(requestParameters['requestId'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async internalTriggerBusinessProvisioningRaw(requestParameters: BusinessSystemApiControllerApiInternalTriggerBusinessProvisioningRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<{ [key: string]: any; }>> {
        const requestOptions = await this.internalTriggerBusinessProvisioningRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse<any>(response);
    }

    async internalTriggerBusinessProvisioning(requestParameters: BusinessSystemApiControllerApiInternalTriggerBusinessProvisioningRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<{ [key: string]: any; }> {
        const response = await this.internalTriggerBusinessProvisioningRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
