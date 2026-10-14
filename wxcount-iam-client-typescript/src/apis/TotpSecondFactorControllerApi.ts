/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type TotpSecondFactorRequest,
    TotpSecondFactorRequestFromJSON,
    TotpSecondFactorRequestToJSON,
} from '../models/TotpSecondFactorRequest';

export interface TotpSecondFactorControllerApiVerifyRequest {
    totpSecondFactorRequest: TotpSecondFactorRequest;
}

export class TotpSecondFactorControllerApi extends runtime.BaseAPI {

    async verifyRequestOpts(requestParameters: TotpSecondFactorControllerApiVerifyRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['totpSecondFactorRequest'] == null) {
            throw new runtime.RequiredError(
                'totpSecondFactorRequest',
                'Required parameter "totpSecondFactorRequest" was null or undefined when calling verify().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/idp/api/login/totp`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: TotpSecondFactorRequestToJSON(requestParameters['totpSecondFactorRequest']),
        };
    }

    async verifyRaw(requestParameters: TotpSecondFactorControllerApiVerifyRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.verifyRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async verify(requestParameters: TotpSecondFactorControllerApiVerifyRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.verifyRaw(requestParameters, initOverrides);
    }

}
