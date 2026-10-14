/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface UserInfoResponse {

    avatarUrl?: string;

    displayName?: string;

    ownerTeamId?: string;

    primaryEmail?: string;

    roles?: Array<string>;

    status?: UserInfoResponseStatusEnum;

    userId?: string;

    username?: string;
}

export const UserInfoResponseStatusEnum = {
    Active: 'active',
    Inactive: 'inactive'
} as const;
export type UserInfoResponseStatusEnum = typeof UserInfoResponseStatusEnum[keyof typeof UserInfoResponseStatusEnum];

export function instanceOfUserInfoResponse(value: object): value is UserInfoResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function UserInfoResponseFromJSON(json: any): UserInfoResponse {
    return UserInfoResponseFromJSONTyped(json, false);
}

export function UserInfoResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): UserInfoResponse {
    if (json == null) {
        return json;
    }
    return {

        'avatarUrl': json['avatarUrl'] == null ? undefined : json['avatarUrl'],
        'displayName': json['displayName'] == null ? undefined : json['displayName'],
        'ownerTeamId': json['ownerTeamId'] == null ? undefined : json['ownerTeamId'],
        'primaryEmail': json['primaryEmail'] == null ? undefined : json['primaryEmail'],
        'roles': json['roles'] == null ? undefined : json['roles'],
        'status': json['status'] == null ? undefined : json['status'],
        'userId': json['userId'] == null ? undefined : json['userId'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function UserInfoResponseToJSON(json: any): UserInfoResponse {
    return UserInfoResponseToJSONTyped(json, false);
}

export function UserInfoResponseToJSONTyped(value?: UserInfoResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'avatarUrl': value['avatarUrl'],
        'displayName': value['displayName'],
        'ownerTeamId': value['ownerTeamId'],
        'primaryEmail': value['primaryEmail'],
        'roles': value['roles'],
        'status': value['status'],
        'userId': value['userId'],
        'username': value['username'],
    };
}
