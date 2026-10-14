/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type PlatformConfigResponse,
    PlatformConfigResponseFromJSON,
    PlatformConfigResponseToJSON,
} from '../models/PlatformConfigResponse';
import {
    type PlatformConfigUpdateRequest,
    PlatformConfigUpdateRequestFromJSON,
    PlatformConfigUpdateRequestToJSON,
} from '../models/PlatformConfigUpdateRequest';

export interface PlatformConfigControllerApiUpdateEndpointRequest {
    configKey: string;
    platformConfigUpdateRequest: PlatformConfigUpdateRequest;
}

export class PlatformConfigControllerApi extends runtime.BaseAPI {

    async listEndpoint1RequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/system/config/platform`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async listEndpoint1Raw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<PlatformConfigResponse>>> {
        const requestOptions = await this.listEndpoint1RequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(PlatformConfigResponseFromJSON));
    }

    async listEndpoint1(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<PlatformConfigResponse>> {
        const response = await this.listEndpoint1Raw(initOverrides);
        return await response.value();
    }

    async updateEndpointRequestOpts(requestParameters: PlatformConfigControllerApiUpdateEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['configKey'] == null) {
            throw new runtime.RequiredError(
                'configKey',
                'Required parameter "configKey" was null or undefined when calling updateEndpoint().'
            );
        }

        if (requestParameters['platformConfigUpdateRequest'] == null) {
            throw new runtime.RequiredError(
                'platformConfigUpdateRequest',
                'Required parameter "platformConfigUpdateRequest" was null or undefined when calling updateEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/system/config/platform/{configKey}`;
        urlPath = urlPath.replace('{configKey}', encodeURIComponent(String(requestParameters['configKey'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: PlatformConfigUpdateRequestToJSON(requestParameters['platformConfigUpdateRequest']),
        };
    }

    async updateEndpointRaw(requestParameters: PlatformConfigControllerApiUpdateEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PlatformConfigResponse>> {
        const requestOptions = await this.updateEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PlatformConfigResponseFromJSON(jsonValue));
    }

    async updateEndpoint(requestParameters: PlatformConfigControllerApiUpdateEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PlatformConfigResponse> {
        const response = await this.updateEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
