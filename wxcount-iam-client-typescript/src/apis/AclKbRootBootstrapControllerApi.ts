/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type KbRootBootstrapGrantRequest,
    KbRootBootstrapGrantRequestFromJSON,
    KbRootBootstrapGrantRequestToJSON,
} from '../models/KbRootBootstrapGrantRequest';
import {
    type KbRootBootstrapPrimaryTeamResponse,
    KbRootBootstrapPrimaryTeamResponseFromJSON,
    KbRootBootstrapPrimaryTeamResponseToJSON,
} from '../models/KbRootBootstrapPrimaryTeamResponse';

export interface AclKbRootBootstrapControllerApiAclKbRootBootstrapGrantManagerRequest {
    kbRootBootstrapGrantRequest: KbRootBootstrapGrantRequest;
}

export interface AclKbRootBootstrapControllerApiAclKbRootBootstrapPrimaryTeamRequest {
    userId: string;
}

export class AclKbRootBootstrapControllerApi extends runtime.BaseAPI {

    async aclKbRootBootstrapGrantManagerRequestOpts(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapGrantManagerRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['kbRootBootstrapGrantRequest'] == null) {
            throw new runtime.RequiredError(
                'kbRootBootstrapGrantRequest',
                'Required parameter "kbRootBootstrapGrantRequest" was null or undefined when calling aclKbRootBootstrapGrantManager().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/kb-root-bootstrap/grant-manager`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: KbRootBootstrapGrantRequestToJSON(requestParameters['kbRootBootstrapGrantRequest']),
        };
    }

    async aclKbRootBootstrapGrantManagerRaw(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapGrantManagerRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclKbRootBootstrapGrantManagerRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclKbRootBootstrapGrantManager(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapGrantManagerRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclKbRootBootstrapGrantManagerRaw(requestParameters, initOverrides);
    }

    async aclKbRootBootstrapPrimaryTeamRequestOpts(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapPrimaryTeamRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['userId'] == null) {
            throw new runtime.RequiredError(
                'userId',
                'Required parameter "userId" was null or undefined when calling aclKbRootBootstrapPrimaryTeam().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['userId'] != null) {
            queryParameters['userId'] = requestParameters['userId'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/acl/kb-root-bootstrap/primary-team`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclKbRootBootstrapPrimaryTeamRaw(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapPrimaryTeamRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<KbRootBootstrapPrimaryTeamResponse>> {
        const requestOptions = await this.aclKbRootBootstrapPrimaryTeamRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => KbRootBootstrapPrimaryTeamResponseFromJSON(jsonValue));
    }

    async aclKbRootBootstrapPrimaryTeam(requestParameters: AclKbRootBootstrapControllerApiAclKbRootBootstrapPrimaryTeamRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<KbRootBootstrapPrimaryTeamResponse> {
        const response = await this.aclKbRootBootstrapPrimaryTeamRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
