/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type InviteAcceptRequest,
    InviteAcceptRequestFromJSON,
    InviteAcceptRequestToJSON,
} from '../models/InviteAcceptRequest';
import {
    type InviteRequest,
    InviteRequestFromJSON,
    InviteRequestToJSON,
} from '../models/InviteRequest';
import {
    type MyPermissionsResponse,
    MyPermissionsResponseFromJSON,
    MyPermissionsResponseToJSON,
} from '../models/MyPermissionsResponse';
import {
    type PageResultUserDirectoryResponse,
    PageResultUserDirectoryResponseFromJSON,
    PageResultUserDirectoryResponseToJSON,
} from '../models/PageResultUserDirectoryResponse';
import {
    type RegisterRequest,
    RegisterRequestFromJSON,
    RegisterRequestToJSON,
} from '../models/RegisterRequest';
import {
    type RegisterResponse,
    RegisterResponseFromJSON,
    RegisterResponseToJSON,
} from '../models/RegisterResponse';
import {
    type ResetPasswordResponse,
    ResetPasswordResponseFromJSON,
    ResetPasswordResponseToJSON,
} from '../models/ResetPasswordResponse';
import {
    type UpdateUserStatusRequest,
    UpdateUserStatusRequestFromJSON,
    UpdateUserStatusRequestToJSON,
} from '../models/UpdateUserStatusRequest';
import {
    type UserDirectoryResponse,
    UserDirectoryResponseFromJSON,
    UserDirectoryResponseToJSON,
} from '../models/UserDirectoryResponse';
import {
    type UserInfoResponse,
    UserInfoResponseFromJSON,
    UserInfoResponseToJSON,
} from '../models/UserInfoResponse';

export interface UserControllerApiDeleteUserRequest {
    id: string;
}

export interface UserControllerApiGet2Request {
    id: string;
}

export interface UserControllerApiInviteAcceptOperationRequest {
    inviteAcceptRequest: InviteAcceptRequest;
}

export interface UserControllerApiInviteEndpointRequest {
    inviteRequest: InviteRequest;
}

export interface UserControllerApiList2Request {
    keyword?: string;
    status?: List2StatusEnum;
    page?: number;
    size?: number;
}

export interface UserControllerApiRegisterEndpointRequest {
    registerRequest: RegisterRequest;
}

export interface UserControllerApiResetPasswordEndpointRequest {
    id: string;
}

export interface UserControllerApiUpdateStatusRequest {
    id: string;
    updateUserStatusRequest: UpdateUserStatusRequest;
}

export class UserControllerApi extends runtime.BaseAPI {

    async deleteUserRequestOpts(requestParameters: UserControllerApiDeleteUserRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling deleteUser().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async deleteUserRaw(requestParameters: UserControllerApiDeleteUserRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.deleteUserRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async deleteUser(requestParameters: UserControllerApiDeleteUserRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.deleteUserRaw(requestParameters, initOverrides);
    }

    async get2RequestOpts(requestParameters: UserControllerApiGet2Request): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling get2().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async get2Raw(requestParameters: UserControllerApiGet2Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<UserDirectoryResponse>> {
        const requestOptions = await this.get2RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => UserDirectoryResponseFromJSON(jsonValue));
    }

    async get2(requestParameters: UserControllerApiGet2Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<UserDirectoryResponse> {
        const response = await this.get2Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async inviteAcceptRequestOpts(requestParameters: UserControllerApiInviteAcceptOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['inviteAcceptRequest'] == null) {
            throw new runtime.RequiredError(
                'inviteAcceptRequest',
                'Required parameter "inviteAcceptRequest" was null or undefined when calling inviteAccept().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/users/invite/accept`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: InviteAcceptRequestToJSON(requestParameters['inviteAcceptRequest']),
        };
    }

    async inviteAcceptRaw(requestParameters: UserControllerApiInviteAcceptOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<RegisterResponse>> {
        const requestOptions = await this.inviteAcceptRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => RegisterResponseFromJSON(jsonValue));
    }

    async inviteAccept(requestParameters: UserControllerApiInviteAcceptOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<RegisterResponse> {
        const response = await this.inviteAcceptRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async inviteEndpointRequestOpts(requestParameters: UserControllerApiInviteEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['inviteRequest'] == null) {
            throw new runtime.RequiredError(
                'inviteRequest',
                'Required parameter "inviteRequest" was null or undefined when calling inviteEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/users/invite`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: InviteRequestToJSON(requestParameters['inviteRequest']),
        };
    }

    async inviteEndpointRaw(requestParameters: UserControllerApiInviteEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<{ [key: string]: string; }>> {
        const requestOptions = await this.inviteEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse<any>(response);
    }

    async inviteEndpoint(requestParameters: UserControllerApiInviteEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<{ [key: string]: string; }> {
        const response = await this.inviteEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async list2RequestOpts(requestParameters: UserControllerApiList2Request): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        if (requestParameters['keyword'] != null) {
            queryParameters['keyword'] = requestParameters['keyword'];
        }

        if (requestParameters['status'] != null) {
            queryParameters['status'] = requestParameters['status'];
        }

        if (requestParameters['page'] != null) {
            queryParameters['page'] = requestParameters['page'];
        }

        if (requestParameters['size'] != null) {
            queryParameters['size'] = requestParameters['size'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async list2Raw(requestParameters: UserControllerApiList2Request, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<PageResultUserDirectoryResponse>> {
        const requestOptions = await this.list2RequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => PageResultUserDirectoryResponseFromJSON(jsonValue));
    }

    async list2(requestParameters: UserControllerApiList2Request = {}, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<PageResultUserDirectoryResponse> {
        const response = await this.list2Raw(requestParameters, initOverrides);
        return await response.value();
    }

    async myPermissionsRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users/me/permissions`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async myPermissionsRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<MyPermissionsResponse>> {
        const requestOptions = await this.myPermissionsRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => MyPermissionsResponseFromJSON(jsonValue));
    }

    async myPermissions(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<MyPermissionsResponse> {
        const response = await this.myPermissionsRaw(initOverrides);
        return await response.value();
    }

    async registerEndpointRequestOpts(requestParameters: UserControllerApiRegisterEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['registerRequest'] == null) {
            throw new runtime.RequiredError(
                'registerRequest',
                'Required parameter "registerRequest" was null or undefined when calling registerEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/register`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: RegisterRequestToJSON(requestParameters['registerRequest']),
        };
    }

    async registerEndpointRaw(requestParameters: UserControllerApiRegisterEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<RegisterResponse>> {
        const requestOptions = await this.registerEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => RegisterResponseFromJSON(jsonValue));
    }

    async registerEndpoint(requestParameters: UserControllerApiRegisterEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<RegisterResponse> {
        const response = await this.registerEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async resetPasswordEndpointRequestOpts(requestParameters: UserControllerApiResetPasswordEndpointRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling resetPasswordEndpoint().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/users/{id}/reset-password`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async resetPasswordEndpointRaw(requestParameters: UserControllerApiResetPasswordEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ResetPasswordResponse>> {
        const requestOptions = await this.resetPasswordEndpointRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ResetPasswordResponseFromJSON(jsonValue));
    }

    async resetPasswordEndpoint(requestParameters: UserControllerApiResetPasswordEndpointRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ResetPasswordResponse> {
        const response = await this.resetPasswordEndpointRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async updateStatusRequestOpts(requestParameters: UserControllerApiUpdateStatusRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling updateStatus().'
            );
        }

        if (requestParameters['updateUserStatusRequest'] == null) {
            throw new runtime.RequiredError(
                'updateUserStatusRequest',
                'Required parameter "updateUserStatusRequest" was null or undefined when calling updateStatus().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/users/{id}/status`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: UpdateUserStatusRequestToJSON(requestParameters['updateUserStatusRequest']),
        };
    }

    async updateStatusRaw(requestParameters: UserControllerApiUpdateStatusRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.updateStatusRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async updateStatus(requestParameters: UserControllerApiUpdateStatusRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.updateStatusRaw(requestParameters, initOverrides);
    }

    async userinfoRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/userinfo`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async userinfoRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<UserInfoResponse>> {
        const requestOptions = await this.userinfoRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => UserInfoResponseFromJSON(jsonValue));
    }

    async userinfo(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<UserInfoResponse> {
        const response = await this.userinfoRaw(initOverrides);
        return await response.value();
    }

}

export const List2StatusEnum = {
    Active: 'active',
    Inactive: 'inactive'
} as const;
export type List2StatusEnum = typeof List2StatusEnum[keyof typeof List2StatusEnum];
