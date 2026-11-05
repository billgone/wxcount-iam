/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type OAuth2ClientResponse,
    OAuth2ClientResponseFromJSON,
    OAuth2ClientResponseToJSON,
} from '../models/OAuth2ClientResponse';
import {
    type UpsertOAuth2ClientRequest,
    UpsertOAuth2ClientRequestFromJSON,
    UpsertOAuth2ClientRequestToJSON,
} from '../models/UpsertOAuth2ClientRequest';

export interface PlatformOAuth2ClientControllerApiUpsertOAuth2ClientOperationRequest {
    upsertOAuth2ClientRequest: UpsertOAuth2ClientRequest;
}

export class PlatformOAuth2ClientControllerApi extends runtime.BaseAPI {

    async upsertOAuth2ClientRequestOpts(requestParameters: PlatformOAuth2ClientControllerApiUpsertOAuth2ClientOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['upsertOAuth2ClientRequest'] == null) {
            throw new runtime.RequiredError(
                'upsertOAuth2ClientRequest',
                'Required parameter "upsertOAuth2ClientRequest" was null or undefined when calling upsertOAuth2Client().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/platform/oauth2-clients`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: UpsertOAuth2ClientRequestToJSON(requestParameters['upsertOAuth2ClientRequest']),
        };
    }

    async upsertOAuth2ClientRaw(requestParameters: PlatformOAuth2ClientControllerApiUpsertOAuth2ClientOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<OAuth2ClientResponse>> {
        const requestOptions = await this.upsertOAuth2ClientRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => OAuth2ClientResponseFromJSON(jsonValue));
    }

    async upsertOAuth2Client(requestParameters: PlatformOAuth2ClientControllerApiUpsertOAuth2ClientOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<OAuth2ClientResponse> {
        const response = await this.upsertOAuth2ClientRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
