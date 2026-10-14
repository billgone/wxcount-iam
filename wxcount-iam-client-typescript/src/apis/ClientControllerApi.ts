/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type ClientListResponse,
    ClientListResponseFromJSON,
    ClientListResponseToJSON,
} from '../models/ClientListResponse';

export class ClientControllerApi extends runtime.BaseAPI {

    async listOauth2ClientsRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/oauth2-clients`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async listOauth2ClientsRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<ClientListResponse>>> {
        const requestOptions = await this.listOauth2ClientsRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(ClientListResponseFromJSON));
    }

    async listOauth2Clients(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<ClientListResponse>> {
        const response = await this.listOauth2ClientsRaw(initOverrides);
        return await response.value();
    }

}
