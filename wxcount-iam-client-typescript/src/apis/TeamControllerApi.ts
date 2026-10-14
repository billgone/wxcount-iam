/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type MemberBindRequest,
    MemberBindRequestFromJSON,
    MemberBindRequestToJSON,
} from '../models/MemberBindRequest';
import {
    type MemberResponse,
    MemberResponseFromJSON,
    MemberResponseToJSON,
} from '../models/MemberResponse';
import {
    type TeamCreateRequest,
    TeamCreateRequestFromJSON,
    TeamCreateRequestToJSON,
} from '../models/TeamCreateRequest';
import {
    type TeamMoveRequest,
    TeamMoveRequestFromJSON,
    TeamMoveRequestToJSON,
} from '../models/TeamMoveRequest';
import {
    type TeamResponse,
    TeamResponseFromJSON,
    TeamResponseToJSON,
} from '../models/TeamResponse';
import {
    type TeamTreeNodeResponse,
    TeamTreeNodeResponseFromJSON,
    TeamTreeNodeResponseToJSON,
} from '../models/TeamTreeNodeResponse';
import {
    type TeamUpdateRequest,
    TeamUpdateRequestFromJSON,
    TeamUpdateRequestToJSON,
} from '../models/TeamUpdateRequest';

export interface TeamControllerApiDeleteRequest {
    id: string;
}

export interface TeamControllerApiAddMemberEndpointRequest {
    id: string;
    memberBindRequest: MemberBindRequest;
}

export interface TeamControllerApiChildrenRequest {
    id: string;
}

export interface TeamControllerApiCreate1Request {
    teamCreateRequest: TeamCreateRequest;
}

export interface TeamControllerApiDescendantsRequest {
    id: string;
}

export interface TeamControllerApiGetRequest {
    id: string;
}

export interface TeamControllerApiMembersRequest {
    id: string;
}

export interface TeamControllerApiMoveRequest {
    id: string;
    teamMoveRequest: TeamMoveRequest;
}

export interface TeamControllerApiRemoveMemberEndpointRequest {
    id: string;
    userId: string;
}

export interface TeamControllerApiSetPrimaryEndpointRequest {
    id: string;
    userId: string;
}

export interface TeamControllerApiUpdateRequest {
    id: string;
    teamUpdateRequest: TeamUpdateRequest;
}

export class TeamControllerApi extends runtime.BaseAPI {

    async _deleteRequestOpts(requestParameters: TeamControllerApiDeleteRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling _delete().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async _deleteRaw(requestParameters: TeamControllerApiDeleteRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this._deleteRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async _delete(requestParameters: TeamControllerApiDeleteRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this._deleteRaw(requestParameters, initOverrides);
    }

    async addMemberEndpointRequestOpts(requestParameters: TeamControllerApiAddMemberEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling addMemberEndpoint().'
            );
        }

        if (requestParameters['memberBindRequest'] == null) {
            throw new runtime.RequiredError(
                'memberBindRequest',
                'Required parameter "memberBindRequest" was null or undefined when calling addMemberEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/teams/{id}/members`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: MemberBindRequestToJSON(requestParameters['memberBindRequest']),
        };
    }

    async addMemberEndpointRaw(requestParameters: TeamControllerApiAddMemberEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<MemberResponse>> {
        const requestOptions = await this.addMemberEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => MemberResponseFromJSON(jsonValue));
    }

    async addMemberEndpoint(requestParameters: TeamControllerApiAddMemberEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<MemberResponse> {
        const response = await this.addMemberEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async childrenRequestOpts(requestParameters: TeamControllerApiChildrenRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling children().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}/children`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async childrenRaw(requestParameters: TeamControllerApiChildrenRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<TeamResponse>>> {
        const requestOptions = await this.childrenRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(TeamResponseFromJSON));
    }

    async children(requestParameters: TeamControllerApiChildrenRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<TeamResponse>> {
        const response = await this.childrenRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async create1RequestOpts(requestParameters: TeamControllerApiCreate1Request): Promise<runtime.RequestOpts> {
        if (requestParameters['teamCreateRequest'] == null) {
            throw new runtime.RequiredError(
                'teamCreateRequest',
                'Required parameter "teamCreateRequest" was null or undefined when calling create1().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/teams`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: TeamCreateRequestToJSON(requestParameters['teamCreateRequest']),
        };
    }

    async create1Raw(requestParameters: TeamControllerApiCreate1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TeamResponse>> {
        const requestOptions = await this.create1RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TeamResponseFromJSON(jsonValue));
    }

    async create1(requestParameters: TeamControllerApiCreate1Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TeamResponse> {
        const response = await this.create1Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async descendantsRequestOpts(requestParameters: TeamControllerApiDescendantsRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling descendants().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}/descendants`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async descendantsRaw(requestParameters: TeamControllerApiDescendantsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<TeamResponse>>> {
        const requestOptions = await this.descendantsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(TeamResponseFromJSON));
    }

    async descendants(requestParameters: TeamControllerApiDescendantsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<TeamResponse>> {
        const response = await this.descendantsRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async getRequestOpts(requestParameters: TeamControllerApiGetRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling get().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async getRaw(requestParameters: TeamControllerApiGetRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TeamResponse>> {
        const requestOptions = await this.getRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TeamResponseFromJSON(jsonValue));
    }

    async get(requestParameters: TeamControllerApiGetRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TeamResponse> {
        const response = await this.getRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async membersRequestOpts(requestParameters: TeamControllerApiMembersRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling members().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}/members`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async membersRaw(requestParameters: TeamControllerApiMembersRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<MemberResponse>>> {
        const requestOptions = await this.membersRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(MemberResponseFromJSON));
    }

    async members(requestParameters: TeamControllerApiMembersRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<MemberResponse>> {
        const response = await this.membersRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async moveRequestOpts(requestParameters: TeamControllerApiMoveRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling move().'
            );
        }

        if (requestParameters['teamMoveRequest'] == null) {
            throw new runtime.RequiredError(
                'teamMoveRequest',
                'Required parameter "teamMoveRequest" was null or undefined when calling move().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/teams/{id}/move`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: TeamMoveRequestToJSON(requestParameters['teamMoveRequest']),
        };
    }

    async moveRaw(requestParameters: TeamControllerApiMoveRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.moveRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async move(requestParameters: TeamControllerApiMoveRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.moveRaw(requestParameters, initOverrides);
    }

    async removeMemberEndpointRequestOpts(requestParameters: TeamControllerApiRemoveMemberEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling removeMemberEndpoint().'
            );
        }

        if (requestParameters['userId'] == null) {
            throw new runtime.RequiredError(
                'userId',
                'Required parameter "userId" was null or undefined when calling removeMemberEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}/members/{userId}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));
        urlPath = urlPath.replace('{userId}', encodeURIComponent(String(requestParameters['userId'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async removeMemberEndpointRaw(requestParameters: TeamControllerApiRemoveMemberEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.removeMemberEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async removeMemberEndpoint(requestParameters: TeamControllerApiRemoveMemberEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.removeMemberEndpointRaw(requestParameters, initOverrides);
    }

    async setPrimaryEndpointRequestOpts(requestParameters: TeamControllerApiSetPrimaryEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling setPrimaryEndpoint().'
            );
        }

        if (requestParameters['userId'] == null) {
            throw new runtime.RequiredError(
                'userId',
                'Required parameter "userId" was null or undefined when calling setPrimaryEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/{id}/members/{userId}/primary`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));
        urlPath = urlPath.replace('{userId}', encodeURIComponent(String(requestParameters['userId'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async setPrimaryEndpointRaw(requestParameters: TeamControllerApiSetPrimaryEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.setPrimaryEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async setPrimaryEndpoint(requestParameters: TeamControllerApiSetPrimaryEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.setPrimaryEndpointRaw(requestParameters, initOverrides);
    }

    async treeRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/teams/tree`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async treeRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<TeamTreeNodeResponse>>> {
        const requestOptions = await this.treeRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(TeamTreeNodeResponseFromJSON));
    }

    async tree(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<TeamTreeNodeResponse>> {
        const response = await this.treeRaw(initOverrides);
        return await response.value();
    }

    async updateRequestOpts(requestParameters: TeamControllerApiUpdateRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling update().'
            );
        }

        if (requestParameters['teamUpdateRequest'] == null) {
            throw new runtime.RequiredError(
                'teamUpdateRequest',
                'Required parameter "teamUpdateRequest" was null or undefined when calling update().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/teams/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: TeamUpdateRequestToJSON(requestParameters['teamUpdateRequest']),
        };
    }

    async updateRaw(requestParameters: TeamControllerApiUpdateRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<TeamResponse>> {
        const requestOptions = await this.updateRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => TeamResponseFromJSON(jsonValue));
    }

    async update(requestParameters: TeamControllerApiUpdateRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<TeamResponse> {
        const response = await this.updateRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
