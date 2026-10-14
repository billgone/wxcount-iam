/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type PingResponse,
    PingResponseFromJSON,
    PingResponseToJSON,
} from '../models/PingResponse';

export class PingControllerApi extends runtime.BaseAPI {

    async pingRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/ping`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async pingRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PingResponse>> {
        const requestOptions = await this.pingRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PingResponseFromJSON(jsonValue));
    }

    async ping(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PingResponse> {
        const response = await this.pingRaw(initOverrides);
        return await response.value();
    }

}
