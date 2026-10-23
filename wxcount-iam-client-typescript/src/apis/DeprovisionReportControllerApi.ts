/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type DeprovisionReportRequest,
    DeprovisionReportRequestFromJSON,
    DeprovisionReportRequestToJSON,
} from '../models/DeprovisionReportRequest';

export interface DeprovisionReportControllerApiReportRequest {
    requestId: number;
    deprovisionReportRequest: DeprovisionReportRequest;
}

export class DeprovisionReportControllerApi extends runtime.BaseAPI {

    async reportRequestOpts(requestParameters: DeprovisionReportControllerApiReportRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['requestId'] == null) {
            throw new runtime.RequiredError(
                'requestId',
                'Required parameter "requestId" was null or undefined when calling report().'
            );
        }

        if (requestParameters['deprovisionReportRequest'] == null) {
            throw new runtime.RequiredError(
                'deprovisionReportRequest',
                'Required parameter "deprovisionReportRequest" was null or undefined when calling report().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/internal/deprovision/{requestId}/report`;
        urlPath = urlPath.replace('{requestId}', encodeURIComponent(String(requestParameters['requestId'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: DeprovisionReportRequestToJSON(requestParameters['deprovisionReportRequest']),
        };
    }

    async reportRaw(requestParameters: DeprovisionReportControllerApiReportRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.reportRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async report(requestParameters: DeprovisionReportControllerApiReportRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.reportRaw(requestParameters, initOverrides);
    }

}
