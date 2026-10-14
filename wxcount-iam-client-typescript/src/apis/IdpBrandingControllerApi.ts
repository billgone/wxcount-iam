/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';

export interface IdpBrandingControllerApiBrandingRequest {
    tenantCode?: string;
}

export class IdpBrandingControllerApi extends runtime.BaseAPI {

    async brandingRequestOpts(requestParameters: IdpBrandingControllerApiBrandingRequest): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        if (requestParameters['tenantCode'] != null) {
            queryParameters['tenantCode'] = requestParameters['tenantCode'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/idp/api/branding`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async brandingRaw(requestParameters: IdpBrandingControllerApiBrandingRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<string>> {
        const requestOptions = await this.brandingRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        if (this.isJsonMime(response.headers.get('content-type'))) {
            return new runtime.JSONApiResponse<string>(response);
        } else {
            return new runtime.TextApiResponse(response) as any;
        }
    }

    async branding(requestParameters: IdpBrandingControllerApiBrandingRequest = {}, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<string> {
        const response = await this.brandingRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
