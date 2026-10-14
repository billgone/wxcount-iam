/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type CsrfToken,
    CsrfTokenFromJSON,
    CsrfTokenToJSON,
} from '../models/CsrfToken';
import {
    type IdpLoginRequest,
    IdpLoginRequestFromJSON,
    IdpLoginRequestToJSON,
} from '../models/IdpLoginRequest';

export interface IdpLoginControllerApiLoginRequest {
    idpLoginRequest: IdpLoginRequest;
}

export interface IdpLoginControllerApiLoginPageRequest {
    csrfToken: CsrfToken;
}

export class IdpLoginControllerApi extends runtime.BaseAPI {

    async loginRequestOpts(requestParameters: IdpLoginControllerApiLoginRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['idpLoginRequest'] == null) {
            throw new runtime.RequiredError(
                'idpLoginRequest',
                'Required parameter "idpLoginRequest" was null or undefined when calling login().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/idp/api/login`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: IdpLoginRequestToJSON(requestParameters['idpLoginRequest']),
        };
    }

    async loginRaw(requestParameters: IdpLoginControllerApiLoginRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<object>> {
        const requestOptions = await this.loginRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse<any>(response);
    }

    async login(requestParameters: IdpLoginControllerApiLoginRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<object> {
        const response = await this.loginRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async loginPageRequestOpts(requestParameters: IdpLoginControllerApiLoginPageRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['csrfToken'] == null) {
            throw new runtime.RequiredError(
                'csrfToken',
                'Required parameter "csrfToken" was null or undefined when calling loginPage().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['csrfToken'] != null) {
            queryParameters['csrfToken'] = requestParameters['csrfToken'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/idp/login`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async loginPageRaw(requestParameters: IdpLoginControllerApiLoginPageRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<string>> {
        const requestOptions = await this.loginPageRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        if (this.isJsonMime(response.headers.get('content-type'))) {
            return new runtime.JSONApiResponse<string>(response);
        } else {
            return new runtime.TextApiResponse(response) as any;
        }
    }

    async loginPage(requestParameters: IdpLoginControllerApiLoginPageRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<string> {
        const response = await this.loginPageRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
