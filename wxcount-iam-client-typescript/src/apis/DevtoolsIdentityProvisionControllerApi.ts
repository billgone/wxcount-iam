/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type CreateDevtoolsTenantRequest,
    CreateDevtoolsTenantRequestFromJSON,
    CreateDevtoolsTenantRequestToJSON,
} from '../models/CreateDevtoolsTenantRequest';
import {
    type DevtoolsProvisionTenantResponse,
    DevtoolsProvisionTenantResponseFromJSON,
    DevtoolsProvisionTenantResponseToJSON,
} from '../models/DevtoolsProvisionTenantResponse';
import {
    type DevtoolsSeedTenantResponse,
    DevtoolsSeedTenantResponseFromJSON,
    DevtoolsSeedTenantResponseToJSON,
} from '../models/DevtoolsSeedTenantResponse';

export interface DevtoolsIdentityProvisionControllerApiProvisionTenantRequest {
    createDevtoolsTenantRequest: CreateDevtoolsTenantRequest;
}

export interface DevtoolsIdentityProvisionControllerApiSeedTenantRequest {
    createDevtoolsTenantRequest: CreateDevtoolsTenantRequest;
}

export class DevtoolsIdentityProvisionControllerApi extends runtime.BaseAPI {

    async provisionTenantRequestOpts(requestParameters: DevtoolsIdentityProvisionControllerApiProvisionTenantRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['createDevtoolsTenantRequest'] == null) {
            throw new runtime.RequiredError(
                'createDevtoolsTenantRequest',
                'Required parameter "createDevtoolsTenantRequest" was null or undefined when calling provisionTenant().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/devtools/provisioning/tenant`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: CreateDevtoolsTenantRequestToJSON(requestParameters['createDevtoolsTenantRequest']),
        };
    }

    async provisionTenantRaw(requestParameters: DevtoolsIdentityProvisionControllerApiProvisionTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<DevtoolsProvisionTenantResponse>> {
        const requestOptions = await this.provisionTenantRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => DevtoolsProvisionTenantResponseFromJSON(jsonValue));
    }

    async provisionTenant(requestParameters: DevtoolsIdentityProvisionControllerApiProvisionTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<DevtoolsProvisionTenantResponse> {
        const response = await this.provisionTenantRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async seedTenantRequestOpts(requestParameters: DevtoolsIdentityProvisionControllerApiSeedTenantRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['createDevtoolsTenantRequest'] == null) {
            throw new runtime.RequiredError(
                'createDevtoolsTenantRequest',
                'Required parameter "createDevtoolsTenantRequest" was null or undefined when calling seedTenant().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/devtools/provisioning/seed-tenant`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: CreateDevtoolsTenantRequestToJSON(requestParameters['createDevtoolsTenantRequest']),
        };
    }

    async seedTenantRaw(requestParameters: DevtoolsIdentityProvisionControllerApiSeedTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<DevtoolsSeedTenantResponse>> {
        const requestOptions = await this.seedTenantRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => DevtoolsSeedTenantResponseFromJSON(jsonValue));
    }

    async seedTenant(requestParameters: DevtoolsIdentityProvisionControllerApiSeedTenantRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<DevtoolsSeedTenantResponse> {
        const response = await this.seedTenantRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
